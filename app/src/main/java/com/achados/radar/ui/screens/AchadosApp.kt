package com.achados.radar.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.achados.radar.data.AchadosRepository
import com.achados.radar.data.Deal
import com.achados.radar.data.DealCategory
import com.achados.radar.data.FirestoreSyncService
import com.achados.radar.data.SampleDeals
import com.achados.radar.data.SortOption
import com.achados.radar.data.Store
import com.achados.radar.data.TelegramSyncService
import com.achados.radar.data.formatBrl
import com.achados.radar.ui.components.DealCard
import com.achados.radar.ui.components.FeaturedDealBanner
import com.achados.radar.ui.theme.BgDark
import com.achados.radar.ui.theme.BorderSubtle
import com.achados.radar.ui.theme.BrandAmber
import com.achados.radar.ui.theme.BrandOrange
import com.achados.radar.ui.theme.DiscountGreen
import com.achados.radar.ui.theme.SurfaceDark
import com.achados.radar.ui.theme.SurfaceElevated
import com.achados.radar.ui.theme.TextMuted
import com.achados.radar.ui.theme.TextPrimary
import com.achados.radar.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private enum class BottomTab(val label: String) {
    RADAR("Radar"),
    FAVORITES("Favoritos"),
    ADD("Novo Achado")
}

@Composable
fun AchadosApp() {
    val context = LocalContext.current
    val repository = remember { AchadosRepository(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var customDeals by remember { mutableStateOf(repository.loadCustomDeals()) }
    var syncedDeals by remember { mutableStateOf(repository.loadCachedTelegramDeals()) }
    var favoriteIds by remember { mutableStateOf(repository.loadFavoriteIds()) }
    var heatedIds by remember { mutableStateOf(repository.loadHeatedIds()) }
    var isSyncing by remember { mutableStateOf(false) }
    var syncStatusLabel by remember { mutableStateOf("Firestore") }

    val allDeals = remember(customDeals, syncedDeals) {
        val baseFeed = if (syncedDeals.isNotEmpty()) syncedDeals else SampleDeals.initialList()
        customDeals + baseFeed
    }

    var currentTab by remember { mutableStateOf(BottomTab.RADAR) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStore by remember { mutableStateOf<Store?>(null) }
    var selectedCategory by remember { mutableStateOf<DealCategory?>(null) }
    var sortOption by remember { mutableStateOf(SortOption.RECENT) }
    var selectedDeal by remember { mutableStateOf<Deal?>(null) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun syncFeeds(showFeedback: Boolean) {
        if (isSyncing) return
        scope.launch {
            isSyncing = true
            val fsResult = FirestoreSyncService.fetchDeals()
            val tgResult = TelegramSyncService.fetchChannelDeals(TelegramSyncService.DEFAULT_CHANNEL)
            isSyncing = false

            val seenUrls = HashSet<String>()
            val merged = buildList {
                fsResult.deals.forEach { deal ->
                    if (seenUrls.add(deal.buyUrl)) add(deal)
                }
                tgResult.deals.forEach { deal ->
                    if (seenUrls.add(deal.buyUrl)) add(deal)
                }
            }.sortedByDescending { it.createdAtMillis }

            if (merged.isNotEmpty()) {
                syncedDeals = merged
                repository.saveCachedTelegramDeals(merged)
                syncStatusLabel = if (fsResult.deals.isNotEmpty()) {
                    "Firestore • ${merged.size}"
                } else {
                    "@buscamu • ${merged.size}"
                }
                if (showFeedback) {
                    showMessage("${merged.size} ofertas sincronizadas!")
                }
            } else if (showFeedback) {
                showMessage(fsResult.error ?: tgResult.error ?: "Nenhuma oferta encontrada agora.")
            }
        }
    }

    LaunchedEffect(Unit) {
        syncFeeds(showFeedback = false)
    }

    fun toggleFavorite(dealId: String) {
        val next = if (dealId in favoriteIds) {
            favoriteIds - dealId
        } else {
            favoriteIds + dealId
        }
        favoriteIds = next
        repository.saveFavoriteIds(next)
        showMessage(if (dealId in next) "Oferta salva nos favoritos!" else "Removida dos favoritos.")
    }

    fun toggleHeat(dealId: String) {
        val next = if (dealId in heatedIds) heatedIds - dealId else heatedIds + dealId
        heatedIds = next
        repository.saveHeatedIds(next)
    }

    fun copyCoupon(code: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Cupom Achados", code))
        showMessage("Cupom $code copiado!")
    }

    fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            showMessage("Não foi possível abrir o link.")
        }
    }

    fun openOfferUrl(deal: Deal) = openExternalUrl(deal.buyUrl)

    fun shareDeal(deal: Deal) {
        val couponText = deal.coupon?.let { "\nCupom: $it" } ?: ""
        val shareBody = buildString {
            append("🔥 Achado na ${deal.store.displayName}!\n")
            append("${deal.title}\n")
            append("Por ${formatBrl(deal.promoPrice)}")
            if (deal.discountPercent > 0) append(" (-${deal.discountPercent}%)")
            append(couponText)
            append("\n\nLink: ${deal.buyUrl}")
            append("\nCanal: https://t.me/buscamu")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareBody)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Compartilhar oferta"))
    }

    val filteredDeals = remember(allDeals, searchQuery, selectedStore, selectedCategory, sortOption, heatedIds) {
        allDeals
            .filter { deal ->
                val matchesStore = selectedStore == null || deal.store == selectedStore
                val matchesCategory = selectedCategory == null || deal.category == selectedCategory
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    deal.title.contains(q, ignoreCase = true) ||
                    deal.description.contains(q, ignoreCase = true) ||
                    deal.store.displayName.contains(q, ignoreCase = true) ||
                    (deal.coupon?.contains(q, ignoreCase = true) == true)
                matchesStore && matchesCategory && matchesQuery
            }
            .let { list ->
                when (sortOption) {
                    SortOption.RECENT -> list.sortedByDescending { it.createdAtMillis }
                    SortOption.HOT -> list.sortedByDescending { it.heatScore + if (it.id in heatedIds) 1 else 0 }
                    SortOption.BIGGEST_DISCOUNT -> list.sortedByDescending { it.discountPercent }
                    SortOption.LOWEST_PRICE -> list.sortedBy { it.promoPrice }
                }
            }
    }

    val featuredDeal = remember(allDeals) {
        allDeals.maxByOrNull { it.discountPercent } ?: allDeals.firstOrNull()
    }

    val favoriteDeals = remember(allDeals, favoriteIds) {
        allDeals.filter { it.id in favoriteIds }
    }

    Scaffold(
        containerColor = BgDark,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            AchadosTopBar(
                statusLabel = syncStatusLabel,
                isSyncing = isSyncing,
                isLive = syncedDeals.isNotEmpty(),
                onSyncClick = { syncFeeds(showFeedback = true) },
                onOpenTelegramClick = { openExternalUrl("https://t.me/buscamu") }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == BottomTab.RADAR,
                    onClick = { currentTab = BottomTab.RADAR },
                    icon = { Icon(Icons.Default.LocalOffer, contentDescription = "Radar") },
                    label = { Text(BottomTab.RADAR.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandOrange,
                        selectedTextColor = BrandOrange,
                        indicatorColor = BrandOrange.copy(alpha = 0.16f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == BottomTab.FAVORITES,
                    onClick = { currentTab = BottomTab.FAVORITES },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (favoriteDeals.isNotEmpty()) {
                                    Badge(containerColor = BrandOrange, contentColor = Color.White) {
                                        Text(favoriteDeals.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favoritos")
                        }
                    },
                    label = { Text(BottomTab.FAVORITES.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandOrange,
                        selectedTextColor = BrandOrange,
                        indicatorColor = BrandOrange.copy(alpha = 0.16f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == BottomTab.ADD,
                    onClick = { currentTab = BottomTab.ADD },
                    icon = { Icon(Icons.Default.AddCircleOutline, contentDescription = "Novo Achado") },
                    label = { Text(BottomTab.ADD.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandOrange,
                        selectedTextColor = BrandOrange,
                        indicatorColor = BrandOrange.copy(alpha = 0.16f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                BottomTab.RADAR -> {
                    RadarFeedContent(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedStore = selectedStore,
                        onSelectStore = { selectedStore = it },
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = it },
                        sortOption = sortOption,
                        onSelectSort = { sortOption = it },
                        featuredDeal = if (searchQuery.isBlank() && selectedStore == null && selectedCategory == null) featuredDeal else null,
                        deals = filteredDeals,
                        favoriteIds = favoriteIds,
                        heatedIds = heatedIds,
                        onOpenDetail = { selectedDeal = it },
                        onToggleFavorite = ::toggleFavorite,
                        onToggleHeat = ::toggleHeat,
                        onCopyCoupon = ::copyCoupon,
                        onBuyClick = ::openOfferUrl
                    )
                }

                BottomTab.FAVORITES -> {
                    FavoritesContent(
                        deals = favoriteDeals,
                        heatedIds = heatedIds,
                        onOpenDetail = { selectedDeal = it },
                        onToggleFavorite = ::toggleFavorite,
                        onToggleHeat = ::toggleHeat,
                        onCopyCoupon = ::copyCoupon,
                        onBuyClick = ::openOfferUrl
                    )
                }

                BottomTab.ADD -> {
                    AddDealScreen(
                        onPublishDeal = { newDeal ->
                            val updated = listOf(newDeal) + customDeals
                            customDeals = updated
                            repository.saveCustomDeals(updated)
                            currentTab = BottomTab.RADAR
                            selectedStore = null
                            selectedCategory = null
                            searchQuery = ""
                            sortOption = SortOption.RECENT
                            showMessage("Novo achado publicado no radar!")
                        }
                    )
                }
            }
        }
    }

    selectedDeal?.let { deal ->
        DealDetailSheet(
            deal = deal,
            isFavorite = deal.id in favoriteIds,
            onDismiss = { selectedDeal = null },
            onToggleFavorite = { toggleFavorite(deal.id) },
            onCopyCoupon = ::copyCoupon,
            onShare = { shareDeal(deal) },
            onBuyClick = { openOfferUrl(deal) }
        )
    }
}

@Composable
private fun AchadosTopBar(
    statusLabel: String,
    isSyncing: Boolean,
    isLive: Boolean,
    onSyncClick: () -> Unit,
    onOpenTelegramClick: () -> Unit
) {
    Surface(
        color = BgDark,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "Achados",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isLive) "Ao vivo de @buscamu" else "Radar de ofertas diárias",
                        color = if (isLive) DiscountGreen else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isLive) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.clickable { onOpenTelegramClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Abrir Telegram",
                            tint = Color(0xFF29B6F6),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = statusLabel,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onSyncClick,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated)
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = BrandOrange,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sincronizar @buscamu",
                            tint = BrandAmber,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarFeedContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedStore: Store?,
    onSelectStore: (Store?) -> Unit,
    selectedCategory: DealCategory?,
    onSelectCategory: (DealCategory?) -> Unit,
    sortOption: SortOption,
    onSelectSort: (SortOption) -> Unit,
    featuredDeal: Deal?,
    deals: List<Deal>,
    favoriteIds: Set<String>,
    heatedIds: Set<String>,
    onOpenDetail: (Deal) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleHeat: (String) -> Unit,
    onCopyCoupon: (String) -> Unit,
    onBuyClick: (Deal) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Buscar produto, loja ou cupom...",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpar busca",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandOrange,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
        }

        // Store filters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStore == null,
                    onClick = { onSelectStore(null) },
                    label = { Text("Todas as lojas", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandOrange,
                        selectedLabelColor = Color.White,
                        containerColor = SurfaceElevated,
                        labelColor = TextSecondary
                    )
                )
                Store.entries.forEach { store ->
                    val selected = selectedStore == store
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectStore(if (selected) null else store) },
                        label = {
                            Text(
                                text = store.displayName,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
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

        // Category filters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("Todas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SurfaceElevated,
                        selectedLabelColor = BrandAmber,
                        containerColor = SurfaceDark,
                        labelColor = TextSecondary
                    )
                )
                DealCategory.entries.forEach { category ->
                    val selected = selectedCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(if (selected) null else category) },
                        label = { Text("${category.emoji} ${category.displayName}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange.copy(alpha = 0.22f),
                            selectedLabelColor = BrandAmber,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        if (featuredDeal != null) {
            item {
                FeaturedDealBanner(
                    deal = featuredDeal,
                    onOpenDetail = { onOpenDetail(featuredDeal) },
                    onBuyClick = { onBuyClick(featuredDeal) }
                )
            }
        }

        // Sort row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SortOption.entries.forEach { option ->
                    val selected = sortOption == option
                    Surface(
                        onClick = { onSelectSort(option) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) TextPrimary else SurfaceDark,
                        border = BorderStroke(1.dp, if (selected) TextPrimary else BorderSubtle)
                    ) {
                        Text(
                            text = option.label,
                            color = if (selected) BgDark else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (deals.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Nenhuma oferta encontrada",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tente limpar os filtros ou buscar por outro termo.",
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(deals, key = { it.id }) { deal ->
                DealCard(
                    deal = deal,
                    isFavorite = deal.id in favoriteIds,
                    isHeated = deal.id in heatedIds,
                    onCardClick = { onOpenDetail(deal) },
                    onToggleFavorite = { onToggleFavorite(deal.id) },
                    onToggleHeat = { onToggleHeat(deal.id) },
                    onCopyCoupon = onCopyCoupon,
                    onBuyClick = { onBuyClick(deal) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun FavoritesContent(
    deals: List<Deal>,
    heatedIds: Set<String>,
    onOpenDetail: (Deal) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleHeat: (String) -> Unit,
    onCopyCoupon: (String) -> Unit,
    onBuyClick: (Deal) -> Unit
) {
    if (deals.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Seus favoritos aparecerão aqui",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Toque no coração em qualquer oferta do Radar para salvar e acessar rápido depois.",
                color = TextSecondary,
                textAlign = TextAlign.Center,
                fontSize = 14.sp
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Ofertas Salvas (${deals.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
            items(deals, key = { it.id }) { deal ->
                DealCard(
                    deal = deal,
                    isFavorite = true,
                    isHeated = deal.id in heatedIds,
                    onCardClick = { onOpenDetail(deal) },
                    onToggleFavorite = { onToggleFavorite(deal.id) },
                    onToggleHeat = { onToggleHeat(deal.id) },
                    onCopyCoupon = onCopyCoupon,
                    onBuyClick = { onBuyClick(deal) }
                )
            }
        }
    }
}
