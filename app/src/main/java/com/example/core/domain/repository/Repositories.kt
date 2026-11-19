package com.example.core.domain.repository

import com.example.core.model.*
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean repository & service interfaces so real backend / SDK implementations
 * can replace mocks via a single container flag without modifying any screen.
 */

interface AuthService {
    val session: StateFlow<AuthSession>
    val resendCooldownSeconds: StateFlow<Int>
    val isAuthServiceAvailable: StateFlow<Boolean>

    suspend fun requestOtp(phoneTenDigits: String): Result<Unit>
    suspend fun verifyOtp(phoneTenDigits: String, otp: String): OtpVerificationResult
    suspend fun setBlocked(blocked: Boolean)
    suspend fun setServiceUnavailable(unavailable: Boolean)
    suspend fun quickSignInPreset(phoneTenDigits: String, name: String)
    suspend fun logout()
    suspend fun deleteAccount()
}

interface CatalogRepository {
    val categories: StateFlow<List<Category>>
    val listedProducts: StateFlow<List<Product>>
    val recentSearches: StateFlow<List<String>>

    fun getProductsForCategory(
        categoryId: String?,
        sort: ProductSortOption,
        filter: ProductFilterState,
        query: String = ""
    ): List<Product>

    fun searchProducts(
        query: String,
        sort: ProductSortOption,
        filter: ProductFilterState
    ): List<Product>

    fun getProductById(productId: String): Product?
    fun getRelatedVariants(product: Product): List<Product>
    suspend fun addRecentSearch(query: String)
    suspend fun clearRecentSearches()

    // Experiment controls for testing live catalog changes
    suspend fun simulatePriceChange(productId: String, newPricePaise: Int)
    suspend fun simulateAvailabilityChange(productId: String, availableToday: Boolean)
    suspend fun resetCatalogOverrides()
}

interface BasketRepository {
    val summary: StateFlow<BasketSummary>

    suspend fun addOrIncrement(productId: String)
    suspend fun decrementOrRemove(productId: String)
    suspend fun setQuantity(productId: String, qty: Int)
    suspend fun updateItemNote(productId: String, note: String)
    suspend fun removeLine(productId: String)
    suspend fun removeUnavailableItems()
    suspend fun acceptPriceChanges()
    suspend fun saveForLater(productId: String)
    suspend fun moveToCart(productId: String)
    suspend fun removeFromSavedForLater(productId: String)
    suspend fun addBulkFromReorder(items: List<ReorderItemPreview>)
    suspend fun clearBasket()
}

interface AddressRepository {
    val addresses: StateFlow<List<Address>>
    val selectedAddress: StateFlow<Address?>

    fun checkRadius(lat: Double, lng: Double): RadiusCheckResult
    suspend fun saveAddress(address: Address): Result<Address>
    suspend fun selectAddress(addressId: String)
    suspend fun deleteAddress(addressId: String)
    suspend fun setAddressesForPreset(addresses: List<Address>)
    suspend fun clearAddresses()
}

interface ShopSettingsRepository {
    val settings: StateFlow<ShopSettings>
    val simulationMode: StateFlow<ScreenSimulationMode>

    suspend fun updateSettings(transform: (ShopSettings) -> ShopSettings)
    suspend fun setSimulationMode(mode: ScreenSimulationMode)
    suspend fun resetDefaults()
}

interface OrderRepository {
    val orders: StateFlow<List<Order>>
    val fulfillmentType: StateFlow<FulfillmentType>
    val checkoutQuote: StateFlow<CheckoutQuote>

    fun setFulfillmentType(type: FulfillmentType)
    fun getTimeSlots(type: FulfillmentType, day: ScheduleDay): List<TimeSlotOption>

    fun quoteItemsForAgent(
        items: List<AgentItemRequest>,
        fulfillmentType: FulfillmentType
    ): AgentQuoteResult

    suspend fun placeAgentOrder(
        items: List<AgentItemRequest>,
        fulfillmentType: FulfillmentType,
        scheduledTimeLabelEn: String,
        scheduledTimeLabelTa: String,
        paymentMethod: PaymentMethod,
        contactInfo: CheckoutContactInfo?,
        idempotencyKey: String,
        agentSourceName: String = "Mobile AI Assistant"
    ): Result<Order>

    fun buildReorderPreview(orderId: String): ReorderPreview?
    suspend fun placeOrder(
        paymentMethod: PaymentMethod,
        idempotencyKey: String,
        priceChangeConfirmed: Boolean,
        fulfillmentType: FulfillmentType = FulfillmentType.DELIVERY,
        scheduledTimeLabelEn: String = "Today • ASAP (30–45 mins)",
        scheduledTimeLabelTa: String = "இன்று • உடனடி (30–45 நிமிடம்)",
        contactInfo: CheckoutContactInfo? = null
    ): Result<Order>

    suspend fun confirmPayNowUpiSubmitted(orderId: String): Result<Order>
    suspend fun cancelOrder(orderId: String): Result<Order>
    suspend fun respondToSubstitution(orderId: String, approve: Boolean): Result<Order>

    // Demo / Simulation triggers
    suspend fun advanceOrderStatus(orderId: String)
    suspend fun triggerSubstitutionRequest(orderId: String)
    suspend fun seedTwoOpenOrdersForLimitTest()
    suspend fun resetOrdersForPreset(includeLakshmiPastOrder: Boolean)
}

interface MapPicker {
    val shopLocation: MapPinLocation
    val presetLocations: List<MapPinLocation>

    fun pinFromMapTap(xFraction: Float, yFraction: Float): MapPinLocation
    fun calculateDistanceKmFromShop(lat: Double, lng: Double): Double
}

interface PaymentLauncher {
    data class UpiAppOption(val id: String, val displayName: String, val accentHex: Long)
    data class UpiIntentRequest(
        val orderId: String,
        val merchantName: String,
        val merchantVpa: String,
        val exactAmount: Money
    )

    fun availableUpiApps(): List<UpiAppOption>
    fun createRequest(orderId: String, exactAmount: Money): UpiIntentRequest
}

interface PushService {
    val activeBanner: StateFlow<PushBannerMessage?>
    fun sendNotification(message: PushBannerMessage)
    fun dismissBanner()
}
