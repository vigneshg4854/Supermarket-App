package com.example.feature.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.CatalogLayoutMode
import com.example.core.model.ProductFilterState
import com.example.core.model.ProductSortOption
import com.example.ui.theme.LocalAmmanColors

/**
 * DMart-inspired PLP Controls row: Result count + Sort pill + Filter pill + Grid/List toggle (blue tint + stroke).
 */
@Composable
fun PlpControlsRow(
    resultCount: Int,
    layoutMode: CatalogLayoutMode,
    sortOption: ProductSortOption,
    filterState: ProductFilterState,
    onToggleLayout: () -> Unit,
    onOpenSortFilterSheet: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = String.format(s.productsCountFormat, resultCount),
            style = MaterialTheme.typography.labelLarge,
            color = ext.mutedText,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sort / Filter compact pill
            val activeBadge = filterState.activeCount + if (sortOption != ProductSortOption.RELEVANCE) 1 else 0
            OutlinedButton(
                onClick = onOpenSortFilterSheet,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (activeBadge > 0) MaterialTheme.colorScheme.primary else ext.border
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (activeBadge > 0) ext.brandTint else MaterialTheme.colorScheme.surface,
                    contentColor = if (activeBadge > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sort_filter_button")
            ) {
                Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (activeBadge > 0) "${s.sortLabel} & ${s.filterLabel} ($activeBadge)"
                    else "${s.sortLabel} / ${s.filterLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }

            // DMart-style Grid <-> List toggle with blue tint + brand stroke
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ext.brandTint,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("grid_list_toggle_button")
            ) {
                IconButton(onClick = onToggleLayout) {
                    Icon(
                        imageVector = if (layoutMode == CatalogLayoutMode.GRID) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                        contentDescription = if (layoutMode == CatalogLayoutMode.GRID) s.listViewDesc else s.gridViewDesc,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortFilterBottomSheet(
    currentSort: ProductSortOption,
    currentFilter: ProductFilterState,
    onApply: (ProductSortOption, ProductFilterState) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    var draftSort by remember { mutableStateOf(currentSort) }
    var draftFilter by remember { mutableStateOf(currentFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("sort_filter_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = s.filterAndSortTitle, style = MaterialTheme.typography.titleLarge)
                TextButton(
                    onClick = {
                        draftSort = ProductSortOption.RELEVANCE
                        draftFilter = ProductFilterState()
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(text = s.clearFilters)
                }
            }

            Text(text = s.sortLabel, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            listOf(
                ProductSortOption.RELEVANCE to s.sortRelevance,
                ProductSortOption.PRICE_LOW_TO_HIGH to s.sortPriceLow,
                ProductSortOption.PRICE_HIGH_TO_LOW to s.sortPriceHigh
            ).forEach { (option, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = draftSort == option,
                        onClick = { draftSort = option }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                }
            }

            HorizontalDivider(color = ext.border)

            Text(text = s.filterLabel, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            FilterCheckboxRow(
                label = s.filterInStockOnly,
                checked = draftFilter.inStockOnly,
                onCheckedChange = { draftFilter = draftFilter.copy(inStockOnly = it) }
            )
            FilterCheckboxRow(
                label = s.filterWeighedOnly,
                checked = draftFilter.weighedOnly,
                onCheckedChange = { draftFilter = draftFilter.copy(weighedOnly = it) }
            )
            FilterCheckboxRow(
                label = s.filterOffersOnly,
                checked = draftFilter.offersOnly,
                onCheckedChange = { draftFilter = draftFilter.copy(offersOnly = it) }
            )

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    onApply(draftSort, draftFilter)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("apply_sort_filter_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = s.applyAction, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FilterCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}
