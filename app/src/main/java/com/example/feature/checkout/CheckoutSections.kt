package com.example.feature.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.components.ProductThumbnail
import com.example.ui.theme.LocalAmmanColors

/**
 * Compact inline cart summary inside Checkout so users clicking the cart can review and adjust
 * item quantities right away without an extra screen hop.
 */
@Composable
fun CheckoutCartItemsCard(
    summary: BasketSummary,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onOpenFullBasket: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("checkout_cart_items_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Rounded.ShoppingCart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = String.format(s.cartItemsSummaryTitle, summary.itemCount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(
                    onClick = onOpenFullBasket,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("checkout_manage_basket_btn")
                ) {
                    Text(
                        text = s.manageFullBasketAction,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (summary.productSavings.isPositive) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.savingsBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Savings,
                            contentDescription = null,
                            tint = ext.savingsText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = String.format(s.youSavedBanner, summary.productSavings.formatRupees()),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.savingsText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            summary.lines.forEachIndexed { index, line ->
                if (index > 0) {
                    HorizontalDivider(color = ext.border.copy(alpha = 0.7f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_line_${line.product.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProductThumbnail(product = line.product, sizeDp = 44)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = line.product.displayName(s.language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${line.weightLabel ?: line.product.packSize} • " +
                                (if (line.product.isWeighed) "~" else "") + line.lineSubtotal.formatRupees(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (line.isUnavailable) ext.errorPanelText else ext.mutedText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.brandSoft,
                        border = BorderStroke(1.dp, ext.brandStroke)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onDecrement(line.product.id) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("checkout_dec_${line.product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = s.removeAction,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = line.weightLabel ?: line.item.qty.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onIncrement(line.product.id) },
                                enabled = !line.isUnavailable && line.item.qty < line.product.maxQtyPerOrder,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("checkout_inc_${line.product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = s.addBtn,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tactile two-option fulfillment switcher: Home Delivery vs. Store Pickup.
 */
@Composable
fun FulfillmentModeSelector(
    selectedType: FulfillmentType,
    onSelect: (FulfillmentType) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fulfillment_selector_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = s.fulfillmentMethodTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FulfillmentOptionTile(
                    icon = Icons.Rounded.LocalShipping,
                    title = s.fulfillmentDeliveryTitle,
                    subtitle = s.fulfillmentDeliverySub,
                    selected = selectedType == FulfillmentType.DELIVERY,
                    badge = null,
                    onClick = { onSelect(FulfillmentType.DELIVERY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fulfillment_delivery_option")
                )
                FulfillmentOptionTile(
                    icon = Icons.Rounded.Storefront,
                    title = s.fulfillmentPickupTitle,
                    subtitle = s.fulfillmentPickupSub,
                    selected = selectedType == FulfillmentType.PICKUP,
                    badge = s.freeLabel,
                    onClick = { onSelect(FulfillmentType.PICKUP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fulfillment_pickup_option")
                )
            }
        }
    }
}

@Composable
private fun FulfillmentOptionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ext.brandSoft else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.border
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else ext.mutedText,
                    modifier = Modifier.size(22.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (badge != null) {
                    Surface(shape = RoundedCornerShape(6.dp), color = ext.savingsBg) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.savingsText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Store Pickup Location Card shown when FulfillmentType.PICKUP is active.
 */
@Composable
fun PickupStoreCard(
    settings: ShopSettings,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pickup_store_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Store,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = s.pickupLocationSection,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = ext.savingsBg) {
                    Text(
                        text = s.pickupNoFeeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.savingsText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = s.pickupStoreAddress,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessTime,
                    contentDescription = null,
                    tint = ext.savingsText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = String.format(s.pickupHoursFormat, settings.openFrom, settings.openTo),
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.savingsText
                )
            }
        }
    }
}

/**
 * Day (Today / Tomorrow) + 2-column Delivery or Pickup Time Slot picker.
 */
@Composable
fun TimeSlotSelectorCard(
    fulfillmentType: FulfillmentType,
    selectedDay: ScheduleDay,
    slots: List<TimeSlotOption>,
    selectedSlotId: String,
    onSelectDay: (ScheduleDay) -> Unit,
    onSelectSlot: (TimeSlotOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("time_slot_selector_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (fulfillmentType == FulfillmentType.PICKUP) s.pickupTimeSection else s.deliveryTimeSection,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Day pills (Today / Tomorrow)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScheduleDayChip(
                    label = s.scheduleDayToday,
                    selected = selectedDay == ScheduleDay.TODAY,
                    onClick = { onSelectDay(ScheduleDay.TODAY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_day_today")
                )
                ScheduleDayChip(
                    label = s.scheduleDayTomorrow,
                    selected = selectedDay == ScheduleDay.TOMORROW,
                    onClick = { onSelectDay(ScheduleDay.TOMORROW) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_day_tomorrow")
                )
            }

            // 2-column grid of selectable time slots
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                slots.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { slot ->
                            val isSelected = slot.id == selectedSlotId
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ext.brandSoft else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ext.border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 68.dp)
                                    .clickable { onSelectSlot(slot) }
                                    .testTag("time_slot_${slot.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (slot.isExpress) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bolt,
                                                contentDescription = null,
                                                tint = if (isSelected) MaterialTheme.colorScheme.primary else ext.savingsText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.AccessTime,
                                                contentDescription = null,
                                                tint = if (isSelected) MaterialTheme.colorScheme.primary else ext.subtleText,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = slot.displayLabel(s.language),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = slot.displaySub(s.language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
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

@Composable
private fun ScheduleDayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.border),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Contact Information card with Name, +91 Phone, and optional Delivery/Pickup instructions.
 */
@Composable
fun ContactInformationCard(
    fulfillmentType: FulfillmentType,
    fullName: String,
    phoneNumber: String,
    instructions: String,
    showValidationErrors: Boolean,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onInstructionsChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val nameError = showValidationErrors && fullName.trim().length < 2
    val phoneError = showValidationErrors && phoneNumber.filter { it.isDigit() }.length != 10

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("checkout_contact_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContactPhone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = s.contactInfoSection,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                label = { Text(s.contactNameLabel) },
                placeholder = { Text(s.contactNameHint) },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text(s.contactNameError) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_contact_name")
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { raw ->
                    onPhoneChange(raw.filter { it.isDigit() }.take(10))
                },
                label = { Text(s.contactPhoneFieldLabel) },
                placeholder = { Text(s.phoneHint) },
                prefix = {
                    Text(
                        text = "+91 ",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                isError = phoneError,
                supportingText = if (phoneError) {
                    { Text(s.contactPhoneError) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_contact_phone")
            )

            OutlinedTextField(
                value = instructions,
                onValueChange = onInstructionsChange,
                label = { Text(s.contactInstructionsLabel) },
                placeholder = {
                    Text(
                        if (fulfillmentType == FulfillmentType.PICKUP) {
                            s.contactPickupInstructionsHint
                        } else {
                            s.contactDeliveryInstructionsHint
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.EditNote, contentDescription = null) },
                minLines = 2,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_contact_instructions")
            )
        }
    }
}
