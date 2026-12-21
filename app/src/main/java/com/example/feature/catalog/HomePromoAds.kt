package com.example.feature.catalog

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.LocalStrings
import com.example.core.model.BelowMinimumRule
import com.example.core.model.ShopSettings
import kotlinx.coroutines.delay

private enum class PromoAdStyle {
    BEST_OFFER,
    LOOSE_STAPLES,
    DELIVERY_PROMISE,
    REORDER_AGAIN
}

private data class PromoAdBannerData(
    val id: String,
    val style: PromoAdStyle,
    val badgeText: String,
    val kickerText: String,
    val headlineText: String,
    val subtitleText: String,
    val ctaText: String,
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val borderColor: Color,
    val badgeBg: Color,
    val badgeTextColor: Color,
    val headlineColor: Color,
    val accentColor: Color,
    val sparkleColor: Color,
    val onClick: () -> Unit
)

/**
 * Reference-inspired Promotional Ad Banner Carousel for the Home storefront.
 * Features pastel gradient backdrops, crisp thin borders, tilted dual-tone sticker badges
 * ("BEST OFFER"), bold discount typography derived from real catalog savings, angled layered
 * product-pack collages with floating sparkle confetti, auto-advance, and animated page dots.
 */
@Composable
fun HomePromoAdCarousel(
    maxDiscountPercent: Int,
    shopSettings: ShopSettings,
    hasPastDeliveredOrders: Boolean,
    onShopDeals: () -> Unit,
    onOpenLooseStaples: () -> Unit,
    onOpenDeliveryLocation: () -> Unit,
    onReorderLastOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val isFreeDelivery = shopSettings.belowMinimumRule == BelowMinimumRule.FREE_ALL

    val ads = remember(
        s.language,
        maxDiscountPercent,
        isFreeDelivery,
        hasPastDeliveredOrders
    ) {
        buildList {
            // 1. Primary Hero Ad — matches reference icy-aqua "BEST OFFER / GET UP TO XX% OFF!" card
            add(
                PromoAdBannerData(
                    id = "best_offer",
                    style = PromoAdStyle.BEST_OFFER,
                    badgeText = s.adBestOfferBadge,
                    kickerText = s.adBestOfferKicker,
                    headlineText = if (maxDiscountPercent > 0) {
                        String.format(s.adBestOfferHeadlineFormat, maxDiscountPercent)
                    } else {
                        s.adBestOfferFallbackHeadline
                    },
                    subtitleText = s.adBestOfferSub,
                    ctaText = s.adShopNowCta,
                    bgStart = Color(0xFFE0F7FA),
                    bgMid = Color(0xFFECFEFF),
                    bgEnd = Color(0xFFDBEAFE),
                    borderColor = Color(0xFF7DD3FC),
                    badgeBg = Color(0xFF0F172A),
                    badgeTextColor = Color(0xFFFBBF24),
                    headlineColor = Color(0xFF0F172A),
                    accentColor = Color(0xFF0369A1),
                    sparkleColor = Color(0xFF38BDF8),
                    onClick = onShopDeals
                )
            )
            // 2. Fresh Loose Staples Ad (Warm Peach/Amber)
            add(
                PromoAdBannerData(
                    id = "loose_staples",
                    style = PromoAdStyle.LOOSE_STAPLES,
                    badgeText = s.adLooseBadge,
                    kickerText = s.adLooseKicker,
                    headlineText = s.adLooseHeadline,
                    subtitleText = s.adLooseSub,
                    ctaText = s.adShopNowCta,
                    bgStart = Color(0xFFFFF7ED),
                    bgMid = Color(0xFFFFEDD5),
                    bgEnd = Color(0xFFFEF3C7),
                    borderColor = Color(0xFFFDBA74),
                    badgeBg = Color(0xFF9A3412),
                    badgeTextColor = Color(0xFFFEF3C7),
                    headlineColor = Color(0xFF431407),
                    accentColor = Color(0xFFEA580C),
                    sparkleColor = Color(0xFFF59E0B),
                    onClick = onOpenLooseStaples
                )
            )
            // 3. Free / Fast Delivery & UPI QR Ad (Fresh Mint/Emerald)
            add(
                PromoAdBannerData(
                    id = "delivery_promise",
                    style = PromoAdStyle.DELIVERY_PROMISE,
                    badgeText = s.adDeliveryBadge,
                    kickerText = s.adDeliveryKicker,
                    headlineText = if (isFreeDelivery) s.adDeliveryHeadlineFree else s.adDeliveryHeadlinePaid,
                    subtitleText = s.adDeliverySub,
                    ctaText = s.changeAction,
                    bgStart = Color(0xFFECFDF5),
                    bgMid = Color(0xFFDCFCE7),
                    bgEnd = Color(0xFFD1FAE5),
                    borderColor = Color(0xFF6EE7B7),
                    badgeBg = Color(0xFF14532D),
                    badgeTextColor = Color(0xFF86EFAC),
                    headlineColor = Color(0xFF052E16),
                    accentColor = Color(0xFF15803D),
                    sparkleColor = Color(0xFF22C55E),
                    onClick = onOpenDeliveryLocation
                )
            )
            // 4. Quick Repeat Order Ad (shown when returning shopper has past delivered orders)
            if (hasPastDeliveredOrders) {
                add(
                    PromoAdBannerData(
                        id = "reorder_again",
                        style = PromoAdStyle.REORDER_AGAIN,
                        badgeText = s.adReorderBadge,
                        kickerText = s.adReorderKicker,
                        headlineText = s.adReorderHeadline,
                        subtitleText = s.adReorderSub,
                        ctaText = s.reorderOneTap,
                        bgStart = Color(0xFFEFF6FF),
                        bgMid = Color(0xFFDBEAFE),
                        bgEnd = Color(0xFFE0E7FF),
                        borderColor = Color(0xFF93C5FD),
                        badgeBg = Color(0xFF1E3A8A),
                        badgeTextColor = Color(0xFFFDE68A),
                        headlineColor = Color(0xFF0F172A),
                        accentColor = Color(0xFF1D4ED8),
                        sparkleColor = Color(0xFF60A5FA),
                        onClick = onReorderLastOrder
                    )
                )
            }
        }
    }

    val pagerState = rememberPagerState(pageCount = { ads.size })
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    // Gentle auto-scroll every 4.5 seconds unless the shopper is actively swiping
    LaunchedEffect(pagerState.pageCount, isDragged) {
        if (pagerState.pageCount <= 1 || isDragged) return@LaunchedEffect
        while (true) {
            delay(4_500L)
            val nextPage = (pagerState.currentPage + 1) % pagerState.pageCount
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_promo_banner_carousel"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val ad = ads[page]
            PromoAdBannerCard(
                ad = ad,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_ad_card_${ad.id}")
            )
        }

        // Animated Pill Pagination Dots
        if (ads.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(ads.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (isSelected) 20.dp else 6.dp,
                        animationSpec = spring(dampingRatio = 0.72f),
                        label = "ad_dot_width"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        label = "ad_dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoAdBannerCard(
    ad: PromoAdBannerData,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ad.bgMid,
        border = BorderStroke(1.2.dp, ad.borderColor),
        shadowElevation = 2.dp,
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = ad.onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(ad.bgStart, ad.bgMid, ad.bgEnd)
                    )
                )
        ) {
            // Subtle celebratory sparkle & ring confetti backdrop (like the reference banner)
            AdSparkleBackdrop(
                sparkleColor = ad.sparkleColor,
                accentColor = ad.accentColor,
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Offer Copy Column
                Column(
                    modifier = Modifier
                        .weight(1.18f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    // Tilted High-Contrast "BEST OFFER" Sticker Badge
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = ad.badgeBg,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier.graphicsLayer { rotationZ = -4.5f }
                    ) {
                        Text(
                            text = ad.badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.6.sp
                            ),
                            fontWeight = FontWeight.Black,
                            color = ad.badgeTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = ad.kickerText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.7.sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = ad.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = ad.headlineText,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 23.sp,
                            lineHeight = 25.sp
                        ),
                        fontWeight = FontWeight.Black,
                        color = ad.headlineColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = ad.subtitleText,
                            style = MaterialTheme.typography.labelSmall,
                            color = ad.headlineColor.copy(alpha = 0.76f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = ad.ctaText,
                            tint = ad.accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right Angled Product-Pack Cluster Collage
                AdProductCollage(
                    style = ad.style,
                    accentColor = ad.accentColor,
                    modifier = Modifier
                        .width(126.dp)
                        .fillMaxHeight()
                )
            }
        }
    }
}

/**
 * Compact mid-feed promotional ad strip placed between category sections inside the Home grid.
 */
@Composable
fun MidFeedPromoAdBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(98.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_mid_feed_ad_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFEF3C7),
                            Color(0xFFFFFBEB),
                            Color(0xFFFFEDD5)
                        )
                    )
                )
        ) {
            AdSparkleBackdrop(
                sparkleColor = Color(0xFFF59E0B),
                accentColor = Color(0xFFEA580C),
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF9A3412),
                        modifier = Modifier.graphicsLayer { rotationZ = -3f }
                    ) {
                        Text(
                            text = s.adMidComboBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.5.sp),
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFEF3C7),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = s.adMidComboTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF431407),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = s.adMidComboSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF7C2D12),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Compact 3-pack spice & oil cluster
                Box(modifier = Modifier.size(width = 92.dp, height = 74.dp)) {
                    MiniProductPackCard(
                        icon = Icons.Rounded.WaterDrop,
                        stripColor = Color(0xFFD97706),
                        bgColor = Color(0xFFFFFFFF),
                        width = 40.dp,
                        height = 54.dp,
                        rotation = -12f,
                        modifier = Modifier.align(Alignment.BottomStart).offset(x = 0.dp, y = (-4).dp)
                    )
                    MiniProductPackCard(
                        icon = Icons.Rounded.Spa,
                        stripColor = Color(0xFFDC2626),
                        bgColor = Color(0xFFFFFFFF),
                        width = 42.dp,
                        height = 58.dp,
                        rotation = 3f,
                        modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-6).dp)
                    )
                    MiniProductPackCard(
                        icon = Icons.Rounded.LocalCafe,
                        stripColor = Color(0xFF15803D),
                        bgColor = Color(0xFFFFFFFF),
                        width = 38.dp,
                        height = 50.dp,
                        rotation = 13f,
                        modifier = Modifier.align(Alignment.BottomEnd).offset(y = (-2).dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdProductCollage(
    style: PromoAdStyle,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Soft radial glow halo behind the pack cluster
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.62f))
        )

        when (style) {
            PromoAdStyle.BEST_OFFER -> {
                MiniProductPackCard(
                    icon = Icons.Rounded.Grain,
                    stripColor = Color(0xFF0284C7),
                    bgColor = Color.White,
                    width = 44.dp,
                    height = 58.dp,
                    rotation = -14f,
                    modifier = Modifier.align(Alignment.BottomStart).offset(x = 2.dp, y = (-10).dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.WaterDrop,
                    stripColor = Color(0xFFEA580C),
                    bgColor = Color.White,
                    width = 44.dp,
                    height = 60.dp,
                    rotation = 9f,
                    modifier = Modifier.align(Alignment.TopCenter).offset(x = 6.dp, y = 4.dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.Spa,
                    stripColor = Color(0xFF16A34A),
                    bgColor = Color.White,
                    width = 42.dp,
                    height = 54.dp,
                    rotation = 16f,
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-2).dp, y = (-8).dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.ShoppingBag,
                    stripColor = Color(0xFF1D4ED8),
                    bgColor = Color.White,
                    width = 48.dp,
                    height = 62.dp,
                    rotation = -3f,
                    badgeLabel = "%",
                    badgeColor = Color(0xFFF59E0B),
                    modifier = Modifier.align(Alignment.BottomCenter).offset(x = (-4).dp, y = (-4).dp)
                )
            }
            PromoAdStyle.LOOSE_STAPLES -> {
                MiniProductPackCard(
                    icon = Icons.Rounded.Eco,
                    stripColor = Color(0xFF65A30D),
                    bgColor = Color.White,
                    width = 44.dp,
                    height = 58.dp,
                    rotation = -13f,
                    modifier = Modifier.align(Alignment.BottomStart).offset(x = 4.dp, y = (-8).dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.Grain,
                    stripColor = Color(0xFFD97706),
                    bgColor = Color.White,
                    width = 48.dp,
                    height = 64.dp,
                    rotation = 4f,
                    badgeLabel = "kg",
                    badgeColor = Color(0xFFEA580C),
                    modifier = Modifier.align(Alignment.TopCenter).offset(x = 2.dp, y = 6.dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.Scale,
                    stripColor = Color(0xFF9A3412),
                    bgColor = Color.White,
                    width = 44.dp,
                    height = 54.dp,
                    rotation = 12f,
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-2).dp, y = (-6).dp)
                )
            }
            PromoAdStyle.DELIVERY_PROMISE -> {
                MiniProductPackCard(
                    icon = Icons.Rounded.QrCode2,
                    stripColor = Color(0xFF0F766E),
                    bgColor = Color.White,
                    width = 44.dp,
                    height = 58.dp,
                    rotation = -11f,
                    modifier = Modifier.align(Alignment.BottomStart).offset(x = 4.dp, y = (-8).dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.TwoWheeler,
                    stripColor = Color(0xFF15803D),
                    bgColor = Color.White,
                    width = 50.dp,
                    height = 64.dp,
                    rotation = 5f,
                    badgeLabel = "₹0",
                    badgeColor = Color(0xFF16A34A),
                    modifier = Modifier.align(Alignment.Center).offset(x = 4.dp, y = (-2).dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.Payments,
                    stripColor = Color(0xFF047857),
                    bgColor = Color.White,
                    width = 40.dp,
                    height = 52.dp,
                    rotation = 15f,
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-2).dp, y = (-6).dp)
                )
            }
            PromoAdStyle.REORDER_AGAIN -> {
                MiniProductPackCard(
                    icon = Icons.Rounded.ReceiptLong,
                    stripColor = Color(0xFF1E3A8A),
                    bgColor = Color.White,
                    width = 44.dp,
                    height = 58.dp,
                    rotation = -12f,
                    modifier = Modifier.align(Alignment.BottomStart).offset(x = 4.dp, y = (-8).dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.Replay,
                    stripColor = accentColor,
                    bgColor = Color.White,
                    width = 50.dp,
                    height = 64.dp,
                    rotation = 3f,
                    badgeLabel = "1x",
                    badgeColor = Color(0xFF1D4ED8),
                    modifier = Modifier.align(Alignment.Center).offset(x = 2.dp, y = (-2).dp)
                )
                MiniProductPackCard(
                    icon = Icons.Rounded.CheckCircle,
                    stripColor = Color(0xFF15803D),
                    bgColor = Color.White,
                    width = 40.dp,
                    height = 50.dp,
                    rotation = 14f,
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-2).dp, y = (-8).dp)
                )
            }
        }
    }
}

@Composable
private fun MiniProductPackCard(
    icon: ImageVector,
    stripColor: Color,
    bgColor: Color,
    width: Dp,
    height: Dp,
    rotation: Float,
    modifier: Modifier = Modifier,
    badgeLabel: String? = null,
    badgeColor: Color = stripColor
) {
    Box(modifier = modifier.graphicsLayer { rotationZ = rotation }) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = bgColor,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.size(width = width, height = height)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(stripColor)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(stripColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = stripColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                // Mini label bars simulating printed grocery packaging
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(stripColor.copy(alpha = 0.3f))
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        if (badgeLabel != null) {
            Surface(
                shape = CircleShape,
                color = badgeColor,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-5).dp)
                    .size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Draws delicate decorative 4-point sparkles, tiny dots, and hollow circles matching the
 * festive promotional aesthetic in the reference banner.
 */
@Composable
private fun AdSparkleBackdrop(
    sparkleColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun drawFourPointStar(cx: Float, cy: Float, r: Float, color: Color) {
            val inner = r * 0.28f
            val path = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + inner, cy - inner)
                lineTo(cx + r, cy)
                lineTo(cx + inner, cy + inner)
                lineTo(cx, cy + r)
                lineTo(cx - inner, cy + inner)
                lineTo(cx - r, cy)
                lineTo(cx - inner, cy - inner)
                close()
            }
            drawPath(path = path, color = color)
        }

        // Right-side sparkle cluster behind product packs
        drawFourPointStar(w * 0.61f, h * 0.24f, 6.dp.toPx(), sparkleColor.copy(alpha = 0.72f))
        drawFourPointStar(w * 0.94f, h * 0.20f, 7.dp.toPx(), sparkleColor.copy(alpha = 0.65f))
        drawFourPointStar(w * 0.56f, h * 0.78f, 5.dp.toPx(), accentColor.copy(alpha = 0.35f))

        // Tiny hollow rings & confetti dots
        drawCircle(
            color = sparkleColor.copy(alpha = 0.55f),
            radius = 3.5.dp.toPx(),
            center = Offset(w * 0.66f, h * 0.14f),
            style = Stroke(width = 1.4.dp.toPx())
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.24f),
            radius = 2.5.dp.toPx(),
            center = Offset(w * 0.95f, h * 0.76f)
        )
        drawCircle(
            color = sparkleColor.copy(alpha = 0.45f),
            radius = 2.2.dp.toPx(),
            center = Offset(w * 0.50f, h * 0.22f)
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.14f),
            radius = 34.dp.toPx(),
            center = Offset(w * 0.04f, h * 0.96f)
        )
    }
}
