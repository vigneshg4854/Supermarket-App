package com.example.agent

import androidx.appfunctions.AppFunctionContext
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.service.AppFunction
import com.example.core.model.FulfillmentType
import com.example.core.model.Order
import com.example.core.model.PaymentMethod
import com.example.core.model.Product
import com.example.core.model.ScheduleDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Official Android Jetpack AppFunctions tool provider exposing Sri Amman Stores capabilities
 * to mobile AI assistants (such as Gemini on Android 16+).
 */
class AmmanAppFunctions(
    private val orchestrator: AgentOrchestrator
) {

    /**
     * Checks whether Sri Amman Stores is open, verifies if the customer on this phone is
     * signed in and ready for AI ordering, and returns delivery/pickup rules and time slots.
     *
     * @param appFunctionContext Platform AppFunction execution context.
     * @param fulfillmentType Optional fulfillment mode: DELIVERY or PICKUP.
     * @param day Optional schedule day: TODAY or TOMORROW.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getStoreStatusAndDeliveryInfo(
        appFunctionContext: AppFunctionContext,
        fulfillmentType: String? = null,
        day: String? = null
    ): StoreStatusInfo = withContext(Dispatchers.IO) {
        val fType = parseFulfillment(fulfillmentType)
        val sDay = parseDay(day)
        val json = orchestrator.getStoreStatusAndDeliveryInfo(fType, sDay)
        val slotsArray = json.getJSONArray("timeSlots")
        val slots = buildList {
            for (i in 0 until slotsArray.length()) {
                val obj = slotsArray.getJSONObject(i)
                add(
                    AgentTimeSlot(
                        id = obj.getString("id"),
                        labelEn = obj.getString("labelEn"),
                        labelTa = obj.getString("labelTa"),
                        isExpress = obj.getBoolean("isExpress")
                    )
                )
            }
        }
        StoreStatusInfo(
            shopNameEn = json.getString("shopNameEn"),
            shopNameTa = json.getString("shopNameTa"),
            phone = json.getString("phone"),
            isOpenNow = json.getBoolean("isOpenNow"),
            openFrom = json.getString("openFrom"),
            openTo = json.getString("openTo"),
            deliveryRadiusKm = json.getDouble("deliveryRadiusKm"),
            freeDeliveryMinRupees = json.getString("freeDeliveryMinRupees"),
            customerVerified = json.getBoolean("customerVerified"),
            customerName = json.getString("customerName"),
            agentOrderingEnabled = json.getBoolean("agentOrderingEnabled"),
            savedDeliveryAddress = json.getString("savedAddress"),
            availableTimeSlots = slots
        )
    }

    /**
     * Lists all grocery categories available at Sri Amman Stores with English and Tamil names.
     *
     * @param appFunctionContext Platform AppFunction execution context.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun listCategories(
        appFunctionContext: AppFunctionContext
    ): List<AgentCategory> = withContext(Dispatchers.IO) {
        orchestrator.listCategories().map { c ->
            AgentCategory(id = c.id, nameEn = c.nameEn, nameTa = c.nameTa)
        }
    }

    /**
     * Searches Sri Amman Stores products by English name, Tamil script, Tanglish keywords
     * (such as arisi, paruppu, manjal, ennai), brand, or category ID, returning live prices
     * and availability.
     *
     * @param appFunctionContext Platform AppFunction execution context.
     * @param query Optional product search text in English, Tamil, or Tanglish.
     * @param categoryId Optional category ID from listCategories.
     * @param inStockOnly Optional flag; true to return only items available today.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun searchProducts(
        appFunctionContext: AppFunctionContext,
        query: String? = null,
        categoryId: String? = null,
        inStockOnly: Boolean? = null
    ): List<AgentProduct> = withContext(Dispatchers.IO) {
        orchestrator.searchProducts(
            query = query.orEmpty(),
            categoryId = categoryId,
            inStockOnly = inStockOnly ?: false
        ).map { it.toAgentProduct() }
    }

    /**
     * Calculates an exact itemized price quote including MRP savings, delivery fee (or FREE
     * store pickup), and grand total so the AI assistant can share the exact cost in chat
     * before placing an order.
     *
     * @param appFunctionContext Platform AppFunction execution context.
     * @param items List of product IDs and quantities to price.
     * @param fulfillmentType Optional fulfillment mode: DELIVERY or PICKUP.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getOrderQuote(
        appFunctionContext: AppFunctionContext,
        items: List<AgentOrderLineInput>,
        fulfillmentType: String? = null
    ): AgentOrderQuote = withContext(Dispatchers.IO) {
        if (items.isEmpty()) {
            throw AppFunctionInvalidArgumentException("At least one product item is required for a quote.")
        }
        val requests = items.map { com.example.core.model.AgentItemRequest(it.productId, it.quantity) }
        val quote = orchestrator.getOrderQuote(requests, parseFulfillment(fulfillmentType))
        AgentOrderQuote(
            fulfillmentType = quote.fulfillmentType.name,
            lines = quote.lines.map { line ->
                AgentQuoteLineSummary(
                    productId = line.product.id,
                    nameEn = line.product.nameEn,
                    nameTa = line.product.nameTa ?: line.product.nameEn,
                    quantity = line.quantity,
                    lineSubtotalRupees = line.lineSubtotal.formatRupees(),
                    availableToday = line.isAvailable
                )
            },
            subtotalRupees = quote.subtotal.formatRupees(),
            savingsRupees = quote.productSavings.formatRupees(),
            deliveryFeeRupees = if (quote.deliveryFee.isZero) "FREE" else quote.deliveryFee.formatRupees(),
            grandTotalRupees = quote.grandTotal.formatRupees(),
            hasEstimatedWeighedItems = quote.hasEstimatedItems,
            canOrderNow = quote.canOrderNow,
            blockReason = quote.blockReason ?: ""
        )
    }

    /**
     * Automatically places a grocery order for an already-verified signed-in customer at
     * Sri Amman Stores using their saved delivery address or Besant Nagar store pickup.
     *
     * @param appFunctionContext Platform AppFunction execution context.
     * @param items List of product IDs and quantities to order.
     * @param fulfillmentType Optional fulfillment mode: DELIVERY or PICKUP.
     * @param day Optional schedule day: TODAY or TOMORROW.
     * @param slotId Optional time slot ID from getStoreStatusAndDeliveryInfo.
     * @param paymentMethod Optional payment mode: COD or UPI_AT_DOOR.
     * @param instructions Optional delivery or pickup note for the shopkeeper.
     * @param idempotencyKey Optional unique request key to prevent duplicate orders.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun placeOrderForVerifiedCustomer(
        appFunctionContext: AppFunctionContext,
        items: List<AgentOrderLineInput>,
        fulfillmentType: String? = null,
        day: String? = null,
        slotId: String? = null,
        paymentMethod: String? = null,
        instructions: String? = null,
        idempotencyKey: String? = null
    ): AgentOrderSummary = withContext(Dispatchers.IO) {
        if (items.isEmpty()) {
            throw AppFunctionInvalidArgumentException("Please provide at least one item to order.")
        }
        val requests = items.map { com.example.core.model.AgentItemRequest(it.productId, it.quantity) }
        val result = orchestrator.placeOrderForVerifiedCustomer(
            items = requests,
            fulfillmentType = fulfillmentType?.let(::parseFulfillment),
            day = parseDay(day),
            slotId = slotId,
            paymentMethod = paymentMethod?.let(::parsePayment),
            instructions = instructions.orEmpty(),
            idempotencyKey = idempotencyKey,
            agentSourceName = "Mobile AI Assistant"
        )
        val order = result.getOrElse { err ->
            throw AppFunctionInvalidArgumentException(err.message ?: "Unable to place order.")
        }
        order.toAgentOrderSummary()
    }

    /**
     * Retrieves active and recent orders for the verified customer, or looks up a specific
     * order by ID to report live delivery or pickup tracking status.
     *
     * @param appFunctionContext Platform AppFunction execution context.
     * @param orderId Optional order ID such as SAS-1043. Leave empty to list recent orders.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getOrderStatusAndHistory(
        appFunctionContext: AppFunctionContext,
        orderId: String? = null
    ): List<AgentOrderSummary> = withContext(Dispatchers.IO) {
        val orders = orchestrator.getOrderStatusAndHistory(orderId)
        if (!orderId.isNullOrBlank() && orders.isEmpty()) {
            throw AppFunctionElementNotFoundException("No order found with ID $orderId")
        }
        orders.map { it.toAgentOrderSummary() }
    }

    /**
     * Repeats the customer's most recent delivered order using currently available items.
     *
     * @param appFunctionContext Platform AppFunction execution context.
     * @param fulfillmentType Optional fulfillment mode: DELIVERY or PICKUP.
     * @param paymentMethod Optional payment mode: COD or UPI_AT_DOOR.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun reorderLastOrder(
        appFunctionContext: AppFunctionContext,
        fulfillmentType: String? = null,
        paymentMethod: String? = null
    ): AgentOrderSummary = withContext(Dispatchers.IO) {
        val result = orchestrator.reorderLastOrder(
            autoPlace = true,
            fulfillmentType = fulfillmentType?.let(::parseFulfillment),
            paymentMethod = paymentMethod?.let(::parsePayment),
            agentSourceName = "Mobile AI Assistant"
        )
        val (_, order) = result.getOrElse { err ->
            throw AppFunctionInvalidArgumentException(err.message ?: "Could not reorder last basket.")
        }
        order?.toAgentOrderSummary()
            ?: throw AppFunctionElementNotFoundException("Could not create repeat order.")
    }

    private fun Product.toAgentProduct() = AgentProduct(
        id = id,
        nameEn = nameEn,
        nameTa = nameTa ?: nameEn,
        categoryId = categoryId,
        brand = brandEn,
        packSize = packSize,
        priceRupees = price.formatRupees(),
        pricePaise = pricePaise,
        mrpRupees = mrp?.formatRupees() ?: "",
        availableToday = availableToday,
        isWeighedEstimated = isWeighed
    )

    private fun Order.toAgentOrderSummary() = AgentOrderSummary(
        orderId = id,
        status = status.name,
        fulfillmentType = fulfillmentType.name,
        scheduledTimeEn = scheduledTimeLabelEn,
        scheduledTimeTa = scheduledTimeLabelTa,
        totalRupees = total.formatRupees(),
        paymentMethod = paymentMethod.name,
        addressSummary = addressSnapshot.addressLine,
        itemCount = items.size,
        placedByAgent = placedByAgent
    )

    private fun parseFulfillment(raw: String?): FulfillmentType =
        if (raw.equals("PICKUP", ignoreCase = true)) FulfillmentType.PICKUP else FulfillmentType.DELIVERY

    private fun parseDay(raw: String?): ScheduleDay =
        if (raw.equals("TOMORROW", ignoreCase = true)) ScheduleDay.TOMORROW else ScheduleDay.TODAY

    private fun parsePayment(raw: String?): PaymentMethod = when (raw?.uppercase(Locale.ROOT)) {
        "UPI_AT_DOOR" -> PaymentMethod.UPI_AT_DOOR
        "PAY_NOW_UPI" -> PaymentMethod.PAY_NOW_UPI
        else -> PaymentMethod.COD
    }
}
