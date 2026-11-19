package com.example.feature.orders

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.AmmanUiState
import com.example.ui.components.*
import com.example.ui.theme.LocalAmmanColors

fun OrderStatus.label(s: AppStrings): String = when (this) {
    OrderStatus.NEW -> s.statusNew
    OrderStatus.ACCEPTED -> s.statusAccepted
    OrderStatus.PACKING -> s.statusPacking
    OrderStatus.OUT_FOR_DELIVERY -> s.statusOutForDelivery
    OrderStatus.DELIVERED -> s.statusDelivered
    OrderStatus.CANCELLED -> s.statusCancelled
}

fun PaymentState.label(s: AppStrings): String = when (this) {
    PaymentState.PAY_ON_DELIVERY -> s.paymentStateCod
    PaymentState.PENDING_SHOP_CONFIRMATION -> s.paymentStatePending
    PaymentState.CONFIRMED -> s.paymentStateConfirmed
    PaymentState.NOT_APPLICABLE -> s.statusCancelled
}

/**
 * Screen 14: Order History & 1-Tap Reorder Screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    state: AmmanUiState,
    onOpenOrderDetail: (String) -> Unit,
    onReorder: (String) -> Unit,
    onStartShopping: () -> Unit,
    onRetryError: () -> Unit,
    onCallShop: () -> Unit,
    onChangeAddress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val activeOrders = remember(state.orders) { state.orders.filter { it.isOpen } }
    val pastOrders = remember(state.orders) { state.orders.filterNot { it.isOpen } }

    // Default to Past Orders tab if no active orders exist so Lakshmi sees her past basket right away!
    LaunchedEffect(activeOrders.isEmpty()) {
        if (activeOrders.isEmpty() && pastOrders.isNotEmpty()) {
            selectedTabIndex = 1
        } else if (activeOrders.isNotEmpty()) {
            selectedTabIndex = 0
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("orders_screen")
    ) {
        TopAppBar(
            title = { Text(text = s.ordersTitle, style = MaterialTheme.typography.titleLarge) },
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

        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("${s.activeOrdersTab} (${activeOrders.size})") },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("${s.pastOrdersTab} (${pastOrders.size})") },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            )
        }

        when (state.simulationMode) {
            ScreenSimulationMode.LOADING -> CatalogLoadingSkeletons()
            ScreenSimulationMode.ERROR -> ErrorRetryPanel(state.shopSettings.phone, onRetryError, onCallShop)
            ScreenSimulationMode.EMPTY -> EmptyStatePanel(
                icon = Icons.Rounded.ReceiptLong,
                title = s.emptyOrdersTitle,
                subtitle = s.emptyOrdersSub,
                ctaLabel = s.startShopping,
                onCta = onStartShopping
            )
            ScreenSimulationMode.NORMAL, ScreenSimulationMode.OFFLINE -> {
                val list = if (selectedTabIndex == 0) activeOrders else pastOrders
                if (list.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Rounded.ReceiptLong,
                        title = s.emptyOrdersTitle,
                        subtitle = s.emptyOrdersSub,
                        ctaLabel = s.startShopping,
                        onCta = onStartShopping
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(list, key = { it.id }) { order ->
                            OrderSummaryCard(
                                order = order,
                                onOpenDetail = { onOpenOrderDetail(order.id) },
                                onReorder = { onReorder(order.id) }
                            )
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryCard(
    order: Order,
    onOpenDetail: () -> Unit,
    onReorder: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val (statusBg, statusFg) = when (order.status) {
        OrderStatus.DELIVERED -> ext.savingsBg to ext.savingsText
        OrderStatus.CANCELLED -> ext.errorPanelBg to ext.errorPanelText
        else -> ext.brandTint to MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${s.orderNumberPrefix}${order.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = order.createdAtLabel, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = statusBg) {
                    Text(
                        text = order.status.label(s),
                        style = MaterialTheme.typography.labelMedium,
                        color = statusFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (order.placedByAgent) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ext.brandTint,
                    modifier = Modifier.testTag("order_agent_badge_${order.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = s.orderedViaAgentBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (order.substitutionRequest?.decision == SubstitutionDecision.PENDING) {
                Surface(shape = RoundedCornerShape(8.dp), color = ext.warningBg, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = s.substitutionBannerTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.warningText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = order.items.take(3).joinToString(", ") { it.displayName(s.language) },
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                maxLines = 2
            )

            HorizontalDivider(color = ext.border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.total.formatRupees(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = order.paymentState.label(s),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (order.paymentState == PaymentState.PENDING_SHOP_CONFIRMATION) ext.warningText else ext.subtleText
                    )
                }

                if (order.status == OrderStatus.DELIVERED || order.status == OrderStatus.CANCELLED) {
                    Button(
                        onClick = onReorder,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("orders_reorder_btn_${order.id}")
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(text = s.reorderOneTap)
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenDetail,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(text = s.orderTrackingTitle)
                    }
                }
            }
        }
    }
}

/**
 * Screens 12 & 13: Order Tracking Timeline + Substitution Request with 5-minute countdown +
 * Cancel allowed while New ONLY, otherwise Call Shop (FR-15, FR-16).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    order: Order,
    justPlaced: Boolean,
    shopPhone: String,
    onCancelOrder: (String) -> Unit,
    onRespondSubstitution: (String, Boolean) -> Unit,
    onReorder: (String) -> Unit,
    onAdvanceStatusDemo: (String) -> Unit,
    onCallShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    var showCancelDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "${s.orderNumberPrefix}${order.id}", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("order_detail_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (justPlaced && order.status == OrderStatus.NEW) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.savingsBg,
                    modifier = Modifier.fillMaxWidth().testTag("order_received_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.savingsText)
                        Text(
                            text = s.orderReceivedBanner,
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.savingsText
                        )
                    }
                }
            }

            if (order.placedByAgent) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.brandTint,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_detail_agent_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (!order.agentSourceName.isNullOrBlank()) {
                                "${s.orderedViaAgentBadge} • ${order.agentSourceName}"
                            } else {
                                s.orderedViaAgentBadge
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Payment State Banner (especially for Pay-Now UPI pending confirmation)
            if (order.paymentState == PaymentState.PENDING_SHOP_CONFIRMATION) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.warningBg,
                    border = BorderStroke(1.dp, ext.warningStroke),
                    modifier = Modifier.fillMaxWidth().testTag("upi_pending_confirmation_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.HourglassTop, contentDescription = null, tint = ext.warningText)
                        Text(
                            text = s.upiPendingShopConfirmation,
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.warningText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Screen 13: Substitution Request Card with live 5-min countdown!
            order.substitutionRequest?.let { sub ->
                SubstitutionRequestCard(
                    sub = sub,
                    onApprove = { onRespondSubstitution(order.id, true) },
                    onDecline = { onRespondSubstitution(order.id, false) }
                )
            }

            // Timeline Card (New -> Accepted -> Packing -> Out for delivery -> Delivered / Cancelled)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = s.orderTimelineTitle, style = MaterialTheme.typography.titleMedium)
                        if (order.isOpen) {
                            TextButton(
                                onClick = { onAdvanceStatusDemo(order.id) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("demo_advance_status_btn")
                            ) {
                                Text(text = s.simulateNextStepBtn, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    val steps = if (order.status == OrderStatus.CANCELLED) {
                        order.statusHistory.map { it.status }
                    } else {
                        listOf(
                            OrderStatus.NEW,
                            OrderStatus.ACCEPTED,
                            OrderStatus.PACKING,
                            OrderStatus.OUT_FOR_DELIVERY,
                            OrderStatus.DELIVERED
                        )
                    }

                    val historyByStatus = order.statusHistory.associateBy { it.status }
                    steps.forEachIndexed { idx, stepStatus ->
                        val entry = historyByStatus[stepStatus]
                        val reached = entry != null
                        val isCancelledStep = stepStatus == OrderStatus.CANCELLED
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCancelledStep -> ext.errorPanelText
                                                reached -> MaterialTheme.colorScheme.primary
                                                else -> ext.border
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (reached) {
                                        Icon(
                                            imageVector = if (isCancelledStep) Icons.Rounded.Close else Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                if (idx < steps.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(26.dp)
                                            .background(if (reached) MaterialTheme.colorScheme.primary else ext.border)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stepStatus.label(s),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (reached) MaterialTheme.colorScheme.onSurface else ext.subtleText
                                    )
                                    if (entry != null) {
                                        Text(
                                            text = entry.timestampLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.mutedText
                                        )
                                    }
                                }
                                if (entry != null) {
                                    Text(
                                        text = if (s.language == AppLanguage.TA) entry.noteTa else entry.noteEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Fulfillment, Scheduled Time & Contact Details
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_fulfillment_contact_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (order.fulfillmentType == FulfillmentType.PICKUP) {
                                Icons.Rounded.Storefront
                            } else {
                                Icons.Rounded.LocalShipping
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (order.fulfillmentType == FulfillmentType.PICKUP) {
                                s.fulfillmentPickupTitle
                            } else {
                                s.fulfillmentDeliveryTitle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = ext.savingsText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${s.orderScheduledTimeLabel}: ${order.displayScheduledTime(s.language)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.savingsText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = order.addressSnapshot.addressLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    val contactLine = buildString {
                        if (order.contactName.isNotBlank()) append(order.contactName)
                        val phone = order.contactPhone.ifBlank { order.addressSnapshot.contactPhone }
                        if (phone.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append("+91 $phone")
                        }
                    }
                    if (contactLine.isNotBlank()) {
                        Text(
                            text = "${s.orderContactLabel}: $contactLine",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (order.specialInstructions.isNotBlank()) {
                        Text(
                            text = "${s.orderInstructionsLabel}: “${order.specialInstructions}”",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Items List & Total
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = s.orderedItemsTitle, style = MaterialTheme.typography.titleMedium)
                    order.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.displayName(s.language), style = MaterialTheme.typography.bodyMedium)
                                val qtyText = item.weightLabel ?: "${item.qty} × ${item.packSize}"
                                Text(text = qtyText, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                if (item.note.isNotBlank()) {
                                    Text(
                                        text = "“${item.note}”",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = (if (item.isWeighed) "~" else "") + item.lineTotal.formatRupees(),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                    HorizontalDivider(color = ext.border)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = s.billDeliveryFee, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                        Text(
                            text = if (order.deliveryFee.isZero) s.freeLabel else order.deliveryFee.formatRupees(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (order.deliveryFee.isZero) ext.savingsText else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = s.billTotalToPay, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = order.total.formatRupees(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${order.paymentMethod.name.replace('_', ' ')} • ${order.paymentState.label(s)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
            }

            // FR-16: Cancel allowed ONLY while New; otherwise show shop phone!
            if (order.canCancel) {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    border = BorderStroke(1.dp, ext.errorPanelText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("cancel_order_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = s.cancelOrderBtn, color = ext.errorPanelText, fontWeight = FontWeight.Bold)
                }
            } else if (order.isOpen) {
                CallShopCard(
                    phone = shopPhone,
                    subtitle = s.cancelNotAllowedCallShop,
                    onCall = onCallShop
                )
            } else {
                Button(
                    onClick = { onReorder(order.id) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(text = s.reorderOneTap, fontWeight = FontWeight.Bold)
                }
            }

            if (order.canCancel || !order.isOpen) {
                CallShopCard(
                    phone = shopPhone,
                    subtitle = s.callShopForHelp,
                    onCall = onCallShop
                )
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(s.cancelOrderConfirmTitle) },
            text = { Text(s.cancelOrderConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        onCancelOrder(order.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.errorPanelText)
                ) { Text(s.cancelOrderBtn) }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text(s.cancelAction) }
            }
        )
    }
}

@Composable
private fun SubstitutionRequestCard(
    sub: SubstitutionRequest,
    onApprove: () -> Unit,
    onDecline: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val mins = sub.remainingSeconds / 60
    val secs = sub.remainingSeconds % 60
    val timerText = String.format("%02d:%02d", mins, secs)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when (sub.decision) {
            SubstitutionDecision.PENDING -> ext.warningBg
            SubstitutionDecision.APPROVED -> ext.savingsBg
            else -> ext.disabledBg
        },
        border = BorderStroke(
            1.5.dp,
            if (sub.decision == SubstitutionDecision.PENDING) ext.warningStroke else ext.border
        ),
        modifier = Modifier.fillMaxWidth().testTag("substitution_request_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.substitutionBannerTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (sub.decision == SubstitutionDecision.PENDING) ext.warningText else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (sub.decision == SubstitutionDecision.PENDING) {
                    Surface(shape = RoundedCornerShape(8.dp), color = ext.errorPanelText) {
                        Text(
                            text = String.format(s.substitutionCountdownLabel, timerText),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            val origName = if (s.language == AppLanguage.TA && !sub.originalProductNameTa.isNullOrBlank()) {
                sub.originalProductNameTa
            } else sub.originalProductNameEn
            val subName = if (s.language == AppLanguage.TA && !sub.substituteNameTa.isNullOrBlank()) {
                sub.substituteNameTa
            } else sub.substituteNameEn

            Text(
                text = "${s.substitutionOriginalLabel}: $origName (${sub.originalPrice.formatRupees()})",
                style = MaterialTheme.typography.bodySmall,
                textDecoration = TextDecoration.LineThrough,
                color = ext.mutedText
            )
            Text(
                text = "${s.substitutionProposedLabel}: $subName • ${sub.substitutePrice.formatRupees()}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            when (sub.decision) {
                SubstitutionDecision.PENDING -> {
                    Text(
                        text = s.substitutionTimeoutNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.warningText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDecline,
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("decline_sub_btn")
                        ) {
                            Text(text = s.declineRemoveItemBtn, maxLines = 1)
                        }
                        Button(
                            onClick = onApprove,
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("approve_sub_btn")
                        ) {
                            Text(text = s.approveSubstituteBtn, maxLines = 1)
                        }
                    }
                }
                SubstitutionDecision.APPROVED -> Text(
                    text = s.substitutionApprovedStatus,
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.savingsText
                )
                SubstitutionDecision.DECLINED -> Text(
                    text = s.substitutionDeclinedStatus,
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.mutedText
                )
                SubstitutionDecision.TIMED_OUT_REMOVED -> Text(
                    text = s.substitutionTimedOutStatus,
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.errorPanelText
                )
            }
        }
    }
}

/**
 * Screen 14B: Reorder Review Bottom Sheet (UJ-1!).
 * Shows unavailable items (greyed out), price-changed items (old -> new), lets customer uncheck/remove,
 * and adds remaining items to basket in one tap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReorderReviewSheet(
    preview: ReorderPreview,
    onToggleItem: (String) -> Unit,
    onConfirmAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val selectedCount = preview.items.count { it.selectedToInclude && it.isAvailable }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("reorder_review_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = s.reorderReviewTitle, style = MaterialTheme.typography.titleLarge)

            val hasIssues = preview.unavailableCount > 0 || preview.priceChangedCount > 0
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (hasIssues) ext.warningBg else ext.savingsBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (hasIssues) {
                        String.format(s.reorderIssuesSummary, preview.unavailableCount, preview.priceChangedCount)
                    } else {
                        s.reorderAllGoodSummary
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (hasIssues) ext.warningText else ext.savingsText,
                    modifier = Modifier.padding(12.dp)
                )
            }

            preview.items.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (!item.isAvailable) ext.disabledBg else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        when {
                            !item.isAvailable -> ext.errorPanelText.copy(alpha = 0.35f)
                            item.priceChanged -> ext.warningStroke
                            else -> ext.border
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = item.isAvailable) { onToggleItem(item.originalItem.productId) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = item.selectedToInclude && item.isAvailable,
                            onCheckedChange = if (item.isAvailable) { { onToggleItem(item.originalItem.productId) } } else null,
                            enabled = item.isAvailable
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.originalItem.displayName(s.language),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (item.isAvailable) MaterialTheme.colorScheme.onSurface else ext.subtleText,
                                textDecoration = if (!item.isAvailable) TextDecoration.LineThrough else TextDecoration.None
                            )
                            if (!item.isAvailable) {
                                Text(
                                    text = s.notAvailableToday,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.errorPanelText,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (item.priceChanged) {
                                Text(
                                    text = String.format(
                                        s.reorderPriceChangedFromTo,
                                        item.oldPrice.formatRupees(),
                                        item.newPrice.formatRupees()
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.warningText,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    text = item.newPrice.formatRupees(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onConfirmAdd,
                enabled = selectedCount > 0,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("confirm_reorder_add_btn")
            ) {
                Text(
                    text = String.format(s.addSelectedToBasketBtn, selectedCount),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
