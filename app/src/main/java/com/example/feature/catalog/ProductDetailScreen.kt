package com.example.feature.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.Money
import com.example.core.model.Product
import com.example.core.model.ResolvedBasketLine
import com.example.data.mock.formatWeightGrams
import com.example.ui.components.ProductThumbnail
import com.example.ui.theme.LocalAmmanColors

/**
 * ModalBottomSheet opened when any product card is tapped across Home, Category PLP, or Search.
 * Displays full bilingual product details, pricing breakdown (selling price, crossed-out MRP, savings),
 * weighed-item step selector, related variants, optional shopkeeper note, and Add to Cart / Stepper CTA.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailBottomSheet(
    product: Product,
    relatedVariants: List<Product>,
    basketLine: ResolvedBasketLine?,
    onSelectVariant: (String) -> Unit,
    onSetQuantity: (String, Int) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onOpenBasket: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currentQty = basketLine?.item?.qty ?: 0
    var selectedWeightSteps by remember(product.id, currentQty) {
        mutableStateOf(if (currentQty > 0) currentQty else 2)
    }
    var noteDraft by remember(product.id, basketLine?.item?.note) {
        mutableStateOf(basketLine?.item?.note ?: "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("product_detail_modal_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header: Thumbnail + Brand/Discount + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ProductThumbnail(product = product, sizeDp = 88)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = ext.brandSoft) {
                                Text(
                                    text = product.brandEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            product.discountPercent?.takeIf { it > 0 && product.availableToday }?.let { pct ->
                                Surface(shape = RoundedCornerShape(6.dp), color = ext.savingsBg) {
                                    Text(
                                        text = String.format(s.offBadgeFormat, pct),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.savingsText,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = product.displayName(s.language),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        product.secondaryName(s.language)?.let { alt ->
                            Text(
                                text = alt,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = product.packSize,
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.mutedText
                            )
                            Text(
                                text = "• ${s.homeDeliveryOnly}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.subtleText
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("pdp_sheet_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = s.dismissAction,
                            tint = ext.mutedText
                        )
                    }
                }

                // Pricing Breakdown Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.brandSoft.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, ext.brandStroke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (product.isWeighed) {
                                Text(
                                    text = s.estimatedPriceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.warningText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val displayPrice = if (product.isWeighed) {
                                    product.estimatedPriceForSteps(selectedWeightSteps).formatRupees()
                                } else {
                                    product.price.formatRupees()
                                }
                                Text(
                                    text = if (product.isWeighed) "~$displayPrice" else displayPrice,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!product.isWeighed && product.hasSavings && product.mrp != null) {
                                    Text(
                                        text = "${s.mrpPrefix}${product.mrp!!.formatRupees()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.subtleText,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }
                            }
                        }
                        val saved = product.unitSavings
                        if (!product.isWeighed && saved != null && product.availableToday) {
                            Surface(shape = RoundedCornerShape(8.dp), color = ext.savingsBg) {
                                Text(
                                    text = "${s.savePrefix}${saved.formatRupees()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.savingsText,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Weighed (Loose) Item Step Selector & Notice
                if (product.isWeighed) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.warningBg,
                        border = BorderStroke(1.dp, ext.warningStroke.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.Scale, contentDescription = null, tint = ext.warningText)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = s.weighedItemNoteTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.warningText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.weighedItemNoteBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.warningText
                                )
                            }
                        }
                    }

                    Text(text = s.chooseWeightLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3, 4, 6, 8).forEach { steps ->
                            val grams = steps * product.weighedStepGrams
                            val label = formatWeightGrams(grams)
                            val estPrice = product.estimatedPriceForSteps(steps).formatRupees()
                            FilterChip(
                                selected = selectedWeightSteps == steps,
                                onClick = { selectedWeightSteps = steps },
                                label = { Text("$label (~$estPrice)") },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sheet_weight_step_$grams")
                            )
                        }
                    }
                }

                // Related Packs & Brands
                if (relatedVariants.isNotEmpty()) {
                    Text(text = s.otherSizesBrandsTitle, style = MaterialTheme.typography.titleSmall)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        relatedVariants.forEach { variant ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectVariant(variant.id) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = variant.displayName(s.language), style = MaterialTheme.typography.titleSmall)
                                        Text(text = variant.packSize, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                    }
                                    Text(
                                        text = variant.price.formatRupees(),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Optional Shopkeeper Item Note
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text(s.itemNoteLabel) },
                    placeholder = { Text(s.itemNoteHint) },
                    minLines = 1,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pdp_sheet_note_input")
                )
            }

            HorizontalDivider(color = ext.border)

            // Sticky Bottom Add-to-Cart Action Bar inside Sheet
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!product.availableToday) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.errorPanelBg,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = s.notAvailableToday,
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.errorPanelText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (product.isWeighed) {
                    Button(
                        onClick = {
                            onSetQuantity(product.id, selectedWeightSteps)
                            if (noteDraft.isNotBlank()) onUpdateNote(product.id, noteDraft)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("pdp_sheet_add_weighed_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        val weightLabel = formatWeightGrams(selectedWeightSteps * product.weighedStepGrams)
                        val estTotal = product.estimatedPriceForSteps(selectedWeightSteps).formatRupees()
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${s.addToCartBtn} • $weightLabel (~$estTotal)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (currentQty == 0) {
                    Button(
                        onClick = {
                            onSetQuantity(product.id, 1)
                            if (noteDraft.isNotBlank()) onUpdateNote(product.id, noteDraft)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("pdp_sheet_add_to_cart_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${s.addToCartBtn} • ${product.price.formatRupees()}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onSetQuantity(product.id, currentQty - 1) },
                                modifier = Modifier.size(48.dp).testTag("pdp_sheet_dec_btn")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = s.removeAction, tint = Color.White)
                            }
                            Text(
                                text = "${s.qtyPrefix}$currentQty",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = {
                                    onSetQuantity(product.id, currentQty + 1)
                                    if (noteDraft.isNotBlank()) onUpdateNote(product.id, noteDraft)
                                },
                                enabled = currentQty < product.maxQtyPerOrder,
                                modifier = Modifier.size(48.dp).testTag("pdp_sheet_inc_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = s.addBtn, tint = Color.White)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (noteDraft != (basketLine?.item?.note ?: "")) {
                                onUpdateNote(product.id, noteDraft)
                            }
                            onDismiss()
                            onOpenBasket()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("pdp_sheet_view_basket_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = s.basketTitle, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Screens 7 & 8: Product Detail + Weighed (Loose) Item Step Selector (e.g., 250 g steps)
 * with estimated price, "Final price after weighing" banner, related sizes/brands, and shopkeeper note.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    relatedVariants: List<Product>,
    basketLine: ResolvedBasketLine?,
    onSelectVariant: (String) -> Unit,
    onSetQuantity: (String, Int) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onOpenBasket: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    val currentQty = basketLine?.item?.qty ?: 0
    var selectedWeightSteps by remember(product.id, currentQty) {
        mutableStateOf(if (currentQty > 0) currentQty else 2) // Default 500 g (2 x 250g) for loose preview
    }
    var noteDraft by remember(product.id, basketLine?.item?.note) {
        mutableStateOf(basketLine?.item?.note ?: "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = product.brandEn, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenBasket, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.ShoppingBasket, contentDescription = s.basketTitle)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!product.availableToday) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.errorPanelBg,
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = s.notAvailableToday,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.errorPanelText
                                )
                            }
                        }
                    } else if (product.isWeighed) {
                        Button(
                            onClick = {
                                onSetQuantity(product.id, selectedWeightSteps)
                                if (noteDraft.isNotBlank()) onUpdateNote(product.id, noteDraft)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("pdp_add_weighed_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            val weightLabel = formatWeightGrams(selectedWeightSteps * product.weighedStepGrams)
                            Text(
                                text = "${s.addToCartBtn} ($weightLabel)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (currentQty == 0) {
                        Button(
                            onClick = {
                                onSetQuantity(product.id, 1)
                                if (noteDraft.isNotBlank()) onUpdateNote(product.id, noteDraft)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("pdp_add_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = s.addToCartBtn, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onSetQuantity(product.id, currentQty - 1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = s.removeAction, tint = Color.White)
                                    }
                                    Text(
                                        text = "${s.qtyPrefix}$currentQty",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { onSetQuantity(product.id, currentQty + 1) },
                                        enabled = currentQty < product.maxQtyPerOrder,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = s.addBtn, tint = Color.White)
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenBasket,
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 52.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = s.basketTitle, fontWeight = FontWeight.Bold)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("product_detail_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Large Visual Header (handles null image cleanly)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProductThumbnail(product = product, sizeDp = 132)
                }
            }

            // Title, Bilingual Subtitle, Pack Size, Home Delivery tag
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = product.displayName(s.language),
                    style = MaterialTheme.typography.headlineSmall
                )
                product.secondaryName(s.language)?.let { alt ->
                    Text(text = alt, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(shape = RoundedCornerShape(6.dp), color = ext.brandSoft) {
                        Text(
                            text = product.packSize,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = ext.disabledBg) {
                        Text(
                            text = s.homeDeliveryOnly,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Price Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        if (product.isWeighed) {
                            Text(
                                text = s.estimatedPriceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.warningText
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val displayPrice = if (product.isWeighed) {
                                product.estimatedPriceForSteps(selectedWeightSteps).formatRupees()
                            } else {
                                product.price.formatRupees()
                            }
                            Text(
                                text = if (product.isWeighed) "~$displayPrice" else displayPrice,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (!product.isWeighed && product.hasSavings && product.mrp != null) {
                                Text(
                                    text = "${s.mrpPrefix}${product.mrp!!.formatRupees()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.subtleText,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                    }
                    product.discountPercent?.takeIf { it > 0 }?.let { pct ->
                        Surface(shape = RoundedCornerShape(8.dp), color = ext.savingsBg) {
                            Text(
                                text = String.format(s.offBadgeFormat, pct),
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.savingsText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Screen 8: Weighed (Loose) Item Fixed Step Picker + Final Price After Weighing Banner
            if (product.isWeighed) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.warningBg,
                    border = BorderStroke(1.dp, ext.warningStroke.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("weighed_item_notice")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.Scale, contentDescription = null, tint = ext.warningText)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.weighedItemNoteTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.warningText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.weighedItemNoteBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.warningText
                            )
                        }
                    }
                }

                Text(text = s.chooseWeightLabel, style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Fixed steps: 1..8 (250g, 500g, 750g, 1kg, 1.5kg, 2kg)
                    listOf(1, 2, 3, 4, 6, 8).forEach { steps ->
                        val grams = steps * product.weighedStepGrams
                        val label = formatWeightGrams(grams)
                        val estPrice = product.estimatedPriceForSteps(steps).formatRupees()
                        val selected = selectedWeightSteps == steps
                        FilterChip(
                            selected = selected,
                            onClick = { selectedWeightSteps = steps },
                            label = { Text("$label (~$estPrice)") },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("weight_step_$grams")
                        )
                    }
                }
            }

            // Related Sizes / Brands
            if (relatedVariants.isNotEmpty()) {
                Text(text = s.otherSizesBrandsTitle, style = MaterialTheme.typography.titleSmall)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    relatedVariants.forEach { variant ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectVariant(variant.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = variant.displayName(s.language), style = MaterialTheme.typography.titleSmall)
                                    Text(text = variant.packSize, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                }
                                Text(
                                    text = variant.price.formatRupees(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Shopkeeper Item Note Field (Optional per Section 5 & Section 9)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = s.itemNoteLabel, style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = { Text(s.itemNoteHint) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("pdp_item_note_input")
                    )
                    if (currentQty > 0 && noteDraft != (basketLine?.item?.note ?: "")) {
                        TextButton(
                            onClick = { onUpdateNote(product.id, noteDraft) },
                            modifier = Modifier.align(Alignment.End).defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(text = s.saveNoteAction)
                        }
                    }
                }
            }
        }
    }
}
