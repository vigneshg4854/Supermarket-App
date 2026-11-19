package com.example.agent

import androidx.appfunctions.AppFunctionSerializable

/** Available delivery or store pickup time slot. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AgentTimeSlot(
    /** Unique slot identifier used when placing an order. */
    val id: String,
    /** Human-readable English time slot label. */
    val labelEn: String,
    /** Human-readable Tamil time slot label. */
    val labelTa: String,
    /** True when this is the fastest express delivery or pickup slot. */
    val isExpress: Boolean
)

/** Store status, delivery rules, verification status, and available time slots. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class StoreStatusInfo(
    /** Store name in English. */
    val shopNameEn: String,
    /** Store name in Tamil. */
    val shopNameTa: String,
    /** Store phone number for customer support. */
    val phone: String,
    /** True when Sri Amman Stores is open and accepting orders now. */
    val isOpenNow: Boolean,
    /** Daily opening time label. */
    val openFrom: String,
    /** Daily closing time label. */
    val openTo: String,
    /** Maximum home delivery radius in kilometers. */
    val deliveryRadiusKm: Double,
    /** Minimum order amount formatted in rupees for free delivery. */
    val freeDeliveryMinRupees: String,
    /** True when the customer on this phone is already verified and signed in. */
    val customerVerified: Boolean,
    /** Verified customer display name. */
    val customerName: String,
    /** True when AI Assistant automatic ordering is enabled in app settings. */
    val agentOrderingEnabled: Boolean,
    /** Customer's saved default delivery address if available. */
    val savedDeliveryAddress: String,
    /** Available delivery or pickup time slots for the requested day. */
    val availableTimeSlots: List<AgentTimeSlot>
)

/** Grocery category with English and Tamil labels. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AgentCategory(
    /** Unique category identifier used to filter products. */
    val id: String,
    /** Category name in English. */
    val nameEn: String,
    /** Category name in Tamil. */
    val nameTa: String
)

/** Grocery product summary with pricing, savings, and stock status. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AgentProduct(
    /** Unique product identifier required when quoting or placing an order. */
    val id: String,
    /** Product name in English. */
    val nameEn: String,
    /** Product name in Tamil. */
    val nameTa: String,
    /** Category identifier this product belongs to. */
    val categoryId: String,
    /** Brand name. */
    val brand: String,
    /** Pack size or weighing step description. */
    val packSize: String,
    /** Current selling price formatted in Indian rupees. */
    val priceRupees: String,
    /** Current selling price in integer paise. */
    val pricePaise: Int,
    /** Original MRP formatted in rupees if discounted, otherwise empty. */
    val mrpRupees: String,
    /** True when available to order today. */
    val availableToday: Boolean,
    /** True when weighed fresh at the counter and price is estimated. */
    val isWeighedEstimated: Boolean
)

/** Line item specifying a product ID and quantity to quote or order. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AgentOrderLineInput(
    /** Product ID obtained from searchProducts. */
    val productId: String,
    /** Quantity of packs or weighing steps (minimum 1). */
    val quantity: Int
)

/** Priced item line returned in an order quote. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AgentQuoteLineSummary(
    /** Product ID. */
    val productId: String,
    /** Product name in English. */
    val nameEn: String,
    /** Product name in Tamil. */
    val nameTa: String,
    /** Quantity included in the quote. */
    val quantity: Int,
    /** Line subtotal formatted in Indian rupees. */
    val lineSubtotalRupees: String,
    /** True when available today. */
    val availableToday: Boolean
)

/** Complete server-computed cost breakdown for a requested basket. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AgentOrderQuote(
    /** Selected fulfillment mode: DELIVERY or PICKUP. */
    val fulfillmentType: String,
    /** Priced line items. */
    val lines: List<AgentQuoteLineSummary>,
    /** Subtotal before delivery fee formatted in rupees. */
    val subtotalRupees: String,
    /** Total MRP savings formatted in rupees. */
    val savingsRupees: String,
    /** Delivery fee formatted in rupees or FREE. */
    val deliveryFeeRupees: String,
    /** Final total payable formatted in rupees. */
    val grandTotalRupees: String,
    /** True when any loose weighed item has an estimated price. */
    val hasEstimatedWeighedItems: Boolean,
    /** True when the verified customer can place this order immediately. */
    val canOrderNow: Boolean,
    /** Reason why ordering is blocked if canOrderNow is false, otherwise empty. */
    val blockReason: String
)

/** Confirmation and tracking summary for an order. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AgentOrderSummary(
    /** Unique Sri Amman Stores order number (e.g., SAS-1043). */
    val orderId: String,
    /** Current order lifecycle status (NEW, ACCEPTED, PACKING, OUT_FOR_DELIVERY, DELIVERED, CANCELLED). */
    val status: String,
    /** Fulfillment method: DELIVERY or PICKUP. */
    val fulfillmentType: String,
    /** Scheduled delivery or pickup time window in English. */
    val scheduledTimeEn: String,
    /** Scheduled delivery or pickup time window in Tamil. */
    val scheduledTimeTa: String,
    /** Final total payable formatted in rupees. */
    val totalRupees: String,
    /** Selected payment method (COD or UPI_AT_DOOR). */
    val paymentMethod: String,
    /** Delivery address or Besant Nagar store pickup counter address. */
    val addressSummary: String,
    /** Number of distinct items in the order. */
    val itemCount: Int,
    /** True when this order was placed through an AI assistant. */
    val placedByAgent: Boolean
)
