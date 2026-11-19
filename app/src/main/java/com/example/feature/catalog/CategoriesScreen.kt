package com.example.feature.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.AmmanUiState
import com.example.ui.components.*
import com.example.ui.theme.LocalAmmanColors

/**
 * Screen 5A: All 14 broad grocery categories browse tab.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    state: AmmanUiState,
    onOpenCategory: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBasket: () -> Unit,
    onRetryError: () -> Unit,
    onCallShop: () -> Unit,
    onChangeAddress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("categories_screen")
    ) {
        TopAppBar(
            title = { Text(text = s.shopByCategoryTitle, style = MaterialTheme.typography.titleLarge) },
            actions = {
                IconButton(onClick = onOpenSearch, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Search, contentDescription = s.searchTitle)
                }
                HeaderCartIconButton(
                    itemCount = state.basketSummary.itemCount,
                    onClick = onOpenBasket,
                    testTag = "categories_header_cart_btn"
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        SystemStatusBanners(
            settings = state.shopSettings,
            simulationMode = state.simulationMode,
            session = state.session,
            selectedAddress = state.selectedAddress,
            onCallShop = onCallShop,
            onChangeAddress = onChangeAddress
        )

        when (state.simulationMode) {
            ScreenSimulationMode.LOADING -> CatalogLoadingSkeletons()
            ScreenSimulationMode.ERROR -> ErrorRetryPanel(state.shopSettings.phone, onRetryError, onCallShop)
            ScreenSimulationMode.EMPTY -> EmptyStatePanel(
                icon = Icons.Rounded.Category,
                title = s.searchEmptyTitle,
                subtitle = s.searchEmptySub,
                ctaLabel = s.retryAction,
                onCta = onRetryError
            )
            ScreenSimulationMode.NORMAL, ScreenSimulationMode.OFFLINE -> {
                val productCountByCat = remember(state.listedProducts) {
                    state.listedProducts.groupingBy { it.categoryId }.eachCount()
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.categories.chunked(2), key = { it.first().id }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { cat ->
                                val count = productCountByCat[cat.id] ?: 0
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 110.dp)
                                        .clickable { onOpenCategory(cat.id) }
                                        .testTag("category_card_${cat.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(ext.brandSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIconFor(cat.iconKey),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = cat.displayName(s.language),
                                            style = MaterialTheme.typography.titleSmall,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = String.format(s.productsCountFormat, count),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.subtleText
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

/**
 * Screen 5B: Category Product Listing Page (PLP) with Grid/List toggle, Sort & Filter.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPlpScreen(
    category: Category?,
    products: List<Product>,
    state: AmmanUiState,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBasket: () -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onAddProduct: (String) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onToggleLayout: () -> Unit,
    onApplySortFilter: (ProductSortOption, ProductFilterState) -> Unit,
    onRetryError: () -> Unit,
    onCallShop: () -> Unit,
    onChangeAddress: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    var showSortSheet by remember { mutableStateOf(false) }

    val qtyByProductId = remember(state.basketSummary.lines) {
        state.basketSummary.lines.associate { it.product.id to it.item.qty }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = category?.displayName(s.language) ?: s.allProductsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSearch, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Search, contentDescription = s.searchTitle)
                    }
                    HeaderCartIconButton(
                        itemCount = state.basketSummary.itemCount,
                        onClick = onOpenBasket,
                        testTag = "plp_header_cart_btn"
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (state.basketSummary.lines.isNotEmpty()) {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    FloatingBasketBar(summary = state.basketSummary, onOpenBasket = onOpenBasket)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("category_plp_screen")
        ) {
            SystemStatusBanners(
                settings = state.shopSettings,
                simulationMode = state.simulationMode,
                session = state.session,
                selectedAddress = state.selectedAddress,
                onCallShop = onCallShop,
                onChangeAddress = onChangeAddress
            )

            PlpControlsRow(
                resultCount = products.size,
                layoutMode = state.layoutMode,
                sortOption = state.sortOption,
                filterState = state.filterState,
                onToggleLayout = onToggleLayout,
                onOpenSortFilterSheet = { showSortSheet = true }
            )

            when (state.simulationMode) {
                ScreenSimulationMode.LOADING -> CatalogLoadingSkeletons()
                ScreenSimulationMode.ERROR -> ErrorRetryPanel(state.shopSettings.phone, onRetryError, onCallShop)
                ScreenSimulationMode.EMPTY -> EmptyStatePanel(
                    icon = Icons.Rounded.Inventory2,
                    title = s.searchEmptyTitle,
                    subtitle = s.searchEmptySub,
                    ctaLabel = s.callTheShop,
                    onCta = onCallShop
                )
                ScreenSimulationMode.NORMAL, ScreenSimulationMode.OFFLINE -> {
                    if (products.isEmpty()) {
                        EmptyStatePanel(
                            icon = Icons.Rounded.SearchOff,
                            title = s.searchEmptyTitle,
                            subtitle = s.searchEmptySub,
                            ctaLabel = s.callTheShop,
                            onCta = onCallShop
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (state.layoutMode == CatalogLayoutMode.LIST) {
                                items(products, key = { it.id }) { product ->
                                    ProductCard(
                                        product = product,
                                        qtyInBasket = qtyByProductId[product.id] ?: 0,
                                        layoutMode = CatalogLayoutMode.LIST,
                                        canOrder = state.canOrderNow,
                                        onOpenDetail = { onOpenProductDetail(product.id) },
                                        onAdd = { onAddProduct(product.id) },
                                        onDecrement = { onDecrementProduct(product.id) }
                                    )
                                }
                            } else {
                                items(products.chunked(2), key = { it.first().id }) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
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
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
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
