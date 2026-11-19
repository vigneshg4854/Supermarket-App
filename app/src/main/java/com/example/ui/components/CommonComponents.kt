package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.theme.LocalAmmanColors

/**
 * Maps category iconKey to crisp M3 vector icons.
 */
fun categoryIconFor(iconKey: String): ImageVector = when (iconKey) {
    "rice" -> Icons.Rounded.Grass
    "dal" -> Icons.Rounded.Grain
    "spice" -> Icons.Rounded.LocalFireDepartment
    "oil" -> Icons.Rounded.WaterDrop
    "flour" -> Icons.Rounded.BakeryDining
    "dairy" -> Icons.Rounded.EggAlt
    "tea" -> Icons.Rounded.EmojiFoodBeverage
    "home" -> Icons.Rounded.CleaningServices
    "care" -> Icons.Rounded.Spa
    "fresh" -> Icons.Rounded.Eco
    "sugar" -> Icons.Rounded.Kitchen
    "drink" -> Icons.Rounded.LocalCafe
    "baby" -> Icons.Rounded.ChildFriendly
    "pooja" -> Icons.Rounded.AutoAwesome
    else -> Icons.Rounded.ShoppingBasket
}

/**
 * Dynamic delivery info summary strictly derived from ShopSettings (never hardcoded).
 */
@Composable
fun formatDeliveryInfoLine(settings: ShopSettings): String {
    val s = LocalStrings.current
    return when {
        settings.freeDeliveryMinPaise <= 0 || settings.belowMinimumRule == BelowMinimumRule.FREE_ALL ->
            String.format(s.deliveryRuleFreeAll, settings.deliveryRadiusKm)
        settings.belowMinimumRule == BelowMinimumRule.CHARGE_FEE ->
            String.format(s.deliveryRuleFreeAbove, settings.deliveryRadiusKm, settings.freeDeliveryMin.formatRupees()) +
                " • " + String.format(s.deliveryRuleFeeBelow, settings.deliveryFee.formatRupees())
        else ->
            String.format(s.deliveryRuleFreeAbove, settings.deliveryRadiusKm, settings.freeDeliveryMin.formatRupees()) +
                " • " + String.format(s.deliveryRuleMinBlock, settings.freeDeliveryMin.formatRupees())
    }
}

/**
 * Persistent System Banners (Offline, Shop Closed, Paused, Out of Radius, Blocked Customer).
 */
@Composable
fun SystemStatusBanners(
    settings: ShopSettings,
    simulationMode: ScreenSimulationMode,
    session: AuthSession,
    selectedAddress: Address?,
    onCallShop: () -> Unit,
    onChangeAddress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Column(modifier = modifier.fillMaxWidth()) {
        if (simulationMode == ScreenSimulationMode.OFFLINE) {
            StatusBannerRow(
                icon = Icons.Rounded.WifiOff,
                title = s.offlineBannerTitle,
                body = s.offlineBannerBody,
                bgColor = ext.warningBg,
                fgColor = ext.warningText,
                testTag = "offline_banner"
            )
        }
        if (session.isBlocked) {
            StatusBannerRow(
                icon = Icons.Rounded.Block,
                title = s.blockedAccountTitle,
                body = s.blockedAccountBody,
                bgColor = ext.errorPanelBg,
                fgColor = ext.errorPanelText,
                actionLabel = s.callTheShop,
                onAction = onCallShop,
                testTag = "blocked_banner"
            )
        }
        if (!settings.isOpenNow) {
            StatusBannerRow(
                icon = Icons.Rounded.Schedule,
                title = String.format(s.shopClosedBannerTitle, settings.openFrom, settings.openTo),
                body = s.shopClosedBannerBody,
                bgColor = ext.warningBg,
                fgColor = ext.warningText,
                testTag = "shop_closed_banner"
            )
        } else if (settings.paused) {
            StatusBannerRow(
                icon = Icons.Rounded.PauseCircle,
                title = s.shopPausedBannerTitle,
                body = s.shopPausedBannerBody,
                bgColor = ext.warningBg,
                fgColor = ext.warningText,
                actionLabel = s.callTheShop,
                onAction = onCallShop,
                testTag = "shop_paused_banner"
            )
        }
        if (selectedAddress != null && !selectedAddress.isWithinRadius) {
            StatusBannerRow(
                icon = Icons.Rounded.LocationOff,
                title = String.format(s.outsideRadiusTitle, selectedAddress.distanceKm, settings.deliveryRadiusKm),
                body = s.outsideRadiusBody,
                bgColor = ext.errorPanelBg,
                fgColor = ext.errorPanelText,
                actionLabel = s.changeAction,
                onAction = onChangeAddress,
                testTag = "out_of_radius_banner"
            )
        }
    }
}

@Composable
fun StatusBannerRow(
    icon: ImageVector,
    title: String,
    body: String,
    bgColor: Color,
    fgColor: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    testTag: String
) {
    Surface(
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = fgColor
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = fgColor.copy(alpha = 0.9f)
                )
            }
            if (actionLabel != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = fgColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Simulated Push Notification Banner (UJ-1: push when order accepted / status updates).
 */
@Composable
fun PushBannerOverlay(
    message: PushBannerMessage?,
    language: AppLanguage,
    onTap: (String?) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            val title = if (language == AppLanguage.TA) message.titleTa else message.titleEn
            val body = if (language == AppLanguage.TA) message.bodyTa else message.bodyEn
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.onSurface,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clickable { onTap(message.orderId) }
                    .testTag("push_notification_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = LocalStrings.current.dismissAction,
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable Call the Shop Card (used in Login fallback, Search no-results, Orders, Maintenance, Account).
 */
@Composable
fun CallShopCard(
    phone: String,
    subtitle: String,
    onCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.brandSoft,
        border = BorderStroke(1.dp, ext.brandStroke),
        modifier = modifier.fillMaxWidth()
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
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                Text(
                    text = phone,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Button(
                onClick = onCall,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("call_shop_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = s.callTheShop, maxLines = 1)
            }
        }
    }
}

/**
 * Full-screen Maintenance state (System State #16).
 */
@Composable
fun MaintenanceScreen(
    settings: ShopSettings,
    onCallShop: () -> Unit,
    onOpenDemoControls: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize().testTag("maintenance_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(ext.brandTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = s.maintenanceTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = s.maintenanceBody,
                style = MaterialTheme.typography.bodyLarge,
                color = ext.mutedText
            )
            Spacer(modifier = Modifier.height(24.dp))
            CallShopCard(
                phone = settings.phone,
                subtitle = s.callShopForHelp,
                onCall = onCallShop
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onOpenDemoControls,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = s.experimentControlsSetting)
            }
        }
    }
}

/**
 * Loading Skeletons for lists/grids (State #6).
 */
@Composable
fun CatalogLoadingSkeletons(modifier: Modifier = Modifier) {
    val ext = LocalAmmanColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("loading_skeletons"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(4) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.disabledBg)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ext.disabledBg)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ext.disabledBg)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.3f)
                                .height(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ext.brandSoft)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Error State with Retry + Call Shop (State #6).
 */
@Composable
fun ErrorRetryPanel(
    phone: String,
    onRetry: () -> Unit,
    onCallShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp)
            .testTag("error_state_panel"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ext.errorPanelBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = ext.errorPanelText,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(text = s.genericErrorTitle, style = MaterialTheme.typography.titleLarge)
        Text(
            text = s.genericErrorBody,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.mutedText
        )
        Button(
            onClick = onRetry,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("retry_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = s.retryAction)
        }
        Spacer(modifier = Modifier.height(6.dp))
        CallShopCard(
            phone = phone,
            subtitle = s.callShopForHelp,
            onCall = onCallShop
        )
    }
}

/**
 * Clean Empty State placeholder with friendly CTA.
 */
@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String? = null,
    onCta: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ext = LocalAmmanColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp)
            .testTag("empty_state_panel"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(ext.brandSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.mutedText
        )
        if (ctaLabel != null && onCta != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onCta,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = ctaLabel)
            }
        }
    }
}

/**
 * Clean category icon resolver for product media containers.
 */
private fun productCategoryIcon(categoryId: String): ImageVector = when (categoryId) {
    "c_rice" -> Icons.Rounded.Grass
    "c_dals" -> Icons.Rounded.Grain
    "c_spices" -> Icons.Rounded.LocalFireDepartment
    "c_oils" -> Icons.Rounded.WaterDrop
    "c_flour" -> Icons.Rounded.BakeryDining
    "c_dairy" -> Icons.Rounded.EggAlt
    "c_snacks" -> Icons.Rounded.EmojiFoodBeverage
    "c_household" -> Icons.Rounded.CleaningServices
    "c_personal" -> Icons.Rounded.Spa
    "c_fresh" -> Icons.Rounded.Eco
    else -> Icons.Rounded.ShoppingBag
}

/**
 * Compact square Product Artwork Placeholder (used in List rows, Basket, and Detail sheets).
 * Renders a crisp elevated icon medallion without truncated brand strings.
 */
@Composable
fun ProductThumbnail(
    product: Product,
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    val ext = LocalAmmanColors.current
    val bgColor = if (product.availableToday) Color(product.accentHex) else ext.disabledBg
    val icon = productCategoryIcon(product.categoryId)

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgColor, bgColor.copy(alpha = 0.55f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = if (product.availableToday) 0.92f else 0.6f),
            shadowElevation = if (product.availableToday) 1.dp else 0.dp,
            modifier = Modifier.size((sizeDp * 0.58f).dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (product.availableToday) MaterialTheme.colorScheme.primary else ext.subtleText,
                    modifier = Modifier.size((sizeDp * 0.34f).dp)
                )
            }
        }
        if (product.isWeighed) {
            Surface(
                shape = RoundedCornerShape(5.dp),
                color = ext.warningBg,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Text(
                    text = LocalStrings.current.estimatedBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.warningText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

/**
 * Polished Grocery Product Card supporting uniform-height Grid cells and spacious List rows,
 * full English + Tamil bilingual labels, non-overlapping badges, and aligned bottom actions.
 */
@Composable
fun ProductCard(
    product: Product,
    qtyInBasket: Int,
    layoutMode: CatalogLayoutMode,
    canOrder: Boolean,
    onOpenDetail: () -> Unit,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val name = product.displayName(s.language)
    val secondary = product.secondaryName(s.language)
    val available = product.availableToday

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (available) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        shadowElevation = if (available) 2.dp else 0.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (qtyInBasket > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else ext.border
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (layoutMode == CatalogLayoutMode.GRID) Modifier.height(294.dp) else Modifier)
            .clickable(onClick = onOpenDetail)
            .testTag("product_card_${product.id}")
    ) {
        if (layoutMode == CatalogLayoutMode.LIST) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProductThumbnail(product = product, sizeDp = 76)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ProductTitleAndMeta(
                        name = name,
                        secondary = secondary,
                        packSize = product.packSize,
                        isWeighed = product.isWeighed,
                        available = available,
                        showPackSizeInline = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProductPriceBlock(product = product)
                        ProductActionControl(
                            product = product,
                            qty = qtyInBasket,
                            canOrder = canOrder,
                            onAdd = onAdd,
                            onDecrement = onDecrement
                        )
                    }
                }
            }
        } else {
            // Grid Card: uniform 294.dp height with full-bleed top media hero & bottom-aligned CTA
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Edge-to-edge rounded media hero container (zero badge/icon collision!)
                val heroTint = if (available) Color(product.accentHex) else ext.disabledBg
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(heroTint, heroTint.copy(alpha = 0.45f))
                            )
                        )
                ) {
                    // Centered crisp circular icon medallion
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = if (available) 0.94f else 0.65f),
                        shadowElevation = if (available) 2.dp else 0.dp,
                        modifier = Modifier
                            .size(54.dp)
                            .align(Alignment.Center)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = productCategoryIcon(product.categoryId),
                                contentDescription = null,
                                tint = if (available) MaterialTheme.colorScheme.primary else ext.subtleText,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Top-left crisp discount badge
                    product.discountPercent?.takeIf { it > 0 && available }?.let { pct ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ext.savingsText,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = String.format(s.offBadgeFormat, pct),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Top-right Estimated weight badge (only for loose weighed items)
                    if (product.isWeighed) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ext.warningBg,
                            border = BorderStroke(0.75.dp, ext.warningStroke.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = s.estimatedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.warningText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Bottom-left compact pack-size pill inside media container
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = product.packSize,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Title, bilingual companion label, flexible spacer, price, and locked bottom button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ProductTitleAndMeta(
                        name = name,
                        secondary = secondary,
                        packSize = product.packSize,
                        isWeighed = product.isWeighed,
                        available = available,
                        showPackSizeInline = false
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    ProductPriceBlock(product = product)

                    Spacer(modifier = Modifier.height(4.dp))

                    ProductActionControl(
                        product = product,
                        qty = qtyInBasket,
                        canOrder = canOrder,
                        onAdd = onAdd,
                        onDecrement = onDecrement,
                        fullWidth = true
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductTitleAndMeta(
    name: String,
    secondary: String?,
    packSize: String,
    isWeighed: Boolean,
    available: Boolean,
    showPackSizeInline: Boolean = true
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    Text(
        text = name,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = if (available) MaterialTheme.colorScheme.onSurface else ext.mutedText,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
    if (!secondary.isNullOrBlank() && secondary != name) {
        Text(
            text = secondary,
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    if (showPackSizeInline) {
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = packSize,
                style = MaterialTheme.typography.labelMedium,
                color = ext.mutedText
            )
            if (isWeighed) {
                Text(
                    text = "• ${s.finalPriceAfterWeighing}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.warningText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else if (isWeighed) {
        Text(
            text = s.finalPriceAfterWeighing,
            style = MaterialTheme.typography.labelSmall,
            color = ext.warningText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ProductPriceBlock(product: Product) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (product.isWeighed) "~${product.price.formatRupees()}" else product.price.formatRupees(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (product.availableToday) MaterialTheme.colorScheme.onSurface else ext.subtleText
            )
            if (product.hasSavings && product.mrp != null) {
                Text(
                    text = product.mrp!!.formatRupees(),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.subtleText,
                    textDecoration = TextDecoration.LineThrough
                )
            }
        }
        val saved = product.unitSavings
        if (saved != null && product.availableToday) {
            Text(
                text = "${s.savePrefix}${saved.formatRupees()}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.savingsText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProductActionControl(
    product: Product,
    qty: Int,
    canOrder: Boolean,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    fullWidth: Boolean = false
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    if (!product.availableToday) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ext.errorPanelBg,
            modifier = if (fullWidth) Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            else Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = s.notAvailableToday,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.errorPanelText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        return
    }

    if (qty <= 0) {
        OutlinedButton(
            onClick = onAdd,
            enabled = true, // Browsing & preparing basket allowed even when closed/offline; checkout enforces gate!
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = ext.brandSoft,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = (if (fullWidth) Modifier.fillMaxWidth() else Modifier)
                .defaultMinSize(minWidth = 84.dp, minHeight = 48.dp)
                .testTag("add_btn_${product.id}")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = s.addBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    } else {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier = (if (fullWidth) Modifier.fillMaxWidth() else Modifier)
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dec_btn_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = s.removeAction,
                        tint = Color.White
                    )
                }
                val qtyDisplay = if (product.isWeighed) {
                    com.example.data.mock.formatWeightGrams(qty * product.weighedStepGrams)
                } else {
                    qty.toString()
                }
                Text(
                    text = qtyDisplay,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onAdd,
                    enabled = qty < product.maxQtyPerOrder,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("inc_btn_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = s.addBtn,
                        tint = if (qty < product.maxQtyPerOrder) Color.White else Color.White.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

/**
 * Top-right header Shopping Cart icon button with live item-count badge.
 * Supports both light TopAppBars and dark branded hero headers via [onDarkSurface].
 */
@Composable
fun HeaderCartIconButton(
    itemCount: Int,
    onClick: () -> Unit,
    testTag: String = "header_cart_button",
    onDarkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val hasItems = itemCount > 0

    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        BadgedBox(
            badge = {
                if (hasItems) {
                    Badge(
                        containerColor = if (onDarkSurface) ext.warmPromoAccent else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("${testTag}_badge")
                    ) {
                        Text(
                            text = if (itemCount > 99) "99+" else itemCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            onDarkSurface -> Color.White.copy(alpha = 0.16f)
                            hasItems -> ext.brandSoft
                            else -> Color.Transparent
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingCart,
                    contentDescription = if (hasItems) "${s.basketTitle} ($itemCount)" else s.basketTitle,
                    tint = when {
                        onDarkSurface -> Color.White
                        hasItems -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

/**
 * Floating Sticky Basket Bar shown on Home/Category/Search when basket has items (one-hand reachability).
 */
@Composable
fun FloatingBasketBar(
    summary: BasketSummary,
    onOpenBasket: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (summary.lines.isEmpty()) return
    val s = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .defaultMinSize(minHeight = 54.dp)
            .clickable(onClick = onOpenBasket)
            .testTag("floating_basket_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBasket,
                    contentDescription = null,
                    tint = Color.White
                )
                Column {
                    val totalPrefix = if (summary.hasEstimatedItems) "~" else ""
                    Text(
                        text = String.format(
                            s.viewBasketBar,
                            summary.itemCount,
                            "$totalPrefix${summary.subtotal.formatRupees()}"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    if (summary.productSavings.isPositive) {
                        Text(
                            text = "${s.savePrefix}${summary.productSavings.formatRupees()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = s.basketTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}
