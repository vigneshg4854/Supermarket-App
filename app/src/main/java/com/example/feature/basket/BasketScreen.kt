package com.example.feature.basket

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.AmmanUiState
import com.example.ui.components.*
import com.example.ui.theme.LocalAmmanColors

/**
 * Screen 9: Basket Screen (persisted via DataStore across restarts).
 * Zero pricing math in Compose — all subtotals, savings, delivery fees, and totals come from BasketSummary.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketScreen(
    state: AmmanUiState,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onRemove: (String) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onSaveForLater: (String) -> Unit,
    onMoveToCart: (String) -> Unit,
    onRemoveSavedForLater: (String) -> Unit,
    onContinueShopping: () -> Unit,
    onProceedToCheckout: () -> Unit,
    onChangeAddress: () -> Unit,
    onCallShop: () -> Unit,
    onRetryError: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val summary = state.basketSummary

    var noteEditingLine by remember { mutableStateOf<ResolvedBasketLine?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = s.basketTitle, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                    }
                },
                actions = {
                    TextButton(
                        onClick = onContinueShopping,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(text = s.continueShopping, style = MaterialTheme.typography.labelMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (summary.lines.isNotEmpty() && state.simulationMode != ScreenSimulationMode.LOADING && state.simulationMode != ScreenSimulationMode.ERROR) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!state.canOrderNow) {
                            val reason = when {
                                state.simulationMode == ScreenSimulationMode.OFFLINE -> s.offlineBannerTitle
                                state.session.isBlocked -> s.blockedAccountTitle
                                !state.shopSettings.isOpenNow -> s.shopClosedBadge
                                state.shopSettings.paused -> s.shopPausedBadge
                                state.selectedAddress?.isWithinRadius == false -> s.outOfAreaBadge
                                else -> ""
                            }
                            Text(
                                text = "${s.orderingDisabledReasonPrefix}$reason",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.errorPanelText
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = s.billTotalToPay,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.mutedText
                                )
                                Text(
                                    text = (if (summary.hasEstimatedItems) "~" else "") + summary.grandTotal.formatRupees(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = onProceedToCheckout,
                                enabled = state.canOrderNow,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("proceed_to_checkout_btn")
                            ) {
                                Text(text = s.proceedToCheckout, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("basket_screen")
        ) {
            SystemStatusBanners(
                settings = state.shopSettings,
                simulationMode = state.simulationMode,
                session = state.session,
                selectedAddress = state.selectedAddress,
                onCallShop = onCallShop,
                onChangeAddress = onChangeAddress
            )

            when {
                state.simulationMode == ScreenSimulationMode.LOADING -> CatalogLoadingSkeletons()
                state.simulationMode == ScreenSimulationMode.ERROR -> ErrorRetryPanel(
                    phone = state.shopSettings.phone,
                    onRetry = onRetryError,
                    onCallShop = onCallShop
                )
                summary.lines.isEmpty() || state.simulationMode == ScreenSimulationMode.EMPTY -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.ShoppingBasket,
                                title = s.basketEmptyTitle,
                                subtitle = s.basketEmptySub,
                                ctaLabel = s.startShopping,
                                onCta = onContinueShopping
                            )
                        }
                        if (summary.savedForLater.isNotEmpty()) {
                            item {
                                Text(text = s.savedForLaterTitle, style = MaterialTheme.typography.titleMedium)
                            }
                            items(summary.savedForLater, key = { it.id }) { prod ->
                                SavedForLaterRow(
                                    product = prod,
                                    onMoveToCart = { onMoveToCart(prod.id) },
                                    onRemove = { onRemoveSavedForLater(prod.id) }
                                )
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // YOU SAVED highlight banner
                        if (summary.productSavings.isPositive) {
                            item(key = "savings_banner") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.savingsBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Savings, contentDescription = null, tint = ext.savingsText)
                                        Text(
                                            text = String.format(s.youSavedBanner, summary.productSavings.formatRupees()),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ext.savingsText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Basket Line Items
                        items(summary.lines, key = { it.product.id }) { line ->
                            BasketItemRow(
                                line = line,
                                onIncrement = { onIncrement(line.product.id) },
                                onDecrement = { onDecrement(line.product.id) },
                                onRemove = { onRemove(line.product.id) },
                                onEditNote = { noteEditingLine = line },
                                onSaveForLater = { onSaveForLater(line.product.id) }
                            )
                        }

                        // Below minimum nudge
                        if (summary.belowMinimumShortfall.isPositive) {
                            item(key = "below_min_card") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.warningBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (summary.isBelowMinimumBlocked) {
                                            String.format(s.belowMinimumBlockTitle, summary.belowMinimumShortfall.formatRupees())
                                        } else {
                                            String.format(
                                                s.belowMinimumFeeNotice,
                                                state.shopSettings.freeDeliveryMin.formatRupees(),
                                                state.shopSettings.deliveryFee.formatRupees()
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.warningText,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        // Server-Computed Bill Summary Card
                        item(key = "bill_summary") {
                            BillSummaryCard(summary = summary)
                        }

                        // Continue shopping nudge (DMart microcopy)
                        item(key = "forgot_nudge") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.brandSoft,
                                border = BorderStroke(1.dp, ext.brandStroke),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = s.forgotSomethingNudge,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = onContinueShopping,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(text = s.continueShopping, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Saved for Later section
                        if (summary.savedForLater.isNotEmpty()) {
                            item(key = "saved_later_header") {
                                Text(
                                    text = s.savedForLaterTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            items(summary.savedForLater, key = { "saved_${it.id}" }) { prod ->
                                SavedForLaterRow(
                                    product = prod,
                                    onMoveToCart = { onMoveToCart(prod.id) },
                                    onRemove = { onRemoveSavedForLater(prod.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    noteEditingLine?.let { line ->
        var noteText by remember(line.product.id) { mutableStateOf(line.item.note) }
        AlertDialog(
            onDismissRequest = { noteEditingLine = null },
            title = { Text(text = s.itemNoteLabel) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text(s.itemNoteHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateNote(line.product.id, noteText)
                    noteEditingLine = null
                }) { Text(s.saveNoteAction) }
            },
            dismissButton = {
                TextButton(onClick = { noteEditingLine = null }) { Text(s.cancelAction) }
            }
        )
    }
}

@Composable
private fun BasketItemRow(
    line: ResolvedBasketLine,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onEditNote: () -> Unit,
    onSaveForLater: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (line.isUnavailable) ext.errorPanelBg.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            when {
                line.isUnavailable -> ext.errorPanelText.copy(alpha = 0.4f)
                line.priceChanged -> ext.warningStroke
                else -> ext.border
            }
        ),
        modifier = Modifier.fillMaxWidth().testTag("basket_item_${line.product.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                ProductThumbnail(product = line.product, sizeDp = 56)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = line.product.displayName(s.language),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = line.weightLabel ?: line.product.packSize,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    if (line.product.isWeighed) {
                        Text(
                            text = "${s.estimatedBadge} • ${s.finalPriceAfterWeighing}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.warningText
                        )
                    }
                    if (line.priceChanged) {
                        Surface(shape = RoundedCornerShape(6.dp), color = ext.warningBg) {
                            Text(
                                text = String.format(
                                    s.priceUpdatedTag,
                                    line.previousUnitPrice.formatRupees(),
                                    line.product.price.formatRupees()
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.warningText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (line.isUnavailable) {
                        Text(
                            text = s.unavailableInBasketTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.errorPanelText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = (if (line.product.isWeighed) "~" else "") + line.lineSubtotal.formatRupees(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (line.lineSavings.isPositive) {
                        Text(
                            text = line.lineMrp.formatRupees(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.subtleText,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }

            if (line.item.note.isNotBlank()) {
                Surface(shape = RoundedCornerShape(8.dp), color = ext.brandSoft) {
                    Text(
                        text = "“${line.item.note}”",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onEditNote,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = if (line.item.note.isBlank()) s.addNoteShort else s.editNoteShort,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    TextButton(
                        onClick = onSaveForLater,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = s.saveForLater,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText
                        )
                    }
                }

                if (line.isUnavailable) {
                    TextButton(
                        onClick = onRemove,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(text = s.removeAction, color = ext.errorPanelText, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDecrement, modifier = Modifier.size(44.dp)) {
                                Icon(Icons.Rounded.Remove, contentDescription = s.removeAction, tint = Color.White)
                            }
                            Text(
                                text = line.weightLabel ?: line.item.qty.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = onIncrement,
                                enabled = line.item.qty < line.product.maxQtyPerOrder,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = s.addBtn, tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedForLaterRow(
    product: Product,
    onMoveToCart: () -> Unit,
    onRemove: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProductThumbnail(product = product, sizeDp = 46)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = product.displayName(s.language), style = MaterialTheme.typography.titleSmall)
                Text(text = product.price.formatRupees(), style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
            }
            TextButton(onClick = onMoveToCart, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(text = s.moveToCart, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = s.removeAction, tint = ext.mutedText)
            }
        }
    }
}

@Composable
fun BillSummaryCard(
    summary: BasketSummary,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier.fillMaxWidth().testTag("bill_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = s.billSummaryTitle, style = MaterialTheme.typography.titleMedium)
            BillRow(label = s.billMrpTotal, value = summary.mrpTotal.formatRupees())
            if (summary.productSavings.isPositive) {
                BillRow(
                    label = s.billProductSavings,
                    value = "-${summary.productSavings.formatRupees()}",
                    valueColor = ext.savingsText
                )
            }
            BillRow(
                label = s.billSubtotal,
                value = (if (summary.hasEstimatedItems) "~" else "") + summary.subtotal.formatRupees()
            )
            BillRow(
                label = s.billDeliveryFee,
                value = if (summary.deliveryFee.isZero) s.freeLabel else summary.deliveryFee.formatRupees(),
                valueColor = if (summary.deliveryFee.isZero) ext.savingsText else MaterialTheme.colorScheme.onSurface
            )
            HorizontalDivider(color = ext.border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.billTotalToPay,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = (if (summary.hasEstimatedItems) "~" else "") + summary.grandTotal.formatRupees(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (summary.hasEstimatedItems) {
                Text(
                    text = s.estimatedTotalFootnote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.warningText
                )
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = LocalAmmanColors.current.mutedText)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
