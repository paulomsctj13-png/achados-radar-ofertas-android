package com.achados.radar.data

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class TelegramSyncResult(
    val deals: List<Deal>,
    val syncedCount: Int,
    val error: String? = null
)

object TelegramSyncService {
    const val DEFAULT_CHANNEL = "buscamu"

    suspend fun fetchChannelDeals(channel: String = DEFAULT_CHANNEL): TelegramSyncResult =
        withContext(Dispatchers.IO) {
            try {
                val cleanChannel = channel.trim().removePrefix("@")
                    .removePrefix("https://t.me/s/")
                    .removePrefix("https://t.me/")
                    .removeSuffix("/")
                    .ifBlank { DEFAULT_CHANNEL }

                val url = URL("https://t.me/s/$cleanChannel")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 12_000
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
                    )
                }

                val status = conn.responseCode
                if (status != HttpURLConnection.HTTP_OK) {
                    return@withContext TelegramSyncResult(
                        deals = emptyList(),
                        syncedCount = 0,
                        error = "Erro HTTP $status ao conectar em @$cleanChannel"
                    )
                }

                val htmlContent = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                    it.readText()
                }
                conn.disconnect()

                val parsed = parseTelegramHtml(htmlContent, cleanChannel)
                TelegramSyncResult(deals = parsed, syncedCount = parsed.size)
            } catch (e: Exception) {
                TelegramSyncResult(
                    deals = emptyList(),
                    syncedCount = 0,
                    error = "Sem conexão com @$DEFAULT_CHANNEL: ${e.localizedMessage ?: "verifique sua internet"}"
                )
            }
        }

    private fun parseTelegramHtml(htmlContent: String, channel: String): List<Deal> {
        val marker = "data-post=\"$channel/"
        val parts = htmlContent.split(marker)
        if (parts.size <= 1) return emptyList()

        val postIdRegex = Regex("""^(\d+)"""")
        val textRegex = Regex(
            """class="tgme_widget_message_text[^"]*"[^>]*>(.*?)</div>""",
            setOf(RegexOption.DOT_MATCHES_ALL)
        )
        val photoRegex = Regex("""tgme_widget_message_photo_wrap[^>]*style="[^"]*background-image:url\('([^']+)'\)""")
        val fallbackPhotoRegex = Regex("""background-image:url\('?(https://cdn\d*\.telesco\.pe/file/[^'")]+)'?\)""")
        val dateRegex = Regex("""datetime="([^"]+)"""")
        val hrefRegex = Regex("""href="(https?://[^"]+)"""")

        val deals = mutableListOf<Deal>()

        for (i in 1 until parts.size) {
            val block = parts[i]
            val postNumber = postIdRegex.find(block)?.groupValues?.get(1) ?: continue
            val rawTextHtml = textRegex.find(block)?.groupValues?.get(1) ?: continue

            val plainText = decodeHtml(rawTextHtml)
            val lines = plainText.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) continue

            val links = hrefRegex.findAll(block)
                .map { it.groupValues[1] }
                .filter { link ->
                    !link.contains("t.me/$channel", ignoreCase = true) &&
                        !link.contains("telegram.org", ignoreCase = true) &&
                        !link.contains("telesco.pe", ignoreCase = true)
                }
                .distinct()
                .toList()

            val buyUrl = links.firstOrNull { isStoreLink(it) } ?: links.firstOrNull() ?: continue
            val store = detectStore(buyUrl, plainText)

            val imageUrl = photoRegex.find(block)?.groupValues?.get(1)
                ?: fallbackPhotoRegex.find(block)?.groupValues?.get(1)
                ?: ""

            val isoDate = dateRegex.find(block)?.groupValues?.get(1)
            val timestampMillis = parseIsoTimestamp(isoDate)
            val postedAgo = formatRelativeTime(timestampMillis)

            val priceInfo = extractPriceAndDiscount(plainText)
            val promoPrice = priceInfo.first
            val explicitDiscount = priceInfo.second
            val originalPrice = if (explicitDiscount in 1..95 && promoPrice > 0.0) {
                ((promoPrice / (1.0 - explicitDiscount / 100.0)) * 100.0).roundToInt() / 100.0
            } else {
                promoPrice
            }

            val coupon = extractCoupon(plainText)
            val title = extractTitle(lines)
            if (title.length < 3) continue

            val description = extractDescription(lines, title, buyUrl)
            val category = detectCategory("$title $description")

            val baseHeat = (80 + (explicitDiscount * 4) + (postNumber.toIntOrNull()?.rem(50) ?: 10))
                .coerceIn(50, 999)
            val ratingMatch = Regex("""⭐\s*([\d.,]+)\s*\|\s*(\d+)""").find(plainText)
            val ratingVal = ratingMatch?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
            val salesVal = ratingMatch?.groupValues?.get(2)?.toIntOrNull() ?: 0
            val shopMatch = Regex("""Loja oficial:\s*(.+)""", RegexOption.IGNORE_CASE).find(plainText)
            val shopNameVal = shopMatch?.groupValues?.get(1)?.trim() ?: ""
            val isOfficial = shopNameVal.isNotBlank()

            deals.add(
                Deal(
                    id = "tg-$channel-$postNumber",
                    title = title,
                    description = description,
                    store = store,
                    category = category,
                    originalPrice = originalPrice,
                    promoPrice = promoPrice,
                    coupon = coupon,
                    buyUrl = buyUrl,
                    imageUrl = imageUrl,
                    postedAgo = postedAgo,
                    heatScore = baseHeat,
                    isFeatured = false,
                    freeShipping = plainText.contains("frete grátis", ignoreCase = true) || isOfficial,
                    officialStore = isOfficial,
                    shopName = shopNameVal,
                    rating = ratingVal,
                    sales = salesVal,
                    createdAtMillis = timestampMillis
                )
            )
        }

        // Newest posts first; mark top discount / newest as featured
        val sorted = deals.sortedByDescending { it.createdAtMillis }
        return sorted.mapIndexed { idx, deal ->
            if (idx == 0) deal.copy(isFeatured = true) else deal
        }
    }

    private fun decodeHtml(raw: String): String {
        val withBreaks = raw.replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
        return Html.fromHtml(withBreaks, Html.FROM_HTML_MODE_LEGACY).toString()
    }

    private fun isStoreLink(url: String): Boolean {
        val u = url.lowercase(Locale.ROOT)
        return u.contains("shopee") || u.contains("shope.ee") ||
            u.contains("aliexpress") || u.contains("ali.ski") ||
            u.contains("mercadolivre") || u.contains("meli.la") ||
            u.contains("amazon") || u.contains("amzn.to")
    }

    private fun detectStore(url: String, text: String): Store {
        val combined = "${url.lowercase(Locale.ROOT)} ${text.lowercase(Locale.ROOT)}"
        return when {
            combined.contains("aliexpress") || combined.contains("ali.ski") ->
                Store.ALIEXPRESS
            combined.contains("mercadolivre") || combined.contains("meli.la") || combined.contains("mercado livre") ->
                Store.MERCADO_LIVRE
            combined.contains("amazon") || combined.contains("amzn.to") ->
                Store.AMAZON
            else -> Store.SHOPEE
        }
    }

    private fun extractPriceAndDiscount(text: String): Pair<Double, Int> {
        val priceRegex = Regex("""R\$\s*([\d.,]+)""")
        val rawPrice = priceRegex.find(text)?.groupValues?.get(1)
        val promo = parseBrazilianPrice(rawPrice) ?: 0.0

        val discountRegex = Regex("""(\d{1,2})\s*%\s*OFF""", RegexOption.IGNORE_CASE)
        val discount = discountRegex.find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        return promo to discount
    }

    private fun parseBrazilianPrice(raw: String?): Double? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw.trim().trimEnd('.', ',')
        // Handle both "607.90" (bot format) and "1.299,90" (BR format)
        val normalized = when {
            cleaned.contains(",") && cleaned.contains(".") ->
                cleaned.replace(".", "").replace(",", ".")
            cleaned.contains(",") ->
                cleaned.replace(",", ".")
            else -> cleaned
        }
        return normalized.toDoubleOrNull()
    }

    private fun extractCoupon(text: String): String? {
        val couponRegex = Regex(
            """(?:cupom|c[oó]digo)[:\s]+([A-Z0-9_-]{4,20})""",
            RegexOption.IGNORE_CASE
        )
        return couponRegex.find(text)?.groupValues?.get(1)?.uppercase(Locale.ROOT)
    }

    private fun extractTitle(lines: List<String>): String {
        val headerNoise = listOf(
            "PREÇO BAIXO", "OFERTA", "DESTAQUE", "PROMOÇÃO", "ACHADINHO",
            "RELÂMPAGO", "IMPERDÍVEL", "CUPOM"
        )
        val candidate = lines.firstOrNull { line ->
            val upper = line.uppercase(Locale.ROOT)
            val isHeader = line.length <= 24 && headerNoise.any { upper.contains(it) }
            val isMeta = line.startsWith("💰") || line.startsWith("⭐") ||
                line.startsWith("✅") || line.startsWith("🛒") ||
                line.startsWith("📢") || line.startsWith("⚠️") ||
                line.startsWith("http")
            !isHeader && !isMeta
        }
        return candidate ?: lines.first()
    }

    private fun extractDescription(lines: List<String>, title: String, buyUrl: String): String {
        val useful = lines.filter { line ->
            line != title &&
                !line.contains(buyUrl) &&
                !line.startsWith("🛒") &&
                !line.startsWith("📢") &&
                !line.startsWith("⚠️") &&
                !line.startsWith("http") &&
                !line.startsWith("💰") &&
                line.length > 3
        }
        return useful.joinToString("\n").ifBlank {
            "Oferta sincronizada ao vivo do canal @buscamu no Telegram."
        }
    }

    private fun detectCategory(text: String): DealCategory {
        val t = text.lowercase(Locale.ROOT)
        return when {
            listOf("ps5", "xbox", "nintendo", "gamer", "controle", "headset", "teclado mecânico", "mouse gamer")
                .any { t.contains(it) } -> DealCategory.GAMES
            listOf("tênis", "camiseta", "jaqueta", "moletom", "calça", "sandália", "chinelo", "bolsa", "relógio masculino")
                .any { t.contains(it) } -> DealCategory.MODA
            listOf("perfume", "skincare", "shampoo", "hidratante", "vitamina c", "maquiagem", "protetor solar", "creme")
                .any { t.contains(it) } -> DealCategory.BELEZA
            listOf("whey", "café", "chocolate", "creatina", "azeite", "fralda", "ração", "sabão", "detergente")
                .any { t.contains(it) } -> DealCategory.MERCADO
            listOf("tv", "smart", "fone", "bluetooth", "celular", "iphone", "galaxy", "notebook", "monitor", "ssd", "echo", "alexa", "carregador", "powerbank")
                .any { t.contains(it) } -> DealCategory.ELETRONICOS
            else -> DealCategory.CASA
        }
    }

    private fun parseIsoTimestamp(iso: String?): Long {
        if (iso.isNullOrBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(iso)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return System.currentTimeMillis()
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
