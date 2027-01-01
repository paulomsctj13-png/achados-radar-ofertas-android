package com.achados.radar.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class GitHubFeedSyncResult(
    val deals: List<Deal>,
    val error: String? = null
)

object GitHubFeedSyncService {
    private const val FEED_URL =
        "https://raw.githubusercontent.com/paulomsctj13-png/achados-radar-ofertas-android/feed/ofertas_app.json"

    suspend fun fetchDeals(): GitHubFeedSyncResult = withContext(Dispatchers.IO) {
        try {
            val url = URL("$FEED_URL?t=${System.currentTimeMillis() / 60_000L}")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
            }

            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                return@withContext GitHubFeedSyncResult(
                    deals = emptyList(),
                    error = "Feed HTTP $code"
                )
            }

            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            conn.disconnect()

            val root = JSONObject(body)
            val arr = root.optJSONArray("deals")
                ?: return@withContext GitHubFeedSyncResult(deals = emptyList())

            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "")
                    val title = obj.optString("title", "")
                    val buyUrl = obj.optString("buyUrl", "")
                    val promoPrice = obj.optDouble("promoPrice", 0.0)
                    if (id.isBlank() || title.isBlank() || buyUrl.isBlank() || promoPrice <= 0.0) {
                        continue
                    }

                    val originalPrice = obj.optDouble("originalPrice", promoPrice).let {
                        if (it > promoPrice) it else promoPrice
                    }
                    val discount = obj.optInt("discountPercent", 0)
                    val rating = obj.optDouble("rating", 0.0)
                    val sales = obj.optInt("sales", 0)
                    val officialStore = obj.optBoolean("officialStore", false)
                    val shopName = obj.optString("shopName", "")
                    val createdAt = obj.optLong("createdAtMillis", System.currentTimeMillis())

                    val heat = (90 + discount * 4 + (if (officialStore) 40 else 0) + (sales / 20))
                        .coerceIn(60, 999)

                    add(
                        Deal(
                            id = "feed-$id",
                            title = title,
                            description = obj.optString("description", ""),
                            store = Store.fromNameOrDefault(obj.optString("store", "SHOPEE")),
                            category = DealCategory.fromNameOrDefault(obj.optString("category", "CASA")),
                            originalPrice = originalPrice,
                            promoPrice = promoPrice,
                            coupon = obj.optString("coupon", "").ifBlank { null },
                            buyUrl = buyUrl,
                            imageUrl = obj.optString("imageUrl", ""),
                            postedAgo = formatRelativeTime(createdAt),
                            heatScore = heat,
                            isFeatured = false,
                            freeShipping = obj.optBoolean("freeShipping", true),
                            officialStore = officialStore,
                            shopName = shopName,
                            rating = rating,
                            sales = sales,
                            createdAtMillis = createdAt
                        )
                    )
                }
            }.sortedByDescending { it.createdAtMillis }

            GitHubFeedSyncResult(deals = parsed)
        } catch (e: Exception) {
            GitHubFeedSyncResult(
                deals = emptyList(),
                error = e.localizedMessage ?: "Erro ao carregar feed de ofertas"
            )
        }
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
