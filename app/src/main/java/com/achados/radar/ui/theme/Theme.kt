package com.achados.radar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BgDark = Color(0xFF0D0F14)
val SurfaceDark = Color(0xFF151922)
val SurfaceElevated = Color(0xFF1E2433)
val BorderSubtle = Color(0xFF283044)
val TextPrimary = Color(0xFFF5F7FA)
val TextSecondary = Color(0xFF9AA4B8)
val TextMuted = Color(0xFF6B758A)

val BrandOrange = Color(0xFFFF5722)
val BrandAmber = Color(0xFFFFB300)
val DiscountGreen = Color(0xFF00C853)
val DiscountGreenBg = Color(0x2200C853)
val HotRed = Color(0xFFFF3D57)

// Official marketplace brand colors
val ShopeeColor = Color(0xFFEE4D2D)
val ShopeeOnColor = Color(0xFFFFFFFF)
val MercadoLivreColor = Color(0xFFFFE600)
val MercadoLivreOnColor = Color(0xFF1E235A)
val AmazonColor = Color(0xFFFF9900)
val AmazonOnColor = Color(0xFF131921)
val AliExpressColor = Color(0xFFE62E04)
val AliExpressOnColor = Color(0xFFFFFFFF)

private val AchadosColorScheme = darkColorScheme(
    primary = BrandOrange,
    onPrimary = Color.White,
    secondary = BrandAmber,
    onSecondary = Color(0xFF141414),
    tertiary = DiscountGreen,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = HotRed,
    onError = Color.White
)

private val AchadosTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun AchadosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AchadosColorScheme,
        typography = AchadosTypography,
        content = content
    )
}
