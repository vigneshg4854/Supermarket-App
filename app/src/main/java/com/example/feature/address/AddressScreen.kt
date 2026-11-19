package com.example.feature.address

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.domain.repository.MapPicker
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.ErrorRedAccent
import com.example.ui.theme.LocalAmmanColors
import com.example.ui.theme.SavingsGreen
import java.util.UUID

/**
 * Screen 3: Delivery Location & Saved Addresses (up to 5).
 * Pin + typed address ONLY (strictly NO address-search per FR-4).
 * Immediate outside-radius message shown BEFORE browsing (FR-11, UJ-2).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddressScreen(
    isOnboardingGate: Boolean,
    addresses: List<Address>,
    selectedAddress: Address?,
    defaultPhone: String,
    settings: ShopSettings,
    mapPicker: MapPicker,
    checkRadius: (Double, Double) -> RadiusCheckResult,
    onSelectAddress: (String) -> Unit,
    onSaveAddress: (Address, Boolean) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    if (!isOnboardingGate) {
        BackHandler { onBack() }
    }

    var isEditingForm by remember(isOnboardingGate, addresses.isEmpty()) {
        mutableStateOf(isOnboardingGate || addresses.isEmpty())
    }
    var editingAddressId by remember { mutableStateOf<String?>(null) }

    var activePin by remember { mutableStateOf(mapPicker.presetLocations.first()) }
    var addressLine by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var contactPhone by remember(defaultPhone) { mutableStateOf(defaultPhone) }
    var selectedTag by remember { mutableStateOf("Home") }

    val radiusResult = remember(activePin, settings.deliveryRadiusKm) {
        checkRadius(activePin.lat, activePin.lng)
    }

    fun startAddNew() {
        editingAddressId = null
        activePin = mapPicker.presetLocations.first()
        addressLine = ""
        landmark = ""
        contactPhone = defaultPhone
        selectedTag = "Home"
        isEditingForm = true
    }

    fun startEdit(addr: Address) {
        editingAddressId = addr.id
        val matchingPreset = mapPicker.presetLocations.minByOrNull {
            kotlin.math.abs(it.lat - addr.lat) + kotlin.math.abs(it.lng - addr.lng)
        } ?: mapPicker.presetLocations.first()
        activePin = matchingPreset.copy(lat = addr.lat, lng = addr.lng)
        addressLine = addr.addressLine
        landmark = addr.landmark
        contactPhone = addr.contactPhone
        selectedTag = addr.label
        isEditingForm = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditingForm) {
                            if (editingAddressId != null) s.editAddress else s.deliveryLocationTitle
                        } else {
                            s.savedAddressesTitle
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    if (!isOnboardingGate || (isEditingForm && addresses.isNotEmpty())) {
                        IconButton(
                            onClick = {
                                if (isEditingForm && addresses.isNotEmpty() && !isOnboardingGate) {
                                    isEditingForm = false
                                } else {
                                    onBack()
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                        }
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
                .testTag("address_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isEditingForm) {
                // Saved Addresses List (max 5)
                Text(
                    text = s.maxAddressesHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )

                addresses.forEach { addr ->
                    val isSelected = selectedAddress?.id == addr.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) ext.brandSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else ext.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectAddress(addr.id)
                                if (!isOnboardingGate) onBack()
                            }
                            .testTag("saved_address_${addr.id}")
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
                                        imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(text = addr.label, style = MaterialTheme.typography.titleMedium)
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (addr.isWithinRadius) ext.savingsBg else ext.errorPanelBg
                                    ) {
                                        Text(
                                            text = if (addr.isWithinRadius) {
                                                String.format(s.distanceAwayFormat, addr.distanceKm)
                                            } else {
                                                "${s.outOfAreaBadge} (${String.format(s.distanceAwayFormat, addr.distanceKm)})"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (addr.isWithinRadius) ext.savingsText else ext.errorPanelText,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = { startEdit(addr) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = s.editAddress, tint = ext.mutedText)
                                    }
                                    IconButton(
                                        onClick = { onDeleteAddress(addr.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = s.deleteAddress, tint = ext.errorPanelText)
                                    }
                                }
                            }
                            Text(text = addr.addressLine, style = MaterialTheme.typography.bodyMedium)
                            if (addr.landmark.isNotBlank()) {
                                Text(text = addr.landmark, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            }
                            Text(text = "+91 ${addr.contactPhone}", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                        }
                    }
                }

                if (addresses.size < 5) {
                    Button(
                        onClick = { startAddNew() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("add_new_address_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AddLocationAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(text = s.addNewAddress)
                    }
                }
            } else {
                // Pin Drop Map + Typed Address Form (NO address-search bar per FR-4!)
                Text(
                    text = s.dropPinPrompt,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = s.pinOnlyNoSearchNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )

                // Interactive Besant Nagar Map Canvas
                BesantNagarPinMap(
                    shopPin = mapPicker.shopLocation,
                    selectedPin = activePin,
                    isWithinRadius = radiusResult.isWithinRadius,
                    deliveryRadiusKm = settings.deliveryRadiusKm,
                    onTapMap = { xFrac, yFrac ->
                        activePin = mapPicker.pinFromMapTap(xFrac, yFrac)
                    }
                )

                // Quick Landmark Pin Chips (makes testing inside 3 km vs 3.4 km outside super easy!)
                Text(
                    text = s.quickLocationPins,
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.mutedText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mapPicker.presetLocations.forEach { preset ->
                        val selected = activePin.id == preset.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                activePin = preset
                                if (addressLine.isBlank()) {
                                    addressLine = if (s.language == AppLanguage.TA) preset.areaTa else preset.areaEn
                                }
                            },
                            label = {
                                Text(
                                    text = if (s.language == AppLanguage.TA) preset.labelTa else preset.labelEn,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("pin_preset_${preset.id}")
                        )
                    }
                }

                // Immediate Radius Feedback Card (FR-11: shown BEFORE browsing!)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (radiusResult.isWithinRadius) ext.savingsBg else ext.errorPanelBg,
                    border = BorderStroke(
                        1.dp,
                        if (radiusResult.isWithinRadius) SavingsGreen.copy(alpha = 0.4f) else ErrorRedAccent.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(if (radiusResult.isWithinRadius) "inside_radius_card" else "outside_radius_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (radiusResult.isWithinRadius) Icons.Rounded.CheckCircle else Icons.Rounded.LocationOff,
                            contentDescription = null,
                            tint = if (radiusResult.isWithinRadius) ext.savingsText else ext.errorPanelText
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (radiusResult.isWithinRadius) {
                                    String.format(s.insideRadiusTitle, radiusResult.distanceKm)
                                } else {
                                    String.format(s.outsideRadiusTitle, radiusResult.distanceKm, radiusResult.maxRadiusKm)
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (radiusResult.isWithinRadius) ext.savingsText else ext.errorPanelText
                            )
                            if (!radiusResult.isWithinRadius) {
                                Text(
                                    text = s.outsideRadiusBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.errorPanelText
                                )
                            }
                        }
                    }
                }

                // Typed Address Inputs
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = addressLine,
                            onValueChange = { addressLine = it },
                            label = { Text(s.addressLineLabel) },
                            placeholder = { Text(s.addressLineHint) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("address_line_input")
                        )
                        OutlinedTextField(
                            value = landmark,
                            onValueChange = { landmark = it },
                            label = { Text(s.landmarkLabel) },
                            placeholder = { Text(s.landmarkHint) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("landmark_input")
                        )
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it.filter { c -> c.isDigit() }.take(10) },
                            label = { Text(s.contactPhoneLabel) },
                            prefix = { Text("+91 ") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("address_phone_input")
                        )

                        Text(text = s.addressTagLabel, style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Home" to s.tagHome, "Work" to s.tagWork, "Other" to s.tagOther).forEach { (key, label) ->
                                FilterChip(
                                    selected = selectedTag == key,
                                    onClick = { selectedTag = key },
                                    label = { Text(label) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val finalLine = addressLine.trim().ifBlank {
                            if (s.language == AppLanguage.TA) activePin.areaTa else activePin.areaEn
                        }
                        val addr = Address(
                            id = editingAddressId ?: "addr_${UUID.randomUUID().toString().take(6)}",
                            label = selectedTag,
                            addressLine = finalLine,
                            landmark = landmark.trim(),
                            contactPhone = contactPhone.ifBlank { "9840123456" },
                            lat = activePin.lat,
                            lng = activePin.lng,
                            distanceKm = radiusResult.distanceKm,
                            isWithinRadius = radiusResult.isWithinRadius,
                            isDefault = true
                        )
                        onSaveAddress(addr, isOnboardingGate)
                        if (!isOnboardingGate) {
                            isEditingForm = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (radiusResult.isWithinRadius) MaterialTheme.colorScheme.primary else ext.mutedText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 54.dp)
                        .testTag("save_address_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = when {
                            !radiusResult.isWithinRadius -> s.saveEvenIfOutside
                            isOnboardingGate -> s.saveAndStartShopping
                            else -> s.saveAddress
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BesantNagarPinMap(
    shopPin: MapPinLocation,
    selectedPin: MapPinLocation,
    isWithinRadius: Boolean,
    deliveryRadiusKm: Double,
    onTapMap: (Float, Float) -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ext.brandStroke),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .testTag("map_pin_canvas")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEAF2FA))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val xFrac = (offset.x / size.width).coerceIn(0.05f, 0.95f)
                        val yFrac = (offset.y / size.height).coerceIn(0.05f, 0.95f)
                        onTapMap(xFrac, yFrac)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Bay of Bengal coastline on the east (right side of Besant Nagar)
                drawRect(
                    color = Color(0xFFBFDBFE),
                    topLeft = Offset(w * 0.82f, 0f),
                    size = androidx.compose.ui.geometry.Size(w * 0.18f, h)
                )

                // Stylized neighborhood roads (2nd Ave, 4th Main, Kalakshetra Rd)
                val roadColor = Color.White
                drawLine(roadColor, Offset(0f, h * 0.45f), Offset(w * 0.82f, h * 0.45f), strokeWidth = 10f)
                drawLine(roadColor, Offset(w * 0.50f, 0f), Offset(w * 0.50f, h), strokeWidth = 10f)
                drawLine(roadColor, Offset(w * 0.25f, 0f), Offset(w * 0.25f, h), strokeWidth = 6f)
                drawLine(roadColor, Offset(0f, h * 0.72f), Offset(w * 0.82f, h * 0.72f), strokeWidth = 6f)

                // Delivery Radius Circle centered on Sri Amman Stores
                val shopCenter = Offset(w * shopPin.mapXFraction, h * shopPin.mapYFraction)
                val radiusPx = (minOf(w, h) * 0.38f) * (deliveryRadiusKm / 3.0).toFloat().coerceIn(0.4f, 1.3f)
                drawCircle(
                    color = BrandBlue.copy(alpha = 0.10f),
                    radius = radiusPx,
                    center = shopCenter
                )
                drawCircle(
                    color = BrandBlue.copy(alpha = 0.65f),
                    radius = radiusPx,
                    center = shopCenter,
                    style = Stroke(
                        width = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )

                // Shop marker dot
                drawCircle(color = BrandBlue, radius = 14f, center = shopCenter)
                drawCircle(color = Color.White, radius = 6f, center = shopCenter)

                // Customer dropped pin
                val pinCenter = Offset(w * selectedPin.mapXFraction, h * selectedPin.mapYFraction)
                val pinColor = if (isWithinRadius) SavingsGreen else ErrorRedAccent
                drawCircle(color = pinColor.copy(alpha = 0.22f), radius = 26f, center = pinCenter)
                drawCircle(color = pinColor, radius = 13f, center = pinCenter)
                drawCircle(color = Color.White, radius = 5f, center = pinCenter)
            }

            // Legend Pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(BrandBlue))
                    Text(
                        text = "${s.shopName} (${String.format("%.1f km", deliveryRadiusKm)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(10.dp)
            ) {
                Text(
                    text = s.tapMapToMovePin,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
