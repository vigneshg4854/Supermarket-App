package com.example.core.model

enum class AppLanguage(val code: String) {
    EN("en"),
    TA("ta")
}

enum class CatalogLayoutMode { GRID, LIST }

enum class ProductSortOption {
    RELEVANCE,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW
}

data class ProductFilterState(
    val inStockOnly: Boolean = false,
    val weighedOnly: Boolean = false,
    val offersOnly: Boolean = false
) {
    val activeCount: Int
        get() = listOf(inStockOnly, weighedOnly, offersOnly).count { it }
}

data class Category(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val sortOrder: Int,
    val iconKey: String
) {
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.TA) nameTa else nameEn
}

data class Product(
    val id: String,
    val nameEn: String,
    val nameTa: String? = null, // Optional: falls back to nameEn when null
    val categoryId: String,
    val brandEn: String,
    val packSize: String,
    val pricePaise: Int,
    val mrpPaise: Int? = null,
    val imageUrl: String? = null, // Many products have no photo initially
    val isWeighed: Boolean = false,
    val weighedStepGrams: Int = 250, // Only for weighed items
    val availableToday: Boolean = true,
    val listed: Boolean = true,
    val searchKeywords: List<String> = emptyList(), // Tamil + transliterated Tamil terms
    val variantGroupId: String? = null,
    val maxQtyPerOrder: Int = 10,
    val accentHex: Long = 0xFFDBEAFE
) {
    val price: Money get() = Money(pricePaise)
    val mrp: Money? get() = mrpPaise?.let { Money(it) }
    val hasSavings: Boolean get() = mrpPaise != null && mrpPaise > pricePaise
    val unitSavings: Money?
        get() = if (mrpPaise != null && mrpPaise > pricePaise) Money(mrpPaise - pricePaise) else null
    val discountPercent: Int?
        get() = if (mrpPaise != null && mrpPaise > pricePaise && mrpPaise > 0) {
            ((mrpPaise - pricePaise) * 100) / mrpPaise
        } else null

    fun estimatedPriceForSteps(steps: Int): Money = Money(pricePaise * steps)

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.TA && !nameTa.isNullOrBlank()) nameTa else nameEn

    fun secondaryName(language: AppLanguage): String? =
        if (language == AppLanguage.TA && !nameTa.isNullOrBlank()) nameEn else nameTa
}

data class BasketItem(
    val productId: String,
    val qty: Int, // For weighed items, number of steps (e.g. qty=2 with 250g step = 500g)
    val addedUnitPricePaise: Int, // Price snapshot when added to detect price changes
    val note: String = ""
)

data class ResolvedBasketLine(
    val item: BasketItem,
    val product: Product,
    val lineSubtotal: Money,
    val lineMrp: Money,
    val lineSavings: Money,
    val weightLabel: String?, // e.g., "500 g" or "1 kg" for weighed items
    val priceChanged: Boolean,
    val previousUnitPrice: Money,
    val isUnavailable: Boolean
)

/**
 * Always computed by BasketRepository (server-side contract). UI never computes totals.
 */
data class BasketSummary(
    val lines: List<ResolvedBasketLine>,
    val savedForLater: List<Product>,
    val itemCount: Int,
    val mrpTotal: Money,
    val subtotal: Money,
    val productSavings: Money,
    val deliveryFee: Money,
    val grandTotal: Money,
    val hasEstimatedItems: Boolean,
    val hasPriceChanges: Boolean,
    val hasUnavailableItems: Boolean,
    val belowMinimumShortfall: Money,
    val isBelowMinimumBlocked: Boolean,
    val freeDeliveryEligible: Boolean
)

data class MapPinLocation(
    val id: String,
    val labelEn: String,
    val labelTa: String,
    val areaEn: String,
    val areaTa: String,
    val lat: Double,
    val lng: Double,
    val mapXFraction: Float, // 0f..1f on Besant Nagar map canvas
    val mapYFraction: Float
)

data class RadiusCheckResult(
    val isWithinRadius: Boolean,
    val distanceKm: Double,
    val maxRadiusKm: Double
)

data class Address(
    val id: String,
    val label: String, // Home, Work, Parents, etc.
    val addressLine: String,
    val landmark: String,
    val contactPhone: String,
    val lat: Double,
    val lng: Double,
    val distanceKm: Double,
    val isWithinRadius: Boolean,
    val isDefault: Boolean = false
)

enum class BelowMinimumRule {
    FREE_ALL,
    CHARGE_FEE,
    BLOCK
}

data class ShopSettings(
    val nameEn: String,
    val nameTa: String,
    val areaEn: String,
    val areaTa: String,
    val phone: String,
    val openFrom: String,
    val openTo: String,
    val isOpenNow: Boolean,
    val paused: Boolean,
    val maintenanceMode: Boolean,
    val deliveryRadiusKm: Double,
    val freeDeliveryMinPaise: Int,
    val belowMinimumRule: BelowMinimumRule,
    val deliveryFeePaise: Int,
    val payNowUpiEnabled: Boolean,
    val maxOpenOrdersPerCustomer: Int,
    val substitutionTimeoutSeconds: Int,
    val codNoticeEn: String?,
    val codNoticeTa: String?
) {
    val freeDeliveryMin: Money get() = Money(freeDeliveryMinPaise)
    val deliveryFee: Money get() = Money(deliveryFeePaise)
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.TA) nameTa else nameEn
}

enum class PaymentMethod {
    COD,
    UPI_AT_DOOR,
    PAY_NOW_UPI
}

enum class PaymentState {
    PAY_ON_DELIVERY,
    PENDING_SHOP_CONFIRMATION,
    CONFIRMED,
    NOT_APPLICABLE
}

enum class OrderStatus {
    NEW,
    ACCEPTED,
    PACKING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}

data class OrderItem(
    val productId: String,
    val nameSnapshotEn: String,
    val nameSnapshotTa: String?,
    val packSize: String,
    val qty: Int,
    val unitPricePaise: Int,
    val lineTotalPaise: Int,
    val isWeighed: Boolean,
    val weightLabel: String? = null,
    val note: String = ""
) {
    val unitPrice: Money get() = Money(unitPricePaise)
    val lineTotal: Money get() = Money(lineTotalPaise)
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.TA && !nameSnapshotTa.isNullOrBlank()) nameSnapshotTa else nameSnapshotEn
}

data class StatusHistoryEntry(
    val status: OrderStatus,
    val timestampLabel: String,
    val noteEn: String,
    val noteTa: String
)

enum class SubstitutionDecision {
    PENDING,
    APPROVED,
    DECLINED,
    TIMED_OUT_REMOVED
}

data class SubstitutionRequest(
    val id: String,
    val orderId: String,
    val originalProductNameEn: String,
    val originalProductNameTa: String?,
    val originalPricePaise: Int,
    val substituteProductId: String,
    val substituteNameEn: String,
    val substituteNameTa: String?,
    val substitutePackSize: String,
    val substitutePricePaise: Int,
    val remainingSeconds: Int,
    val decision: SubstitutionDecision = SubstitutionDecision.PENDING
) {
    val originalPrice: Money get() = Money(originalPricePaise)
    val substitutePrice: Money get() = Money(substitutePricePaise)
    val priceDiff: Money get() = Money(substitutePricePaise - originalPricePaise)
}

enum class FulfillmentType {
    DELIVERY,
    PICKUP
}

enum class ScheduleDay {
    TODAY,
    TOMORROW
}

data class TimeSlotOption(
    val id: String,
    val labelEn: String,
    val labelTa: String,
    val subEn: String,
    val subTa: String,
    val isExpress: Boolean = false
) {
    fun displayLabel(language: AppLanguage): String =
        if (language == AppLanguage.TA) labelTa else labelEn

    fun displaySub(language: AppLanguage): String =
        if (language == AppLanguage.TA) subTa else subEn
}

data class CheckoutContactInfo(
    val fullName: String,
    val phoneNumber: String,
    val instructions: String = ""
) {
    val cleanPhone: String get() = phoneNumber.filter { it.isDigit() }
    val isNameValid: Boolean get() = fullName.trim().length >= 2
    val isPhoneValid: Boolean get() = cleanPhone.length == 10
    val isValid: Boolean get() = isNameValid && isPhoneValid
}

data class Order(
    val id: String,
    val status: OrderStatus,
    val items: List<OrderItem>,
    val mrpTotalPaise: Int,
    val subtotalPaise: Int,
    val savingsPaise: Int,
    val deliveryFeePaise: Int,
    val totalPaise: Int,
    val hasEstimatedItems: Boolean,
    val paymentMethod: PaymentMethod,
    val paymentState: PaymentState,
    val addressSnapshot: Address,
    val createdAtLabel: String,
    val statusHistory: List<StatusHistoryEntry>,
    val substitutionRequest: SubstitutionRequest? = null,
    val fulfillmentType: FulfillmentType = FulfillmentType.DELIVERY,
    val scheduledTimeLabelEn: String = "Today • ASAP (30–45 mins)",
    val scheduledTimeLabelTa: String = "இன்று • உடனடி (30–45 நிமிடம்)",
    val contactName: String = "",
    val contactPhone: String = "",
    val specialInstructions: String = "",
    val placedByAgent: Boolean = false,
    val agentSourceName: String? = null
) {
    val mrpTotal: Money get() = Money(mrpTotalPaise)
    val subtotal: Money get() = Money(subtotalPaise)
    val savings: Money get() = Money(savingsPaise)
    val deliveryFee: Money get() = Money(deliveryFeePaise)
    val total: Money get() = Money(totalPaise)
    val canCancel: Boolean get() = status == OrderStatus.NEW
    val isOpen: Boolean get() = status in listOf(
        OrderStatus.NEW, OrderStatus.ACCEPTED, OrderStatus.PACKING, OrderStatus.OUT_FOR_DELIVERY
    )

    fun displayScheduledTime(language: AppLanguage): String =
        if (language == AppLanguage.TA) scheduledTimeLabelTa else scheduledTimeLabelEn
}

data class CheckoutQuote(
    val summary: BasketSummary,
    val selectedAddress: Address?,
    val canPlaceOrder: Boolean,
    val blockingReason: CheckoutBlockReason?,
    val requiresPriceReconfirmation: Boolean,
    val openOrdersCount: Int,
    val maxOpenOrders: Int,
    val fulfillmentType: FulfillmentType = FulfillmentType.DELIVERY
)

enum class CheckoutBlockReason {
    OFFLINE,
    MAINTENANCE,
    SHOP_CLOSED,
    SHOP_PAUSED,
    CUSTOMER_BLOCKED,
    NO_ADDRESS,
    OUT_OF_RADIUS,
    EMPTY_BASKET,
    UNAVAILABLE_ITEMS,
    BELOW_MINIMUM_BLOCKED,
    TOO_MANY_OPEN_ORDERS
}

data class ReorderItemPreview(
    val originalItem: OrderItem,
    val currentProduct: Product?,
    val isAvailable: Boolean,
    val priceChanged: Boolean,
    val oldPrice: Money,
    val newPrice: Money,
    val selectedToInclude: Boolean
)

data class ReorderPreview(
    val sourceOrderId: String,
    val items: List<ReorderItemPreview>,
    val unavailableCount: Int,
    val priceChangedCount: Int
)

data class AuthSession(
    val isSignedIn: Boolean = false,
    val phoneNumber: String = "", // 10 digits without +91
    val customerName: String = "",
    val isBlocked: Boolean = false
)

sealed class OtpVerificationResult {
    data class Success(val session: AuthSession) : OtpVerificationResult()
    data class InvalidOtp(val remainingAttempts: Int) : OtpVerificationResult()
    data object TooManyAttempts : OtpVerificationResult()
    data object PhoneBlocked : OtpVerificationResult()
    data object ServiceUnavailable : OtpVerificationResult()
}

enum class ScreenSimulationMode {
    NORMAL,
    LOADING,
    ERROR,
    OFFLINE,
    EMPTY
}

data class PushBannerMessage(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val bodyEn: String,
    val bodyTa: String,
    val orderId: String? = null
)

enum class AgentConfirmationMode {
    /** Place orders automatically for verified customers (active default). */
    AUTO_PLACE,
    /** Extensible hook for future step-up confirmation (PIN, voice, or family approval). */
    REQUIRE_CONFIRMATION
}

data class AgentAccessSettings(
    val agentOrderingEnabled: Boolean = true,
    val maxAutoOrderPaise: Int? = 250000, // ₹2,500 default safety cap; null = unlimited
    val defaultFulfillmentType: FulfillmentType = FulfillmentType.DELIVERY,
    val defaultPaymentMethod: PaymentMethod = PaymentMethod.COD,
    val confirmationMode: AgentConfirmationMode = AgentConfirmationMode.AUTO_PLACE
) {
    val maxAutoOrderMoney: Money? get() = maxAutoOrderPaise?.let { Money(it) }
}

data class AgentItemRequest(
    val productId: String,
    val quantity: Int
)

data class AgentQuoteLine(
    val product: Product,
    val quantity: Int,
    val weightLabel: String?,
    val lineSubtotal: Money,
    val lineMrp: Money,
    val lineSavings: Money,
    val isAvailable: Boolean
)

data class AgentQuoteResult(
    val fulfillmentType: FulfillmentType,
    val lines: List<AgentQuoteLine>,
    val missingProductIds: List<String>,
    val unavailableProductIds: List<String>,
    val mrpTotal: Money,
    val subtotal: Money,
    val productSavings: Money,
    val deliveryFee: Money,
    val grandTotal: Money,
    val hasEstimatedItems: Boolean,
    val belowMinimumShortfall: Money,
    val isBelowMinimumBlocked: Boolean,
    val canOrderNow: Boolean,
    val blockReason: String?
)

data class AgentActivityEntry(
    val id: String,
    val timestampLabel: String,
    val toolName: String,
    val summaryEn: String,
    val summaryTa: String,
    val success: Boolean,
    val orderId: String? = null
)
