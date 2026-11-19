package com.example.feature.catalog

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.AmmanUiState
import com.example.ui.components.*
import com.example.ui.theme.LocalAmmanColors

/**
 * Main Storefront Screen for Sri Amman Stores:
 * Clean, airy branded Royal-Blue hero header (Brand + Open pill + Language + Cart,
 * full-width Delivery Location pill, elevated Search Pill) -> Dynamic Delivery Promise ribbon ->
 * Adaptive LazyVerticalGrid displaying highlights, Order Again, Categories, bilingual filter chips,
 * and uniformly aligned 2-column ProductCards with English & Tamil labels.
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

    // Ensure crisp light status-bar icons while the dark royal-blue hero header is on screen
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = true
        }
    }

    val qtyByProductId = remember(state.basketSummary.lines) {
        state.basketSummary.lines.associate { it.product.id to it.item.qty }
    }

    val pastDeliveredOrders = remember(state.orders) {
        state.orders.filter { it.status == OrderStatus.DELIVERED }
    }

    val categoriesWithProducts = remember(state.categories, state.listedProducts) {
        val catIds = state.listedProducts.map { it.categoryId }.toSet()
        state.categories.filter { it.id in catIds }
    }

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
        // Redesigned Airy Branded Hero Header (2 clean tiers + elevated search pill)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ext.headerStart, ext.headerEnd)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tier 1: Spacious Brand Lockup (Left) + ONLY Language & Cart (Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = state.shopSettings.displayName(s.language),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                ShopStatusChipOnDark(settings = state.shopSettings)
                            }
                            Text(
                                text = if (state.language == AppLanguage.TA) {
                                    state.shopSettings.nameEn
                                } else {
                                    state.shopSettings.nameTa
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Crisp Glassmorphic Tamil <-> English Toggle Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clickable(onClick = onToggleLanguage)
                                .testTag("home_language_toggle")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = if (state.language == AppLanguage.TA) "EN" else "தமிழ்",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        // Top-Right Shopping Cart with Live Count Badge
                        HeaderCartIconButton(
                            itemCount = state.basketSummary.itemCount,
                            onClick = onOpenBasket,
                            testTag = "home_header_cart_btn",
                            onDarkSurface = true
                        )
                    }
                }

                // Tier 2: Full-Width Uncluttered Delivery Location Pill
                val addr = state.selectedAddress
                val isOutOfRadius = addr != null && !addr.isWithinRadius
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOutOfRadius) ext.errorPanelBg else Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clickable(onClick = onOpenAddressPicker)
                        .testTag("home_delivery_address_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isOutOfRadius) Icons.Rounded.LocationOff else Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (isOutOfRadius) ext.errorPanelText else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (addr != null) {
                                "${addr.label} • ${addr.addressLine}"
                            } else {
                                s.selectDeliveryAddress
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (isOutOfRadius) ext.errorPanelText else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = s.changeAction,
                            tint = if (isOutOfRadius) ext.errorPanelText else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Tier 3: Elevated Pure-White Search Bar (English, Tamil, Tanglish)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = state.homeSearchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = s.searchPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.subtleText,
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
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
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
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_products_grid"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Subtle Delivery Promise Pill at top of scroll body
                    if (!isSearching) {
                        item(key = "delivery_promise_strip", span = { GridItemSpan(maxLineSpan) }) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.savingsBg.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, ext.savingsText.copy(alpha = 0.18f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        tint = ext.savingsText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = formatDeliveryInfoLine(state.shopSettings),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ext.savingsText,
                                        maxLines = 2
                                    )
                                }
                            }
                        }

                        // 1. Refined Horizontal Store Highlights
                        item(key = "promo_cards", span = { GridItemSpan(maxLineSpan) }) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    TwoToneHighlightCard(
                                        icon = Icons.Rounded.TwoWheeler,
                                        title = s.promoCardFreeTitle,
                                        subtitle = s.promoCardFreeSub,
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

                        // 2. "Order Again" Shelf (1-Tap Reorder)
                        if (pastDeliveredOrders.isNotEmpty()) {
                            item(key = "order_again_shelf", span = { GridItemSpan(maxLineSpan) }) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = s.orderAgainTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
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

                        // 3. "Shop by Category" 4-up Grid
                        item(key = "category_grid_section", span = { GridItemSpan(maxLineSpan) }) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.shopByCategoryTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(
                                        onClick = onOpenCategoriesTab,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(text = s.seeAll, fontWeight = FontWeight.SemiBold)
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

                    // 4. Daily Essentials Header + High-Contrast Bilingual Category Filter Chips
                    item(key = "plp_header", span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = s.allProductsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.testTag("home_category_filter_rail")
                            ) {
                                item(key = "cat_chip_all") {
                                    val selectedAll = state.selectedHomeCategoryId == null
                                    FilterChip(
                                        selected = selectedAll,
                                        onClick = { onSelectHomeCategory(null) },
                                        label = {
                                            Text(
                                                text = s.allCategoriesChip,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selectedAll,
                                            borderColor = ext.border,
                                            selectedBorderColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 44.dp)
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
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White,
                                            selectedLeadingIconColor = Color.White
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = ext.border,
                                            selectedBorderColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 44.dp)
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
                                onOpenSortFilterSheet = { showSortSheet = true },
                                horizontalPadding = 0.dp
                            )
                        }
                    }

                    if (filteredProducts.isEmpty()) {
                        item(key = "plp_empty", span = { GridItemSpan(maxLineSpan) }) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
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
                        // Category-based sections with crisp bilingual headers + aligned LazyVerticalGrid cards
                        groupedByCategory.forEach { (category, catProducts) ->
                            val visibleItems = if (state.selectedHomeCategoryId == null && !isSearching) {
                                catProducts.take(4)
                            } else {
                                catProducts
                            }

                            item(
                                key = "cat_section_header_${category.id}",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(ext.brandTint),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIconFor(category.iconKey),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = category.displayName(s.language),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            val secondaryCatLabel = if (s.language == AppLanguage.TA) category.nameEn else category.nameTa
                                            Text(
                                                text = secondaryCatLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.mutedText
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { onOpenCategory(category.id) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(text = s.seeAll, fontWeight = FontWeight.SemiBold)
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            items(
                                items = visibleItems,
                                key = { "prod_${category.id}_${it.id}" },
                                span = {
                                    GridItemSpan(
                                        if (state.layoutMode == CatalogLayoutMode.LIST) maxLineSpan else 1
                                    )
                                }
                            ) { product ->
                                ProductCard(
                                    product = product,
                                    qtyInBasket = qtyByProductId[product.id] ?: 0,
                                    layoutMode = state.layoutMode,
                                    canOrder = state.canOrderNow,
                                    onOpenDetail = { onOpenProductDetail(product.id) },
                                    onAdd = { onAddProduct(product.id) },
                                    onDecrement = { onDecrementProduct(product.id) }
                                )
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
private fun ShopStatusChipOnDark(settings: ShopSettings) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val (label, dotColor, bgColor, textColor) = when {
        !settings.isOpenNow -> Quadruple(s.shopClosedBadge, ext.errorPanelText, ext.errorPanelBg, ext.errorPanelText)
        settings.paused -> Quadruple(s.shopPausedBadge, ext.warningStroke, ext.warningBg, ext.warningText)
        else -> Quadruple(s.shopOpenBadge, Color(0xFF4ADE80), Color.White.copy(alpha = 0.16f), Color.White)
    }
    Surface(shape = RoundedCornerShape(20.dp), color = bgColor) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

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
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.14f)),
        modifier = Modifier
            .widthIn(min = 186.dp, max = 224.dp)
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
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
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
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.brandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${s.orderNumberPrefix}${order.id}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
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
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("home_reorder_btn_${order.id}")
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(text = s.reorderOneTap, maxLines = 1, fontWeight = FontWeight.Bold)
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
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .height(94.dp)
            .clickable(onClick = onClick)
            .testTag("home_category_${category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.brandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIconFor(category.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = category.displayName(s.language),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
