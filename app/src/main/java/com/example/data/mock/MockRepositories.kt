package com.example.data.mock

import com.example.core.domain.repository.*
import com.example.core.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.*

// ---------------------------------------------------------------------------
// 1. MockShopSettingsRepository
// ---------------------------------------------------------------------------
class MockShopSettingsRepository : ShopSettingsRepository {
    private val _settings = MutableStateFlow(MockCatalogData.defaultShopSettings)
    override val settings: StateFlow<ShopSettings> = _settings.asStateFlow()

    private val _simulationMode = MutableStateFlow(ScreenSimulationMode.NORMAL)
    override val simulationMode: StateFlow<ScreenSimulationMode> = _simulationMode.asStateFlow()

    override suspend fun updateSettings(transform: (ShopSettings) -> ShopSettings) {
        _settings.update(transform)
    }

    override suspend fun setSimulationMode(mode: ScreenSimulationMode) {
        _simulationMode.value = mode
    }

    override suspend fun resetDefaults() {
        _settings.value = MockCatalogData.defaultShopSettings
        _simulationMode.value = ScreenSimulationMode.NORMAL
    }
}

// ---------------------------------------------------------------------------
// 2. MockPushService
// ---------------------------------------------------------------------------
class MockPushService : PushService {
    private val _activeBanner = MutableStateFlow<PushBannerMessage?>(null)
    override val activeBanner: StateFlow<PushBannerMessage?> = _activeBanner.asStateFlow()

    override fun sendNotification(message: PushBannerMessage) {
        _activeBanner.value = message
    }

    override fun dismissBanner() {
        _activeBanner.value = null
    }
}

// ---------------------------------------------------------------------------
// 3. MockMapPicker (Besant Nagar, Chennai pin-only picker; NO address search)
// ---------------------------------------------------------------------------
class MockMapPicker : MapPicker {
    override val shopLocation = MapPinLocation(
        id = "shop_amman",
        labelEn = "Sri Amman Stores",
        labelTa = "ஸ்ரீ அம்மன் ஸ்டோர்ஸ்",
        areaEn = "2nd Avenue, Besant Nagar",
        areaTa = "2வது அவென்யூ, பெசன்ட் நகர்",
        lat = 13.0001,
        lng = 80.2668,
        mapXFraction = 0.50f,
        mapYFraction = 0.45f
    )

    override val presetLocations: List<MapPinLocation> = listOf(
        MapPinLocation(
            id = "pin_ashtalakshmi",
            labelEn = "Ashtalakshmi Kovil (0.8 km)",
            labelTa = "அஷ்டலக்ஷ்மி கோவில் (0.8 கி.மீ)",
            areaEn = "4th Main Road, Besant Nagar",
            areaTa = "4வது மெயின் ரோடு, பெசன்ட் நகர்",
            lat = 12.9992,
            lng = 80.2740,
            mapXFraction = 0.68f,
            mapYFraction = 0.48f
        ),
        MapPinLocation(
            id = "pin_kalakshetra",
            labelEn = "Kalakshetra Colony (1.4 km)",
            labelTa = "கலாக்ஷேத்ரா காலனி (1.4 கி.மீ)",
            areaEn = "Kalakshetra Road, Besant Nagar",
            areaTa = "கலாக்ஷேத்ரா ரோடு, பெசன்ட் நகர்",
            lat = 12.9895,
            lng = 80.2655,
            mapXFraction = 0.48f,
            mapYFraction = 0.65f
        ),
        MapPinLocation(
            id = "pin_adyar",
            labelEn = "Adyar Indira Nagar (2.2 km)",
            labelTa = "அடையாறு இந்திரா நகர் (2.2 கி.மீ)",
            areaEn = "Indira Nagar, Adyar",
            areaTa = "இந்திரா நகர், அடையாறு",
            lat = 12.9980,
            lng = 80.2470,
            mapXFraction = 0.25f,
            mapYFraction = 0.42f
        ),
        MapPinLocation(
            id = "pin_thiruvanmiyur_far",
            labelEn = "Taramani / OMR (3.4 km • Outside)",
            labelTa = "தரமணி / OMR (3.4 கி.மீ • வெளியே)",
            areaEn = "Taramani Link Road, Chennai",
            areaTa = "தரமணி இணைப்பு சாலை, சென்னை",
            lat = 12.9765,
            lng = 80.2465,
            mapXFraction = 0.16f,
            mapYFraction = 0.84f
        )
    )

    override fun pinFromMapTap(xFraction: Float, yFraction: Float): MapPinLocation {
        val clampedX = xFraction.coerceIn(0.05f, 0.95f)
        val clampedY = yFraction.coerceIn(0.05f, 0.95f)
        // Map canvas represents roughly 8 km x 8 km centered around Sri Amman Stores
        val dLng = (clampedX - shopLocation.mapXFraction) * 0.068
        val dLat = -(clampedY - shopLocation.mapYFraction) * 0.068
        val lat = shopLocation.lat + dLat
        val lng = shopLocation.lng + dLng
        return MapPinLocation(
            id = "pin_custom_${(clampedX * 100).toInt()}_${(clampedY * 100).toInt()}",
            labelEn = "Dropped Pin",
            labelTa = "வைத்த பின்",
            areaEn = "Besant Nagar Area",
            areaTa = "பெசன்ட் நகர் பகுதி",
            lat = lat,
            lng = lng,
            mapXFraction = clampedX,
            mapYFraction = clampedY
        )
    }

    override fun calculateDistanceKmFromShop(lat: Double, lng: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat - shopLocation.lat)
        val dLng = Math.toRadians(lng - shopLocation.lng)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(shopLocation.lat)) *
            cos(Math.toRadians(lat)) *
            sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val raw = r * c
        return (raw * 10.0).roundToInt() / 10.0
    }
}

// ---------------------------------------------------------------------------
// 4. MockAuthService
// ---------------------------------------------------------------------------
class MockAuthService(
    private val persistence: LocalPersistence,
    private val scope: CoroutineScope
) : AuthService {
    private val _session = MutableStateFlow(AuthSession())
    override val session: StateFlow<AuthSession> = _session.asStateFlow()

    private val _resendCooldownSeconds = MutableStateFlow(0)
    override val resendCooldownSeconds: StateFlow<Int> = _resendCooldownSeconds.asStateFlow()

    private val _isAuthServiceAvailable = MutableStateFlow(true)
    override val isAuthServiceAvailable: StateFlow<Boolean> = _isAuthServiceAvailable.asStateFlow()

    private var failedAttempts = 0
    private var cooldownJob: Job? = null

    init {
        scope.launch {
            _session.value = persistence.loadAuthSession()
        }
    }

    override suspend fun requestOtp(phoneTenDigits: String): Result<Unit> {
        if (!_isAuthServiceAvailable.value) {
            return Result.failure(IllegalStateException("OTP service unavailable"))
        }
        val clean = phoneTenDigits.filter { it.isDigit() }
        if (clean.length != 10) {
            return Result.failure(IllegalArgumentException("Invalid phone"))
        }
        failedAttempts = 0
        startCooldown(30)
        return Result.success(Unit)
    }

    private fun startCooldown(seconds: Int) {
        cooldownJob?.cancel()
        cooldownJob = scope.launch {
            for (s in seconds downTo 0) {
                _resendCooldownSeconds.value = s
                if (s > 0) delay(1000L)
            }
        }
    }

    override suspend fun verifyOtp(phoneTenDigits: String, otp: String): OtpVerificationResult {
        if (!_isAuthServiceAvailable.value) return OtpVerificationResult.ServiceUnavailable
        if (failedAttempts >= 3) return OtpVerificationResult.TooManyAttempts

        val cleanPhone = phoneTenDigits.filter { it.isDigit() }
        if (cleanPhone == "9999999999") {
            return OtpVerificationResult.PhoneBlocked
        }

        if (otp.trim() == "123456") {
            failedAttempts = 0
            cooldownJob?.cancel()
            _resendCooldownSeconds.value = 0
            val newSession = AuthSession(
                isSignedIn = true,
                phoneNumber = cleanPhone,
                customerName = if (cleanPhone == "9840123456") "Lakshmi" else "Karthik",
                isBlocked = false
            )
            _session.value = newSession
            persistence.saveAuthSession(newSession)
            return OtpVerificationResult.Success(newSession)
        } else {
            failedAttempts++
            val remaining = (3 - failedAttempts).coerceAtLeast(0)
            return if (remaining == 0) {
                OtpVerificationResult.TooManyAttempts
            } else {
                OtpVerificationResult.InvalidOtp(remaining)
            }
        }
    }

    override suspend fun setBlocked(blocked: Boolean) {
        _session.update { it.copy(isBlocked = blocked) }
    }

    override suspend fun setServiceUnavailable(unavailable: Boolean) {
        _isAuthServiceAvailable.value = !unavailable
    }

    override suspend fun quickSignInPreset(phoneTenDigits: String, name: String) {
        failedAttempts = 0
        val newSession = AuthSession(
            isSignedIn = true,
            phoneNumber = phoneTenDigits,
            customerName = name,
            isBlocked = false
        )
        _session.value = newSession
        persistence.saveAuthSession(newSession)
    }

    override suspend fun logout() {
        val cleared = AuthSession(isSignedIn = false)
        _session.value = cleared
        persistence.saveAuthSession(cleared)
    }

    override suspend fun deleteAccount() {
        val cleared = AuthSession(isSignedIn = false)
        _session.value = cleared
        persistence.clearAllUserData()
    }
}

// ---------------------------------------------------------------------------
// 5. MockCatalogRepository (Only LISTED products exposed; bilingual + translit search)
// ---------------------------------------------------------------------------
class MockCatalogRepository(
    private val persistence: LocalPersistence,
    private val scope: CoroutineScope
) : CatalogRepository {

    private val _categories = MutableStateFlow(MockCatalogData.categories.sortedBy { it.sortOrder })
    override val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _allProducts = MutableStateFlow(MockCatalogData.initialProducts)

    // FR-6: Only Listed products ever appear to customers
    override val listedProducts: StateFlow<List<Product>> = _allProducts
        .map { list -> list.filter { it.listed } }
        .stateIn(scope, SharingStarted.Eagerly, MockCatalogData.initialProducts.filter { it.listed })

    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    override val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    init {
        scope.launch {
            val saved = persistence.loadRecentSearches()
            _recentSearches.value = if (saved.isEmpty()) listOf("arisi", "paruppu", "மஞ்சள்") else saved
        }
    }

    override fun getProductsForCategory(
        categoryId: String?,
        sort: ProductSortOption,
        filter: ProductFilterState,
        query: String
    ): List<Product> {
        val byCategory = listedProducts.value.let { list ->
            if (categoryId == null) list else list.filter { it.categoryId == categoryId }
        }
        val q = query.trim().lowercase(Locale.ROOT)
        val matched = if (q.isEmpty()) {
            byCategory
        } else {
            byCategory.filter { p -> matchesQuery(p, q) }
        }
        return applySortAndFilter(matched, sort, filter)
    }

    override fun searchProducts(
        query: String,
        sort: ProductSortOption,
        filter: ProductFilterState
    ): List<Product> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.length < 2) return emptyList()
        val matched = listedProducts.value.filter { p -> matchesQuery(p, q) }
        return applySortAndFilter(matched, sort, filter)
    }

    private fun matchesQuery(p: Product, q: String): Boolean =
        p.nameEn.lowercase(Locale.ROOT).contains(q) ||
            (p.nameTa?.lowercase(Locale.ROOT)?.contains(q) == true) ||
            p.brandEn.lowercase(Locale.ROOT).contains(q) ||
            p.searchKeywords.any { kw -> kw.lowercase(Locale.ROOT).contains(q) }

    private fun applySortAndFilter(
        input: List<Product>,
        sort: ProductSortOption,
        filter: ProductFilterState
    ): List<Product> {
        val filtered = input.filter { p ->
            (!filter.inStockOnly || p.availableToday) &&
                (!filter.weighedOnly || p.isWeighed) &&
                (!filter.offersOnly || p.hasSavings)
        }
        return when (sort) {
            ProductSortOption.RELEVANCE -> filtered.sortedWith(
                compareByDescending<Product> { it.availableToday }.thenBy { it.nameEn }
            )
            ProductSortOption.PRICE_LOW_TO_HIGH -> filtered.sortedWith(
                compareByDescending<Product> { it.availableToday }.thenBy { it.pricePaise }
            )
            ProductSortOption.PRICE_HIGH_TO_LOW -> filtered.sortedWith(
                compareByDescending<Product> { it.availableToday }.thenByDescending { it.pricePaise }
            )
        }
    }

    override fun getProductById(productId: String): Product? =
        listedProducts.value.firstOrNull { it.id == productId }

    override fun getRelatedVariants(product: Product): List<Product> {
        val group = product.variantGroupId ?: return emptyList()
        return listedProducts.value.filter { it.variantGroupId == group && it.id != product.id }
    }

    override suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        val updated = (listOf(trimmed) + _recentSearches.value.filterNot { it.equals(trimmed, true) }).take(6)
        _recentSearches.value = updated
        persistence.saveRecentSearches(updated)
    }

    override suspend fun clearRecentSearches() {
        _recentSearches.value = emptyList()
        persistence.saveRecentSearches(emptyList())
    }

    override suspend fun simulatePriceChange(productId: String, newPricePaise: Int) {
        _allProducts.update { list ->
            list.map { p ->
                if (p.id == productId) p.copy(pricePaise = newPricePaise) else p
            }
        }
    }

    override suspend fun simulateAvailabilityChange(productId: String, availableToday: Boolean) {
        _allProducts.update { list ->
            list.map { p ->
                if (p.id == productId) p.copy(availableToday = availableToday) else p
            }
        }
    }

    override suspend fun resetCatalogOverrides() {
        _allProducts.value = MockCatalogData.initialProducts
    }
}

// ---------------------------------------------------------------------------
// 6. MockAddressRepository (Max 5 addresses; radius check evaluated here, never in UI)
// ---------------------------------------------------------------------------
class MockAddressRepository(
    private val mapPicker: MapPicker,
    private val settingsRepo: ShopSettingsRepository,
    private val persistence: LocalPersistence,
    private val scope: CoroutineScope
) : AddressRepository {

    private val _addresses = MutableStateFlow<List<Address>>(emptyList())
    override val addresses: StateFlow<List<Address>> = _addresses.asStateFlow()

    private val _selectedAddressId = MutableStateFlow<String?>(null)

    override val selectedAddress: StateFlow<Address?> = combine(
        _addresses,
        _selectedAddressId,
        settingsRepo.settings
    ) { list, selId, settings ->
        val reevaluated = list.map { addr ->
            val within = addr.distanceKm <= settings.deliveryRadiusKm
            addr.copy(isWithinRadius = within)
        }
        reevaluated.firstOrNull { it.id == selId } ?: reevaluated.firstOrNull()
    }.stateIn(scope, SharingStarted.Eagerly, null)

    init {
        scope.launch {
            val (savedList, savedSel) = persistence.loadAddresses()
            if (savedList.isNotEmpty()) {
                _addresses.value = savedList
                _selectedAddressId.value = savedSel ?: savedList.first().id
            }
        }
    }

    override fun checkRadius(lat: Double, lng: Double): RadiusCheckResult {
        val dist = mapPicker.calculateDistanceKmFromShop(lat, lng)
        val max = settingsRepo.settings.value.deliveryRadiusKm
        return RadiusCheckResult(
            isWithinRadius = dist <= max,
            distanceKm = dist,
            maxRadiusKm = max
        )
    }

    override suspend fun saveAddress(address: Address): Result<Address> {
        val existingIdx = _addresses.value.indexOfFirst { it.id == address.id }
        if (existingIdx == -1 && _addresses.value.size >= 5) {
            return Result.failure(IllegalStateException("Maximum 5 addresses allowed"))
        }
        val radiusCheck = checkRadius(address.lat, address.lng)
        val enriched = address.copy(
            distanceKm = radiusCheck.distanceKm,
            isWithinRadius = radiusCheck.isWithinRadius,
            isDefault = true
        )
        val updated = if (existingIdx >= 0) {
            _addresses.value.mapIndexed { idx, a ->
                if (idx == existingIdx) enriched else a.copy(isDefault = false)
            }
        } else {
            _addresses.value.map { it.copy(isDefault = false) } + enriched
        }
        _addresses.value = updated
        _selectedAddressId.value = enriched.id
        persistence.saveAddresses(updated, enriched.id)
        return Result.success(enriched)
    }

    override suspend fun selectAddress(addressId: String) {
        val updated = _addresses.value.map { it.copy(isDefault = it.id == addressId) }
        _addresses.value = updated
        _selectedAddressId.value = addressId
        persistence.saveAddresses(updated, addressId)
    }

    override suspend fun deleteAddress(addressId: String) {
        val updated = _addresses.value.filterNot { it.id == addressId }
        val newSel = if (_selectedAddressId.value == addressId) updated.firstOrNull()?.id else _selectedAddressId.value
        val normalized = updated.map { it.copy(isDefault = it.id == newSel) }
        _addresses.value = normalized
        _selectedAddressId.value = newSel
        persistence.saveAddresses(normalized, newSel)
    }

    override suspend fun setAddressesForPreset(addresses: List<Address>) {
        val sel = addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id
        _addresses.value = addresses
        _selectedAddressId.value = sel
        persistence.saveAddresses(addresses, sel)
    }

    override suspend fun clearAddresses() {
        _addresses.value = emptyList()
        _selectedAddressId.value = null
        persistence.saveAddresses(emptyList(), null)
    }
}

// ---------------------------------------------------------------------------
// 7. MockBasketRepository (All pricing & delivery fee math lives HERE, never in UI!)
// ---------------------------------------------------------------------------
class MockBasketRepository(
    private val catalogRepo: CatalogRepository,
    private val settingsRepo: ShopSettingsRepository,
    private val persistence: LocalPersistence,
    private val scope: CoroutineScope
) : BasketRepository {

    private val _items = MutableStateFlow<List<BasketItem>>(emptyList())
    private val _savedForLaterIds = MutableStateFlow<List<String>>(emptyList())

    override val summary: StateFlow<BasketSummary> = combine(
        _items,
        _savedForLaterIds,
        catalogRepo.listedProducts,
        settingsRepo.settings
    ) { items, savedIds, products, settings ->
        computeServerBasketSummary(items, savedIds, products, settings)
    }.stateIn(
        scope,
        SharingStarted.Eagerly,
        computeServerBasketSummary(emptyList(), emptyList(), catalogRepo.listedProducts.value, settingsRepo.settings.value)
    )

    init {
        scope.launch {
            val (loadedItems, loadedSaved) = persistence.loadBasket()
            _items.value = loadedItems
            _savedForLaterIds.value = loadedSaved
        }
    }

    private fun computeServerBasketSummary(
        items: List<BasketItem>,
        savedIds: List<String>,
        products: List<Product>,
        settings: ShopSettings
    ): BasketSummary {
        val byId = products.associateBy { it.id }
        val lines = items.mapNotNull { item ->
            val p = byId[item.productId] ?: return@mapNotNull null
            val unitPaise = p.pricePaise
            val mrpUnitPaise = maxOf(p.mrpPaise ?: unitPaise, unitPaise)
            val lineSub = Money(unitPaise * item.qty)
            val lineMrp = Money(mrpUnitPaise * item.qty)
            val lineSav = Money((mrpUnitPaise - unitPaise) * item.qty)
            val weightLabel = if (p.isWeighed) formatWeightGrams(item.qty * p.weighedStepGrams) else null
            ResolvedBasketLine(
                item = item,
                product = p,
                lineSubtotal = lineSub,
                lineMrp = lineMrp,
                lineSavings = lineSav,
                weightLabel = weightLabel,
                priceChanged = item.addedUnitPricePaise != p.pricePaise,
                previousUnitPrice = Money(item.addedUnitPricePaise),
                isUnavailable = !p.availableToday
            )
        }

        val savedProducts = savedIds.mapNotNull { byId[it] }
        val mrpTotalPaise = lines.sumOf { it.lineMrp.paise }
        val subtotalPaise = lines.sumOf { it.lineSubtotal.paise }
        val savingsPaise = lines.sumOf { it.lineSavings.paise }

        val minPaise = settings.freeDeliveryMinPaise
        val shortfallPaise = if (subtotalPaise > 0 && subtotalPaise < minPaise) minPaise - subtotalPaise else 0
        val isBelowMin = subtotalPaise > 0 && shortfallPaise > 0

        val deliveryFeePaise = when {
            lines.isEmpty() -> 0
            settings.belowMinimumRule == BelowMinimumRule.FREE_ALL -> 0
            settings.belowMinimumRule == BelowMinimumRule.CHARGE_FEE && isBelowMin -> settings.deliveryFeePaise
            else -> 0
        }

        val isBlockedByMin = settings.belowMinimumRule == BelowMinimumRule.BLOCK && isBelowMin
        val grandTotalPaise = subtotalPaise + deliveryFeePaise

        return BasketSummary(
            lines = lines,
            savedForLater = savedProducts,
            itemCount = lines.sumOf { if (it.product.isWeighed) 1 else it.item.qty },
            mrpTotal = Money(mrpTotalPaise),
            subtotal = Money(subtotalPaise),
            productSavings = Money(savingsPaise),
            deliveryFee = Money(deliveryFeePaise),
            grandTotal = Money(grandTotalPaise),
            hasEstimatedItems = lines.any { it.product.isWeighed },
            hasPriceChanges = lines.any { it.priceChanged },
            hasUnavailableItems = lines.any { it.isUnavailable },
            belowMinimumShortfall = Money(shortfallPaise),
            isBelowMinimumBlocked = isBlockedByMin,
            freeDeliveryEligible = deliveryFeePaise == 0 && !isBlockedByMin
        )
    }

    private suspend fun persist() {
        persistence.saveBasket(_items.value, _savedForLaterIds.value)
    }

    override suspend fun addOrIncrement(productId: String) {
        val product = catalogRepo.getProductById(productId) ?: return
        if (!product.availableToday) return
        _items.update { list ->
            val existing = list.firstOrNull { it.productId == productId }
            if (existing != null) {
                val nextQty = (existing.qty + 1).coerceAtMost(product.maxQtyPerOrder)
                list.map { if (it.productId == productId) it.copy(qty = nextQty) else it }
            } else {
                list + BasketItem(
                    productId = productId,
                    qty = 1,
                    addedUnitPricePaise = product.pricePaise
                )
            }
        }
        _savedForLaterIds.update { it.filterNot { id -> id == productId } }
        persist()
    }

    override suspend fun decrementOrRemove(productId: String) {
        _items.update { list ->
            list.mapNotNull { item ->
                if (item.productId == productId) {
                    if (item.qty <= 1) null else item.copy(qty = item.qty - 1)
                } else item
            }
        }
        persist()
    }

    override suspend fun setQuantity(productId: String, qty: Int) {
        val product = catalogRepo.getProductById(productId) ?: return
        if (qty <= 0) {
            removeLine(productId)
            return
        }
        val clamped = qty.coerceAtMost(product.maxQtyPerOrder)
        _items.update { list ->
            val exists = list.any { it.productId == productId }
            if (exists) {
                list.map { if (it.productId == productId) it.copy(qty = clamped) else it }
            } else {
                list + BasketItem(productId = productId, qty = clamped, addedUnitPricePaise = product.pricePaise)
            }
        }
        persist()
    }

    override suspend fun updateItemNote(productId: String, note: String) {
        _items.update { list ->
            list.map { if (it.productId == productId) it.copy(note = note.trim()) else it }
        }
        persist()
    }

    override suspend fun removeLine(productId: String) {
        _items.update { list -> list.filterNot { it.productId == productId } }
        persist()
    }

    override suspend fun removeUnavailableItems() {
        val availIds = catalogRepo.listedProducts.value.filter { it.availableToday }.map { it.id }.toSet()
        _items.update { list -> list.filter { it.productId in availIds } }
        persist()
    }

    override suspend fun acceptPriceChanges() {
        val pricesById = catalogRepo.listedProducts.value.associate { it.id to it.pricePaise }
        _items.update { list ->
            list.map { item ->
                val latest = pricesById[item.productId] ?: item.addedUnitPricePaise
                item.copy(addedUnitPricePaise = latest)
            }
        }
        persist()
    }

    override suspend fun saveForLater(productId: String) {
        _items.update { list -> list.filterNot { it.productId == productId } }
        _savedForLaterIds.update { ids -> if (productId in ids) ids else ids + productId }
        persist()
    }

    override suspend fun moveToCart(productId: String) {
        _savedForLaterIds.update { ids -> ids.filterNot { it == productId } }
        addOrIncrement(productId)
    }

    override suspend fun removeFromSavedForLater(productId: String) {
        _savedForLaterIds.update { ids -> ids.filterNot { it == productId } }
        persist()
    }

    override suspend fun addBulkFromReorder(items: List<ReorderItemPreview>) {
        val selected = items.filter { it.selectedToInclude && it.isAvailable && it.currentProduct != null }
        _items.update { current ->
            val map = current.associateBy { it.productId }.toMutableMap()
            selected.forEach { preview ->
                val prod = preview.currentProduct!!
                // Keep oldPrice snapshot if priceChanged so Checkout can also highlight/confirm if desired,
                // or sync to current price since user already saw it in ReorderReviewSheet.
                // Let's keep oldPrice if user reordered directly, or update to current?
                // Wait: in UJ-1, Lakshmi sees 2 unavailable + 1 changed price in Reorder review, removes one,
                // confirms address, picks COD, places order! So updating snapshot to latest price after review makes UJ-1 smooth!
                map[prod.id] = BasketItem(
                    productId = prod.id,
                    qty = preview.originalItem.qty.coerceAtMost(prod.maxQtyPerOrder),
                    addedUnitPricePaise = prod.pricePaise,
                    note = preview.originalItem.note
                )
            }
            map.values.toList()
        }
        persist()
    }

    override suspend fun clearBasket() {
        _items.value = emptyList()
        _savedForLaterIds.value = emptyList()
        persist()
    }
}

fun formatWeightGrams(grams: Int): String {
    return if (grams >= 1000) {
        val kg = grams / 1000
        val rem = grams % 1000
        if (rem == 0) "$kg kg" else "$kg.${rem / 100} kg"
    } else {
        "$grams g"
    }
}

// ---------------------------------------------------------------------------
// 8. MockOrderRepository (Server-computed quotes, idempotency, substitution timer)
// ---------------------------------------------------------------------------
class MockOrderRepository(
    private val catalogRepo: CatalogRepository,
    private val basketRepo: BasketRepository,
    private val addressRepo: AddressRepository,
    private val settingsRepo: ShopSettingsRepository,
    private val authService: AuthService,
    private val pushService: PushService,
    private val scope: CoroutineScope
) : OrderRepository {

    private val _orders = MutableStateFlow<List<Order>>(listOf(MockCatalogData.createLakshmiPastOrder()))
    override val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _fulfillmentType = MutableStateFlow(FulfillmentType.DELIVERY)
    override val fulfillmentType: StateFlow<FulfillmentType> = _fulfillmentType.asStateFlow()

    private val processedIdempotencyKeys = mutableMapOf<String, Order>()
    private var orderCounter = 1043
    private var substitutionTimerJob: Job? = null

    override fun setFulfillmentType(type: FulfillmentType) {
        _fulfillmentType.value = type
    }

    override fun getTimeSlots(type: FulfillmentType, day: ScheduleDay): List<TimeSlotOption> {
        return when (type) {
            FulfillmentType.DELIVERY -> when (day) {
                ScheduleDay.TODAY -> listOf(
                    TimeSlotOption(
                        id = "del_today_asap",
                        labelEn = "ASAP (30–45 mins)",
                        labelTa = "உடனடி (30–45 நிமிடம்)",
                        subEn = "Fastest doorstep delivery",
                        subTa = "விரைவு வீட்டு டெலிவரி",
                        isExpress = true
                    ),
                    TimeSlotOption(
                        id = "del_today_12_2",
                        labelEn = "12:00 PM – 2:00 PM",
                        labelTa = "மதியம் 12:00 – 2:00",
                        subEn = "Midday slot",
                        subTa = "மதிய நேரம்"
                    ),
                    TimeSlotOption(
                        id = "del_today_4_6",
                        labelEn = "4:00 PM – 6:00 PM",
                        labelTa = "மாலை 4:00 – 6:00",
                        subEn = "Evening slot",
                        subTa = "மாலை நேரம்"
                    ),
                    TimeSlotOption(
                        id = "del_today_6_8",
                        labelEn = "6:00 PM – 8:30 PM",
                        labelTa = "மாலை 6:00 – 8:30",
                        subEn = "Late evening",
                        subTa = "இரவு முன் நேரம்"
                    )
                )
                ScheduleDay.TOMORROW -> listOf(
                    TimeSlotOption(
                        id = "del_tmrw_8_10",
                        labelEn = "8:00 AM – 10:00 AM",
                        labelTa = "காலை 8:00 – 10:00",
                        subEn = "Morning fresh slot",
                        subTa = "காலை முதல் நேரம்"
                    ),
                    TimeSlotOption(
                        id = "del_tmrw_10_12",
                        labelEn = "10:00 AM – 12:00 PM",
                        labelTa = "காலை 10:00 – 12:00",
                        subEn = "Late morning",
                        subTa = "நண்பகல் முன்"
                    ),
                    TimeSlotOption(
                        id = "del_tmrw_4_6",
                        labelEn = "4:00 PM – 6:00 PM",
                        labelTa = "மாலை 4:00 – 6:00",
                        subEn = "Evening slot",
                        subTa = "மாலை நேரம்"
                    ),
                    TimeSlotOption(
                        id = "del_tmrw_6_8",
                        labelEn = "6:00 PM – 8:30 PM",
                        labelTa = "மாலை 6:00 – 8:30",
                        subEn = "Late evening",
                        subTa = "இரவு முன் நேரம்"
                    )
                )
            }
            FulfillmentType.PICKUP -> when (day) {
                ScheduleDay.TODAY -> listOf(
                    TimeSlotOption(
                        id = "pick_today_express",
                        labelEn = "Ready in 20 mins",
                        labelTa = "20 நிமிடத்தில் தயார்",
                        subEn = "Express counter pickup",
                        subTa = "விரைவு கடை பிக்கப்",
                        isExpress = true
                    ),
                    TimeSlotOption(
                        id = "pick_today_12_1",
                        labelEn = "12:00 PM – 1:00 PM",
                        labelTa = "மதியம் 12:00 – 1:00",
                        subEn = "Counter pickup",
                        subTa = "கடையில் பெறுக"
                    ),
                    TimeSlotOption(
                        id = "pick_today_5_6",
                        labelEn = "5:00 PM – 6:00 PM",
                        labelTa = "மாலை 5:00 – 6:00",
                        subEn = "Evening pickup",
                        subTa = "மாலை பிக்கப்"
                    ),
                    TimeSlotOption(
                        id = "pick_today_7_8",
                        labelEn = "7:00 PM – 8:30 PM",
                        labelTa = "இரவு 7:00 – 8:30",
                        subEn = "Before closing",
                        subTa = "மூடுவதற்கு முன்"
                    )
                )
                ScheduleDay.TOMORROW -> listOf(
                    TimeSlotOption(
                        id = "pick_tmrw_8_9",
                        labelEn = "8:00 AM – 9:30 AM",
                        labelTa = "காலை 8:00 – 9:30",
                        subEn = "Morning pickup",
                        subTa = "காலை பிக்கப்"
                    ),
                    TimeSlotOption(
                        id = "pick_tmrw_10_12",
                        labelEn = "10:00 AM – 12:00 PM",
                        labelTa = "காலை 10:00 – 12:00",
                        subEn = "Late morning",
                        subTa = "நண்பகல் முன்"
                    ),
                    TimeSlotOption(
                        id = "pick_tmrw_4_6",
                        labelEn = "4:00 PM – 6:00 PM",
                        labelTa = "மாலை 4:00 – 6:00",
                        subEn = "Evening pickup",
                        subTa = "மாலை பிக்கப்"
                    ),
                    TimeSlotOption(
                        id = "pick_tmrw_6_8",
                        labelEn = "6:00 PM – 8:30 PM",
                        labelTa = "மாலை 6:00 – 8:30",
                        subEn = "Before closing",
                        subTa = "மூடுவதற்கு முன்"
                    )
                )
            }
        }
    }

    override val checkoutQuote: StateFlow<CheckoutQuote> = combine(
        basketRepo.summary,
        addressRepo.selectedAddress,
        settingsRepo.settings,
        combine(settingsRepo.simulationMode, _fulfillmentType) { sim, fType -> sim to fType },
        combine(authService.session, _orders) { s, o -> s to o }
    ) { rawSummary, addr, settings, (simMode, fulfillment), (session, ordersList) ->
        val effectiveSummary = if (fulfillment == FulfillmentType.PICKUP) {
            rawSummary.copy(
                deliveryFee = Money.ZERO,
                grandTotal = rawSummary.subtotal,
                belowMinimumShortfall = Money.ZERO,
                isBelowMinimumBlocked = false,
                freeDeliveryEligible = true
            )
        } else {
            rawSummary
        }
        val openCount = ordersList.count { it.isOpen }
        val blockReason = when {
            settings.maintenanceMode -> CheckoutBlockReason.MAINTENANCE
            simMode == ScreenSimulationMode.OFFLINE -> CheckoutBlockReason.OFFLINE
            session.isBlocked -> CheckoutBlockReason.CUSTOMER_BLOCKED
            !settings.isOpenNow -> CheckoutBlockReason.SHOP_CLOSED
            settings.paused -> CheckoutBlockReason.SHOP_PAUSED
            effectiveSummary.lines.isEmpty() -> CheckoutBlockReason.EMPTY_BASKET
            fulfillment == FulfillmentType.DELIVERY && addr == null -> CheckoutBlockReason.NO_ADDRESS
            fulfillment == FulfillmentType.DELIVERY && !addr!!.isWithinRadius -> CheckoutBlockReason.OUT_OF_RADIUS
            effectiveSummary.hasUnavailableItems -> CheckoutBlockReason.UNAVAILABLE_ITEMS
            fulfillment == FulfillmentType.DELIVERY && effectiveSummary.isBelowMinimumBlocked -> CheckoutBlockReason.BELOW_MINIMUM_BLOCKED
            openCount >= settings.maxOpenOrdersPerCustomer -> CheckoutBlockReason.TOO_MANY_OPEN_ORDERS
            else -> null
        }
        CheckoutQuote(
            summary = effectiveSummary,
            selectedAddress = addr,
            canPlaceOrder = blockReason == null,
            blockingReason = blockReason,
            requiresPriceReconfirmation = effectiveSummary.hasPriceChanges,
            openOrdersCount = openCount,
            maxOpenOrders = settings.maxOpenOrdersPerCustomer,
            fulfillmentType = fulfillment
        )
    }.stateIn(
        scope,
        SharingStarted.Eagerly,
        CheckoutQuote(
            summary = basketRepo.summary.value,
            selectedAddress = null,
            canPlaceOrder = false,
            blockingReason = CheckoutBlockReason.EMPTY_BASKET,
            requiresPriceReconfirmation = false,
            openOrdersCount = 0,
            maxOpenOrders = 2,
            fulfillmentType = FulfillmentType.DELIVERY
        )
    )

    override fun quoteItemsForAgent(
        items: List<AgentItemRequest>,
        fulfillmentType: FulfillmentType
    ): AgentQuoteResult {
        val byId = catalogRepo.listedProducts.value.associateBy { it.id }
        val settings = settingsRepo.settings.value
        val simMode = settingsRepo.simulationMode.value
        val session = authService.session.value
        val addr = addressRepo.selectedAddress.value

        val missingIds = mutableListOf<String>()
        val unavailableIds = mutableListOf<String>()
        val resolvedLines = mutableListOf<AgentQuoteLine>()

        items.filter { it.quantity > 0 }.forEach { req ->
            val p = byId[req.productId]
            if (p == null) {
                missingIds += req.productId
            } else {
                val clampedQty = req.quantity.coerceAtMost(p.maxQtyPerOrder)
                val unitPaise = p.pricePaise
                val mrpUnitPaise = maxOf(p.mrpPaise ?: unitPaise, unitPaise)
                val lineSub = Money(unitPaise * clampedQty)
                val lineMrp = Money(mrpUnitPaise * clampedQty)
                val lineSav = Money((mrpUnitPaise - unitPaise) * clampedQty)
                val weightLabel = if (p.isWeighed) formatWeightGrams(clampedQty * p.weighedStepGrams) else null
                if (!p.availableToday) unavailableIds += p.id
                resolvedLines += AgentQuoteLine(
                    product = p,
                    quantity = clampedQty,
                    weightLabel = weightLabel,
                    lineSubtotal = lineSub,
                    lineMrp = lineMrp,
                    lineSavings = lineSav,
                    isAvailable = p.availableToday
                )
            }
        }

        val mrpTotalPaise = resolvedLines.sumOf { it.lineMrp.paise }
        val subtotalPaise = resolvedLines.sumOf { it.lineSubtotal.paise }
        val savingsPaise = resolvedLines.sumOf { it.lineSavings.paise }

        val minPaise = settings.freeDeliveryMinPaise
        val shortfallPaise = if (fulfillmentType == FulfillmentType.DELIVERY && subtotalPaise > 0 && subtotalPaise < minPaise) {
            minPaise - subtotalPaise
        } else 0
        val isBelowMin = fulfillmentType == FulfillmentType.DELIVERY && subtotalPaise > 0 && shortfallPaise > 0

        val deliveryFeePaise = when {
            resolvedLines.isEmpty() -> 0
            fulfillmentType == FulfillmentType.PICKUP -> 0
            settings.belowMinimumRule == BelowMinimumRule.FREE_ALL -> 0
            settings.belowMinimumRule == BelowMinimumRule.CHARGE_FEE && isBelowMin -> settings.deliveryFeePaise
            else -> 0
        }
        val isBlockedByMin = fulfillmentType == FulfillmentType.DELIVERY &&
            settings.belowMinimumRule == BelowMinimumRule.BLOCK &&
            isBelowMin
        val grandTotalPaise = subtotalPaise + deliveryFeePaise

        val openCount = _orders.value.count { it.isOpen }
        val blockReason = when {
            !session.isSignedIn -> "Customer is not verified/signed in yet"
            session.isBlocked -> "Ordering is paused for this phone number"
            settings.maintenanceMode -> "Store is temporarily under maintenance"
            simMode == ScreenSimulationMode.OFFLINE -> "Device is offline"
            !settings.isOpenNow -> "Sri Amman Stores is currently closed (${settings.openFrom} – ${settings.openTo})"
            settings.paused -> "Store has temporarily paused new orders"
            resolvedLines.isEmpty() -> "No valid grocery items found in request"
            unavailableIds.isNotEmpty() -> "Some requested items are not available today: ${unavailableIds.joinToString()}"
            fulfillmentType == FulfillmentType.DELIVERY && addr == null -> "No saved delivery address found; switch to Store Pickup or save an address"
            fulfillmentType == FulfillmentType.DELIVERY && !addr!!.isWithinRadius -> "Saved address is outside the ${settings.deliveryRadiusKm} km delivery radius; switch to Store Pickup"
            isBlockedByMin -> "Add ${Money(shortfallPaise).formatRupees()} more to reach the minimum delivery order"
            openCount >= settings.maxOpenOrdersPerCustomer -> "Maximum ${settings.maxOpenOrdersPerCustomer} active orders reached"
            else -> null
        }

        return AgentQuoteResult(
            fulfillmentType = fulfillmentType,
            lines = resolvedLines,
            missingProductIds = missingIds,
            unavailableProductIds = unavailableIds,
            mrpTotal = Money(mrpTotalPaise),
            subtotal = Money(subtotalPaise),
            productSavings = Money(savingsPaise),
            deliveryFee = Money(deliveryFeePaise),
            grandTotal = Money(grandTotalPaise),
            hasEstimatedItems = resolvedLines.any { it.product.isWeighed },
            belowMinimumShortfall = Money(shortfallPaise),
            isBelowMinimumBlocked = isBlockedByMin,
            canOrderNow = blockReason == null,
            blockReason = blockReason
        )
    }

    override suspend fun placeAgentOrder(
        items: List<AgentItemRequest>,
        fulfillmentType: FulfillmentType,
        scheduledTimeLabelEn: String,
        scheduledTimeLabelTa: String,
        paymentMethod: PaymentMethod,
        contactInfo: CheckoutContactInfo?,
        idempotencyKey: String,
        agentSourceName: String
    ): Result<Order> {
        processedIdempotencyKeys[idempotencyKey]?.let { existing ->
            return Result.success(existing)
        }

        val quote = quoteItemsForAgent(items, fulfillmentType)
        if (!quote.canOrderNow) {
            return Result.failure(IllegalStateException(quote.blockReason ?: "Cannot place order right now"))
        }

        val session = authService.session.value
        val storePickupAddress = Address(
            id = "store_pickup_amman",
            label = "Store Pickup",
            addressLine = "Sri Amman Stores, 2nd Avenue, Besant Nagar, Chennai",
            landmark = "Counter Pickup",
            contactPhone = contactInfo?.cleanPhone?.ifBlank { session.phoneNumber } ?: session.phoneNumber,
            lat = 13.0001,
            lng = 80.2668,
            distanceKm = 0.0,
            isWithinRadius = true,
            isDefault = false
        )
        val resolvedAddress = if (fulfillmentType == FulfillmentType.PICKUP) {
            storePickupAddress
        } else {
            addressRepo.selectedAddress.value
        } ?: return Result.failure(IllegalStateException("Delivery address not set"))

        val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val createdLabel = "Today • $nowLabel"
        val newOrderId = "SAS-${orderCounter++}"

        val orderItems = quote.lines.map { line ->
            OrderItem(
                productId = line.product.id,
                nameSnapshotEn = line.product.nameEn,
                nameSnapshotTa = line.product.nameTa,
                packSize = line.product.packSize,
                qty = line.quantity,
                unitPricePaise = line.product.pricePaise,
                lineTotalPaise = line.lineSubtotal.paise,
                isWeighed = line.product.isWeighed,
                weightLabel = line.weightLabel,
                note = ""
            )
        }

        val resolvedPayment = if (paymentMethod == PaymentMethod.PAY_NOW_UPI && !settingsRepo.settings.value.payNowUpiEnabled) {
            PaymentMethod.COD
        } else {
            paymentMethod
        }
        val initialPaymentState = when (resolvedPayment) {
            PaymentMethod.PAY_NOW_UPI -> PaymentState.PENDING_SHOP_CONFIRMATION
            PaymentMethod.COD, PaymentMethod.UPI_AT_DOOR -> PaymentState.PAY_ON_DELIVERY
        }

        val resolvedContactName = contactInfo?.fullName?.trim()?.ifBlank { session.customerName } ?: session.customerName
        val resolvedContactPhone = contactInfo?.cleanPhone?.ifBlank { resolvedAddress.contactPhone } ?: resolvedAddress.contactPhone
        val resolvedInstructions = contactInfo?.instructions?.trim().orEmpty()

        val placedNoteEn = "Placed via $agentSourceName ($scheduledTimeLabelEn)"
        val placedNoteTa = "$agentSourceName மூலம் ஆர்டர் பதிவானது ($scheduledTimeLabelTa)"

        val newOrder = Order(
            id = newOrderId,
            status = OrderStatus.NEW,
            items = orderItems,
            mrpTotalPaise = quote.mrpTotal.paise,
            subtotalPaise = quote.subtotal.paise,
            savingsPaise = quote.productSavings.paise,
            deliveryFeePaise = quote.deliveryFee.paise,
            totalPaise = quote.grandTotal.paise,
            hasEstimatedItems = quote.hasEstimatedItems,
            paymentMethod = resolvedPayment,
            paymentState = initialPaymentState,
            addressSnapshot = resolvedAddress.copy(contactPhone = resolvedContactPhone),
            createdAtLabel = createdLabel,
            statusHistory = listOf(
                StatusHistoryEntry(
                    status = OrderStatus.NEW,
                    timestampLabel = nowLabel,
                    noteEn = placedNoteEn,
                    noteTa = placedNoteTa
                )
            ),
            fulfillmentType = fulfillmentType,
            scheduledTimeLabelEn = scheduledTimeLabelEn,
            scheduledTimeLabelTa = scheduledTimeLabelTa,
            contactName = resolvedContactName,
            contactPhone = resolvedContactPhone,
            specialInstructions = resolvedInstructions,
            placedByAgent = true,
            agentSourceName = agentSourceName
        )

        processedIdempotencyKeys[idempotencyKey] = newOrder
        _orders.update { listOf(newOrder) + it }

        pushService.sendNotification(
            PushBannerMessage(
                id = "push_agent_$newOrderId",
                titleEn = "AI Assistant Placed Order #$newOrderId",
                titleTa = "AI உதவியாளர் ஆர்டர் #$newOrderId பதிவானது",
                bodyEn = "${quote.lines.size} items • ${quote.grandTotal.formatRupees()} • $scheduledTimeLabelEn",
                bodyTa = "${quote.lines.size} பொருட்கள் • ${quote.grandTotal.formatRupees()} • $scheduledTimeLabelTa",
                orderId = newOrderId
            )
        )

        scope.launch {
            delay(6000L)
            val latest = _orders.value.firstOrNull { it.id == newOrderId }
            if (latest != null && latest.status == OrderStatus.NEW) {
                advanceOrderStatus(newOrderId)
            }
        }

        return Result.success(newOrder)
    }

    override fun buildReorderPreview(orderId: String): ReorderPreview? {
        val pastOrder = _orders.value.firstOrNull { it.id == orderId } ?: return null
        val previews = pastOrder.items.map { item ->
            val currentProd = catalogRepo.getProductById(item.productId)
            val available = currentProd != null && currentProd.availableToday
            val currentPrice = currentProd?.price ?: item.unitPrice
            val priceChanged = available && currentPrice.paise != item.unitPricePaise
            ReorderItemPreview(
                originalItem = item,
                currentProduct = currentProd,
                isAvailable = available,
                priceChanged = priceChanged,
                oldPrice = item.unitPrice,
                newPrice = currentPrice,
                selectedToInclude = available
            )
        }
        return ReorderPreview(
            sourceOrderId = orderId,
            items = previews,
            unavailableCount = previews.count { !it.isAvailable },
            priceChangedCount = previews.count { it.priceChanged }
        )
    }

    override suspend fun placeOrder(
        paymentMethod: PaymentMethod,
        idempotencyKey: String,
        priceChangeConfirmed: Boolean,
        fulfillmentType: FulfillmentType,
        scheduledTimeLabelEn: String,
        scheduledTimeLabelTa: String,
        contactInfo: CheckoutContactInfo?
    ): Result<Order> {
        // FR-13: Server-side idempotency guard against double-submit
        processedIdempotencyKeys[idempotencyKey]?.let { existing ->
            return Result.success(existing)
        }

        // Brief realistic network latency so spinner & disabled CTA are visible
        delay(550L)

        val quote = checkoutQuote.value
        val storePickupAddress = Address(
            id = "store_pickup_amman",
            label = "Store Pickup",
            addressLine = "Sri Amman Stores, 2nd Avenue, Besant Nagar, Chennai",
            landmark = "Counter Pickup",
            contactPhone = contactInfo?.cleanPhone?.ifBlank { authService.session.value.phoneNumber }
                ?: authService.session.value.phoneNumber,
            lat = 13.0001,
            lng = 80.2668,
            distanceKm = 0.0,
            isWithinRadius = true,
            isDefault = false
        )
        val resolvedAddress = if (fulfillmentType == FulfillmentType.PICKUP) {
            storePickupAddress
        } else {
            quote.selectedAddress
        }

        if (!quote.canPlaceOrder || resolvedAddress == null) {
            return Result.failure(IllegalStateException(quote.blockingReason?.name ?: "Cannot place order"))
        }
        if (quote.requiresPriceReconfirmation && !priceChangeConfirmed) {
            return Result.failure(IllegalStateException("Price reconfirmation required"))
        }

        val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val createdLabel = "Today • $nowLabel"
        val newOrderId = "SAS-${orderCounter++}"

        val orderItems = quote.summary.lines.map { line ->
            OrderItem(
                productId = line.product.id,
                nameSnapshotEn = line.product.nameEn,
                nameSnapshotTa = line.product.nameTa,
                packSize = line.product.packSize,
                qty = line.item.qty,
                unitPricePaise = line.product.pricePaise,
                lineTotalPaise = line.lineSubtotal.paise,
                isWeighed = line.product.isWeighed,
                weightLabel = line.weightLabel,
                note = line.item.note
            )
        }

        val initialPaymentState = when (paymentMethod) {
            PaymentMethod.PAY_NOW_UPI -> PaymentState.PENDING_SHOP_CONFIRMATION
            PaymentMethod.COD, PaymentMethod.UPI_AT_DOOR -> PaymentState.PAY_ON_DELIVERY
        }

        val resolvedContactName = contactInfo?.fullName?.trim()
            ?.ifBlank { authService.session.value.customerName }
            ?: authService.session.value.customerName
        val resolvedContactPhone = contactInfo?.cleanPhone
            ?.ifBlank { resolvedAddress.contactPhone }
            ?: resolvedAddress.contactPhone
        val resolvedInstructions = contactInfo?.instructions?.trim().orEmpty()

        val placedNoteEn = if (fulfillmentType == FulfillmentType.PICKUP) {
            "Pickup order received ($scheduledTimeLabelEn)"
        } else {
            "Order received by Sri Amman Stores ($scheduledTimeLabelEn)"
        }
        val placedNoteTa = if (fulfillmentType == FulfillmentType.PICKUP) {
            "கடை பிக்கப் ஆர்டர் பெறப்பட்டது ($scheduledTimeLabelTa)"
        } else {
            "ஸ்ரீ அம்மன் ஸ்டோர்ஸ் ஆர்டரைப் பெற்றது ($scheduledTimeLabelTa)"
        }

        val newOrder = Order(
            id = newOrderId,
            status = OrderStatus.NEW,
            items = orderItems,
            mrpTotalPaise = quote.summary.mrpTotal.paise,
            subtotalPaise = quote.summary.subtotal.paise,
            savingsPaise = quote.summary.productSavings.paise,
            deliveryFeePaise = quote.summary.deliveryFee.paise,
            totalPaise = quote.summary.grandTotal.paise,
            hasEstimatedItems = quote.summary.hasEstimatedItems,
            paymentMethod = paymentMethod,
            paymentState = initialPaymentState,
            addressSnapshot = resolvedAddress.copy(contactPhone = resolvedContactPhone),
            createdAtLabel = createdLabel,
            statusHistory = listOf(
                StatusHistoryEntry(
                    status = OrderStatus.NEW,
                    timestampLabel = nowLabel,
                    noteEn = placedNoteEn,
                    noteTa = placedNoteTa
                )
            ),
            fulfillmentType = fulfillmentType,
            scheduledTimeLabelEn = scheduledTimeLabelEn,
            scheduledTimeLabelTa = scheduledTimeLabelTa,
            contactName = resolvedContactName,
            contactPhone = resolvedContactPhone,
            specialInstructions = resolvedInstructions
        )

        processedIdempotencyKeys[idempotencyKey] = newOrder
        _orders.update { listOf(newOrder) + it }
        basketRepo.clearBasket()

        // Simulated push when shop accepts order shortly after (for UJ-1 delight!)
        scope.launch {
            delay(5000L)
            val latest = _orders.value.firstOrNull { it.id == newOrderId }
            if (latest != null && latest.status == OrderStatus.NEW) {
                advanceOrderStatus(newOrderId)
            }
        }

        return Result.success(newOrder)
    }

    override suspend fun confirmPayNowUpiSubmitted(orderId: String): Result<Order> {
        val target = _orders.value.firstOrNull { it.id == orderId }
            ?: return Result.failure(IllegalArgumentException("Order not found"))
        val updated = target.copy(paymentState = PaymentState.PENDING_SHOP_CONFIRMATION)
        _orders.update { list -> list.map { if (it.id == orderId) updated else it } }
        return Result.success(updated)
    }

    override suspend fun cancelOrder(orderId: String): Result<Order> {
        val target = _orders.value.firstOrNull { it.id == orderId }
            ?: return Result.failure(IllegalArgumentException("Order not found"))
        if (!target.canCancel) {
            return Result.failure(IllegalStateException("Cancel allowed only while New"))
        }
        val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val updated = target.copy(
            status = OrderStatus.CANCELLED,
            paymentState = PaymentState.NOT_APPLICABLE,
            statusHistory = target.statusHistory + StatusHistoryEntry(
                status = OrderStatus.CANCELLED,
                timestampLabel = nowLabel,
                noteEn = "Cancelled by customer",
                noteTa = "வாடிக்கையாளர் ரத்து செய்தார்"
            )
        )
        _orders.update { list -> list.map { if (it.id == orderId) updated else it } }
        return Result.success(updated)
    }

    override suspend fun advanceOrderStatus(orderId: String) {
        val target = _orders.value.firstOrNull { it.id == orderId } ?: return
        val next = when (target.status) {
            OrderStatus.NEW -> OrderStatus.ACCEPTED
            OrderStatus.ACCEPTED -> OrderStatus.PACKING
            OrderStatus.PACKING -> OrderStatus.OUT_FOR_DELIVERY
            OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.DELIVERED
            OrderStatus.DELIVERED, OrderStatus.CANCELLED -> return
        }
        val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val (noteEn, noteTa, titleEn, titleTa) = when (next) {
            OrderStatus.ACCEPTED -> Quad(
                "Shop accepted your order",
                "கடை உங்கள் ஆர்டரை ஏற்றுக்கொண்டது",
                "Order #$orderId Accepted",
                "ஆர்டர் #$orderId ஏற்றுக்கொள்ளப்பட்டது"
            )
            OrderStatus.PACKING -> Quad(
                "Packing your groceries at counter",
                "உங்கள் பொருட்கள் பேக் செய்யப்படுகின்றன",
                "Packing Order #$orderId",
                "ஆர்டர் #$orderId பேக்கிங் நடக்கிறது"
            )
            OrderStatus.OUT_FOR_DELIVERY -> Quad(
                "Our shop rider is on the way",
                "கடை ஊழியர் டெலிவரிக்கு புறப்பட்டுவிட்டார்",
                "Out for Delivery • #$orderId",
                "டெலிவரிக்கு புறப்பட்டது • #$orderId"
            )
            OrderStatus.DELIVERED -> Quad(
                "Delivered to your doorstep",
                "உங்கள் வீட்டில் டெலிவரி செய்யப்பட்டது",
                "Order #$orderId Delivered",
                "ஆர்டர் #$orderId டெலிவரி முடிந்தது"
            )
            else -> Quad("", "", "", "")
        }

        val updatedPayment = if (next == OrderStatus.DELIVERED || (next == OrderStatus.ACCEPTED && target.paymentMethod == PaymentMethod.PAY_NOW_UPI)) {
            PaymentState.CONFIRMED
        } else {
            target.paymentState
        }

        val updated = target.copy(
            status = next,
            paymentState = updatedPayment,
            statusHistory = target.statusHistory + StatusHistoryEntry(next, nowLabel, noteEn, noteTa)
        )
        _orders.update { list -> list.map { if (it.id == orderId) updated else it } }
        pushService.sendNotification(
            PushBannerMessage(
                id = "push_${orderId}_${next.name}",
                titleEn = titleEn,
                titleTa = titleTa,
                bodyEn = noteEn,
                bodyTa = noteTa,
                orderId = orderId
            )
        )
    }

    override suspend fun triggerSubstitutionRequest(orderId: String) {
        val target = _orders.value.firstOrNull { it.id == orderId } ?: return
        val firstItem = target.items.firstOrNull() ?: return
        val timeout = settingsRepo.settings.value.substitutionTimeoutSeconds
        val request = SubstitutionRequest(
            id = "sub_${System.currentTimeMillis()}",
            orderId = orderId,
            originalProductNameEn = firstItem.nameSnapshotEn,
            originalProductNameTa = firstItem.nameSnapshotTa,
            originalPricePaise = firstItem.unitPricePaise,
            substituteProductId = "p_sakthi_turmeric_200g",
            substituteNameEn = "Sakthi Turmeric Powder 200 g",
            substituteNameTa = "சக்தி மஞ்சள் தூள் 200 கி",
            substitutePackSize = "200 g",
            substitutePricePaise = 8400,
            remainingSeconds = timeout,
            decision = SubstitutionDecision.PENDING
        )
        _orders.update { list ->
            list.map { if (it.id == orderId) it.copy(substitutionRequest = request) else it }
        }
        pushService.sendNotification(
            PushBannerMessage(
                id = "push_sub_$orderId",
                titleEn = "Substitute suggested for #$orderId",
                titleTa = "#$orderId மாற்றுப் பொருள் பரிந்துரை",
                bodyEn = "Tap to approve or decline within 5 minutes",
                bodyTa = "5 நிமிடங்களுக்குள் பதிலளிக்க தட்டவும்",
                orderId = orderId
            )
        )
        startSubstitutionCountdown(orderId)
    }

    private fun startSubstitutionCountdown(orderId: String) {
        substitutionTimerJob?.cancel()
        substitutionTimerJob = scope.launch {
            while (isActive) {
                delay(1000L)
                var stillPending = false
                _orders.update { list ->
                    list.map { order ->
                        val sub = order.substitutionRequest
                        if (order.id == orderId && sub != null && sub.decision == SubstitutionDecision.PENDING) {
                            val nextSec = (sub.remainingSeconds - 1).coerceAtLeast(0)
                            if (nextSec == 0) {
                                // Auto-remove item when timer expires
                                val updatedSub = sub.copy(
                                    remainingSeconds = 0,
                                    decision = SubstitutionDecision.TIMED_OUT_REMOVED
                                )
                                val reducedTotal = (order.totalPaise - sub.originalPricePaise).coerceAtLeast(0)
                                order.copy(
                                    totalPaise = reducedTotal,
                                    subtotalPaise = (order.subtotalPaise - sub.originalPricePaise).coerceAtLeast(0),
                                    substitutionRequest = updatedSub
                                )
                            } else {
                                stillPending = true
                                order.copy(substitutionRequest = sub.copy(remainingSeconds = nextSec))
                            }
                        } else order
                    }
                }
                if (!stillPending) break
            }
        }
    }

    override suspend fun respondToSubstitution(orderId: String, approve: Boolean): Result<Order> {
        val target = _orders.value.firstOrNull { it.id == orderId }
            ?: return Result.failure(IllegalArgumentException("Order not found"))
        val sub = target.substitutionRequest
            ?: return Result.failure(IllegalStateException("No substitution pending"))
        substitutionTimerJob?.cancel()

        val updated = if (approve) {
            val delta = sub.substitutePricePaise - sub.originalPricePaise
            target.copy(
                subtotalPaise = (target.subtotalPaise + delta).coerceAtLeast(0),
                totalPaise = (target.totalPaise + delta).coerceAtLeast(0),
                substitutionRequest = sub.copy(decision = SubstitutionDecision.APPROVED)
            )
        } else {
            target.copy(
                subtotalPaise = (target.subtotalPaise - sub.originalPricePaise).coerceAtLeast(0),
                totalPaise = (target.totalPaise - sub.originalPricePaise).coerceAtLeast(0),
                substitutionRequest = sub.copy(decision = SubstitutionDecision.DECLINED)
            )
        }
        _orders.update { list -> list.map { if (it.id == orderId) updated else it } }
        return Result.success(updated)
    }

    override suspend fun seedTwoOpenOrdersForLimitTest() {
        val addr = addressRepo.selectedAddress.value ?: MockCatalogData.lakshmiAddress
        val now = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val open1 = Order(
            id = "SAS-${orderCounter++}",
            status = OrderStatus.PACKING,
            items = listOf(
                OrderItem("p_00123", "Aachi Turmeric Powder 100 g", "ஆச்சி மஞ்சள் தூள் 100 கி", "100 g", 1, 4500, 4500, false)
            ),
            mrpTotalPaise = 5000,
            subtotalPaise = 4500,
            savingsPaise = 500,
            deliveryFeePaise = 0,
            totalPaise = 4500,
            hasEstimatedItems = false,
            paymentMethod = PaymentMethod.COD,
            paymentState = PaymentState.PAY_ON_DELIVERY,
            addressSnapshot = addr,
            createdAtLabel = "Today • $now",
            statusHistory = listOf(
                StatusHistoryEntry(OrderStatus.NEW, now, "Order placed", "ஆர்டர் பதிவானது"),
                StatusHistoryEntry(OrderStatus.ACCEPTED, now, "Accepted", "ஏற்றுக்கொள்ளப்பட்டது"),
                StatusHistoryEntry(OrderStatus.PACKING, now, "Packing", "பேக்கிங் நடக்கிறது")
            )
        )
        val open2 = open1.copy(
            id = "SAS-${orderCounter++}",
            status = OrderStatus.NEW,
            statusHistory = listOf(StatusHistoryEntry(OrderStatus.NEW, now, "Order placed", "ஆர்டர் பதிவானது"))
        )
        _orders.update { listOf(open2, open1) + it.filterNot { o -> o.isOpen } }
    }

    override suspend fun resetOrdersForPreset(includeLakshmiPastOrder: Boolean) {
        substitutionTimerJob?.cancel()
        _orders.value = if (includeLakshmiPastOrder) {
            listOf(MockCatalogData.createLakshmiPastOrder())
        } else {
            emptyList()
        }
    }

    private data class Quad(val a: String, val b: String, val c: String, val d: String)
}

// ---------------------------------------------------------------------------
// 9. MockPaymentLauncher (UPI intent interface; zero proof/screenshot upload)
// ---------------------------------------------------------------------------
class MockPaymentLauncher : PaymentLauncher {
    override fun availableUpiApps(): List<PaymentLauncher.UpiAppOption> = listOf(
        PaymentLauncher.UpiAppOption("gpay", "Google Pay", 0xFF1A73E8),
        PaymentLauncher.UpiAppOption("phonepe", "PhonePe", 0xFF5F259F),
        PaymentLauncher.UpiAppOption("paytm", "Paytm UPI", 0xFF00BAF2),
        PaymentLauncher.UpiAppOption("bhim", "BHIM UPI", 0xFF00897B)
    )

    override fun createRequest(orderId: String, exactAmount: Money): PaymentLauncher.UpiIntentRequest =
        PaymentLauncher.UpiIntentRequest(
            orderId = orderId,
            merchantName = "Sri Amman Stores Super Market",
            merchantVpa = "sriammanstores.besant@upi",
            exactAmount = exactAmount
        )
}
