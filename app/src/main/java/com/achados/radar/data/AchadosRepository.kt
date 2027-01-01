package com.achados.radar.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class AchadosRepository(context: Context) {
    private val prefs = context.getSharedPreferences("achados_radar_prefs", Context.MODE_PRIVATE)

    fun loadFavoriteIds(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun saveFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
    }

    fun loadHeatedIds(): Set<String> =
        prefs.getStringSet(KEY_HEATED, emptySet())?.toSet() ?: emptySet()

    fun saveHeatedIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_HEATED, ids).apply()
    }

    fun loadCustomDeals(): List<Deal> = loadDealsList(KEY_CUSTOM_DEALS, "Adicionado por você")

    fun saveCustomDeals(deals: List<Deal>) = saveDealsList(KEY_CUSTOM_DEALS, deals)

    fun loadCachedTelegramDeals(): List<Deal> = loadDealsList(KEY_TELEGRAM_DEALS, "Sincronizado")

    fun saveCachedTelegramDeals(deals: List<Deal>) = saveDealsList(KEY_TELEGRAM_DEALS, deals)

    private fun loadDealsList(key: String, defaultPostedAgo: String): List<Deal> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        Deal(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            description = obj.optString("description", ""),
                            store = Store.fromNameOrDefault(obj.getString("store")),
                            category = DealCategory.fromNameOrDefault(obj.getString("category")),
                            originalPrice = obj.getDouble("originalPrice"),
                            promoPrice = obj.getDouble("promoPrice"),
                            coupon = obj.optString("coupon", "").ifBlank { null },
                            buyUrl = obj.getString("buyUrl"),
                            imageUrl = obj.optString("imageUrl", ""),
                            postedAgo = obj.optString("postedAgo", defaultPostedAgo),
                            heatScore = obj.optInt("heatScore", 1),
                            isFeatured = obj.optBoolean("isFeatured", false),
                            freeShipping = obj.optBoolean("freeShipping", true),
                            officialStore = obj.optBoolean("officialStore", false),
                            shopName = obj.optString("shopName", ""),
                            rating = obj.optDouble("rating", 0.0),
                            sales = obj.optInt("sales", 0),
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveDealsList(key: String, deals: List<Deal>) {
        val arr = JSONArray()
        deals.forEach { deal ->
            val obj = JSONObject().apply {
                put("id", deal.id)
                put("title", deal.title)
                put("description", deal.description)
                put("store", deal.store.name)
                put("category", deal.category.name)
                put("originalPrice", deal.originalPrice)
                put("promoPrice", deal.promoPrice)
                put("coupon", deal.coupon ?: "")
                put("buyUrl", deal.buyUrl)
                put("imageUrl", deal.imageUrl)
                put("postedAgo", deal.postedAgo)
                put("heatScore", deal.heatScore)
                put("isFeatured", deal.isFeatured)
                put("freeShipping", deal.freeShipping)
                put("officialStore", deal.officialStore)
                put("shopName", deal.shopName)
                put("rating", deal.rating)
                put("sales", deal.sales)
                put("createdAtMillis", deal.createdAtMillis)
            }
            arr.put(obj)
        }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    companion object {
        private const val KEY_FAVORITES = "favorite_deal_ids"
        private const val KEY_HEATED = "heated_deal_ids"
        private const val KEY_CUSTOM_DEALS = "custom_deals_json"
        private const val KEY_TELEGRAM_DEALS = "telegram_deals_json"
    }
}
