package com.achados.radar.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class FirestoreSyncResult(
    val deals: List<Deal>,
    val error: String? = null
)

object FirestoreSyncService {
    private const val PROJECT_ID = "empyrean-league-g3zd3"
    private const val DATABASE_ID = "achados-db"
    private const val COLLECTION = "ofertas"

    suspend fun fetchDeals(): FirestoreSyncResult = withContext(Dispatchers.IO) {
        try {
            val endpoint = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/$DATABASE_ID/documents/$COLLECTION?pageSize=100"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
            }

            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                return@withContext FirestoreSyncResult(
                    deals = emptyList(),
                    error = "Firestore HTTP $code"
                )
            }

            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            conn.disconnect()

            val root = JSONObject(body)
            val docs = root.optJSONArray("documents")
                ?: return@withContext FirestoreSyncResult(deals = emptyList())

            val parsed = buildList {
                for (i in 0 until docs.length()) {
                    val doc = docs.optJSONObject(i) ?: continue
                    val fields = doc.optJSONObject("fields") ?: continue

                    val id = readString(fields, "id").ifBlank {
                        doc.optString("name", "").substringAfterLast("/")
                    }
                    val title = readString(fields, "title")
                    val buyUrl = readString(fields, "buyUrl")
                    val promoPrice = readDouble(fields, "promoPrice")
                    if (id.isBlank() || title.isBlank() || buyUrl.isBlank() || promoPrice <= 0.0) {
                        continue
                    }

                    val originalPrice = readDouble(fields, "originalPrice").let {
                        if (it > promoPrice) it else promoPrice
                    }
                    val discount = readInt(fields, "discountPercent")
                    val rating = readDouble(fields, "rating")
                    val sales = readInt(fields, "sales")
                    val createdAt = readLong(fields, "createdAtMillis").let {
                        if (it > 0L) it else System.currentTimeMillis()
                    }
                    val officialStore = readBool(fields, "officialStore")
                    val shopName = readString(fields, "shopName")

                    val heat = (90 + discount * 4 + (if (officialStore) 40 else 0) + (sales / 20))
                        .coerceIn(60, 999)

                    add(
                        Deal(
                            id = "fs-$id",
                            title = title,
                            description = readString(fields, "description"),
                            store = Store.fromNameOrDefault(readString(fields, "store")),
                            category = DealCategory.fromNameOrDefault(readString(fields, "category")),
                            originalPrice = originalPrice,
                            promoPrice = promoPrice,
                            coupon = readString(fields, "coupon").ifBlank { null },
                            buyUrl = buyUrl,
                            imageUrl = readString(fields, "imageUrl"),
                            postedAgo = formatRelativeTime(createdAt),
                            heatScore = heat,
                            isFeatured = false,
                            freeShipping = readBool(fields, "freeShipping", true),
                            officialStore = officialStore,
                            shopName = shopName,
                            rating = rating,
                            sales = sales,
                            createdAtMillis = createdAt
                        )
                    )
                }
            }.sortedByDescending { it.createdAtMillis }

            FirestoreSyncResult(deals = parsed)
        } catch (e: Exception) {
            FirestoreSyncResult(
                deals = emptyList(),
                error = e.localizedMessage ?: "Erro ao conectar ao Firestore"
            )
        }
    }

    private fun readString(fields: JSONObject, key: String): String =
        fields.optJSONObject(key)?.optString("stringValue", "") ?: ""

    private fun readDouble(fields: JSONObject, key: String): Double {
        val obj = fields.optJSONObject(key) ?: return 0.0
        if (obj.has("doubleValue")) return obj.optDouble("doubleValue", 0.0)
        if (obj.has("integerValue")) return obj.optString("integerValue", "0").toDoubleOrNull() ?: 0.0
        return 0.0
    }

    private fun readInt(fields: JSONObject, key: String): Int {
        val obj = fields.optJSONObject(key) ?: return 0
        if (obj.has("integerValue")) return obj.optString("integerValue", "0").toIntOrNull() ?: 0
        if (obj.has("doubleValue")) return obj.optDouble("doubleValue", 0.0).toInt()
        return 0
    }

    private fun readLong(fields: JSONObject, key: String): Long {
        val obj = fields.optJSONObject(key) ?: return 0L
        if (obj.has("integerValue")) return obj.optString("integerValue", "0").toLongOrNull() ?: 0L
        if (obj.has("doubleValue")) return obj.optDouble("doubleValue", 0.0).toLong()
        return 0L
    }

    private fun readBool(fields: JSONObject, key: String, default: Boolean = false): Boolean {
        val obj = fields.optJSONObject(key) ?: return default
        return obj.optBoolean("booleanValue", default)
    }

    private fun formatRelativeTime(timestampMillis: Long): String {
        val diffMin = ((System.currentTimeMillis() - timestampMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 2 -> "agora"
            diffMin < 60 -> "há $diffMin min"
            diffMin < 60 * 24 -> "há ${diffMin / 60}h"
            diffMin < 60 * 48 -> "ontem"
            else -> "há ${diffMin / (60 * 24)}d"
        }
    }
}
