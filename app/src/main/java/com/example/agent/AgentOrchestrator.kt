package com.example.agent

import android.content.Context
import android.os.Build
import com.example.core.domain.repository.*
import com.example.core.model.*
import com.example.data.mock.LocalPersistence
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Extensible confirmation policy hook.
 * Currently defaults to AUTO_PLACE for already-verified customers so mobile AI assistants
 * can complete orders directly, while keeping a clean seam for future step-up confirmation
 * (voice confirm, PIN, biometric, or family approval).
 */
sealed class ConfirmationDecision {
    data object Proceed : ConfirmationDecision()
    data class RequireStepUp(val reasonEn: String, val reasonTa: String) : ConfirmationDecision()
}

interface OrderConfirmationPolicy {
    fun evaluate(
        quote: AgentQuoteResult,
        settings: AgentAccessSettings,
        session: AuthSession
    ): ConfirmationDecision
}

class DefaultOrderConfirmationPolicy : OrderConfirmationPolicy {
    override fun evaluate(
        quote: AgentQuoteResult,
        settings: AgentAccessSettings,
        session: AuthSession
    ): ConfirmationDecision {
        return when (settings.confirmationMode) {
            AgentConfirmationMode.AUTO_PLACE -> ConfirmationDecision.Proceed
            AgentConfirmationMode.REQUIRE_CONFIRMATION -> ConfirmationDecision.RequireStepUp(
                reasonEn = "Step-up confirmation is enabled. Please confirm this ${quote.grandTotal.formatRupees()} order inside Sri Amman Stores.",
                reasonTa = "கூடுதல் உறுதிப்படுத்தல் இயக்கப்பட்டுள்ளது. ${quote.grandTotal.formatRupees()} ஆர்டரை ஸ்ரீ அம்மன் ஸ்டோர்ஸ் செயலியில் உறுதிப்படுத்தவும்."
            )
        }
    }
}

data class AgentToolExecutionResult(
    val toolName: String,
    val success: Boolean,
    val replyEn: String,
    val replyTa: String,
    val jsonPayload: String,
    val placedOrderId: String? = null
)

/**
 * Single domain orchestrator shared by:
 * 1. Android Jetpack AppFunctions (Gemini & OS agents on Android 16+)
 * 2. Deep Links & Explicit Android Agent Intents (API 24+)
 * 3. In-app Live Mobile AI Assistant Simulator
 */
class AgentOrchestrator(
    private val appContext: Context,
    private val persistence: LocalPersistence,
    private val authService: AuthService,
    private val catalogRepository: CatalogRepository,
    private val addressRepository: AddressRepository,
    private val shopSettingsRepository: ShopSettingsRepository,
    private val orderRepository: OrderRepository,
    private val scope: CoroutineScope,
    private val confirmationPolicy: OrderConfirmationPolicy = DefaultOrderConfirmationPolicy()
) {
    private val _agentSettings = MutableStateFlow(AgentAccessSettings())
    val agentSettings: StateFlow<AgentAccessSettings> = _agentSettings.asStateFlow()

    private val _activityLog = MutableStateFlow<List<AgentActivityEntry>>(emptyList())
    val activityLog: StateFlow<List<AgentActivityEntry>> = _activityLog.asStateFlow()

    init {
        scope.launch {
            val loaded = persistence.loadAgentSettings()
            _agentSettings.value = loaded
            syncAppFunctionRuntimeAvailability(loaded.agentOrderingEnabled)
        }
    }

    fun updateSettings(transform: (AgentAccessSettings) -> AgentAccessSettings) {
        val updated = transform(_agentSettings.value)
        _agentSettings.value = updated
        scope.launch {
            persistence.saveAgentSettings(updated)
            syncAppFunctionRuntimeAvailability(updated.agentOrderingEnabled)
        }
    }

    private fun syncAppFunctionRuntimeAvailability(enabled: Boolean) {
        if (Build.VERSION.SDK_INT < 36) return
        // Best-effort runtime sync with Android 16 AppFunctionManager when available.
        runCatching {
            val managerClass = Class.forName("androidx.appfunctions.AppFunctionManagerCompat")
            val getInstance = managerClass.getMethod("getInstance", Context::class.java)
            val manager = getInstance.invoke(null, appContext)
            if (manager != null) {
                val idsClass = Class.forName("com.example.agent.AmmanAppFunctionsIds")
                val placeOrderId = idsClass.getField("PLACE_ORDER_FOR_VERIFIED_CUSTOMER_ID").get(null) as? String
                val stateVal = if (enabled) 1 else 2
                if (placeOrderId != null) {
                    val setMethod = managerClass.getMethod(
                        "setAppFunctionEnabled",
                        String::class.java,
                        Int::class.javaPrimitiveType
                    )
                    setMethod.invoke(manager, placeOrderId, stateVal)
                }
            }
        }
    }

    private fun recordActivity(
        toolName: String,
        summaryEn: String,
        summaryTa: String,
        success: Boolean,
        orderId: String? = null
    ) {
        val now = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val entry = AgentActivityEntry(
            id = "act_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
            timestampLabel = now,
            toolName = toolName,
            summaryEn = summaryEn,
            summaryTa = summaryTa,
            success = success,
            orderId = orderId
        )
        _activityLog.update { (listOf(entry) + it).take(20) }
    }

    // -------------------------------------------------------------------------
    // Core Agent Capabilities
    // -------------------------------------------------------------------------

    fun getStoreStatusAndDeliveryInfo(
        fulfillmentType: FulfillmentType = _agentSettings.value.defaultFulfillmentType,
        day: ScheduleDay = ScheduleDay.TODAY
    ): JSONObject {
        val shop = shopSettingsRepository.settings.value
        val session = authService.session.value
        val addr = addressRepository.selectedAddress.value
        val slots = orderRepository.getTimeSlots(fulfillmentType, day)

        recordActivity(
            toolName = "getStoreStatusAndDeliveryInfo",
            summaryEn = "Checked store hours & ${slots.size} ${fulfillmentType.name.lowercase()} slots",
            summaryTa = "கடை நேரம் & ${slots.size} நேர இடைவெளிகளை சரிபார்த்தது",
            success = true
        )

        return JSONObject().apply {
            put("shopNameEn", shop.nameEn)
            put("shopNameTa", shop.nameTa)
            put("areaEn", shop.areaEn)
            put("areaTa", shop.areaTa)
            put("phone", shop.phone)
            put("isOpenNow", shop.isOpenNow && !shop.paused && !shop.maintenanceMode)
            put("openFrom", shop.openFrom)
            put("openTo", shop.openTo)
            put("deliveryRadiusKm", shop.deliveryRadiusKm)
            put("freeDeliveryMinRupees", shop.freeDeliveryMin.formatRupees())
            put("deliveryFeeRupees", shop.deliveryFee.formatRupees())
            put("customerVerified", session.isSignedIn && !session.isBlocked)
            put("customerName", session.customerName)
            put("agentOrderingEnabled", _agentSettings.value.agentOrderingEnabled)
            put("savedAddress", addr?.addressLine ?: "")
            put("savedAddressWithinRadius", addr?.isWithinRadius ?: false)
            put("fulfillmentType", fulfillmentType.name)
            put("day", day.name)
            put(
                "timeSlots",
                JSONArray().apply {
                    slots.forEach { slot ->
                        put(
                            JSONObject().apply {
                                put("id", slot.id)
                                put("labelEn", slot.labelEn)
                                put("labelTa", slot.labelTa)
                                put("isExpress", slot.isExpress)
                            }
                        )
                    }
                }
            )
        }
    }

    fun listCategories(): List<Category> {
        val cats = catalogRepository.categories.value
        recordActivity(
            toolName = "listCategories",
            summaryEn = "Listed ${cats.size} grocery categories",
            summaryTa = "${cats.size} மளிகை பிரிவுகளைப் பெற்றது",
            success = true
        )
        return cats
    }

    fun searchProducts(
        query: String = "",
        categoryId: String? = null,
        inStockOnly: Boolean = false
    ): List<Product> {
        val filter = ProductFilterState(inStockOnly = inStockOnly)
        val results = catalogRepository.getProductsForCategory(
            categoryId = categoryId?.takeIf { it.isNotBlank() },
            sort = ProductSortOption.RELEVANCE,
            filter = filter,
            query = query
        )
        recordActivity(
            toolName = "searchProducts",
            summaryEn = "Searched '${query.ifBlank { "all" }}' → ${results.size} items",
            summaryTa = "'${query.ifBlank { "அனைத்தும்" }}' தேடல் → ${results.size} பொருட்கள்",
            success = true
        )
        return results
    }

    fun getOrderQuote(
        items: List<AgentItemRequest>,
        fulfillmentType: FulfillmentType = _agentSettings.value.defaultFulfillmentType
    ): AgentQuoteResult {
        val quote = orderRepository.quoteItemsForAgent(items, fulfillmentType)
        recordActivity(
            toolName = "getOrderQuote",
            summaryEn = "Quoted ${quote.lines.size} items (${quote.grandTotal.formatRupees()})",
            summaryTa = "${quote.lines.size} பொருட்கள் விலை மதிப்பீடு (${quote.grandTotal.formatRupees()})",
            success = quote.lines.isNotEmpty()
        )
        return quote
    }

    suspend fun placeOrderForVerifiedCustomer(
        items: List<AgentItemRequest>,
        fulfillmentType: FulfillmentType? = null,
        day: ScheduleDay = ScheduleDay.TODAY,
        slotId: String? = null,
        paymentMethod: PaymentMethod? = null,
        instructions: String = "",
        idempotencyKey: String? = null,
        agentSourceName: String = "Mobile AI Assistant"
    ): Result<Order> {
        val settings = _agentSettings.value
        val session = authService.session.value

        if (!session.isSignedIn) {
            val msg = "Customer account is not verified/signed in on this phone yet."
            recordActivity("placeOrderForVerifiedCustomer", msg, "வாடிக்கையாளர் கணக்கு இன்னும் சரிபார்க்கப்படவில்லை.", false)
            return Result.failure(IllegalStateException(msg))
        }
        if (session.isBlocked) {
            val msg = "Ordering is currently paused for this phone number. Please call the shop."
            recordActivity("placeOrderForVerifiedCustomer", msg, "இந்த எண்ணுக்கு ஆர்டர் நிறுத்தப்பட்டுள்ளது.", false)
            return Result.failure(IllegalStateException(msg))
        }
        if (!settings.agentOrderingEnabled) {
            val msg = "AI Assistant automatic ordering is currently turned off in Sri Amman Stores Account settings."
            recordActivity("placeOrderForVerifiedCustomer", msg, "AI உதவியாளர் ஆர்டர் அமைப்பு நிறுத்தப்பட்டுள்ளது.", false)
            return Result.failure(IllegalStateException(msg))
        }

        val resolvedFulfillment = fulfillmentType ?: settings.defaultFulfillmentType
        val resolvedPayment = paymentMethod ?: settings.defaultPaymentMethod
        val quote = orderRepository.quoteItemsForAgent(items, resolvedFulfillment)
        if (!quote.canOrderNow) {
            val reason = quote.blockReason ?: "Order cannot be placed right now."
            recordActivity("placeOrderForVerifiedCustomer", reason, reason, false)
            return Result.failure(IllegalStateException(reason))
        }

        val capPaise = settings.maxAutoOrderPaise
        if (capPaise != null && quote.grandTotal.paise > capPaise) {
            val msg = "Order total ${quote.grandTotal.formatRupees()} exceeds the configured AI auto-order limit of ${Money(capPaise).formatRupees()}."
            recordActivity(
                "placeOrderForVerifiedCustomer",
                msg,
                "ஆர்டர் தொகை ${quote.grandTotal.formatRupees()} வரம்பை (${Money(capPaise).formatRupees()}) மீறுகிறது.",
                false
            )
            return Result.failure(IllegalStateException(msg))
        }

        when (val decision = confirmationPolicy.evaluate(quote, settings, session)) {
            is ConfirmationDecision.Proceed -> Unit
            is ConfirmationDecision.RequireStepUp -> {
                recordActivity("placeOrderForVerifiedCustomer", decision.reasonEn, decision.reasonTa, false)
                return Result.failure(IllegalStateException(decision.reasonEn))
            }
        }

        val slots = orderRepository.getTimeSlots(resolvedFulfillment, day)
        val chosenSlot = slots.firstOrNull { it.id == slotId } ?: slots.first()
        val dayEn = if (day == ScheduleDay.TODAY) "Today" else "Tomorrow"
        val dayTa = if (day == ScheduleDay.TODAY) "இன்று" else "நாளை"
        val slotEn = "$dayEn • ${chosenSlot.labelEn}"
        val slotTa = "$dayTa • ${chosenSlot.labelTa}"

        val addr = addressRepository.selectedAddress.value
        val contact = CheckoutContactInfo(
            fullName = session.customerName.ifBlank { "Verified Customer" },
            phoneNumber = (addr?.contactPhone ?: session.phoneNumber).filter { it.isDigit() },
            instructions = instructions
        )

        val result = orderRepository.placeAgentOrder(
            items = items,
            fulfillmentType = resolvedFulfillment,
            scheduledTimeLabelEn = slotEn,
            scheduledTimeLabelTa = slotTa,
            paymentMethod = resolvedPayment,
            contactInfo = contact,
            idempotencyKey = idempotencyKey?.takeIf { it.isNotBlank() } ?: "agent_${UUID.randomUUID()}",
            agentSourceName = agentSourceName
        )

        result.onSuccess { order ->
            recordActivity(
                toolName = "placeOrderForVerifiedCustomer",
                summaryEn = "Placed Order #${order.id} • ${order.total.formatRupees()} (${resolvedFulfillment.name.lowercase()})",
                summaryTa = "ஆர்டர் #${order.id} பதிவானது • ${order.total.formatRupees()}",
                success = true,
                orderId = order.id
            )
        }.onFailure { err ->
            recordActivity(
                toolName = "placeOrderForVerifiedCustomer",
                summaryEn = err.message ?: "Order failed",
                summaryTa = err.message ?: "ஆர்டர் தோல்வியடைந்தது",
                success = false
            )
        }
        return result
    }

    fun getOrderStatusAndHistory(orderId: String? = null): List<Order> {
        val all = orderRepository.orders.value
        val matched = if (orderId.isNullOrBlank()) all else all.filter { it.id.equals(orderId, ignoreCase = true) }
        recordActivity(
            toolName = "getOrderStatusAndHistory",
            summaryEn = if (orderId.isNullOrBlank()) "Fetched ${matched.size} orders" else "Checked status of #$orderId",
            summaryTa = if (orderId.isNullOrBlank()) "${matched.size} ஆர்டர்களைப் பெற்றது" else "#$orderId நிலையைச் சரிபார்த்தது",
            success = matched.isNotEmpty()
        )
        return matched
    }

    suspend fun reorderLastOrder(
        autoPlace: Boolean = false,
        fulfillmentType: FulfillmentType? = null,
        paymentMethod: PaymentMethod? = null,
        agentSourceName: String = "Mobile AI Assistant"
    ): Result<Pair<AgentQuoteResult, Order?>> {
        val lastDelivered = orderRepository.orders.value.firstOrNull { it.status == OrderStatus.DELIVERED }
            ?: orderRepository.orders.value.firstOrNull()
            ?: return Result.failure(IllegalStateException("No previous order found to reorder."))

        val preview = orderRepository.buildReorderPreview(lastDelivered.id)
            ?: return Result.failure(IllegalStateException("Could not load previous order items."))

        val availableItems = preview.items
            .filter { it.isAvailable && it.currentProduct != null }
            .map { AgentItemRequest(it.currentProduct!!.id, it.originalItem.qty) }

        if (availableItems.isEmpty()) {
            return Result.failure(IllegalStateException("None of the items from order #${lastDelivered.id} are available today."))
        }

        val resolvedFulfillment = fulfillmentType ?: _agentSettings.value.defaultFulfillmentType
        val quote = getOrderQuote(availableItems, resolvedFulfillment)
        if (!autoPlace) {
            return Result.success(quote to null)
        }

        val orderResult = placeOrderForVerifiedCustomer(
            items = availableItems,
            fulfillmentType = resolvedFulfillment,
            paymentMethod = paymentMethod,
            instructions = "Repeat of order #${lastDelivered.id}",
            agentSourceName = agentSourceName
        )
        return orderResult.map { order -> quote to order }
    }

    // -------------------------------------------------------------------------
    // JSON Serialization & Intent Bridge Execution (API 24+ compatible)
    // -------------------------------------------------------------------------

    suspend fun executeJsonAction(action: String, payloadJson: String?): JSONObject {
        val payload = runCatching {
            if (payloadJson.isNullOrBlank()) JSONObject() else JSONObject(payloadJson)
        }.getOrDefault(JSONObject())

        return when (action.lowercase(Locale.ROOT)) {
            "get_store_info" -> {
                val f = parseFulfillment(payload.optString("fulfillmentType"))
                val d = parseDay(payload.optString("day"))
                JSONObject().apply {
                    put("ok", true)
                    put("tool", "getStoreStatusAndDeliveryInfo")
                    put("data", getStoreStatusAndDeliveryInfo(f, d))
                }
            }
            "list_categories" -> {
                val cats = listCategories()
                JSONObject().apply {
                    put("ok", true)
                    put("tool", "listCategories")
                    put("categories", JSONArray().apply {
                        cats.forEach { c ->
                            put(JSONObject().apply {
                                put("id", c.id)
                                put("nameEn", c.nameEn)
                                put("nameTa", c.nameTa)
                            })
                        }
                    })
                }
            }
            "search_products" -> {
                val q = payload.optString("query", "")
                val cat = payload.optString("categoryId", "").ifBlank { null }
                val inStock = payload.optBoolean("inStockOnly", false)
                val list = searchProducts(q, cat, inStock)
                JSONObject().apply {
                    put("ok", true)
                    put("tool", "searchProducts")
                    put("count", list.size)
                    put("products", productsToJson(list))
                }
            }
            "get_quote" -> {
                val items = parseItemsJson(payload.optJSONArray("items"))
                val f = parseFulfillment(payload.optString("fulfillmentType"))
                val quote = getOrderQuote(items, f)
                JSONObject().apply {
                    put("ok", true)
                    put("tool", "getOrderQuote")
                    put("quote", quoteToJson(quote))
                }
            }
            "place_order" -> {
                val items = parseItemsJson(payload.optJSONArray("items"))
                val f = payload.optString("fulfillmentType").takeIf { it.isNotBlank() }?.let(::parseFulfillment)
                val d = parseDay(payload.optString("day"))
                val slotId = payload.optString("slotId", "").ifBlank { null }
                val pay = payload.optString("paymentMethod").takeIf { it.isNotBlank() }?.let(::parsePayment)
                val note = payload.optString("instructions", "")
                val idem = payload.optString("idempotencyKey", "").ifBlank { null }
                val source = payload.optString("agentName", "External Android Agent")
                val res = placeOrderForVerifiedCustomer(
                    items = items,
                    fulfillmentType = f,
                    day = d,
                    slotId = slotId,
                    paymentMethod = pay,
                    instructions = note,
                    idempotencyKey = idem,
                    agentSourceName = source
                )
                if (res.isSuccess) {
                    val order = res.getOrThrow()
                    JSONObject().apply {
                        put("ok", true)
                        put("tool", "placeOrderForVerifiedCustomer")
                        put("order", orderToJson(order))
                    }
                } else {
                    JSONObject().apply {
                        put("ok", false)
                        put("tool", "placeOrderForVerifiedCustomer")
                        put("error", res.exceptionOrNull()?.message ?: "Unable to place order")
                    }
                }
            }
            "get_orders" -> {
                val oid = payload.optString("orderId", "").ifBlank { null }
                val orders = getOrderStatusAndHistory(oid)
                JSONObject().apply {
                    put("ok", true)
                    put("tool", "getOrderStatusAndHistory")
                    put("orders", JSONArray().apply { orders.forEach { put(orderToJson(it)) } })
                }
            }
            else -> JSONObject().apply {
                put("ok", false)
                put("error", "Unknown agent action: $action")
            }
        }
    }

    /**
     * Interactive in-app simulator that maps natural English/Tamil/Tanglish elder prompts
     * directly to the real AgentOrchestrator tools and returns both a friendly chat reply
     * and the exact structured JSON output.
     */
    suspend fun runAssistantSimulation(
        prompt: String,
        language: AppLanguage
    ): AgentToolExecutionResult {
        val lower = prompt.trim().lowercase(Locale.ROOT)
        val matchedProducts = extractProductsFromNaturalPrompt(prompt)
        val wantsPickup = lower.contains("pickup") || lower.contains("pick up") || lower.contains("counter") || lower.contains("பிக்கப்")
        val fulfillment = if (wantsPickup) FulfillmentType.PICKUP else _agentSettings.value.defaultFulfillmentType

        // 1. Track / Order Status intent
        if (lower.contains("status") || lower.contains("where is") || lower.contains("track") || lower.contains("my order") || lower.contains("எங்கே") || lower.contains("நிலை")) {
            val orders = getOrderStatusAndHistory(null)
            val latest = orders.firstOrNull()
            val json = JSONObject().apply {
                put("tool", "getOrderStatusAndHistory")
                put("orders", JSONArray().apply { orders.take(3).forEach { put(orderToJson(it)) } })
            }.toString(2)
            return if (latest != null) {
                AgentToolExecutionResult(
                    toolName = "getOrderStatusAndHistory",
                    success = true,
                    replyEn = "Your latest order #${latest.id} is currently ${latest.status.name.replace('_', ' ')} (${latest.total.formatRupees()}, ${latest.scheduledTimeLabelEn}).",
                    replyTa = "உங்கள் சமீபத்திய ஆர்டர் #${latest.id} தற்போது ${latest.status.name.replace('_', ' ')} நிலையில் உள்ளது (${latest.total.formatRupees()}, ${latest.scheduledTimeLabelTa}).",
                    jsonPayload = json,
                    placedOrderId = latest.id
                )
            } else {
                AgentToolExecutionResult(
                    toolName = "getOrderStatusAndHistory",
                    success = true,
                    replyEn = "You don't have any orders yet. Ask me to check prices or place your first grocery order!",
                    replyTa = "இதுவரை ஆர்டர்கள் எதுவும் இல்லை. பொருள் விலையைக் கேட்கவும் அல்லது முதல் ஆர்டரைப் பதிவு செய்யவும்!",
                    jsonPayload = json
                )
            }
        }

        // 2. Place Order intent
        val wantsOrder = lower.contains("place") || lower.contains("order ") || lower.startsWith("order") ||
            lower.contains("buy") || lower.contains("deliver") || lower.contains("ஆர்டர் செய்") || lower.contains("வாங்கு")
        if (wantsOrder) {
            val requests = if (matchedProducts.isNotEmpty()) {
                matchedProducts
            } else {
                // Default everyday bundle if prompt says "place my grocery order"
                listOf(
                    AgentItemRequest("p_ponni_rice_5kg", 1),
                    AgentItemRequest("p_gold_winner_1l", 1)
                )
            }
            val res = placeOrderForVerifiedCustomer(
                items = requests,
                fulfillmentType = fulfillment,
                instructions = "Ordered via Mobile AI Assistant",
                agentSourceName = "Mobile AI Assistant"
            )
            return if (res.isSuccess) {
                val order = res.getOrThrow()
                val itemsEn = order.items.joinToString(", ") { "${it.qty} × ${it.nameSnapshotEn}" }
                val itemsTa = order.items.joinToString(", ") { "${it.qty} × ${it.displayName(AppLanguage.TA)}" }
                val json = JSONObject().apply {
                    put("tool", "placeOrderForVerifiedCustomer")
                    put("ok", true)
                    put("order", orderToJson(order))
                }.toString(2)
                AgentToolExecutionResult(
                    toolName = "placeOrderForVerifiedCustomer",
                    success = true,
                    replyEn = "Done! Order #${order.id} placed for ${order.contactName.ifBlank { "you" }}: $itemsEn. Total: ${order.total.formatRupees()} (${order.scheduledTimeLabelEn}, ${order.paymentMethod.name.replace('_', ' ')}).",
                    replyTa = "முடிந்தது! ஆர்டர் #${order.id} பதிவானது: $itemsTa. மொத்தம்: ${order.total.formatRupees()} (${order.scheduledTimeLabelTa}).",
                    jsonPayload = json,
                    placedOrderId = order.id
                )
            } else {
                val errMsg = res.exceptionOrNull()?.message ?: "Could not place order"
                val json = JSONObject().apply {
                    put("tool", "placeOrderForVerifiedCustomer")
                    put("ok", false)
                    put("error", errMsg)
                }.toString(2)
                AgentToolExecutionResult(
                    toolName = "placeOrderForVerifiedCustomer",
                    success = false,
                    replyEn = "I couldn't place the order right now: $errMsg",
                    replyTa = "தற்போது ஆர்டர் செய்ய முடியவில்லை: $errMsg",
                    jsonPayload = json
                )
            }
        }

        // 3. Cost / Quote intent
        val wantsQuote = lower.contains("cost") || lower.contains("total") || lower.contains("how much") ||
            lower.contains("quote") || lower.contains("bill") || lower.contains("எவ்வளவு") || lower.contains("மொத்தம்")
        if (wantsQuote && matchedProducts.isNotEmpty()) {
            val quote = getOrderQuote(matchedProducts, fulfillment)
            val linesEn = quote.lines.joinToString("\n") { l ->
                "• ${l.quantity} × ${l.product.nameEn}: ${l.lineSubtotal.formatRupees()}"
            }
            val linesTa = quote.lines.joinToString("\n") { l ->
                "• ${l.quantity} × ${l.product.displayName(AppLanguage.TA)}: ${l.lineSubtotal.formatRupees()}"
            }
            val feeEn = if (quote.deliveryFee.isZero) "FREE" else quote.deliveryFee.formatRupees()
            val feeTa = if (quote.deliveryFee.isZero) "இலவசம்" else quote.deliveryFee.formatRupees()
            val json = JSONObject().apply {
                put("tool", "getOrderQuote")
                put("quote", quoteToJson(quote))
            }.toString(2)
            return AgentToolExecutionResult(
                toolName = "getOrderQuote",
                success = true,
                replyEn = "Here is your cost breakdown at Sri Amman Stores:\n$linesEn\nDelivery: $feeEn • You save ${quote.productSavings.formatRupees()}\nTotal: ${quote.grandTotal.formatRupees()}. Say \"Place order\" whenever you're ready!",
                replyTa = "ஸ்ரீ அம்மன் ஸ்டோர்ஸ் விலை விவரம்:\n$linesTa\nடெலிவரி: $feeTa • சேமிப்பு ${quote.productSavings.formatRupees()}\nமொத்தம்: ${quote.grandTotal.formatRupees()}. ஆர்டர் செய்ய \"ஆர்டர் செய்\" என்று சொல்லுங்கள்!",
                jsonPayload = json
            )
        }

        // 4. Default: Product Search & Price Lookup
        val searchResults = if (matchedProducts.isNotEmpty()) {
            matchedProducts.mapNotNull { catalogRepository.getProductById(it.productId) }
        } else {
            val cleaned = prompt.replace(Regex("(?i)(price|of|check|find|search|show|me|what|is|the|cost|விலை|என்ன)"), "").trim()
            searchProducts(cleaned.ifBlank { prompt })
        }
        val json = JSONObject().apply {
            put("tool", "searchProducts")
            put("count", searchResults.size)
            put("products", productsToJson(searchResults.take(6)))
        }.toString(2)

        return if (searchResults.isNotEmpty()) {
            val listEn = searchResults.take(4).joinToString("\n") { p ->
                val avail = if (p.availableToday) "In stock" else "Out of stock today"
                "• ${p.nameEn} (${p.packSize}) — ${p.price.formatRupees()} ($avail)"
            }
            val listTa = searchResults.take(4).joinToString("\n") { p ->
                val avail = if (p.availableToday) "இன்று உள்ளது" else "இன்று இல்லை"
                "• ${p.displayName(AppLanguage.TA)} (${p.packSize}) — ${p.price.formatRupees()} ($avail)"
            }
            AgentToolExecutionResult(
                toolName = "searchProducts",
                success = true,
                replyEn = "Found ${searchResults.size} matching items at Sri Amman Stores:\n$listEn",
                replyTa = "ஸ்ரீ அம்மன் ஸ்டோர்ஸில் ${searchResults.size} பொருட்கள் உள்ளன:\n$listTa",
                jsonPayload = json
            )
        } else {
            AgentToolExecutionResult(
                toolName = "searchProducts",
                success = false,
                replyEn = "I couldn't find an exact match for \"$prompt\". Try asking for Ponni rice (arisi), Gold Winner oil, Toor dal (paruppu), or Aachi turmeric (manjal).",
                replyTa = "\"$prompt\" பொருள் கிடைக்கவில்லை. பொன்னி அரிசி, கோல்ட் வின்னர் எண்ணெய், துவரம் பருப்பு அல்லது மஞ்சள் தூள் எனக் கேளுங்கள்.",
                jsonPayload = json
            )
        }
    }

    private fun extractProductsFromNaturalPrompt(prompt: String): List<AgentItemRequest> {
        val lower = prompt.lowercase(Locale.ROOT)
        val all = catalogRepository.listedProducts.value
        val found = LinkedHashMap<String, Int>()

        // Match common bilingual / Tanglish grocery phrases cleanly
        val phraseRules = listOf(
            listOf("ponni", "arisi", "rice", "அரிசி", "பொன்னி") to "p_ponni_rice_5kg",
            listOf("gold winner", "oil", "ennai", "எண்ணெய்") to "p_gold_winner_1l",
            listOf("turmeric", "manjal", "மஞ்சள்") to "p_00123",
            listOf("toor", "dal", "paruppu", "பருப்பு", "துவரம்") to "p_toor_dal_loose",
            listOf("sugar", "sarkarai", "சர்க்கரை") to "p_sugar_1kg",
            listOf("milk", "paal", "aavin", "பால்") to "p_aavin_milk_500ml",
            listOf("coffee", "bru", "காபி") to "p_bru_coffee_100g",
            listOf("idli", "rava", "இட்லி") to "p_idli_rice_5kg",
            listOf("tamarind", "puli", "புளி") to "p_tamarind_500g"
        )

        phraseRules.forEach { (keywords, prodId) ->
            val matchedKw = keywords.firstOrNull { lower.contains(it) }
            if (matchedKw != null && all.any { it.id == prodId }) {
                val qtyRegex = Regex("(\\d+)\\s*(?:x|×|packs?|packets?|bags?|litres?|l|kg)?\\s*${Regex.escape(matchedKw)}")
                val qty = qtyRegex.find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 5) ?: 1
                found[prodId] = qty
            }
        }

        if (found.isEmpty()) {
            all.forEach { p ->
                val tokens = (p.nameEn.lowercase(Locale.ROOT).split(" ") + p.searchKeywords.map { it.lowercase(Locale.ROOT) })
                    .filter { it.length >= 4 }
                if (tokens.any { lower.contains(it) }) {
                    found.putIfAbsent(p.id, 1)
                }
            }
        }

        return found.entries.take(5).map { AgentItemRequest(it.key, it.value) }
    }

    fun productsToJson(products: List<Product>): JSONArray = JSONArray().apply {
        products.forEach { p ->
            put(
                JSONObject().apply {
                    put("id", p.id)
                    put("nameEn", p.nameEn)
                    put("nameTa", p.nameTa ?: p.nameEn)
                    put("brand", p.brandEn)
                    put("packSize", p.packSize)
                    put("pricePaise", p.pricePaise)
                    put("priceRupees", p.price.formatRupees())
                    p.mrp?.let { put("mrpRupees", it.formatRupees()) }
                    put("availableToday", p.availableToday)
                    put("isWeighed", p.isWeighed)
                }
            )
        }
    }

    fun quoteToJson(q: AgentQuoteResult): JSONObject = JSONObject().apply {
        put("fulfillmentType", q.fulfillmentType.name)
        put("subtotalRupees", q.subtotal.formatRupees())
        put("productSavingsRupees", q.productSavings.formatRupees())
        put("deliveryFeeRupees", if (q.deliveryFee.isZero) "FREE" else q.deliveryFee.formatRupees())
        put("grandTotalRupees", q.grandTotal.formatRupees())
        put("grandTotalPaise", q.grandTotal.paise)
        put("hasEstimatedItems", q.hasEstimatedItems)
        put("canOrderNow", q.canOrderNow)
        q.blockReason?.let { put("blockReason", it) }
        put("lines", JSONArray().apply {
            q.lines.forEach { l ->
                put(JSONObject().apply {
                    put("productId", l.product.id)
                    put("nameEn", l.product.nameEn)
                    put("nameTa", l.product.nameTa ?: l.product.nameEn)
                    put("quantity", l.quantity)
                    put("lineSubtotalRupees", l.lineSubtotal.formatRupees())
                    put("available", l.isAvailable)
                })
            }
        })
    }

    fun orderToJson(o: Order): JSONObject = JSONObject().apply {
        put("orderId", o.id)
        put("status", o.status.name)
        put("fulfillmentType", o.fulfillmentType.name)
        put("scheduledTimeEn", o.scheduledTimeLabelEn)
        put("scheduledTimeTa", o.scheduledTimeLabelTa)
        put("totalRupees", o.total.formatRupees())
        put("paymentMethod", o.paymentMethod.name)
        put("placedByAgent", o.placedByAgent)
        put("agentSource", o.agentSourceName ?: "")
        put("contactName", o.contactName)
        put("contactPhone", o.contactPhone)
        put("itemCount", o.items.size)
    }

    private fun parseItemsJson(arr: JSONArray?): List<AgentItemRequest> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val pid = obj.optString("productId", "").trim()
                val qty = obj.optInt("quantity", 1)
                if (pid.isNotEmpty() && qty > 0) add(AgentItemRequest(pid, qty))
            }
        }
    }

    private fun parseFulfillment(raw: String): FulfillmentType =
        if (raw.equals("PICKUP", ignoreCase = true)) FulfillmentType.PICKUP else FulfillmentType.DELIVERY

    private fun parseDay(raw: String): ScheduleDay =
        if (raw.equals("TOMORROW", ignoreCase = true)) ScheduleDay.TOMORROW else ScheduleDay.TODAY

    private fun parsePayment(raw: String): PaymentMethod = when (raw.uppercase(Locale.ROOT)) {
        "UPI_AT_DOOR" -> PaymentMethod.UPI_AT_DOOR
        "PAY_NOW_UPI" -> PaymentMethod.PAY_NOW_UPI
        else -> PaymentMethod.COD
    }
}
