package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.agent.AgentToolExecutionResult
import com.example.core.model.*
import com.example.data.mock.AppContainer
import com.example.data.mock.MockCatalogData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

enum class BottomTab { HOME, CATEGORIES, CART, ORDERS, ACCOUNT }

sealed interface AppDestination {
    data object LanguageSplash : AppDestination
    data object Login : AppDestination
    data class AddressManager(val isOnboardingGate: Boolean = false) : AppDestination
    data class Main(val tab: BottomTab = BottomTab.HOME) : AppDestination
    data class CategoryPlp(val categoryId: String) : AppDestination
    data object Search : AppDestination
    data class ProductDetail(val productId: String) : AppDestination
    data object Basket : AppDestination
    data object Checkout : AppDestination
    data class UpiHandoff(val orderId: String) : AppDestination
    data class OrderDetail(val orderId: String, val justPlaced: Boolean = false) : AppDestination
    data object ShopInfoPolicy : AppDestination
    data object AgentConnect : AppDestination
}

data class AmmanUiState(
    val isInitialized: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val backStack: List<AppDestination> = listOf(AppDestination.LanguageSplash),
    val session: AuthSession = AuthSession(),
    val resendCooldownSeconds: Int = 0,
    val isAuthServiceAvailable: Boolean = true,
    val shopSettings: ShopSettings = MockCatalogData.defaultShopSettings,
    val simulationMode: ScreenSimulationMode = ScreenSimulationMode.NORMAL,
    val categories: List<Category> = emptyList(),
    val listedProducts: List<Product> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val basketSummary: BasketSummary = BasketSummary(
        lines = emptyList(),
        savedForLater = emptyList(),
        itemCount = 0,
        mrpTotal = Money.ZERO,
        subtotal = Money.ZERO,
        productSavings = Money.ZERO,
        deliveryFee = Money.ZERO,
        grandTotal = Money.ZERO,
        hasEstimatedItems = false,
        hasPriceChanges = false,
        hasUnavailableItems = false,
        belowMinimumShortfall = Money.ZERO,
        isBelowMinimumBlocked = false,
        freeDeliveryEligible = true
    ),
    val addresses: List<Address> = emptyList(),
    val selectedAddress: Address? = null,
    val orders: List<Order> = emptyList(),
    val checkoutQuote: CheckoutQuote = CheckoutQuote(
        summary = BasketSummary(
            lines = emptyList(), savedForLater = emptyList(), itemCount = 0,
            mrpTotal = Money.ZERO, subtotal = Money.ZERO, productSavings = Money.ZERO,
            deliveryFee = Money.ZERO, grandTotal = Money.ZERO, hasEstimatedItems = false,
            hasPriceChanges = false, hasUnavailableItems = false, belowMinimumShortfall = Money.ZERO,
            isBelowMinimumBlocked = false, freeDeliveryEligible = true
        ),
        selectedAddress = null,
        canPlaceOrder = false,
        blockingReason = CheckoutBlockReason.EMPTY_BASKET,
        requiresPriceReconfirmation = false,
        openOrdersCount = 0,
        maxOpenOrders = 2
    ),
    val pushBanner: PushBannerMessage? = null,
    val layoutMode: CatalogLayoutMode = CatalogLayoutMode.GRID,
    val sortOption: ProductSortOption = ProductSortOption.RELEVANCE,
    val filterState: ProductFilterState = ProductFilterState(),
    val selectedHomeCategoryId: String? = null,
    val homeSearchQuery: String = "",
    val activeProductSheetId: String? = null,
    val activeReorderPreview: ReorderPreview? = null,
    val showDemoControlsSheet: Boolean = false,
    val isSubmittingOrder: Boolean = false,
    val toastMessage: String? = null,
    val agentSettings: AgentAccessSettings = AgentAccessSettings(),
    val agentActivityLog: List<AgentActivityEntry> = emptyList(),
    val lastAgentSimResult: AgentToolExecutionResult? = null,
    val isRunningAgentSim: Boolean = false
) {
    val currentDestination: AppDestination
        get() = backStack.lastOrNull() ?: AppDestination.LanguageSplash

    val canOrderNow: Boolean
        get() {
            val s = shopSettings
            val addr = selectedAddress
            return !s.maintenanceMode &&
                simulationMode != ScreenSimulationMode.OFFLINE &&
                s.isOpenNow &&
                !s.paused &&
                !session.isBlocked &&
                (addr == null || addr.isWithinRadius)
        }
}

class AppViewModel(val container: AppContainer) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.EN)
    private val _isInitialized = MutableStateFlow(false)
    private val _backStack = MutableStateFlow<List<AppDestination>>(listOf(AppDestination.LanguageSplash))
    private val _layoutMode = MutableStateFlow(CatalogLayoutMode.GRID)
    private val _sortOption = MutableStateFlow(ProductSortOption.RELEVANCE)
    private val _filterState = MutableStateFlow(ProductFilterState())
    private val _selectedHomeCategoryId = MutableStateFlow<String?>(null)
    private val _homeSearchQuery = MutableStateFlow("")
    private val _activeProductSheetId = MutableStateFlow<String?>(null)
    private val _activeReorderPreview = MutableStateFlow<ReorderPreview?>(null)
    private val _showDemoControlsSheet = MutableStateFlow(false)
    private val _isSubmittingOrder = MutableStateFlow(false)
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _lastAgentSimResult = MutableStateFlow<AgentToolExecutionResult?>(null)
    private val _isRunningAgentSim = MutableStateFlow(false)

    private var activeCheckoutIdempotencyKey: String = UUID.randomUUID().toString()

    // Combine repository flows cleanly into a single immutable UI state
    private val coreDataFlow = combine(
        container.authService.session,
        container.authService.resendCooldownSeconds,
        container.authService.isAuthServiceAvailable,
        container.shopSettingsRepository.settings,
        container.shopSettingsRepository.simulationMode
    ) { session, cooldown, authAvail, settings, sim ->
        CoreSlice(session, cooldown, authAvail, settings, sim)
    }

    private val catalogBasketFlow = combine(
        container.catalogRepository.categories,
        container.catalogRepository.listedProducts,
        container.catalogRepository.recentSearches,
        container.basketRepository.summary,
        container.addressRepository.addresses
    ) { cats, prods, searches, basket, addrs ->
        CatalogBasketSlice(cats, prods, searches, basket, addrs)
    }

    private val orderPushFlow = combine(
        container.addressRepository.selectedAddress,
        container.orderRepository.orders,
        container.orderRepository.checkoutQuote,
        container.pushService.activeBanner
    ) { selAddr, orders, quote, push ->
        OrderPushSlice(selAddr, orders, quote, push)
    }

    private val localNavFlow = combine(
        _isInitialized,
        _language,
        _backStack,
        _layoutMode,
        _sortOption
    ) { init, lang, stack, layout, sort ->
        LocalNavSlice(init, lang, stack, layout, sort)
    }

    private val localUiFlow = combine(
        _filterState,
        combine(_selectedHomeCategoryId, _homeSearchQuery, _activeProductSheetId) { catId, query, sheetId ->
            Triple(catId, query, sheetId)
        },
        _activeReorderPreview,
        _showDemoControlsSheet,
        combine(_isSubmittingOrder, _toastMessage) { sub, toast -> sub to toast }
    ) { filter, (homeCatId, homeQuery, sheetId), reorder, demoSheet, (submitting, toast) ->
        LocalUiSlice(filter, homeCatId, homeQuery, sheetId, reorder, demoSheet, submitting, toast)
    }

    private val agentFlow = combine(
        container.agentOrchestrator.agentSettings,
        container.agentOrchestrator.activityLog,
        _lastAgentSimResult,
        _isRunningAgentSim
    ) { settings, log, simRes, simRunning ->
        AgentSlice(settings, log, simRes, simRunning)
    }

    val uiState: StateFlow<AmmanUiState> = combine(
        combine(coreDataFlow, catalogBasketFlow) { c, cb -> c to cb },
        orderPushFlow,
        localNavFlow,
        localUiFlow,
        agentFlow
    ) { (core, catBasket), ordPush, nav, ui, agent ->
        AmmanUiState(
            isInitialized = nav.isInitialized,
            language = nav.language,
            backStack = nav.backStack,
            session = core.session,
            resendCooldownSeconds = core.cooldown,
            isAuthServiceAvailable = core.authAvail,
            shopSettings = core.settings,
            simulationMode = core.simMode,
            categories = catBasket.categories,
            listedProducts = catBasket.listedProducts,
            recentSearches = catBasket.recentSearches,
            basketSummary = catBasket.basketSummary,
            addresses = catBasket.addresses,
            selectedAddress = ordPush.selectedAddress,
            orders = ordPush.orders,
            checkoutQuote = ordPush.checkoutQuote,
            pushBanner = ordPush.pushBanner,
            layoutMode = nav.layoutMode,
            sortOption = nav.sortOption,
            filterState = ui.filterState,
            selectedHomeCategoryId = ui.selectedHomeCategoryId,
            homeSearchQuery = ui.homeSearchQuery,
            activeProductSheetId = ui.activeProductSheetId,
            activeReorderPreview = ui.activeReorderPreview,
            showDemoControlsSheet = ui.showDemoControlsSheet,
            isSubmittingOrder = ui.isSubmittingOrder,
            toastMessage = ui.toastMessage,
            agentSettings = agent.settings,
            agentActivityLog = agent.activityLog,
            lastAgentSimResult = agent.lastSimResult,
            isRunningAgentSim = agent.isRunningSim
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AmmanUiState())

    init {
        viewModelScope.launch {
            val (savedLang, chosen) = container.persistence.loadLanguage()
            _language.value = savedLang
            val savedAuth = container.persistence.loadAuthSession()
            val (savedAddrs, _) = container.persistence.loadAddresses()

            if (!savedAuth.isSignedIn) {
                container.authService.quickSignInPreset("9840123456", "Lakshmi")
            }
            if (savedAddrs.isEmpty()) {
                container.addressRepository.setAddressesForPreset(
                    listOf(MockCatalogData.lakshmiAddress, MockCatalogData.outOfRadiusAddressExample)
                )
            }
            if (!chosen) {
                container.persistence.saveLanguage(savedLang, chosen = true)
            }

            _backStack.value = listOf(AppDestination.Main(BottomTab.HOME))
            _isInitialized.value = true
        }
    }

    // ---------------- Navigation ----------------
    fun navigateTo(dest: AppDestination) {
        if (dest is AppDestination.Checkout) {
            activeCheckoutIdempotencyKey = UUID.randomUUID().toString()
        }
        _backStack.update { stack ->
            if (stack.lastOrNull() == dest) stack else stack + dest
        }
    }

    fun replaceStack(dest: AppDestination) {
        _backStack.value = listOf(dest)
    }

    fun selectTab(tab: BottomTab) {
        if (tab == BottomTab.CART) {
            activeCheckoutIdempotencyKey = UUID.randomUUID().toString()
        }
        _backStack.value = listOf(AppDestination.Main(tab))
    }

    fun popBack(): Boolean {
        val current = _backStack.value
        if (current.size <= 1) return false
        _backStack.value = current.dropLast(1)
        return true
    }

    // ---------------- Language ----------------
    fun setLanguage(language: AppLanguage, finishSplash: Boolean = false) {
        _language.value = language
        viewModelScope.launch {
            container.persistence.saveLanguage(language, chosen = true)
            if (finishSplash) {
                val signedIn = container.authService.session.value.isSignedIn
                val hasAddress = container.addressRepository.addresses.value.isNotEmpty()
                val next = when {
                    !signedIn -> AppDestination.Login
                    !hasAddress -> AppDestination.AddressManager(isOnboardingGate = true)
                    else -> AppDestination.Main(BottomTab.HOME)
                }
                replaceStack(next)
            }
        }
    }

    fun toggleLanguageLive() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.TA else AppLanguage.EN
        setLanguage(next, finishSplash = false)
    }

    // ---------------- Auth ----------------
    suspend fun requestOtp(phone: String): Result<Unit> =
        container.authService.requestOtp(phone)

    suspend fun verifyOtp(phone: String, otp: String): OtpVerificationResult {
        val result = container.authService.verifyOtp(phone, otp)
        if (result is OtpVerificationResult.Success) {
            val hasAddress = container.addressRepository.addresses.value.isNotEmpty()
            if (hasAddress) {
                replaceStack(AppDestination.Main(BottomTab.HOME))
            } else {
                replaceStack(AppDestination.AddressManager(isOnboardingGate = true))
            }
        }
        return result
    }

    fun logout() {
        viewModelScope.launch {
            container.authService.logout()
            replaceStack(AppDestination.Login)
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            container.basketRepository.clearBasket()
            container.addressRepository.clearAddresses()
            container.authService.deleteAccount()
            replaceStack(AppDestination.Login)
        }
    }

    // ---------------- Address & Map Pin ----------------
    fun checkRadius(lat: Double, lng: Double): RadiusCheckResult =
        container.addressRepository.checkRadius(lat, lng)

    fun saveAddress(address: Address, finishOnboarding: Boolean) {
        viewModelScope.launch {
            val res = container.addressRepository.saveAddress(address)
            if (res.isSuccess && finishOnboarding) {
                replaceStack(AppDestination.Main(BottomTab.HOME))
            }
        }
    }

    fun selectAddress(addressId: String) {
        viewModelScope.launch { container.addressRepository.selectAddress(addressId) }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch { container.addressRepository.deleteAddress(addressId) }
    }

    // ---------------- Catalog & Search ----------------
    fun toggleLayoutMode() {
        _layoutMode.update {
            if (it == CatalogLayoutMode.GRID) CatalogLayoutMode.LIST else CatalogLayoutMode.GRID
        }
    }

    fun setSortOption(sort: ProductSortOption) {
        _sortOption.value = sort
    }

    fun setFilterState(filter: ProductFilterState) {
        _filterState.value = filter
    }

    fun selectHomeCategory(categoryId: String?) {
        _selectedHomeCategoryId.value = categoryId
    }

    fun updateHomeSearchQuery(query: String) {
        _homeSearchQuery.value = query
    }

    fun openProductDetailSheet(productId: String) {
        _activeProductSheetId.value = productId
    }

    fun dismissProductDetailSheet() {
        _activeProductSheetId.value = null
    }

    fun getFilteredProducts(categoryId: String?, query: String = ""): List<Product> =
        container.catalogRepository.getProductsForCategory(
            categoryId = categoryId,
            sort = _sortOption.value,
            filter = _filterState.value,
            query = query
        )

    fun searchProducts(query: String): List<Product> =
        container.catalogRepository.searchProducts(
            query = query,
            sort = _sortOption.value,
            filter = _filterState.value
        )

    fun recordRecentSearch(query: String) {
        viewModelScope.launch { container.catalogRepository.addRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { container.catalogRepository.clearRecentSearches() }
    }

    // ---------------- Basket ----------------
    fun addOrIncrement(productId: String) {
        viewModelScope.launch { container.basketRepository.addOrIncrement(productId) }
    }

    fun decrementOrRemove(productId: String) {
        viewModelScope.launch { container.basketRepository.decrementOrRemove(productId) }
    }

    fun setQuantity(productId: String, qty: Int) {
        viewModelScope.launch { container.basketRepository.setQuantity(productId, qty) }
    }

    fun updateItemNote(productId: String, note: String) {
        viewModelScope.launch { container.basketRepository.updateItemNote(productId, note) }
    }

    fun removeBasketLine(productId: String) {
        viewModelScope.launch { container.basketRepository.removeLine(productId) }
    }

    fun removeUnavailableFromBasket() {
        viewModelScope.launch { container.basketRepository.removeUnavailableItems() }
    }

    fun acceptBasketPriceChanges() {
        viewModelScope.launch { container.basketRepository.acceptPriceChanges() }
    }

    fun saveForLater(productId: String) {
        viewModelScope.launch { container.basketRepository.saveForLater(productId) }
    }

    fun moveToCart(productId: String) {
        viewModelScope.launch { container.basketRepository.moveToCart(productId) }
    }

    fun removeFromSavedForLater(productId: String) {
        viewModelScope.launch { container.basketRepository.removeFromSavedForLater(productId) }
    }

    // ---------------- Orders, Checkout, UPI, Reorder ----------------
    fun openReorderReview(orderId: String) {
        _activeReorderPreview.value = container.orderRepository.buildReorderPreview(orderId)
    }

    fun toggleReorderItemSelection(productId: String) {
        _activeReorderPreview.update { preview ->
            preview?.copy(
                items = preview.items.map { item ->
                    if (item.originalItem.productId == productId && item.isAvailable) {
                        item.copy(selectedToInclude = !item.selectedToInclude)
                    } else item
                }
            )
        }
    }

    fun dismissReorderReview() {
        _activeReorderPreview.value = null
    }

    fun confirmReorderSelection() {
        val preview = _activeReorderPreview.value ?: return
        viewModelScope.launch {
            container.basketRepository.addBulkFromReorder(preview.items)
            _activeReorderPreview.value = null
            navigateTo(AppDestination.Basket)
        }
    }

    fun setFulfillmentType(type: FulfillmentType) {
        container.orderRepository.setFulfillmentType(type)
    }

    fun getTimeSlots(type: FulfillmentType, day: ScheduleDay): List<TimeSlotOption> =
        container.orderRepository.getTimeSlots(type, day)

    fun submitOrder(
        paymentMethod: PaymentMethod,
        priceChangeConfirmed: Boolean,
        fulfillmentType: FulfillmentType = FulfillmentType.DELIVERY,
        scheduledTimeLabelEn: String = "Today • ASAP (30–45 mins)",
        scheduledTimeLabelTa: String = "இன்று • உடனடி (30–45 நிமிடம்)",
        contactInfo: CheckoutContactInfo? = null
    ) {
        if (_isSubmittingOrder.value) return // Duplicate-tap guard (FR-13)
        _isSubmittingOrder.value = true
        viewModelScope.launch {
            val result = container.orderRepository.placeOrder(
                paymentMethod = paymentMethod,
                idempotencyKey = activeCheckoutIdempotencyKey,
                priceChangeConfirmed = priceChangeConfirmed,
                fulfillmentType = fulfillmentType,
                scheduledTimeLabelEn = scheduledTimeLabelEn,
                scheduledTimeLabelTa = scheduledTimeLabelTa,
                contactInfo = contactInfo
            )
            _isSubmittingOrder.value = false
            result.onSuccess { order ->
                if (paymentMethod == PaymentMethod.PAY_NOW_UPI) {
                    _backStack.value = listOf(
                        AppDestination.Main(BottomTab.ORDERS),
                        AppDestination.UpiHandoff(order.id)
                    )
                } else {
                    _backStack.value = listOf(
                        AppDestination.Main(BottomTab.ORDERS),
                        AppDestination.OrderDetail(order.id, justPlaced = true)
                    )
                }
            }
        }
    }

    fun completeUpiHandoff(orderId: String) {
        viewModelScope.launch {
            container.orderRepository.confirmPayNowUpiSubmitted(orderId)
            _backStack.value = listOf(
                AppDestination.Main(BottomTab.ORDERS),
                AppDestination.OrderDetail(orderId, justPlaced = true)
            )
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            container.orderRepository.cancelOrder(orderId)
        }
    }

    fun advanceOrderStatus(orderId: String) {
        viewModelScope.launch {
            container.orderRepository.advanceOrderStatus(orderId)
        }
    }

    fun triggerSubstitutionOnLatestOpenOrder() {
        viewModelScope.launch {
            val openOrder = container.orderRepository.orders.value.firstOrNull { it.isOpen }
            if (openOrder != null) {
                container.orderRepository.triggerSubstitutionRequest(openOrder.id)
            }
        }
    }

    fun respondToSubstitution(orderId: String, approve: Boolean) {
        viewModelScope.launch {
            container.orderRepository.respondToSubstitution(orderId, approve)
        }
    }

    fun dismissPushBanner() {
        container.pushService.dismissBanner()
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // ---------------- Mobile AI Agent Access & Deep Links ----------------
    fun updateAgentSettings(transform: (AgentAccessSettings) -> AgentAccessSettings) {
        container.agentOrchestrator.updateSettings(transform)
    }

    fun runAgentSimulation(prompt: String) {
        if (prompt.isBlank() || _isRunningAgentSim.value) return
        _isRunningAgentSim.value = true
        viewModelScope.launch {
            val result = container.agentOrchestrator.runAssistantSimulation(prompt, _language.value)
            _lastAgentSimResult.value = result
            _isRunningAgentSim.value = false
        }
    }

    fun handleAgentDeepLink(uri: Uri) {
        viewModelScope.launch {
            val path = uri.path.orEmpty().trim('/').lowercase()
            when (path) {
                "search" -> {
                    val q = uri.getQueryParameter("q").orEmpty()
                    _homeSearchQuery.value = q
                    replaceStack(AppDestination.Main(BottomTab.HOME))
                }
                "checkout" -> {
                    val itemsParam = uri.getQueryParameter("items").orEmpty()
                    val fulfillmentParam = uri.getQueryParameter("fulfillment").orEmpty()
                    if (fulfillmentParam.equals("PICKUP", ignoreCase = true)) {
                        container.orderRepository.setFulfillmentType(FulfillmentType.PICKUP)
                    } else if (fulfillmentParam.equals("DELIVERY", ignoreCase = true)) {
                        container.orderRepository.setFulfillmentType(FulfillmentType.DELIVERY)
                    }
                    itemsParam.split(",").forEach { token ->
                        val parts = token.split(":")
                        val pid = parts.getOrNull(0)?.trim().orEmpty()
                        val qty = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 1
                        if (pid.isNotEmpty() && qty > 0) {
                            container.basketRepository.setQuantity(pid, qty)
                        }
                    }
                    _backStack.value = listOf(AppDestination.Main(BottomTab.HOME), AppDestination.Checkout)
                }
                "order" -> {
                    val orderId = uri.getQueryParameter("id").orEmpty()
                    if (orderId.isNotBlank()) {
                        _backStack.value = listOf(
                            AppDestination.Main(BottomTab.ORDERS),
                            AppDestination.OrderDetail(orderId)
                        )
                    } else {
                        selectTab(BottomTab.ORDERS)
                    }
                }
                "connect" -> {
                    _backStack.value = listOf(AppDestination.Main(BottomTab.ACCOUNT), AppDestination.AgentConnect)
                }
            }
        }
    }

    // ---------------- Demo / Experiment Controls ----------------
    fun setShowDemoControlsSheet(show: Boolean) {
        _showDemoControlsSheet.value = show
    }

    fun setSimulationMode(mode: ScreenSimulationMode) {
        viewModelScope.launch { container.shopSettingsRepository.setSimulationMode(mode) }
    }

    fun updateShopSettings(transform: (ShopSettings) -> ShopSettings) {
        viewModelScope.launch { container.shopSettingsRepository.updateSettings(transform) }
    }

    fun setCustomerBlocked(blocked: Boolean) {
        viewModelScope.launch { container.authService.setBlocked(blocked) }
    }

    fun simulatePriceChangeInBasket() {
        viewModelScope.launch {
            val firstLine = container.basketRepository.summary.value.lines.firstOrNull()
            val targetId = firstLine?.product?.id ?: "p_gold_winner_1l"
            val currentPrice = container.catalogRepository.getProductById(targetId)?.pricePaise ?: 14800
            container.catalogRepository.simulatePriceChange(targetId, currentPrice + 1200)
        }
    }

    fun simulateItemUnavailableInBasket() {
        viewModelScope.launch {
            val firstLine = container.basketRepository.summary.value.lines.firstOrNull()
            val targetId = firstLine?.product?.id ?: "p_00123"
            container.catalogRepository.simulateAvailabilityChange(targetId, false)
        }
    }

    fun seedTwoOpenOrders() {
        viewModelScope.launch { container.orderRepository.seedTwoOpenOrdersForLimitTest() }
    }

    /**
     * UJ-1 Lakshmi preset: Tamil language, signed in, saved Besant Nagar address,
     * past order with 2 unavailable items + 1 price-changed item ready for 1-tap Reorder!
     */
    fun launchJourneyLakshmiUj1() {
        viewModelScope.launch {
            container.shopSettingsRepository.resetDefaults()
            container.catalogRepository.resetCatalogOverrides()
            container.basketRepository.clearBasket()
            container.authService.quickSignInPreset("9840123456", "Lakshmi")
            container.addressRepository.setAddressesForPreset(
                listOf(MockCatalogData.lakshmiAddress, MockCatalogData.outOfRadiusAddressExample)
            )
            container.orderRepository.resetOrdersForPreset(includeLakshmiPastOrder = true)
            setLanguage(AppLanguage.TA, finishSplash = false)
            _showDemoControlsSheet.value = false
            replaceStack(AppDestination.Main(BottomTab.HOME))
        }
    }

    /**
     * UJ-2 Karthik preset: Fresh install experience (Language -> Login -> Address Pin),
     * Pay-Now UPI enabled so Karthik can test out-of-radius gate, search "arisi", and Pay-Now UPI!
     */
    fun launchJourneyKarthikUj2() {
        viewModelScope.launch {
            container.shopSettingsRepository.resetDefaults()
            container.shopSettingsRepository.updateSettings { it.copy(payNowUpiEnabled = true) }
            container.catalogRepository.resetCatalogOverrides()
            container.basketRepository.clearBasket()
            container.addressRepository.clearAddresses()
            container.orderRepository.resetOrdersForPreset(includeLakshmiPastOrder = false)
            container.authService.logout()
            setLanguage(AppLanguage.EN, finishSplash = false)
            _showDemoControlsSheet.value = false
            replaceStack(AppDestination.LanguageSplash)
        }
    }

    fun resetAllExperimentDefaults() {
        viewModelScope.launch {
            container.shopSettingsRepository.resetDefaults()
            container.catalogRepository.resetCatalogOverrides()
            container.authService.setBlocked(false)
            container.authService.setServiceUnavailable(false)
            container.orderRepository.resetOrdersForPreset(includeLakshmiPastOrder = true)
            _filterState.value = ProductFilterState()
            _sortOption.value = ProductSortOption.RELEVANCE
        }
    }

    private data class CoreSlice(
        val session: AuthSession,
        val cooldown: Int,
        val authAvail: Boolean,
        val settings: ShopSettings,
        val simMode: ScreenSimulationMode
    )

    private data class CatalogBasketSlice(
        val categories: List<Category>,
        val listedProducts: List<Product>,
        val recentSearches: List<String>,
        val basketSummary: BasketSummary,
        val addresses: List<Address>
    )

    private data class OrderPushSlice(
        val selectedAddress: Address?,
        val orders: List<Order>,
        val checkoutQuote: CheckoutQuote,
        val pushBanner: PushBannerMessage?
    )

    private data class LocalNavSlice(
        val isInitialized: Boolean,
        val language: AppLanguage,
        val backStack: List<AppDestination>,
        val layoutMode: CatalogLayoutMode,
        val sortOption: ProductSortOption
    )

    private data class LocalUiSlice(
        val filterState: ProductFilterState,
        val selectedHomeCategoryId: String?,
        val homeSearchQuery: String,
        val activeProductSheetId: String?,
        val activeReorderPreview: ReorderPreview?,
        val showDemoControlsSheet: Boolean,
        val isSubmittingOrder: Boolean,
        val toastMessage: String?
    )

    private data class AgentSlice(
        val settings: AgentAccessSettings,
        val activityLog: List<AgentActivityEntry>,
        val lastSimResult: AgentToolExecutionResult?,
        val isRunningSim: Boolean
    )

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = AppViewModel(container) as T
    }
}
