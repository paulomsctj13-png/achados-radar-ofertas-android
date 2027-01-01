package com.achados.radar.data

import androidx.compose.ui.graphics.Color
import com.achados.radar.ui.theme.AliExpressColor
import com.achados.radar.ui.theme.AliExpressOnColor
import com.achados.radar.ui.theme.AmazonColor
import com.achados.radar.ui.theme.AmazonOnColor
import com.achados.radar.ui.theme.MercadoLivreColor
import com.achados.radar.ui.theme.MercadoLivreOnColor
import com.achados.radar.ui.theme.ShopeeColor
import com.achados.radar.ui.theme.ShopeeOnColor
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

enum class Store(
    val displayName: String,
    val badgeColor: Color,
    val badgeTextColor: Color,
    val baseUrl: String
) {
    SHOPEE("Shopee", ShopeeColor, ShopeeOnColor, "https://shopee.com.br"),
    ALIEXPRESS("AliExpress", AliExpressColor, AliExpressOnColor, "https://pt.aliexpress.com"),
    MERCADO_LIVRE("Mercado Livre", MercadoLivreColor, MercadoLivreOnColor, "https://www.mercadolivre.com.br"),
    AMAZON("Amazon", AmazonColor, AmazonOnColor, "https://www.amazon.com.br");

    companion object {
        fun fromNameOrDefault(name: String): Store =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SHOPEE
    }
}

enum class DealCategory(val displayName: String, val emoji: String) {
    ELETRONICOS("Eletrônicos", "📱"),
    CASA("Casa & Cozinha", "🏠"),
    MODA("Moda", "👟"),
    BELEZA("Beleza", "✨"),
    GAMES("Games", "🎮"),
    MERCADO("Mercado", "🛒");

    companion object {
        fun fromNameOrDefault(name: String): DealCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ELETRONICOS
    }
}

enum class SortOption(val label: String) {
    HOT("Mais Quentes"),
    BIGGEST_DISCOUNT("Maior Desconto"),
    LOWEST_PRICE("Menor Preço"),
    RECENT("Mais Recentes")
}

data class Deal(
    val id: String,
    val title: String,
    val description: String,
    val store: Store,
    val category: DealCategory,
    val originalPrice: Double,
    val promoPrice: Double,
    val coupon: String? = null,
    val buyUrl: String,
    val imageUrl: String = "",
    val postedAgo: String = "Agora",
    val heatScore: Int = 100,
    val isFeatured: Boolean = false,
    val freeShipping: Boolean = true,
    val officialStore: Boolean = false,
    val shopName: String = "",
    val rating: Double = 0.0,
    val sales: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val discountPercent: Int
        get() = if (originalPrice > promoPrice && originalPrice > 0.0) {
            (((originalPrice - promoPrice) / originalPrice) * 100.0).roundToInt().coerceIn(1, 99)
        } else {
            0
        }

    val savings: Double
        get() = (originalPrice - promoPrice).coerceAtLeast(0.0)
}

fun formatBrl(value: Double): String {
    val nf = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    return nf.format(value)
}

object SampleDeals {
    fun initialList(): List<Deal> = listOf(
        Deal(
            id = "deal-1",
            title = "Fritadeira Elétrica Air Fryer Mondial 4L Grand Family AFN-40-BI",
            description = "Cesto removível antiaderente, controle de temperatura até 200°C e timer de 60 minutos. Menor preço dos últimos 90 dias com entrega Full.",
            store = Store.MERCADO_LIVRE,
            category = DealCategory.CASA,
            originalPrice = 449.90,
            promoPrice = 249.90,
            coupon = "ACHADOS10",
            buyUrl = "https://lista.mercadolivre.com.br/air-fryer-mondial-4l",
            imageUrl = "https://images.unsplash.com/photo-1585515320310-259814833e62?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 8 min",
            heatScore = 412,
            isFeatured = true,
            freeShipping = true,
            createdAtMillis = 1_700_000_010_000L
        ),
        Deal(
            id = "deal-2",
            title = "Fone Bluetooth QCY T13 ANC Cancelamento Ativo de Ruído",
            description = "Até 30h de bateria com estojo, 4 microfones ENC para chamadas nítidas, Bluetooth 5.3 e modo transparência. Estoque no Brasil.",
            store = Store.SHOPEE,
            category = DealCategory.ELETRONICOS,
            originalPrice = 219.90,
            promoPrice = 109.90,
            coupon = "SHOPEE15",
            buyUrl = "https://shopee.com.br/search?keyword=QCY%20T13%20ANC",
            imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 18 min",
            heatScore = 365,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_009_000L
        ),
        Deal(
            id = "deal-3",
            title = "Echo Dot 5ª Geração com Alexa — Cor Preta",
            description = "Áudio ainda mais potente com graves reforçados, sensor de temperatura integrado e automação de casa inteligente. Envio Prime grátis.",
            store = Store.AMAZON,
            category = DealCategory.ELETRONICOS,
            originalPrice = 429.00,
            promoPrice = 269.00,
            coupon = null,
            buyUrl = "https://www.amazon.com.br/s?k=Echo+Dot+5+geracao",
            imageUrl = "https://images.unsplash.com/photo-1543512214-318c7553f230?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 32 min",
            heatScore = 298,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_008_000L
        ),
        Deal(
            id = "deal-4",
            title = "Controle Sem Fio DualSense PS5 Branco Original Sony",
            description = "Resposta tátil imersiva, gatilhos adaptáveis e microfone embutido. Compatível com PS5, PC e Android via Bluetooth.",
            store = Store.AMAZON,
            category = DealCategory.GAMES,
            originalPrice = 499.90,
            promoPrice = 339.90,
            coupon = "GAME20",
            buyUrl = "https://www.amazon.com.br/s?k=Controle+DualSense+PS5",
            imageUrl = "https://images.unsplash.com/photo-1606144042614-b2417e99c4e3?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 45 min",
            heatScore = 274,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_007_000L
        ),
        Deal(
            id = "deal-5",
            title = "Tênis Nike Revolution 7 Masculino Corrida e Caminhada",
            description = "Entressola de espuma macia, cabedal respirável e solado durável para treinos diários. Várias numerações disponíveis.",
            store = Store.MERCADO_LIVRE,
            category = DealCategory.MODA,
            originalPrice = 399.99,
            promoPrice = 229.90,
            coupon = "MODA15",
            buyUrl = "https://lista.mercadolivre.com.br/tenis-nike-revolution-7",
            imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 1h",
            heatScore = 241,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_006_000L
        ),
        Deal(
            id = "deal-6",
            title = "Kit Skincare Principia Vitamina C 10% + Niacinamida 10%",
            description = "Combinação antioxidante e uniformizadora com alta concentração de ativos dermatologicamente testados. Envio imediato.",
            store = Store.SHOPEE,
            category = DealCategory.BELEZA,
            originalPrice = 148.00,
            promoPrice = 89.90,
            coupon = "BELEZA10",
            buyUrl = "https://shopee.com.br/search?keyword=Principia%20Vitamina%20C%20Niacinamida",
            imageUrl = "https://images.unsplash.com/photo-1556228720-195a672e8a03?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 1h",
            heatScore = 219,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_005_000L
        ),
        Deal(
            id = "deal-7",
            title = "Cafeteira Expresso Nespresso Essenza Mini Preta 110V",
            description = "Compacta, 19 bar de pressão, aquecimento rápido em 25 segundos e desligamento automático após 9 minutos.",
            store = Store.AMAZON,
            category = DealCategory.CASA,
            originalPrice = 649.00,
            promoPrice = 399.00,
            coupon = null,
            buyUrl = "https://www.amazon.com.br/s?k=Nespresso+Essenza+Mini",
            imageUrl = "https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 2h",
            heatScore = 195,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_004_000L
        ),
        Deal(
            id = "deal-8",
            title = "Kit 3x Whey Protein Concentrado 900g Sabor Chocolate",
            description = "24g de proteína por porção, baixo teor de carboidratos e excelente solubilidade. Ótimo custo-benefício no kit promocional.",
            store = Store.MERCADO_LIVRE,
            category = DealCategory.MERCADO,
            originalPrice = 299.70,
            promoPrice = 179.90,
            coupon = "FIT10",
            buyUrl = "https://lista.mercadolivre.com.br/whey-protein-concentrado-900g",
            imageUrl = "https://images.unsplash.com/photo-1593095948071-474c5cc2989d?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 2h",
            heatScore = 183,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_003_000L
        ),
        Deal(
            id = "deal-9",
            title = "Smartwatch Amazfit Bip 5 Tela 1.91\" GPS Integrado e Chamadas",
            description = "Mais de 120 modos esportivos, Alexa integrada, monitoramento cardíaco 24h e bateria para até 10 dias de uso típico.",
            store = Store.SHOPEE,
            category = DealCategory.ELETRONICOS,
            originalPrice = 549.00,
            promoPrice = 319.00,
            coupon = "TECH25",
            buyUrl = "https://shopee.com.br/search?keyword=Amazfit%20Bip%205",
            imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 3h",
            heatScore = 167,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_002_000L
        ),
        Deal(
            id = "deal-10",
            title = "Headset Gamer HyperX Cloud Stinger 2 Core Multiplataforma",
            description = "Drivers direcionais de 40mm, microfone giratório com cancelamento de ruído e espuma viscoelástica ultraleve.",
            store = Store.AMAZON,
            category = DealCategory.GAMES,
            originalPrice = 279.90,
            promoPrice = 159.90,
            coupon = null,
            buyUrl = "https://www.amazon.com.br/s?k=HyperX+Cloud+Stinger+2",
            imageUrl = "https://images.unsplash.com/photo-1599669454699-248893623440?auto=format&fit=crop&w=600&q=80",
            postedAgo = "há 4h",
            heatScore = 148,
            isFeatured = false,
            freeShipping = true,
            createdAtMillis = 1_700_000_001_000L
        )
    )
}
