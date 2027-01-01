package com.achados.radar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.achados.radar.data.Deal
import com.achados.radar.data.Store
import com.achados.radar.data.formatBrl
import com.achados.radar.ui.theme.BorderSubtle
import com.achados.radar.ui.theme.BrandAmber
import com.achados.radar.ui.theme.BrandOrange
import com.achados.radar.ui.theme.DiscountGreen
import com.achados.radar.ui.theme.DiscountGreenBg
import com.achados.radar.ui.theme.HotRed
import com.achados.radar.ui.theme.SurfaceDark
import com.achados.radar.ui.theme.SurfaceElevated
import com.achados.radar.ui.theme.TextMuted
import com.achados.radar.ui.theme.TextPrimary
import com.achados.radar.ui.theme.TextSecondary

@Composable
fun StoreBadge(store: Store, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = store.badgeColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = store.displayName,
            color = store.badgeTextColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun DiscountBadge(percent: Int, modifier: Modifier = Modifier) {
    if (percent <= 0) return
    Surface(
        modifier = modifier,
        color = DiscountGreen,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = "-$percent%",
            color = Color(0xFF041F0D),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun DealImageBox(
    imageUrl: String,
    fallbackEmoji: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Text(text = fallbackEmoji, fontSize = 34.sp)
                },
                error = {
                    Text(text = fallbackEmoji, fontSize = 34.sp)
                }
            )
        } else {
            Text(text = fallbackEmoji, fontSize = 34.sp)
        }
    }
}

@Composable
fun FeaturedDealBanner(
    deal: Deal,
    onOpenDetail: () -> Unit,
    onBuyClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF2B1710),
                            Color(0xFF1A1624),
                            Color(0xFF141824)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BrandOrange.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = BrandAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "OFERTA RELÂMPAGO",
                                color = BrandAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StoreBadge(deal.store)
                        DiscountBadge(deal.discountPercent)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DealImageBox(
                        imageUrl = deal.imageUrl,
                        fallbackEmoji = deal.category.emoji,
                        modifier = Modifier.size(86.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = deal.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = formatBrl(deal.promoPrice),
                                color = DiscountGreen,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                            if (deal.originalPrice > deal.promoPrice) {
                                Text(
                                    text = formatBrl(deal.originalPrice),
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                        if (deal.savings > 0) {
                            Text(
                                text = "Economize ${formatBrl(deal.savings)}",
                                color = BrandAmber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Button(
                    onClick = onBuyClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 11.dp)
                ) {
                    Text(
                        text = "Aproveitar na ${deal.store.displayName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DealCard(
    deal: Deal,
    isFavorite: Boolean,
    isHeated: Boolean,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHeat: () -> Unit,
    onCopyCoupon: (String) -> Unit,
    onBuyClick: () -> Unit
) {
    val displayedHeat = deal.heatScore + if (isHeated) 1 else 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box {
                    DealImageBox(
                        imageUrl = deal.imageUrl,
                        fallbackEmoji = deal.category.emoji,
                        modifier = Modifier.size(96.dp)
                    )
                    if (deal.discountPercent > 0) {
                        DiscountBadge(
                            percent = deal.discountPercent,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StoreBadge(deal.store)
                            if (deal.officialStore) {
                                Surface(
                                    color = Color(0x2229B6F6),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "✓ Oficial",
                                        color = Color(0xFF4FC3F7),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = deal.postedAgo,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = deal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (deal.rating > 0.0) {
                        val ratingText = buildString {
                            append("★ ${"%.1f".format(deal.rating)}")
                            if (deal.sales > 0) append(" • ${deal.sales} vendidos")
                            if (deal.shopName.isNotBlank()) append(" • ${deal.shopName}")
                        }
                        Text(
                            text = ratingText,
                            color = BrandAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatBrl(deal.promoPrice),
                            color = DiscountGreen,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black
                        )
                        if (deal.originalPrice > deal.promoPrice) {
                            Text(
                                text = formatBrl(deal.originalPrice),
                                color = TextMuted,
                                fontSize = 12.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (deal.freeShipping) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = DiscountGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Frete grátis",
                                    color = DiscountGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (!deal.coupon.isNullOrBlank()) {
                            Surface(
                                color = DiscountGreenBg,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        DiscountGreen.copy(alpha = 0.45f),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onCopyCoupon(deal.coupon) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = deal.coupon,
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copiar cupom",
                                        tint = DiscountGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onToggleHeat,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isHeated) BrandOrange.copy(alpha = 0.2f) else SurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isHeated) BrandOrange else BorderSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Esquentar oferta",
                                tint = if (isHeated) BrandOrange else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${displayedHeat}°",
                                color = if (isHeated) BrandAmber else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceElevated)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favoritar",
                            tint = if (isFavorite) HotRed else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Button(
                    onClick = onBuyClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Ir para a Loja",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
