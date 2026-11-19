package com.example.data.mock

import android.content.Context
import com.example.agent.AgentOrchestrator
import com.example.core.domain.repository.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Single dependency container.
 * Flip [useMocks] or swap individual interface implementations here to connect
 * real backend APIs, Google Maps SDK, Firebase Auth/Push, and UPI Intents
 * without modifying any UI screen.
 */
class AppContainer(
    context: Context,
    val useMocks: Boolean = true
) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val persistence = LocalPersistence(context.applicationContext)
    val shopSettingsRepository: ShopSettingsRepository = MockShopSettingsRepository()
    val pushService: PushService = MockPushService()
    val mapPicker: MapPicker = MockMapPicker()
    val authService: AuthService = MockAuthService(persistence, appScope)
    val catalogRepository: CatalogRepository = MockCatalogRepository(persistence, appScope)
    val addressRepository: AddressRepository = MockAddressRepository(
        mapPicker = mapPicker,
        settingsRepo = shopSettingsRepository,
        persistence = persistence,
        scope = appScope
    )
    val basketRepository: BasketRepository = MockBasketRepository(
        catalogRepo = catalogRepository,
        settingsRepo = shopSettingsRepository,
        persistence = persistence,
        scope = appScope
    )
    val orderRepository: OrderRepository = MockOrderRepository(
        catalogRepo = catalogRepository,
        basketRepo = basketRepository,
        addressRepo = addressRepository,
        settingsRepo = shopSettingsRepository,
        authService = authService,
        pushService = pushService,
        scope = appScope
    )
    val paymentLauncher: PaymentLauncher = MockPaymentLauncher()
    val agentOrchestrator: AgentOrchestrator = AgentOrchestrator(
        appContext = context.applicationContext,
        persistence = persistence,
        authService = authService,
        catalogRepository = catalogRepository,
        addressRepository = addressRepository,
        shopSettingsRepository = shopSettingsRepository,
        orderRepository = orderRepository,
        scope = appScope
    )
}
