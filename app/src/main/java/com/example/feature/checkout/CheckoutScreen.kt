package com.example.feature.checkout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.feature.basket.BillSummaryCard
import com.example.ui.AmmanUiState
import com.example.ui.components.CallShopCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SystemStatusBanners
import com.example.ui.components.formatDeliveryInfoLine
import com.example.ui.theme.LocalAmmanColors

/**
 * Unified Cart & Checkout Screen opened directly when tapping the shopping cart icon.
 * Allows users to:
 * - Review & adjust items in their cart inline
 * - Choose Home Delivery or Store Pickup (with automatic ₹0 fee on pickup via repository)
 * - Select Today / Tomorrow delivery or pickup time slot
 * - Provide or update Contact Information (Name, +91 Phone, Instructions)
 * - Choose Payment Method and place order with server-computed totals
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    state: AmmanUiState,
    getTimeSlots: (FulfillmentType, ScheduleDay) -> List<TimeSlotOption>,
    onSelectFulfillmentType: (FulfillmentType) -> Unit,
    onIncrementItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onOpenFullBasket: () -> Unit,
    onChangeAddress: () -> Unit,
    onRemoveUnavailable: () -> Unit,
    onAcceptPriceChanges: () -> Unit,
    onContinueShopping: () -> Unit,
    onPlaceOrder: (
        paymentMethod: PaymentMethod,
        priceChangeConfirmed: Boolean,
        fulfillmentType: FulfillmentType,
        scheduledTimeLabelEn: String,
        scheduledTimeLabelTa: String,
        contactInfo: CheckoutContactInfo
    ) -> Unit,
    onCallShop: () -> Unit,
    onBack: () -> Unit,
    isBottomTab: Boolean = false
) {
    if (!isBottomTab) {
        BackHandler { onBack() }
    }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val quote = state.checkoutQuote
    val fulfillmentType = quote.fulfillmentType

    var selectedDay by remember { mutableStateOf(ScheduleDay.TODAY) }
    val timeSlots = remember(fulfillmentType, selectedDay) {
        getTimeSlots(fulfillmentType, selectedDay)
    }
    var selectedSlotId by remember(fulfillmentType, selectedDay) {
        mutableStateOf(timeSlots.firstOrNull()?.id.orEmpty())
    }
    val selectedSlot = remember(timeSlots, selectedSlotId) {
        timeSlots.firstOrNull { it.id == selectedSlotId } ?: timeSlots.firstOrNull()
    }

    var contactName by remember {
        mutableStateOf(state.session.customerName.ifBlank { "" })
    }
    var contactPhone by remember {
        mutableStateOf(
            (quote.selectedAddress?.contactPhone ?: state.session.phoneNumber)
                .filter { it.isDigit() }
                .take(10)
        )
    }
    var specialInstructions by remember { mutableStateOf("") }
    var showContactErrors by remember { mutableStateOf(false) }

    val contactInfo = CheckoutContactInfo(
        fullName = contactName,
        phoneNumber = contactPhone,
        instructions = specialInstructions
    )

    var selectedPayment by remember(state.shopSettings.payNowUpiEnabled) {
        mutableStateOf(PaymentMethod.COD)
    }
    var priceChangeConfirmed by remember(quote.requiresPriceReconfirmation) {
        mutableStateOf(!quote.requiresPriceReconfirmation)
    }

    LaunchedEffect(state.shopSettings.payNowUpiEnabled) {
        if (!state.shopSettings.payNowUpiEnabled && selectedPayment == PaymentMethod.PAY_NOW_UPI) {
            selectedPayment = PaymentMethod.COD
        }
    }

    val isCartEmpty = quote.summary.lines.isEmpty()
    val canSubmit = quote.canPlaceOrder &&
        (!quote.requiresPriceReconfirmation || priceChangeConfirmed) &&
        contactInfo.isValid &&
        selectedSlot != null &&
        !state.isSubmittingOrder

    val dayLabelEn = if (selectedDay == ScheduleDay.TODAY) "Today" else "Tomorrow"
    val dayLabelTa = if (selectedDay == ScheduleDay.TODAY) "இன்று" else "நாளை"
    val fullSlotLabelEn = selectedSlot?.let { "$dayLabelEn • ${it.labelEn}" } ?: "$dayLabelEn • ASAP"
    val fullSlotLabelTa = selectedSlot?.let { "$dayLabelTa • ${it.labelTa}" } ?: "$dayLabelTa • உடனடி"

    Scaffold(
        contentWindowInsets = if (isBottomTab) WindowInsets(0.dp) else ScaffoldDefaults.contentWindowInsets,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = s.cartAndCheckoutTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (!isBottomTab) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("checkout_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (!isCartEmpty) {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 10.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isBottomTab) Modifier else Modifier.navigationBarsPadding())
                            .imePadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Compact selected fulfillment & time slot summary above CTA
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (fulfillmentType == FulfillmentType.PICKUP) {
                                        Icons.Rounded.Storefront
                                    } else {
                                        Icons.Rounded.LocalShipping
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (s.language == AppLanguage.TA) fullSlotLabelTa else fullSlotLabelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!contactInfo.isValid) {
                                Text(
                                    text = s.fillContactPrompt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.errorPanelText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (!contactInfo.isValid) {
                                    showContactErrors = true
                                } else {
                                    onPlaceOrder(
                                        selectedPayment,
                                        priceChangeConfirmed,
                                        fulfillmentType,
                                        fullSlotLabelEn,
                                        fullSlotLabelTa,
                                        contactInfo
                                    )
                                }
                            },
                            enabled = quote.canPlaceOrder &&
                                (!quote.requiresPriceReconfirmation || priceChangeConfirmed) &&
                                !state.isSubmittingOrder,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                                .testTag("place_order_button")
                        ) {
                            if (state.isSubmittingOrder) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(text = s.placingOrderBtn, fontWeight = FontWeight.Bold)
                            } else {
                                val isUpiQr = selectedPayment == PaymentMethod.PAY_NOW_UPI
                                val cta = if (isUpiQr) {
                                    s.payAndPlaceOrderBtn
                                } else {
                                    s.placeOrderBtn
                                }
                                if (isUpiQr) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = "$cta • ${quote.summary.grandTotal.formatRupees()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (!canSubmit && !contactInfo.isValid && showContactErrors) {
                            Text(
                                text = s.fillContactPrompt,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.errorPanelText,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else {
                            Text(
                                text = s.duplicateSubmitProtected,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.subtleText,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (isCartEmpty) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .testTag("checkout_empty_state"),
                contentAlignment = Alignment.Center
            ) {
                EmptyStatePanel(
                    icon = Icons.Rounded.ShoppingCart,
                    title = s.basketEmptyTitle,
                    subtitle = s.basketEmptySub,
                    ctaLabel = s.startShopping,
                    onCta = onContinueShopping
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .testTag("checkout_screen")
            ) {
                SystemStatusBanners(
                    settings = state.shopSettings,
                    simulationMode = state.simulationMode,
                    session = state.session,
                    selectedAddress = if (fulfillmentType == FulfillmentType.DELIVERY) quote.selectedAddress else null,
                    onCallShop = onCallShop,
                    onChangeAddress = onChangeAddress
                )

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Blocker: Unavailable items
                    if (quote.blockingReason == CheckoutBlockReason.UNAVAILABLE_ITEMS) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.errorPanelBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_unavailable_blocker")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = s.unavailableBlockerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.errorPanelText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.unavailableBlockerBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.errorPanelText
                                )
                                Button(
                                    onClick = onRemoveUnavailable,
                                    colors = ButtonDefaults.buttonColors(containerColor = ext.errorPanelText),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(text = s.removeUnavailableBtn)
                                }
                            }
                        }
                    }

                    // Blocker: Below minimum order (BLOCK rule for Delivery)
                    if (quote.blockingReason == CheckoutBlockReason.BELOW_MINIMUM_BLOCKED) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.warningBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_below_min_blocker")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = String.format(
                                        s.belowMinimumBlockTitle,
                                        quote.summary.belowMinimumShortfall.formatRupees()
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.warningText,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = onContinueShopping,
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(text = s.continueShopping)
                                }
                            }
                        }
                    }

                    // Blocker: Too many open orders (FR-14)
                    if (quote.blockingReason == CheckoutBlockReason.TOO_MANY_OPEN_ORDERS) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.errorPanelBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_open_orders_blocker")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = String.format(s.tooManyOpenOrdersTitle, quote.maxOpenOrders),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.errorPanelText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.tooManyOpenOrdersBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.errorPanelText
                                )
                                CallShopCard(
                                    phone = state.shopSettings.phone,
                                    subtitle = s.callShopForHelp,
                                    onCall = onCallShop
                                )
                            }
                        }
                    }

                    // Alert: Price changed since basket -> require explicit reconfirmation
                    if (quote.requiresPriceReconfirmation) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.warningBg,
                            border = BorderStroke(1.5.dp, ext.warningStroke),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_price_changed_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = s.priceChangedAlertTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.warningText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.priceChangedAlertBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.warningText
                                )
                                quote.summary.lines.filter { it.priceChanged }.forEach { line ->
                                    Text(
                                        text = "• ${line.product.displayName(s.language)}: ${line.previousUnitPrice.formatRupees()} → ${line.product.price.formatRupees()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.warningText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable {
                                            priceChangeConfirmed = !priceChangeConfirmed
                                            if (priceChangeConfirmed) onAcceptPriceChanges()
                                        }
                                        .testTag("confirm_price_change_checkbox")
                                ) {
                                    Checkbox(
                                        checked = priceChangeConfirmed,
                                        onCheckedChange = {
                                            priceChangeConfirmed = it
                                            if (it) onAcceptPriceChanges()
                                        }
                                    )
                                    Text(
                                        text = s.acceptUpdatedPricesCheckbox,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.warningText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // 1. Inline Cart Items Summary (with +/- steppers)
                    CheckoutCartItemsCard(
                        summary = quote.summary,
                        onIncrement = onIncrementItem,
                        onDecrement = onDecrementItem,
                        onOpenFullBasket = onOpenFullBasket
                    )

                    // 2. Fulfillment Mode Selector (Home Delivery vs Store Pickup)
                    FulfillmentModeSelector(
                        selectedType = fulfillmentType,
                        onSelect = { nextType -> onSelectFulfillmentType(nextType) }
                    )

                    // 3. Delivery Address OR Store Pickup Card
                    if (fulfillmentType == FulfillmentType.DELIVERY) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("delivery_address_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = s.deliveryAddressSection,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    TextButton(
                                        onClick = onChangeAddress,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(text = s.changeAction)
                                    }
                                }
                                val addr = quote.selectedAddress
                                if (addr != null) {
                                    Text(
                                        text = "${addr.label} • ${addr.addressLine}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (addr.landmark.isNotBlank()) {
                                        Text(
                                            text = addr.landmark,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.mutedText
                                        )
                                    }
                                    Text(
                                        text = "+91 ${addr.contactPhone} • ${String.format(s.distanceAwayFormat, addr.distanceKm)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (addr.isWithinRadius) ext.savingsText else ext.errorPanelText
                                    )
                                } else {
                                    Text(text = s.selectDeliveryAddress, color = ext.errorPanelText)
                                }
                                HorizontalDivider(color = ext.border, modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        tint = ext.savingsText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = formatDeliveryInfoLine(state.shopSettings),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.savingsText
                                    )
                                }
                            }
                        }
                    } else {
                        PickupStoreCard(settings = state.shopSettings)
                    }

                    // 4. Delivery or Pickup Time Slot Picker
                    TimeSlotSelectorCard(
                        fulfillmentType = fulfillmentType,
                        selectedDay = selectedDay,
                        slots = timeSlots,
                        selectedSlotId = selectedSlot?.id.orEmpty(),
                        onSelectDay = { day -> selectedDay = day },
                        onSelectSlot = { slot -> selectedSlotId = slot.id }
                    )

                    // 5. Contact Information Form
                    ContactInformationCard(
                        fulfillmentType = fulfillmentType,
                        fullName = contactName,
                        phoneNumber = contactPhone,
                        instructions = specialInstructions,
                        showValidationErrors = showContactErrors,
                        onFullNameChange = { contactName = it },
                        onPhoneChange = { contactPhone = it },
                        onInstructionsChange = { specialInstructions = it }
                    )

                    // 6. Payment Method Selector
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = s.paymentMethodSection,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            val isPickup = fulfillmentType == FulfillmentType.PICKUP
                            val codSelected = selectedPayment == PaymentMethod.COD || selectedPayment == PaymentMethod.UPI_AT_DOOR
                            PaymentOptionTile(
                                title = if (isPickup) s.paymentCounterCashTitle else s.paymentCodTitle,
                                subtitle = if (isPickup) s.paymentCounterCashSub else s.paymentCodSub,
                                leadingIcon = Icons.Rounded.Payments,
                                chips = listOf(
                                    Icons.Rounded.CurrencyRupee to s.codChipCash,
                                    Icons.Rounded.QrCodeScanner to (if (isPickup) s.codChipCounterUpi else s.codChipDoorstepUpi),
                                    Icons.Rounded.CreditCard to s.codChipPosCards
                                ),
                                selected = codSelected,
                                onClick = { selectedPayment = PaymentMethod.COD },
                                testTag = "pay_option_cod"
                            )

                            if (state.shopSettings.payNowUpiEnabled) {
                                PaymentOptionTile(
                                    title = s.paymentPayNowUpiTitle,
                                    subtitle = s.paymentPayNowUpiSub,
                                    leadingIcon = Icons.Rounded.QrCode2,
                                    chips = listOf(
                                        Icons.Rounded.QrCode2 to s.upiQrChipLiveQr,
                                        Icons.Rounded.Timer to s.upiQrChipTimer,
                                        Icons.Rounded.Smartphone to s.upiQrChipAnyApp
                                    ),
                                    selected = selectedPayment == PaymentMethod.PAY_NOW_UPI,
                                    onClick = { selectedPayment = PaymentMethod.PAY_NOW_UPI },
                                    testTag = "pay_option_pay_now_upi"
                                )
                            }

                            val codNotice = if (s.language == AppLanguage.TA) state.shopSettings.codNoticeTa else state.shopSettings.codNoticeEn
                            if (!codNotice.isNullOrBlank() && codSelected && !isPickup) {
                                Surface(shape = RoundedCornerShape(8.dp), color = ext.brandSoft) {
                                    Text(
                                        text = codNotice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Text(
                                text = s.noProofUploadNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.subtleText
                            )
                        }
                    }

                    // 7. Server-Computed Bill Summary
                    BillSummaryCard(summary = quote.summary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaymentOptionTile(
    title: String,
    subtitle: String,
    leadingIcon: ImageVector,
    chips: List<Pair<ImageVector, String>>,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ext.brandSoft else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RadioButton(selected = selected, onClick = onClick)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else ext.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
            }

            if (chips.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 46.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chips.forEach { (icon, label) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) ext.brandStroke else ext.border
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else ext.mutedText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
