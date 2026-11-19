package com.example.feature.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.AmmanUiState
import com.example.ui.components.*
import com.example.ui.theme.LocalAmmanColors

/**
 * Screen 4: Home Screen following the amman-store + DMart Ready structure:
 * Delivery bar -> Header Search bar -> Dynamic Delivery Info Line -> Two-Tone Promo Cards ->
 * Order Again (1-tap Reorder) shelf -> 4-up Shop by Category Grid -> Daily Essentials PLP (Grid/List + Sort/Filter).
 */
@Composable
fun HomeScreen(
    state: AmmanUiState,
    filteredProducts: List<Product>,
    onOpenAddressPicker: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenBasket: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenDemoControls: () -> Unit,
    onOpenCategoriesTab: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onSelectHomeCategory: (String?) -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onAddProduct: (String) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onReorderOrder: (String) -> Unit,
    onToggleLayout: () -> Unit,
    onApplySortFilter: (ProductSortOption, ProductFilterState) -> Unit,
    onRetryError: () -> Unit,
    onCallShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    var showSortSheet by remember { mutableStateOf(false) }

    val qtyByProductId = remember(state.basketSummary.lines) {
        state.basketSummary.lines.associate { it.product.id to it.item.qty }
    }

    val pastDeliveredOrders = remember(state.orders) {
        state.orders.filter { it.status == OrderStatus.DELIVERED }
    }

    // Categories that have products in the current catalog
    val categoriesWithProducts = remember(state.categories, state.listedProducts) {
        val catIds = state.listedProducts.map { it.categoryId }.toSet()
        state.categories.filter { it.id in catIds }
    }

    // Group filtered products by category when "All" is selected for a clean category-based grid
    val groupedByCategory = remember(filteredProducts, state.categories, state.selectedHomeCategoryId) {
        val byCatId = filteredProducts.groupBy { it.categoryId }
        state.categories.mapNotNull { cat ->
            val items = byCatId[cat.id]
            if (items.isNullOrEmpty()) null else cat to items
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen")
    ) {
        // Sticky Brand & Delivery Location Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Row 1: Shop name + Open/Closed pill + Lang switch + Cart + Demo Lab
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.shopSettings.displayName(s.language),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            ShopStatusChip(settings = state.shopSettings)
                        }
                        Text(
                            text = if (state.language == AppLanguage.TA) {
                                "${state.shopSettings.nameEn} • ${state.shopSettings.areaTa}"
                            } else {
                                "${state.shopSettings.nameTa} • ${state.shopSettings.areaEn}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.subtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Delivery Location Tap Bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clickable(onClick = onOpenAddressPicker)
                                .testTag("home_delivery_address_bar")
                        ) {
                            val addr = state.selectedAddress
                            Icon(
                                imageVector = if (addr != null && !addr.isWithinRadius) Icons.Rounded.LocationOff else Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (addr != null && !addr.isWithinRadius) ext.errorPanelText else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (addr != null) {
                                    "${addr.label}: ${addr.addressLine}"
                                } else {
                                    s.selectDeliveryAddress
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (addr != null && !addr.isWithinRadius) ext.errorPanelText else ext.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = s.changeAction,
                                tint = ext.mutedText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Instant Tamil <-> English toggle pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.brandSoft,
                            border = BorderStroke(1.dp, ext.brandStroke),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clickable(onClick = onToggleLanguage)
                                .testTag("home_language_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(
                                    text = if (state.language == AppLanguage.TA) "En" else "தமிழ்",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Experiment / QA Controls quick button
                        IconButton(
                            onClick = onOpenDemoControls,
                            modifier = Modifier.size(48.dp).testTag("home_demo_lab_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = s.experimentControlsSetting,
                                tint = ext.mutedText
                            )
                        }

                        // Shopping Cart icon with live item count badge at top-right corner
                        HeaderCartIconButton(
                            itemCount = state.basketSummary.itemCount,
                            onClick = onOpenBasket,
                            testTag = "home_header_cart_btn"
                        )
                    }
                }

                // Live Search Input Field (filters English, Tamil, and transliterated Tamil names inline)
                OutlinedTextField(
                    value = state.homeSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = s.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = s.searchTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (state.homeSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.size(48.dp).testTag("home_search_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = s.clearFilters,
                                    tint = ext.mutedText
                                )
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = ext.brandSoft,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ext.brandStroke
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                // Dynamic Delivery Rule Line (always rendered from ShopSettings)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalShipping,
                        contentDescription = null,
                        tint = ext.savingsText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formatDeliveryInfoLine(state.shopSettings),
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.savingsText
                    )
                }
            }
        }

        // System Banners (Offline / Closed / Paused / Blocked / Out-of-radius)
        SystemStatusBanners(
            settings = state.shopSettings,
            simulationMode = state.simulationMode,
            session = state.session,
            selectedAddress = state.selectedAddress,
            onCallShop = onCallShop,
            onChangeAddress = onOpenAddressPicker
        )

        // Simulation state handling (Loading / Error / Empty)
        when (state.simulationMode) {
            ScreenSimulationMode.LOADING -> {
                CatalogLoadingSkeletons()
            }
            ScreenSimulationMode.ERROR -> {
                ErrorRetryPanel(
                    phone = state.shopSettings.phone,
                    onRetry = onRetryError,
                    onCallShop = onCallShop
                )
            }
            ScreenSimulationMode.EMPTY -> {
                EmptyStatePanel(
                    icon = Icons.Rounded.Inventory2,
                    title = s.searchEmptyTitle,
                    subtitle = s.searchEmptySub,
                    ctaLabel = s.retryAction,
                    onCta = onRetryError
                )
            }
            ScreenSimulationMode.NORMAL, ScreenSimulationMode.OFFLINE -> {
                val isSearching = state.homeSearchQuery.isNotBlank()
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isSearching) {
                        // 1. Two-tone quick highlight cards (amman-store pattern)
                        item(key = "promo_cards") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    TwoToneHighlightCard(
                                        icon = Icons.Rounded.TwoWheeler,
                                        title = s.promoCardFreeTitle,
                                        subtitle = formatDeliveryInfoLine(state.shopSettings),
                                        bgColor = ext.brandTint,
                                        accentColor = MaterialTheme.colorScheme.primary,
                                        onClick = onOpenAddressPicker
                                    )
                                }
                                if (pastDeliveredOrders.isNotEmpty()) {
                                    item {
                                        TwoToneHighlightCard(
                                            icon = Icons.Rounded.Replay,
                                            title = s.promoCardReorderTitle,
                                            subtitle = s.promoCardReorderSub,
                                            bgColor = ext.warmPromoBg,
                                            accentColor = ext.warmPromoText,
                                            onClick = { onReorderOrder(pastDeliveredOrders.first().id) }
                                        )
                                    }
                                }
                                item {
                                    TwoToneHighlightCard(
                                        icon = Icons.Rounded.Scale,
                                        title = s.promoCardLooseTitle,
                                        subtitle = s.promoCardLooseSub,
                                        bgColor = ext.savingsBg,
                                        accentColor = ext.savingsText,
                                        onClick = { onOpenCategory("c_rice") }
                                    )
                                }
                            }
                        }

                        // 2. "Order Again" shelf (Fastest repeat path — UJ-1!)
                        if (pastDeliveredOrders.isNotEmpty()) {
                            item(key = "order_again_shelf") {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = s.orderAgainTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    pastDeliveredOrders.take(2).forEach { order ->
                                        OrderAgainCard(
                                            order = order,
                                            onReorder = { onReorderOrder(order.id) }
                                        )
                                    }
                                }
                            }
                        }

                        // 3. "Shop by Category" 4-up grid (amman-store pattern)
                        item(key = "category_grid_section") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.shopByCategoryTitle,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    TextButton(
                                        onClick = onOpenCategoriesTab,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(text = s.seeAll)
                                    }
                                }

                                val top8 = state.categories.take(8)
                                top8.chunked(4).forEach { rowCats ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowCats.forEach { cat ->
                                            CategoryTileCompact(
                                                category = cat,
                                                onClick = { onOpenCategory(cat.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(4 - rowCats.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Category-Based Product Grid Header + Interactive Category Filter Chips (English & Tamil)
                    item(key = "plp_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = s.allProductsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                            )

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.testTag("home_category_filter_rail")
                            ) {
                                item(key = "cat_chip_all") {
                                    FilterChip(
                                        selected = state.selectedHomeCategoryId == null,
                                        onClick = { onSelectHomeCategory(null) },
                                        label = {
                                            Text(
                                                text = s.allCategoriesChip,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ext.brandTint,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = state.selectedHomeCategoryId == null,
                                            borderColor = ext.border,
                                            selectedBorderColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("home_cat_chip_all")
                                    )
                                }
                                items(categoriesWithProducts, key = { "cat_chip_${it.id}" }) { cat ->
                                    val selected = state.selectedHomeCategoryId == cat.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectHomeCategory(if (selected) null else cat.id) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = categoryIconFor(cat.iconKey),
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = cat.displayName(s.language),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ext.brandTint,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = ext.border,
                                            selectedBorderColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("home_cat_chip_${cat.id}")
                                    )
                                }
                            }

                            PlpControlsRow(
                                resultCount = filteredProducts.size,
                                layoutMode = state.layoutMode,
                                sortOption = state.sortOption,
                                filterState = state.filterState,
                                onToggleLayout = onToggleLayout,
                                onOpenSortFilterSheet = { showSortSheet = true }
                            )
                        }
                    }

                    if (filteredProducts.isEmpty()) {
                        item(key = "plp_empty") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                EmptyStatePanel(
                                    icon = Icons.Rounded.SearchOff,
                                    title = s.searchEmptyTitle,
                                    subtitle = s.searchEmptySub,
                                    ctaLabel = s.clearFilters,
                                    onCta = {
                                        onSearchQueryChange("")
                                        onSelectHomeCategory(null)
                                        onApplySortFilter(ProductSortOption.RELEVANCE, ProductFilterState())
                                    }
                                )
                                if (isSearching) {
                                    CallShopCard(
                                        phone = state.shopSettings.phone,
                                        subtitle = s.searchCallShopPrompt,
                                        onCall = onCallShop
                                    )
                                }
                            }
                        }
                    } else {
                        // Render category-based sections with bilingual headers + 2-column grid (or list)
                        groupedByCategory.forEach { (category, catProducts) ->
                            val visibleItems = if (state.selectedHomeCategoryId == null && !isSearching) {
                                catProducts.take(4)
                            } else {
                                catProducts
                            }
                            item(key = "cat_section_header_${category.id}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 8.dp, top = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(ext.brandSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIconFor(category.iconKey),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = category.displayName(s.language),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            val secondaryCatLabel = if (s.language == AppLanguage.TA) category.nameEn else category.nameTa
                                            Text(
                                                text = secondaryCatLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.subtleText
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { onOpenCategory(category.id) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(text = s.seeAll)
                                    }
                                }
                            }

                            if (state.layoutMode == CatalogLayoutMode.LIST) {
                                items(visibleItems, key = { "list_${category.id}_${it.id}" }) { product ->
                                    ProductCard(
                                        product = product,
                                        qtyInBasket = qtyByProductId[product.id] ?: 0,
                                        layoutMode = CatalogLayoutMode.LIST,
                                        canOrder = state.canOrderNow,
                                        onOpenDetail = { onOpenProductDetail(product.id) },
                                        onAdd = { onAddProduct(product.id) },
                                        onDecrement = { onDecrementProduct(product.id) },
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            } else {
                                val rows = visibleItems.chunked(2)
                                items(rows, key = { pair -> "grid_${category.id}_${pair.joinToString("_") { it.id }}" }) { pair ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { product ->
                                            ProductCard(
                                                product = product,
                                                qtyInBasket = qtyByProductId[product.id] ?: 0,
                                                layoutMode = CatalogLayoutMode.GRID,
                                                canOrder = state.canOrderNow,
                                                onOpenDetail = { onOpenProductDetail(product.id) },
                                                onAdd = { onAddProduct(product.id) },
                                                onDecrement = { onDecrementProduct(product.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        SortFilterBottomSheet(
            currentSort = state.sortOption,
            currentFilter = state.filterState,
            onApply = onApplySortFilter,
            onDismiss = { showSortSheet = false }
        )
    }
}

@Composable
private fun ShopStatusChip(settings: ShopSettings) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val (label, bg, fg) = when {
        !settings.isOpenNow -> Triple(s.shopClosedBadge, ext.errorPanelBg, ext.errorPanelText)
        settings.paused -> Triple(s.shopPausedBadge, ext.warningBg, ext.warningText)
        else -> Triple(s.shopOpenBadge, ext.savingsBg, ext.savingsText)
    }
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun TwoToneHighlightCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    bgColor: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = Modifier
            .widthIn(min = 196.dp, max = 240.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OrderAgainCard(
    order: Order,
    onReorder: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val previewNames = order.items.take(3).joinToString(", ") { it.displayName(s.language) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.brandStroke),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_again_card_${order.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${s.orderNumberPrefix}${order.id}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "• ${order.total.formatRupees()}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = previewNames,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onReorder,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("home_reorder_btn_${order.id}")
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(text = s.reorderOneTap, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CategoryTileCompact(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .defaultMinSize(minHeight = 86.dp)
            .clickable(onClick = onClick)
            .testTag("home_category_${category.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ext.brandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIconFor(category.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = category.displayName(s.language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
