package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.LocalStrings
import com.example.core.i18n.stringsFor
import com.example.core.model.AppLanguage
import com.example.core.model.ScreenSimulationMode
import com.example.feature.address.AddressScreen
import com.example.feature.agent.AgentConnectScreen
import com.example.feature.auth.LanguageSplashScreen
import com.example.feature.auth.LoginScreen
import com.example.feature.basket.BasketScreen
import com.example.feature.catalog.*
import com.example.feature.checkout.CheckoutScreen
import com.example.feature.checkout.UpiHandoffScreen
import com.example.feature.orders.OrderDetailScreen
import com.example.feature.orders.OrdersScreen
import com.example.feature.orders.ReorderReviewSheet
import com.example.feature.profile.ProfileScreen
import com.example.feature.profile.ShopInfoPolicyScreen
import com.example.ui.components.DemoControlsSheet
import com.example.ui.components.FloatingBasketBar
import com.example.ui.components.MaintenanceScreen
import com.example.ui.components.PushBannerOverlay
import com.example.ui.theme.AmmanStoresTheme
import com.example.ui.theme.LocalAmmanColors

@Composable
fun AmmanStoresApp(viewModel: AppViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsFor(state.language) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    fun callShop() {
        val phone = state.shopSettings.phone
        viewModel.showToast(String.format(strings.dialerSimulatedToast, phone))
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.replace(" ", "")}"))
            context.startActivity(intent)
        }
    }

    CompositionLocalProvider(LocalStrings provides strings) {
        AmmanStoresTheme(isTamil = state.language == AppLanguage.TA) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!state.isInitialized) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (state.shopSettings.maintenanceMode) {
                    MaintenanceScreen(
                        settings = state.shopSettings,
                        onCallShop = ::callShop,
                        onOpenDemoControls = { viewModel.setShowDemoControlsSheet(true) }
                    )
                } else {
                    when (val dest = state.currentDestination) {
                        AppDestination.LanguageSplash -> {
                            LanguageSplashScreen(
                                selectedLanguage = state.language,
                                onPreviewLanguage = { lang -> viewModel.setLanguage(lang, finishSplash = false) },
                                onContinue = { lang -> viewModel.setLanguage(lang, finishSplash = true) }
                            )
                        }

                        AppDestination.Login -> {
                            LoginScreen(
                                settings = state.shopSettings,
                                resendCooldownSeconds = state.resendCooldownSeconds,
                                isAuthServiceAvailable = state.isAuthServiceAvailable,
                                onToggleLanguage = { viewModel.toggleLanguageLive() },
                                onRequestOtp = { phone -> viewModel.requestOtp(phone) },
                                onVerifyOtp = { phone, otp -> viewModel.verifyOtp(phone, otp) },
                                onCallShop = ::callShop,
                                onQuickLakshmiUj1 = { viewModel.launchJourneyLakshmiUj1() },
                                onOpenDemoControls = { viewModel.setShowDemoControlsSheet(true) }
                            )
                        }

                        is AppDestination.AddressManager -> {
                            AddressScreen(
                                isOnboardingGate = dest.isOnboardingGate,
                                addresses = state.addresses,
                                selectedAddress = state.selectedAddress,
                                defaultPhone = state.session.phoneNumber,
                                settings = state.shopSettings,
                                mapPicker = viewModel.container.mapPicker,
                                checkRadius = { lat, lng -> viewModel.checkRadius(lat, lng) },
                                onSelectAddress = { id -> viewModel.selectAddress(id) },
                                onSaveAddress = { addr, finish -> viewModel.saveAddress(addr, finish) },
                                onDeleteAddress = { id -> viewModel.deleteAddress(id) },
                                onBack = { viewModel.popBack() }
                            )
                        }

                        is AppDestination.Main -> {
                            MainTabsScaffold(
                                currentTab = dest.tab,
                                state = state,
                                viewModel = viewModel,
                                onCallShop = ::callShop
                            )
                        }

                        is AppDestination.CategoryPlp -> {
                            val category = remember(dest.categoryId, state.categories) {
                                state.categories.firstOrNull { it.id == dest.categoryId }
                            }
                            val products = remember(
                                dest.categoryId,
                                state.listedProducts,
                                state.sortOption,
                                state.filterState
                            ) {
                                viewModel.getFilteredProducts(dest.categoryId)
                            }
                            CategoryPlpScreen(
                                category = category,
                                products = products,
                                state = state,
                                onBack = { viewModel.popBack() },
                                onOpenSearch = { viewModel.navigateTo(AppDestination.Search) },
                                onOpenBasket = { viewModel.navigateTo(AppDestination.Checkout) },
                                onOpenProductDetail = { pid -> viewModel.openProductDetailSheet(pid) },
                                onAddProduct = { pid -> viewModel.addOrIncrement(pid) },
                                onDecrementProduct = { pid -> viewModel.decrementOrRemove(pid) },
                                onToggleLayout = { viewModel.toggleLayoutMode() },
                                onApplySortFilter = { sort, filter ->
                                    viewModel.setSortOption(sort)
                                    viewModel.setFilterState(filter)
                                },
                                onRetryError = { viewModel.setSimulationMode(ScreenSimulationMode.NORMAL) },
                                onCallShop = ::callShop,
                                onChangeAddress = { viewModel.navigateTo(AppDestination.AddressManager(false)) }
                            )
                        }

                        AppDestination.Search -> {
                            SearchScreen(
                                state = state,
                                searchProducts = { q -> viewModel.searchProducts(q) },
                                onRecordSearch = { q -> viewModel.recordRecentSearch(q) },
                                onClearRecentSearches = { viewModel.clearRecentSearches() },
                                onOpenProductDetail = { pid -> viewModel.openProductDetailSheet(pid) },
                                onAddProduct = { pid -> viewModel.addOrIncrement(pid) },
                                onDecrementProduct = { pid -> viewModel.decrementOrRemove(pid) },
                                onOpenBasket = { viewModel.navigateTo(AppDestination.Checkout) },
                                onToggleLayout = { viewModel.toggleLayoutMode() },
                                onApplySortFilter = { sort, filter ->
                                    viewModel.setSortOption(sort)
                                    viewModel.setFilterState(filter)
                                },
                                onCallShop = ::callShop,
                                onRetryError = { viewModel.setSimulationMode(ScreenSimulationMode.NORMAL) },
                                onBack = { viewModel.popBack() }
                            )
                        }

                        is AppDestination.ProductDetail -> {
                            val product = remember(dest.productId, state.listedProducts) {
                                viewModel.container.catalogRepository.getProductById(dest.productId)
                            }
                            if (product == null) {
                                LaunchedEffect(Unit) { viewModel.popBack() }
                            } else {
                                val variants = remember(product, state.listedProducts) {
                                    viewModel.container.catalogRepository.getRelatedVariants(product)
                                }
                                val line = remember(product.id, state.basketSummary.lines) {
                                    state.basketSummary.lines.firstOrNull { it.product.id == product.id }
                                }
                                ProductDetailScreen(
                                    product = product,
                                    relatedVariants = variants,
                                    basketLine = line,
                                    onSelectVariant = { vid -> viewModel.navigateTo(AppDestination.ProductDetail(vid)) },
                                    onSetQuantity = { pid, qty -> viewModel.setQuantity(pid, qty) },
                                    onUpdateNote = { pid, note -> viewModel.updateItemNote(pid, note) },
                                    onOpenBasket = { viewModel.navigateTo(AppDestination.Checkout) },
                                    onBack = { viewModel.popBack() }
                                )
                            }
                        }

                        AppDestination.Basket -> {
                            BasketScreen(
                                state = state,
                                onIncrement = { pid -> viewModel.addOrIncrement(pid) },
                                onDecrement = { pid -> viewModel.decrementOrRemove(pid) },
                                onRemove = { pid -> viewModel.removeBasketLine(pid) },
                                onUpdateNote = { pid, note -> viewModel.updateItemNote(pid, note) },
                                onSaveForLater = { pid -> viewModel.saveForLater(pid) },
                                onMoveToCart = { pid -> viewModel.moveToCart(pid) },
                                onRemoveSavedForLater = { pid -> viewModel.removeFromSavedForLater(pid) },
                                onContinueShopping = { viewModel.selectTab(BottomTab.HOME) },
                                onProceedToCheckout = { viewModel.navigateTo(AppDestination.Checkout) },
                                onChangeAddress = { viewModel.navigateTo(AppDestination.AddressManager(false)) },
                                onCallShop = ::callShop,
                                onRetryError = { viewModel.setSimulationMode(ScreenSimulationMode.NORMAL) },
                                onBack = { viewModel.popBack() }
                            )
                        }

                        AppDestination.Checkout -> {
                            CheckoutScreen(
                                state = state,
                                getTimeSlots = { type, day -> viewModel.getTimeSlots(type, day) },
                                onSelectFulfillmentType = { type -> viewModel.setFulfillmentType(type) },
                                onIncrementItem = { pid -> viewModel.addOrIncrement(pid) },
                                onDecrementItem = { pid -> viewModel.decrementOrRemove(pid) },
                                onOpenFullBasket = { viewModel.navigateTo(AppDestination.Basket) },
                                onChangeAddress = { viewModel.navigateTo(AppDestination.AddressManager(false)) },
                                onRemoveUnavailable = { viewModel.removeUnavailableFromBasket() },
                                onAcceptPriceChanges = { viewModel.acceptBasketPriceChanges() },
                                onContinueShopping = { viewModel.selectTab(BottomTab.HOME) },
                                onPlaceOrder = { method, confirmed, fulfillment, slotEn, slotTa, contact ->
                                    viewModel.submitOrder(
                                        paymentMethod = method,
                                        priceChangeConfirmed = confirmed,
                                        fulfillmentType = fulfillment,
                                        scheduledTimeLabelEn = slotEn,
                                        scheduledTimeLabelTa = slotTa,
                                        contactInfo = contact
                                    )
                                },
                                onCallShop = ::callShop,
                                onBack = { viewModel.popBack() }
                            )
                        }

                        is AppDestination.UpiHandoff -> {
                            val order = state.orders.firstOrNull { it.id == dest.orderId }
                            if (order == null) {
                                LaunchedEffect(Unit) { viewModel.selectTab(BottomTab.ORDERS) }
                            } else {
                                UpiHandoffScreen(
                                    order = order,
                                    paymentLauncher = viewModel.container.paymentLauncher,
                                    onCompletedReturn = { viewModel.completeUpiHandoff(order.id) },
                                    onBack = { viewModel.completeUpiHandoff(order.id) }
                                )
                            }
                        }

                        is AppDestination.OrderDetail -> {
                            val order = state.orders.firstOrNull { it.id == dest.orderId }
                            if (order == null) {
                                LaunchedEffect(Unit) { viewModel.popBack() }
                            } else {
                                OrderDetailScreen(
                                    order = order,
                                    justPlaced = dest.justPlaced,
                                    shopPhone = state.shopSettings.phone,
                                    onCancelOrder = { oid -> viewModel.cancelOrder(oid) },
                                    onRespondSubstitution = { oid, approve -> viewModel.respondToSubstitution(oid, approve) },
                                    onReorder = { oid -> viewModel.openReorderReview(oid) },
                                    onAdvanceStatusDemo = { oid -> viewModel.advanceOrderStatus(oid) },
                                    onCallShop = ::callShop,
                                    onBack = { viewModel.popBack() }
                                )
                            }
                        }

                        AppDestination.ShopInfoPolicy -> {
                            ShopInfoPolicyScreen(
                                settings = state.shopSettings,
                                onCallShop = ::callShop,
                                onBack = { viewModel.popBack() }
                            )
                        }

                        AppDestination.AgentConnect -> {
                            AgentConnectScreen(
                                state = state,
                                onUpdateSettings = { transform -> viewModel.updateAgentSettings(transform) },
                                onRunSimulation = { prompt -> viewModel.runAgentSimulation(prompt) },
                                onOpenOrderDetail = { oid -> viewModel.navigateTo(AppDestination.OrderDetail(oid)) },
                                onBack = { viewModel.popBack() }
                            )
                        }
                    }
                }

                // Simulated Push Notification Overlay (top safe area)
                PushBannerOverlay(
                    message = state.pushBanner,
                    language = state.language,
                    onTap = { orderId ->
                        viewModel.dismissPushBanner()
                        if (orderId != null) {
                            viewModel.navigateTo(AppDestination.OrderDetail(orderId))
                        }
                    },
                    onDismiss = { viewModel.dismissPushBanner() },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                )

                // Toast / Snackbar host
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 72.dp)
                )

                // Product Detail ModalBottomSheet (opened when tapping any product card)
                state.activeProductSheetId?.let { productId ->
                    val sheetProduct = remember(productId, state.listedProducts) {
                        viewModel.container.catalogRepository.getProductById(productId)
                    }
                    if (sheetProduct != null) {
                        val variants = remember(sheetProduct, state.listedProducts) {
                            viewModel.container.catalogRepository.getRelatedVariants(sheetProduct)
                        }
                        val line = remember(sheetProduct.id, state.basketSummary.lines) {
                            state.basketSummary.lines.firstOrNull { it.product.id == sheetProduct.id }
                        }
                        ProductDetailBottomSheet(
                            product = sheetProduct,
                            relatedVariants = variants,
                            basketLine = line,
                            onSelectVariant = { vid -> viewModel.openProductDetailSheet(vid) },
                            onSetQuantity = { pid, qty -> viewModel.setQuantity(pid, qty) },
                            onUpdateNote = { pid, note -> viewModel.updateItemNote(pid, note) },
                            onOpenBasket = {
                                viewModel.dismissProductDetailSheet()
                                viewModel.navigateTo(AppDestination.Checkout)
                            },
                            onDismiss = { viewModel.dismissProductDetailSheet() }
                        )
                    }
                }

                // Reorder Review Modal Sheet (UJ-1)
                state.activeReorderPreview?.let { preview ->
                    ReorderReviewSheet(
                        preview = preview,
                        onToggleItem = { pid -> viewModel.toggleReorderItemSelection(pid) },
                        onConfirmAdd = { viewModel.confirmReorderSelection() },
                        onDismiss = { viewModel.dismissReorderReview() }
                    )
                }

                // Experiment / QA Controls Sheet
                if (state.showDemoControlsSheet) {
                    DemoControlsSheet(
                        state = state,
                        viewModel = viewModel,
                        onDismiss = { viewModel.setShowDemoControlsSheet(false) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainTabsScaffold(
    currentTab: BottomTab,
    state: AmmanUiState,
    viewModel: AppViewModel,
    onCallShop: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    val homeProducts = remember(
        state.listedProducts,
        state.selectedHomeCategoryId,
        state.homeSearchQuery,
        state.sortOption,
        state.filterState
    ) {
        viewModel.getFilteredProducts(state.selectedHomeCategoryId, state.homeSearchQuery)
    }

    Scaffold(
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (state.basketSummary.lines.isNotEmpty() && (currentTab == BottomTab.HOME || currentTab == BottomTab.CATEGORIES)) {
                    FloatingBasketBar(
                        summary = state.basketSummary,
                        onOpenBasket = { viewModel.selectTab(BottomTab.CART) }
                    )
                }
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val items = listOf(
                        Triple(BottomTab.HOME, s.navHome, Icons.Rounded.Home to Icons.Outlined.Home),
                        Triple(BottomTab.CATEGORIES, s.navCategories, Icons.Rounded.GridView to Icons.Outlined.GridView),
                        Triple(BottomTab.CART, s.navCart, Icons.Rounded.ShoppingCart to Icons.Outlined.ShoppingCart),
                        Triple(BottomTab.ORDERS, s.navOrders, Icons.Rounded.ReceiptLong to Icons.Outlined.ReceiptLong),
                        Triple(BottomTab.ACCOUNT, s.navAccount, Icons.Rounded.Person to Icons.Outlined.Person)
                    )
                    val cartItemCount = state.basketSummary.itemCount
                    items.forEach { (tab, label, icons) ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                if (tab == BottomTab.CART && cartItemCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.testTag("nav_cart_badge")
                                            ) {
                                                Text(
                                                    text = if (cartItemCount > 99) "99+" else cartItemCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = "$label ($cartItemCount)"
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = ext.brandTint,
                                unselectedIconColor = ext.subtleText,
                                unselectedTextColor = ext.subtleText
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                BottomTab.HOME -> {
                    HomeScreen(
                        state = state,
                        filteredProducts = homeProducts,
                        onOpenAddressPicker = { viewModel.navigateTo(AppDestination.AddressManager(false)) },
                        onSearchQueryChange = { q -> viewModel.updateHomeSearchQuery(q) },
                        onOpenBasket = { viewModel.selectTab(BottomTab.CART) },
                        onToggleLanguage = { viewModel.toggleLanguageLive() },
                        onOpenDemoControls = { viewModel.setShowDemoControlsSheet(true) },
                        onOpenCategoriesTab = { viewModel.selectTab(BottomTab.CATEGORIES) },
                        onOpenCategory = { cid -> viewModel.navigateTo(AppDestination.CategoryPlp(cid)) },
                        onSelectHomeCategory = { cid -> viewModel.selectHomeCategory(cid) },
                        onOpenProductDetail = { pid -> viewModel.openProductDetailSheet(pid) },
                        onAddProduct = { pid -> viewModel.addOrIncrement(pid) },
                        onDecrementProduct = { pid -> viewModel.decrementOrRemove(pid) },
                        onReorderOrder = { oid -> viewModel.openReorderReview(oid) },
                        onToggleLayout = { viewModel.toggleLayoutMode() },
                        onApplySortFilter = { sort, filter ->
                            viewModel.setSortOption(sort)
                            viewModel.setFilterState(filter)
                        },
                        onRetryError = { viewModel.setSimulationMode(ScreenSimulationMode.NORMAL) },
                        onCallShop = onCallShop
                    )
                }

                BottomTab.CATEGORIES -> {
                    CategoriesScreen(
                        state = state,
                        onOpenCategory = { cid -> viewModel.navigateTo(AppDestination.CategoryPlp(cid)) },
                        onOpenSearch = { viewModel.navigateTo(AppDestination.Search) },
                        onOpenBasket = { viewModel.selectTab(BottomTab.CART) },
                        onRetryError = { viewModel.setSimulationMode(ScreenSimulationMode.NORMAL) },
                        onCallShop = onCallShop,
                        onChangeAddress = { viewModel.navigateTo(AppDestination.AddressManager(false)) }
                    )
                }

                BottomTab.CART -> {
                    CheckoutScreen(
                        state = state,
                        getTimeSlots = { type, day -> viewModel.getTimeSlots(type, day) },
                        onSelectFulfillmentType = { type -> viewModel.setFulfillmentType(type) },
                        onIncrementItem = { pid -> viewModel.addOrIncrement(pid) },
                        onDecrementItem = { pid -> viewModel.decrementOrRemove(pid) },
                        onOpenFullBasket = { viewModel.navigateTo(AppDestination.Basket) },
                        onChangeAddress = { viewModel.navigateTo(AppDestination.AddressManager(false)) },
                        onRemoveUnavailable = { viewModel.removeUnavailableFromBasket() },
                        onAcceptPriceChanges = { viewModel.acceptBasketPriceChanges() },
                        onContinueShopping = { viewModel.selectTab(BottomTab.HOME) },
                        onPlaceOrder = { method, confirmed, fulfillment, slotEn, slotTa, contact ->
                            viewModel.submitOrder(
                                paymentMethod = method,
                                priceChangeConfirmed = confirmed,
                                fulfillmentType = fulfillment,
                                scheduledTimeLabelEn = slotEn,
                                scheduledTimeLabelTa = slotTa,
                                contactInfo = contact
                            )
                        },
                        onCallShop = onCallShop,
                        onBack = { viewModel.selectTab(BottomTab.HOME) },
                        isBottomTab = true
                    )
                }

                BottomTab.ORDERS -> {
                    OrdersScreen(
                        state = state,
                        onOpenOrderDetail = { oid -> viewModel.navigateTo(AppDestination.OrderDetail(oid)) },
                        onReorder = { oid -> viewModel.openReorderReview(oid) },
                        onStartShopping = { viewModel.selectTab(BottomTab.HOME) },
                        onRetryError = { viewModel.setSimulationMode(ScreenSimulationMode.NORMAL) },
                        onCallShop = onCallShop,
                        onChangeAddress = { viewModel.navigateTo(AppDestination.AddressManager(false)) }
                    )
                }

                BottomTab.ACCOUNT -> {
                    ProfileScreen(
                        state = state,
                        onSelectLanguage = { lang -> viewModel.setLanguage(lang, finishSplash = false) },
                        onOpenAddresses = { viewModel.navigateTo(AppDestination.AddressManager(false)) },
                        onOpenAgentConnect = { viewModel.navigateTo(AppDestination.AgentConnect) },
                        onOpenShopInfoPolicy = { viewModel.navigateTo(AppDestination.ShopInfoPolicy) },
                        onOpenDemoControls = { viewModel.setShowDemoControlsSheet(true) },
                        onCallShop = onCallShop,
                        onDeleteAccount = { viewModel.deleteAccount() },
                        onLogout = { viewModel.logout() }
                    )
                }
            }
        }
    }
}
