package com.achados.radar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.achados.radar.data.Deal
import com.achados.radar.data.DealCategory
import com.achados.radar.data.Store
import com.achados.radar.ui.theme.BorderSubtle
import com.achados.radar.ui.theme.BrandOrange
import com.achados.radar.ui.theme.DiscountGreen
import com.achados.radar.ui.theme.HotRed
import com.achados.radar.ui.theme.SurfaceDark
import com.achados.radar.ui.theme.SurfaceElevated
import com.achados.radar.ui.theme.TextMuted
import com.achados.radar.ui.theme.TextPrimary
import com.achados.radar.ui.theme.TextSecondary
import java.util.UUID

@Composable
fun AddDealScreen(
    onPublishDeal: (Deal) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedStore by remember { mutableStateOf(Store.SHOPEE) }
    var selectedCategory by remember { mutableStateOf(DealCategory.ELETRONICOS) }
    var originalPriceText by remember { mutableStateOf("") }
    var promoPriceText by remember { mutableStateOf("") }
    var coupon by remember { mutableStateOf("") }
    var buyUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var freeShipping by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandOrange,
        unfocusedBorderColor = BorderSubtle,
        focusedContainerColor = SurfaceDark,
        unfocusedContainerColor = SurfaceDark,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = BrandOrange,
        unfocusedLabelColor = TextSecondary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Cadastrar Novo Achado",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Text(
            text = "Adicione uma promoção da Shopee, Mercado Livre ou Amazon para acompanhar e compartilhar direto do seu radar.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; errorMessage = null },
            label = { Text("Título da oferta *") },
            placeholder = { Text("Ex: Smart TV 50\" 4K Samsung", color = TextMuted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = textFieldColors
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Loja",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Store.entries.forEach { store ->
                    val selected = selectedStore == store
                    FilterChip(
                        selected = selected,
                        onClick = { selectedStore = store },
                        label = {
                            Text(
                                text = store.displayName,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = store.badgeColor,
                            selectedLabelColor = store.badgeTextColor,
                            containerColor = SurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderSubtle,
                            selectedBorderColor = store.badgeColor
                        )
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Categoria",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DealCategory.entries.forEach { category ->
                    val selected = selectedCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = { Text("${category.emoji} ${category.displayName}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = promoPriceText,
                onValueChange = { promoPriceText = it; errorMessage = null },
                label = { Text("Preço promo (R$) *") },
                placeholder = { Text("199,90", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors
            )
            OutlinedTextField(
                value = originalPriceText,
                onValueChange = { originalPriceText = it },
                label = { Text("Preço normal (R$)") },
                placeholder = { Text("349,90", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = textFieldColors
            )
        }

        OutlinedTextField(
            value = buyUrl,
            onValueChange = { buyUrl = it; errorMessage = null },
            label = { Text("Link da oferta (URL) *") },
            placeholder = { Text("https://shopee.com.br/...", color = TextMuted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = textFieldColors
        )

        OutlinedTextField(
            value = coupon,
            onValueChange = { coupon = it.uppercase() },
            label = { Text("Cupom de desconto (opcional)") },
            placeholder = { Text("EX: ACHADOS15", color = TextMuted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = textFieldColors
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Detalhes da oferta (opcional)") },
            placeholder = { Text("Condições, estoque, vendedor oficial...", color = TextMuted) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = textFieldColors
        )

        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Frete grátis disponível",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = freeShipping,
                    onCheckedChange = { freeShipping = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = DiscountGreen
                    )
                )
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = HotRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = {
                val cleanTitle = title.trim()
                val promo = promoPriceText.trim().replace(",", ".").toDoubleOrNull()
                val orig = originalPriceText.trim().replace(",", ".").toDoubleOrNull()
                val cleanUrl = buyUrl.trim()

                when {
                    cleanTitle.length < 3 -> {
                        errorMessage = "Informe um título com pelo menos 3 caracteres."
                    }
                    promo == null || promo <= 0.0 -> {
                        errorMessage = "Informe um preço promocional válido."
                    }
                    cleanUrl.isBlank() -> {
                        errorMessage = "Cole o link de compra da oferta."
                    }
                    else -> {
                        val normalizedUrl = if (cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
                            cleanUrl
                        } else {
                            "https://$cleanUrl"
                        }
                        val finalOriginal = if (orig != null && orig > promo) orig else promo
                        val newDeal = Deal(
                            id = "custom-${UUID.randomUUID()}",
                            title = cleanTitle,
                            description = description.trim().ifBlank {
                                "Oferta adicionada manualmente ao seu Radar Achados."
                            },
                            store = selectedStore,
                            category = selectedCategory,
                            originalPrice = finalOriginal,
                            promoPrice = promo,
                            coupon = coupon.trim().ifBlank { null },
                            buyUrl = normalizedUrl,
                            postedAgo = "Agora",
                            heatScore = 1,
                            freeShipping = freeShipping,
                            createdAtMillis = System.currentTimeMillis()
                        )
                        onPublishDeal(newDeal)
                        title = ""
                        originalPriceText = ""
                        promoPriceText = ""
                        coupon = ""
                        buyUrl = ""
                        description = ""
                        errorMessage = null
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandOrange,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(vertical = 15.dp)
        ) {
            Text(
                text = "Publicar no Radar",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
