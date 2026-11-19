package com.example.feature.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.AmmanUiState
import com.example.ui.components.*
import com.example.ui.theme.LocalAmmanColors

/**
 * Screen 6: Search with type-ahead in Tamil, English, and transliterated Tamil ("arisi" finds rice),
 * Recent Searches with Clear All, and No-Results state with Call Shop hint (FR-6, UJ-2).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    state: AmmanUiState,
    searchProducts: (String) -> List<Product>,
    onRecordSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onAddProduct: (String) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onOpenBasket: () -> Unit,
    onToggleLayout: () -> Unit,
    onApplySortFilter: (ProductSortOption, ProductFilterState) -> Unit,
    onCallShop: () -> Unit,
    onRetryError: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    var query by remember { mutableStateOf("") }
    var showSortSheet by remember { mutableStateOf(false) }

    val results = remember(query, state.listedProducts, state.sortOption, state.filterState) {
        searchProducts(query)
    }
    val qtyByProductId = remember(state.basketSummary.lines) {
        state.basketSummary.lines.associate { it.product.id to it.item.qty }
    }

    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(s.searchPlaceholder, maxLines = 1) },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = s.clearFilters)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input")
                    )
                    HeaderCartIconButton(
                        itemCount = state.basketSummary.itemCount,
                        onClick = onOpenBasket,
                        testTag = "search_header_cart_btn"
                    )
                }
            }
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
                .testTag("search_screen")
        ) {
            when (state.simulationMode) {
                ScreenSimulationMode.LOADING -> CatalogLoadingSkeletons()
                ScreenSimulationMode.ERROR -> ErrorRetryPanel(state.shopSettings.phone, onRetryError, onCallShop)
                else -> {
                    if (query.trim().length < 2) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (state.recentSearches.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = s.recentSearches, style = MaterialTheme.typography.titleMedium)
                                    TextButton(
                                        onClick = onClearRecentSearches,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(text = s.clearAll)
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    state.recentSearches.forEach { term ->
                                        AssistChip(
                                            onClick = { query = term },
                                            label = { Text(term) },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.brandSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = s.searchMinCharsHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = s.searchTranslitHint,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    } else if (results.isEmpty() || state.simulationMode == ScreenSimulationMode.EMPTY) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            EmptyStatePanel(
                                icon = Icons.Rounded.SearchOff,
                                title = s.searchEmptyTitle,
                                subtitle = s.searchEmptySub
                            )
                            CallShopCard(
                                phone = state.shopSettings.phone,
                                subtitle = s.searchCallShopPrompt,
                                onCall = onCallShop
                            )
                        }
                    } else {
                        PlpControlsRow(
                            resultCount = results.size,
                            layoutMode = state.layoutMode,
                            sortOption = state.sortOption,
                            filterState = state.filterState,
                            onToggleLayout = onToggleLayout,
                            onOpenSortFilterSheet = { showSortSheet = true }
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(results, key = { it.id }) { product ->
                                ProductCard(
                                    product = product,
                                    qtyInBasket = qtyByProductId[product.id] ?: 0,
                                    layoutMode = if (state.layoutMode == CatalogLayoutMode.LIST) CatalogLayoutMode.LIST else CatalogLayoutMode.LIST,
                                    canOrder = state.canOrderNow,
                                    onOpenDetail = {
                                        onRecordSearch(query)
                                        onOpenProductDetail(product.id)
                                    },
                                    onAdd = {
                                        onRecordSearch(query)
                                        onAddProduct(product.id)
                                    },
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
