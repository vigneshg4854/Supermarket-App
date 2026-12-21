package com.example.core.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.core.model.AppLanguage

/**
 * Interface-based bilingual string contract (avoids JVM/DEX 255-parameter constructor limit
 * while keeping zero-allocation singleton lookup for Tamil and English).
 */
@Immutable
interface AppStrings {
    val language: AppLanguage
    // Brand & Splash
    val shopName: String
    val shopTagline: String
    val chooseLanguageTitle: String
    val chooseLanguageSubtitle: String
    val languageChangeLaterHint: String
    val continueAction: String
    val tamilLabel: String
    val englishLabel: String

    // Navigation Tabs
    val navHome: String
    val navCategories: String
    val navCart: String
    val navOrders: String
    val navAccount: String

    // Login & Auth
    val loginTitle: String
    val loginSubtitle: String
    val phoneNumberLabel: String
    val phoneHint: String
    val sendOtp: String
    val enterOtpTitle: String
    val otpSentToPrefix: String
    val otpHint: String
    val verifyAndContinue: String
    val resendOtp: String
    val resendInSeconds: String
    val changeNumber: String
    val invalidPhoneError: String
    val invalidOtpError: String
    val tooManyAttemptsError: String
    val loginUnavailableHint: String
    val blockedAccountTitle: String
    val blockedAccountBody: String
    val callTheShop: String
    val callShopForHelp: String
    val mockOtpTip: String
    val demoLoginPresetsTitle: String
    val presetLakshmiTa: String
    val presetKarthikNew: String

    // Address & Map Pin
    val deliveryLocationTitle: String
    val savedAddressesTitle: String
    val addNewAddress: String
    val editAddress: String
    val deleteAddress: String
    val maxAddressesHint: String
    val dropPinPrompt: String
    val pinOnlyNoSearchNote: String
    val tapMapToMovePin: String
    val quickLocationPins: String
    val insideRadiusTitle: String
    val outsideRadiusTitle: String
    val outsideRadiusBody: String
    val addressLineLabel: String
    val addressLineHint: String
    val landmarkLabel: String
    val landmarkHint: String
    val contactPhoneLabel: String
    val addressTagLabel: String
    val tagHome: String
    val tagWork: String
    val tagOther: String
    val saveAddress: String
    val saveAndStartShopping: String
    val saveEvenIfOutside: String
    val deliverTo: String
    val selectDeliveryAddress: String
    val outOfAreaBadge: String
    val distanceAwayFormat: String
    val defaultBadge: String
    val changeAction: String
    val emptyAddressesTitle: String
    val emptyAddressesSub: String

    // Home & Catalog
    val shopOpenBadge: String
    val shopClosedBadge: String
    val shopPausedBadge: String
    val searchPlaceholder: String
    val deliveryRuleFreeAll: String
    val deliveryRuleFreeAbove: String
    val deliveryRuleFeeBelow: String
    val deliveryRuleMinBlock: String
    val orderAgainTitle: String
    val reorderOneTap: String
    val shopByCategoryTitle: String
    val seeAll: String
    val allCategoriesChip: String
    val allProductsTitle: String
    val productsCountFormat: String
    val sortLabel: String
    val filterLabel: String
    val filterAndSortTitle: String
    val sortRelevance: String
    val sortPriceLow: String
    val sortPriceHigh: String
    val filterInStockOnly: String
    val filterWeighedOnly: String
    val filterOffersOnly: String
    val clearFilters: String
    val applyAction: String
    val gridViewDesc: String
    val listViewDesc: String
    val promoCardFreeTitle: String
    val promoCardFreeSub: String
    val promoCardReorderTitle: String
    val promoCardReorderSub: String
    val promoCardLooseTitle: String
    val promoCardLooseSub: String
    val adBestOfferBadge: String
    val adBestOfferKicker: String
    val adBestOfferHeadlineFormat: String
    val adBestOfferFallbackHeadline: String
    val adBestOfferSub: String
    val adShopNowCta: String
    val adLooseBadge: String
    val adLooseKicker: String
    val adLooseHeadline: String
    val adLooseSub: String
    val adDeliveryBadge: String
    val adDeliveryKicker: String
    val adDeliveryHeadlineFree: String
    val adDeliveryHeadlinePaid: String
    val adDeliverySub: String
    val adReorderBadge: String
    val adReorderKicker: String
    val adReorderHeadline: String
    val adReorderSub: String
    val adMidComboBadge: String
    val adMidComboTitle: String
    val adMidComboSub: String

    // Product Card & Detail
    val addBtn: String
    val addToCartBtn: String
    val notAvailableToday: String
    val mrpPrefix: String
    val offBadgeFormat: String
    val savePrefix: String
    val estimatedBadge: String
    val finalPriceAfterWeighing: String
    val weighedItemNoteTitle: String
    val weighedItemNoteBody: String
    val chooseWeightLabel: String
    val estimatedPriceLabel: String
    val homeDeliveryOnly: String
    val otherSizesBrandsTitle: String
    val itemNoteLabel: String
    val itemNoteHint: String
    val saveNoteAction: String
    val maxQtyReachedFormat: String
    val qtyPrefix: String
    val viewBasketBar: String

    // Search
    val searchTitle: String
    val recentSearches: String
    val clearAll: String
    val searchMinCharsHint: String
    val searchTranslitHint: String
    val searchEmptyTitle: String
    val searchEmptySub: String
    val searchCallShopPrompt: String

    // Basket
    val basketTitle: String
    val basketEmptyTitle: String
    val basketEmptySub: String
    val startShopping: String
    val continueShopping: String
    val proceedToCheckout: String
    val saveForLater: String
    val moveToCart: String
    val savedForLaterTitle: String
    val removeAction: String
    val addNoteShort: String
    val editNoteShort: String
    val billSummaryTitle: String
    val billMrpTotal: String
    val billProductSavings: String
    val billDeliveryFee: String
    val freeLabel: String
    val billSubtotal: String
    val billTotalToPay: String
    val youSavedBanner: String
    val estimatedTotalFootnote: String
    val forgotSomethingNudge: String
    val priceUpdatedTag: String
    val unavailableInBasketTag: String

    // Checkout & Payment
    val checkoutTitle: String
    val deliveryAddressSection: String
    val deliveryInfoSection: String
    val paymentMethodSection: String
    val paymentCodTitle: String
    val paymentCodSub: String
    val paymentUpiDoorTitle: String
    val paymentUpiDoorSub: String
    val paymentPayNowUpiTitle: String
    val paymentPayNowUpiSub: String
    val noProofUploadNote: String
    val priceChangedAlertTitle: String
    val priceChangedAlertBody: String
    val acceptUpdatedPricesCheckbox: String
    val unavailableBlockerTitle: String
    val unavailableBlockerBody: String
    val removeUnavailableBtn: String
    val belowMinimumBlockTitle: String
    val belowMinimumFeeNotice: String
    val tooManyOpenOrdersTitle: String
    val tooManyOpenOrdersBody: String
    val placeOrderBtn: String
    val placingOrderBtn: String
    val payAndPlaceOrderBtn: String
    val duplicateSubmitProtected: String
    val cartAndCheckoutTitle: String
    val cartItemsSummaryTitle: String
    val manageFullBasketAction: String
    val fulfillmentMethodTitle: String
    val fulfillmentDeliveryTitle: String
    val fulfillmentDeliverySub: String
    val fulfillmentPickupTitle: String
    val fulfillmentPickupSub: String
    val pickupLocationSection: String
    val pickupStoreAddress: String
    val pickupHoursFormat: String
    val pickupNoFeeBadge: String
    val deliveryTimeSection: String
    val pickupTimeSection: String
    val scheduleDayToday: String
    val scheduleDayTomorrow: String
    val contactInfoSection: String
    val contactNameLabel: String
    val contactNameHint: String
    val contactNameError: String
    val contactPhoneFieldLabel: String
    val contactPhoneError: String
    val contactInstructionsLabel: String
    val contactDeliveryInstructionsHint: String
    val contactPickupInstructionsHint: String
    val paymentCounterCashTitle: String
    val paymentCounterCashSub: String
    val paymentCounterUpiTitle: String
    val paymentCounterUpiSub: String
    val orderFulfillmentLabel: String
    val orderScheduledTimeLabel: String
    val orderContactLabel: String
    val orderInstructionsLabel: String
    val fillContactPrompt: String

    // Pay-Now UPI Handoff & Dynamic QR Timer
    val upiHandoffTitle: String
    val upiExactAmountLabel: String
    val upiMerchantLabel: String
    val upiChooseAppTitle: String
    val upiSimulateCompleteBtn: String
    val upiCancelReturnBtn: String
    val upiNoScreenshotBanner: String
    val upiPendingShopConfirmation: String
    val codChipCash: String
    val codChipDoorstepUpi: String
    val codChipCounterUpi: String
    val codChipPosCards: String
    val upiQrChipLiveQr: String
    val upiQrChipTimer: String
    val upiQrChipAnyApp: String
    val upiQrSubtitle: String
    val upiQrExpiresInFormat: String
    val upiQrExpiringSoonFormat: String
    val upiQrExpiredTitle: String
    val upiQrExpiredBody: String
    val upiQrRegenerateBtn: String
    val upiQrCopyIdBtn: String
    val upiQrCopiedMsg: String
    val upiQrOpenAppBtn: String
    val upiQrAppUnavailableMsg: String
    val upiQrSupportedAppsLabel: String
    val upiQrScanHint: String

    // Orders & Tracking
    val ordersTitle: String
    val activeOrdersTab: String
    val pastOrdersTab: String
    val emptyOrdersTitle: String
    val emptyOrdersSub: String
    val orderNumberPrefix: String
    val statusNew: String
    val statusAccepted: String
    val statusPacking: String
    val statusOutForDelivery: String
    val statusDelivered: String
    val statusCancelled: String
    val paymentStateCod: String
    val paymentStatePending: String
    val paymentStateConfirmed: String
    val orderTrackingTitle: String
    val orderReceivedBanner: String
    val orderTimelineTitle: String
    val orderedItemsTitle: String
    val cancelOrderBtn: String
    val cancelOrderConfirmTitle: String
    val cancelOrderConfirmBody: String
    val cancelNotAllowedCallShop: String
    val simulateNextStepBtn: String

    // Substitution Request
    val substitutionBannerTitle: String
    val substitutionCountdownLabel: String
    val substitutionOriginalLabel: String
    val substitutionProposedLabel: String
    val substitutionTimeoutNote: String
    val approveSubstituteBtn: String
    val declineRemoveItemBtn: String
    val substitutionApprovedStatus: String
    val substitutionDeclinedStatus: String
    val substitutionTimedOutStatus: String

    // Reorder Review Sheet
    val reorderReviewTitle: String
    val reorderIssuesSummary: String
    val reorderAllGoodSummary: String
    val reorderPriceChangedFromTo: String
    val addSelectedToBasketBtn: String

    // Profile & Settings
    val profileTitle: String
    val signedInAs: String
    val languageSettingTitle: String
    val savedAddressesSetting: String
    val shopContactAndPolicy: String
    val supportHelpSetting: String
    val experimentControlsSetting: String
    val experimentControlsSub: String
    val deleteAccountSetting: String
    val deleteAccountDialogTitle: String
    val deleteAccountDialogBody: String
    val deleteAccountConfirmBtn: String
    val logoutSetting: String
    val cancelAction: String
    val retryAction: String
    val dismissAction: String
    val backAction: String

    // Shop Info & Policy
    val shopInfoTitle: String
    val storeAddressLabel: String
    val storeHoursLabel: String
    val deliveryAreaLabel: String
    val deliveryChargesLabel: String
    val returnsPolicyTitle: String
    val returnsPolicyBody: String
    val weighedPolicyTitle: String
    val weighedPolicyBody: String
    val paymentPolicyTitle: String
    val paymentPolicyBody: String

    // System States
    val offlineBannerTitle: String
    val offlineBannerBody: String
    val shopClosedBannerTitle: String
    val shopClosedBannerBody: String
    val shopPausedBannerTitle: String
    val shopPausedBannerBody: String
    val maintenanceTitle: String
    val maintenanceBody: String
    val genericErrorTitle: String
    val genericErrorBody: String
    val orderingDisabledReasonPrefix: String
    val dialerSimulatedToast: String

    // Experiment / QA Controls
    val demoLabTitle: String
    val demoLabSubtitle: String
    val demoJourneysSection: String
    val demoScreenStateSection: String
    val demoShopRulesSection: String
    val demoEdgeTriggersSection: String
    val demoResetAll: String

    // AI Assistant & Agent Access
    val agentAccessTitle: String
    val agentAccessMenuTitle: String
    val agentAccessMenuSub: String
    val agentReadyBadge: String
    val agentPausedBadge: String
    val agentVerifiedAccountTitle: String
    val agentNotVerifiedTitle: String
    val agentAllowOrdersLabel: String
    val agentAllowOrdersSub: String
    val agentDefaultsSection: String
    val agentSpendCapLabel: String
    val agentNoLimitLabel: String
    val agentConfirmationHookLabel: String
    val agentConfirmationAutoActive: String
    val agentConfirmationHookNote: String
    val agentSimulatorSection: String
    val agentSimulatorSubtitle: String
    val agentSimulatorInputHint: String
    val agentSimulatorSendBtn: String
    val agentPromptPriceCheck: String
    val agentPromptQuoteTotal: String
    val agentPromptPlaceOrder: String
    val agentPromptTrackOrder: String
    val agentShowJsonLabel: String
    val agentHideJsonLabel: String
    val agentViewPlacedOrderBtn: String
    val agentActivityLogTitle: String
    val agentActivityEmpty: String
    val agentConnectedStandardsTitle: String
    val agentConnectedStandardsBody: String
    val orderedViaAgentBadge: String
}

object EnglishStrings : AppStrings {
    override val language = AppLanguage.EN
    override val shopName = "Sri Amman Stores"
    override val shopTagline = "Super Market • Besant Nagar, Chennai"
    override val chooseLanguageTitle = "Choose your language"
    override val chooseLanguageSubtitle = "You can switch between Tamil and English anytime from the top bar or Account."
    override val languageChangeLaterHint = "Saved automatically on this phone"
    override val continueAction = "Continue"
    override val tamilLabel = "தமிழ்"
    override val englishLabel = "English"

    override val navHome = "Home"
    override val navCategories = "Categories"
    override val navCart = "Cart"
    override val navOrders = "Orders"
    override val navAccount = "Account"

    override val loginTitle = "Sign in with your mobile"
    override val loginSubtitle = "Enter your +91 mobile number. Once verified, you stay signed in."
    override val phoneNumberLabel = "Mobile Number"
    override val phoneHint = "10-digit mobile number"
    override val sendOtp = "Send OTP"
    override val enterOtpTitle = "Enter 6-digit OTP"
    override val otpSentToPrefix = "OTP sent to +91 "
    override val otpHint = "Enter 6-digit code"
    override val verifyAndContinue = "Verify & Continue"
    override val resendOtp = "Resend OTP"
    override val resendInSeconds = "Resend in %ds"
    override val changeNumber = "Change number"
    override val invalidPhoneError = "Please enter a valid 10-digit Indian mobile number."
    override val invalidOtpError = "Incorrect OTP. %d attempts remaining."
    override val tooManyAttemptsError = "Too many wrong attempts. Please wait a few minutes or call the shop to order."
    override val loginUnavailableHint = "Having trouble signing in? Call the shop directly."
    override val blockedAccountTitle = "Ordering paused for this number"
    override val blockedAccountBody = "Your phone number is currently restricted from placing online orders. Please call Sri Amman Stores for assistance."
    override val callTheShop = "Call Shop"
    override val callShopForHelp = "Call Sri Amman Stores"
    override val mockOtpTip = "Demo OTP: 123456 (enter any wrong code 3x to test lockout)"
    override val demoLoginPresetsTitle = "Quick Test Journeys"
    override val presetLakshmiTa = "UJ-1: Lakshmi (Tamil, Repeat)"
    override val presetKarthikNew = "UJ-2: Karthik (New + UPI)"

    override val deliveryLocationTitle = "Delivery Location"
    override val savedAddressesTitle = "Saved Addresses"
    override val addNewAddress = "Add New Address"
    override val editAddress = "Edit Address"
    override val deleteAddress = "Delete"
    override val maxAddressesHint = "You can save up to 5 delivery addresses."
    override val dropPinPrompt = "1. Drop your delivery pin in Besant Nagar"
    override val pinOnlyNoSearchNote = "Tap the map or a nearby street pin below, then type your house address."
    override val tapMapToMovePin = "Tap anywhere on map to place pin"
    override val quickLocationPins = "Nearby landmarks"
    override val insideRadiusTitle = "We deliver here! (%.1f km from shop)"
    override val outsideRadiusTitle = "Outside delivery area (%.1f km away • max %.1f km)"
    override val outsideRadiusBody = "Sri Amman Stores currently delivers only within this radius. You can still browse products or save this address, but ordering is disabled for this pin."
    override val addressLineLabel = "Door No., Street & Apartment"
    override val addressLineHint = "e.g., No. 14, 2nd Avenue, Besant Nagar"
    override val landmarkLabel = "Nearby Landmark"
    override val landmarkHint = "e.g., Near Ashtalakshmi Kovil / Bus Depot"
    override val contactPhoneLabel = "Delivery Contact Phone"
    override val addressTagLabel = "Address Label"
    override val tagHome = "Home"
    override val tagWork = "Work"
    override val tagOther = "Other"
    override val saveAddress = "Save Address"
    override val saveAndStartShopping = "Save & Start Shopping"
    override val saveEvenIfOutside = "Save Address (Browse Only)"
    override val deliverTo = "Deliver to"
    override val selectDeliveryAddress = "Set delivery location"
    override val outOfAreaBadge = "Out of area"
    override val distanceAwayFormat = "%.1f km"
    override val defaultBadge = "Selected"
    override val changeAction = "Change"
    override val emptyAddressesTitle = "No saved addresses yet"
    override val emptyAddressesSub = "Drop a pin to check if we deliver to your street before building your basket."

    override val shopOpenBadge = "Open"
    override val shopClosedBadge = "Closed"
    override val shopPausedBadge = "Paused"
    override val searchPlaceholder = "What do you need? (e.g. arisi, dal, oil)"
    override val deliveryRuleFreeAll = "Free home delivery within %.1f km"
    override val deliveryRuleFreeAbove = "Free delivery within %.1f km on orders %s+"
    override val deliveryRuleFeeBelow = "%s delivery fee below minimum"
    override val deliveryRuleMinBlock = "Minimum order %s for delivery"
    override val orderAgainTitle = "Order Again"
    override val reorderOneTap = "Reorder"
    override val shopByCategoryTitle = "Shop by Category"
    override val seeAll = "See all"
    override val allCategoriesChip = "All"
    override val allProductsTitle = "Daily Essentials"
    override val productsCountFormat = "%d Products"
    override val sortLabel = "Sort"
    override val filterLabel = "Filter"
    override val filterAndSortTitle = "Filter & Sort"
    override val sortRelevance = "Relevance"
    override val sortPriceLow = "Price: Low to High"
    override val sortPriceHigh = "Price: High to Low"
    override val filterInStockOnly = "Available today only"
    override val filterWeighedOnly = "Loose / Weighed items"
    override val filterOffersOnly = "Items with MRP savings"
    override val clearFilters = "Clear"
    override val applyAction = "Apply"
    override val gridViewDesc = "Switch to Grid view"
    override val listViewDesc = "Switch to List view"
    override val promoCardFreeTitle = "Own Shop Riders"
    override val promoCardFreeSub = "Fast neighborhood delivery"
    override val promoCardReorderTitle = "1-Tap Repeat"
    override val promoCardReorderSub = "Reorder last basket"
    override val promoCardLooseTitle = "Fresh Loose Items"
    override val promoCardLooseSub = "Weighed fresh at counter"
    override val adBestOfferBadge = "BEST OFFER"
    override val adBestOfferKicker = "GET UP TO"
    override val adBestOfferHeadlineFormat = "%d%% OFF!"
    override val adBestOfferFallbackHeadline = "DAILY DEALS!"
    override val adBestOfferSub = "Below MRP on essentials"
    override val adShopNowCta = "Shop now"
    override val adLooseBadge = "FRESH WEIGHED"
    override val adLooseKicker = "STRAIGHT FROM COUNTER"
    override val adLooseHeadline = "RICE & DALS"
    override val adLooseSub = "Loose packs in 250g steps"
    override val adDeliveryBadge = "NO EXTRA FEE"
    override val adDeliveryKicker = "OWN SHOP RIDERS"
    override val adDeliveryHeadlineFree = "FREE DELIVERY"
    override val adDeliveryHeadlinePaid = "FAST DELIVERY"
    override val adDeliverySub = "COD, Doorstep UPI & QR Pay"
    override val adReorderBadge = "QUICK REPEAT"
    override val adReorderKicker = "SAVE TIME TODAY"
    override val adReorderHeadline = "ORDER AGAIN"
    override val adReorderSub = "Repeat your last basket in 1 tap"
    override val adMidComboBadge = "KITCHEN SPECIAL"
    override val adMidComboTitle = "Spices, Oils & Masala Deals"
    override val adMidComboSub = "Stock up your pantry & save below MRP"

    override val addBtn = "ADD"
    override val addToCartBtn = "ADD TO CART"
    override val notAvailableToday = "Not available today"
    override val mrpPrefix = "MRP "
    override val offBadgeFormat = "%d%% OFF"
    override val savePrefix = "Save "
    override val estimatedBadge = "Est."
    override val finalPriceAfterWeighing = "Final price after weighing"
    override val weighedItemNoteTitle = "Weighed Loose Item"
    override val weighedItemNoteBody = "Choose an approximate weight in fixed steps. The shop weighs it fresh and updates the final price before delivery."
    override val chooseWeightLabel = "Select Weight"
    override val estimatedPriceLabel = "Estimated Price"
    override val homeDeliveryOnly = "Home delivery only"
    override val otherSizesBrandsTitle = "Other Packs & Brands"
    override val itemNoteLabel = "Note for Shopkeeper (optional)"
    override val itemNoteHint = "e.g., Green bananas, less spicy, medium size"
    override val saveNoteAction = "Save Note"
    override val maxQtyReachedFormat = "Only %d units allowed per order"
    override val qtyPrefix = "QTY: "
    override val viewBasketBar = "%d items • %s"

    override val searchTitle = "Search Groceries"
    override val recentSearches = "Recent Searches"
    override val clearAll = "Clear All"
    override val searchMinCharsHint = "Type at least 2 letters in English, Tamil, or Tanglish (e.g. arisi, paruppu, manjal, ennai)."
    override val searchTranslitHint = "Try: arisi, paruppu, manjal, sarkarai, ennai, puli"
    override val searchEmptyTitle = "We did not find any results for your selection"
    override val searchEmptySub = "Try another spelling or call Sri Amman Stores — we may still have it in stock at the counter."
    override val searchCallShopPrompt = "Can't find an item?"

    override val basketTitle = "Your Basket"
    override val basketEmptyTitle = "Your basket is empty"
    override val basketEmptySub = "Forgot to buy something? Don't worry! Browse our daily groceries or reorder a past basket."
    override val startShopping = "START SHOPPING"
    override val continueShopping = "CONTINUE SHOPPING"
    override val proceedToCheckout = "PROCEED TO CHECKOUT"
    override val saveForLater = "SAVE FOR LATER"
    override val moveToCart = "MOVE TO CART"
    override val savedForLaterTitle = "Saved for Later"
    override val removeAction = "Remove"
    override val addNoteShort = "+ Add note"
    override val editNoteShort = "Edit note"
    override val billSummaryTitle = "Bill Summary"
    override val billMrpTotal = "MRP Total"
    override val billProductSavings = "Product Savings"
    override val billDeliveryFee = "Delivery Fee"
    override val freeLabel = "FREE"
    override val billSubtotal = "Subtotal"
    override val billTotalToPay = "Total Amount to Pay"
    override val youSavedBanner = "YOU SAVED %s on this basket"
    override val estimatedTotalFootnote = "* Includes weighed loose items. Final amount is confirmed after weighing at the shop."
    override val forgotSomethingNudge = "Forgot to buy something? Don't worry!"
    override val priceUpdatedTag = "Price updated: %s → %s"
    override val unavailableInBasketTag = "Not available today — please remove to checkout"

    override val checkoutTitle = "Checkout"
    override val deliveryAddressSection = "Delivery Address"
    override val deliveryInfoSection = "Delivery Details"
    override val paymentMethodSection = "Payment Method"
    override val paymentCodTitle = "Cash on Delivery (COD)"
    override val paymentCodSub = "Pay via Cash, UPI at doorstep, or POS card machine when groceries arrive"
    override val paymentUpiDoorTitle = "UPI at the Door (Pay after packing)"
    override val paymentUpiDoorSub = "Scan the QR on our rider's phone after weighing & packing"
    override val paymentPayNowUpiTitle = "Pay with UPI (QR Code)"
    override val paymentPayNowUpiSub = "Generates & opens a live UPI QR code with 5-min timer"
    override val noProofUploadNote = "No screenshot or payment proof upload needed."
    override val priceChangedAlertTitle = "Price changed since you added to basket"
    override val priceChangedAlertBody = "The shop updated prices for one or more items. Please review the new total below and confirm to continue."
    override val acceptUpdatedPricesCheckbox = "I confirm the updated prices and new total"
    override val unavailableBlockerTitle = "Some items are no longer available today"
    override val unavailableBlockerBody = "Remove unavailable items from your basket before placing this order."
    override val removeUnavailableBtn = "Remove Unavailable Items"
    override val belowMinimumBlockTitle = "Add %s more to reach the minimum order for delivery"
    override val belowMinimumFeeNotice = "Orders below %s include a %s delivery fee."
    override val tooManyOpenOrdersTitle = "Maximum %d open orders reached"
    override val tooManyOpenOrdersBody = "Please wait for an active order to be delivered before placing another, or call the shop to add items."
    override val placeOrderBtn = "PLACE ORDER"
    override val placingOrderBtn = "Placing order..."
    override val payAndPlaceOrderBtn = "GENERATE UPI QR & PAY"
    override val duplicateSubmitProtected = "Order submission protected against double tap"
    override val cartAndCheckoutTitle = "Cart & Checkout"
    override val cartItemsSummaryTitle = "Your Cart (%d)"
    override val manageFullBasketAction = "Notes & Saved"
    override val fulfillmentMethodTitle = "How would you like your order?"
    override val fulfillmentDeliveryTitle = "Home Delivery"
    override val fulfillmentDeliverySub = "Delivered to your doorstep"
    override val fulfillmentPickupTitle = "Store Pickup"
    override val fulfillmentPickupSub = "Collect at counter • FREE"
    override val pickupLocationSection = "Pickup Store"
    override val pickupStoreAddress = "Sri Amman Stores, 2nd Avenue, Besant Nagar, Chennai"
    override val pickupHoursFormat = "Counter open today: %s – %s"
    override val pickupNoFeeBadge = "₹0 Delivery Fee"
    override val deliveryTimeSection = "Select Delivery Time"
    override val pickupTimeSection = "Select Pickup Time"
    override val scheduleDayToday = "Today"
    override val scheduleDayTomorrow = "Tomorrow"
    override val contactInfoSection = "Contact Information"
    override val contactNameLabel = "Full Name"
    override val contactNameHint = "e.g., Lakshmi Narayanan"
    override val contactNameError = "Please enter your name (at least 2 characters)"
    override val contactPhoneFieldLabel = "Mobile Number"
    override val contactPhoneError = "Please enter a valid 10-digit mobile number"
    override val contactInstructionsLabel = "Delivery / Pickup Instructions (optional)"
    override val contactDeliveryInstructionsHint = "e.g., Call on arrival, leave at security gate"
    override val contactPickupInstructionsHint = "e.g., Pack in cloth bag, I will arrive by bike"
    override val paymentCounterCashTitle = "Pay at Counter (COD)"
    override val paymentCounterCashSub = "Pay via Cash, Counter UPI, or POS card machine when collecting"
    override val paymentCounterUpiTitle = "UPI at Counter"
    override val paymentCounterUpiSub = "Scan our store UPI QR when collecting your order"
    override val orderFulfillmentLabel = "Fulfillment"
    override val orderScheduledTimeLabel = "Scheduled Time"
    override val orderContactLabel = "Contact"
    override val orderInstructionsLabel = "Instructions"
    override val fillContactPrompt = "Enter your name and 10-digit mobile number to place order"

    override val upiHandoffTitle = "Pay with UPI QR"
    override val upiExactAmountLabel = "Exact Amount to Pay"
    override val upiMerchantLabel = "Paying Sri Amman Stores"
    override val upiChooseAppTitle = "Select your UPI app"
    override val upiSimulateCompleteBtn = "I Completed UPI Payment"
    override val upiCancelReturnBtn = "Cancel & Choose Another Method"
    override val upiNoScreenshotBanner = "Do not take or upload a screenshot. After paying, tap below and the shop will confirm your payment."
    override val upiPendingShopConfirmation = "Payment pending shop confirmation"
    override val codChipCash = "Cash"
    override val codChipDoorstepUpi = "UPI at Doorstep"
    override val codChipCounterUpi = "Counter UPI"
    override val codChipPosCards = "POS Machine (Cards)"
    override val upiQrChipLiveQr = "Live QR Code"
    override val upiQrChipTimer = "5 Min Timer"
    override val upiQrChipAnyApp = "Any UPI App"
    override val upiQrSubtitle = "Scan with GPay, PhonePe, Paytm, BHIM or any UPI app"
    override val upiQrExpiresInFormat = "QR valid for %s"
    override val upiQrExpiringSoonFormat = "Expiring soon • %s"
    override val upiQrExpiredTitle = "QR Code Expired"
    override val upiQrExpiredBody = "For your security, payment QR codes expire after 5 minutes. Generate a fresh QR code to pay."
    override val upiQrRegenerateBtn = "Regenerate QR Code"
    override val upiQrCopyIdBtn = "Copy UPI ID"
    override val upiQrCopiedMsg = "UPI ID copied"
    override val upiQrOpenAppBtn = "Open UPI App on This Phone"
    override val upiQrAppUnavailableMsg = "No UPI app installed on this phone. Scan the QR code above from any UPI app."
    override val upiQrSupportedAppsLabel = "Works with all UPI apps"
    override val upiQrScanHint = "Exact amount is pre-filled automatically when scanned"

    override val ordersTitle = "My Orders"
    override val activeOrdersTab = "Active"
    override val pastOrdersTab = "Past Orders"
    override val emptyOrdersTitle = "No orders yet"
    override val emptyOrdersSub = "Your active deliveries and past baskets for 1-tap reorder will appear here."
    override val orderNumberPrefix = "Order #"
    override val statusNew = "New"
    override val statusAccepted = "Accepted"
    override val statusPacking = "Packing"
    override val statusOutForDelivery = "Out for delivery"
    override val statusDelivered = "Delivered"
    override val statusCancelled = "Cancelled"
    override val paymentStateCod = "Pay on delivery"
    override val paymentStatePending = "Payment pending shop confirmation"
    override val paymentStateConfirmed = "Payment confirmed"
    override val orderTrackingTitle = "Order Details"
    override val orderReceivedBanner = "Order received! We will notify you once the shop accepts it."
    override val orderTimelineTitle = "Order Status"
    override val orderedItemsTitle = "Items in Order"
    override val cancelOrderBtn = "Cancel Order"
    override val cancelOrderConfirmTitle = "Cancel this order?"
    override val cancelOrderConfirmBody = "Orders can only be cancelled while still New. Do you want to cancel?"
    override val cancelNotAllowedCallShop = "Order is already being handled. To change or cancel, please call the shop."
    override val simulateNextStepBtn = "Demo: Advance Status"

    override val substitutionBannerTitle = "Item Unavailable — Substitute Proposed"
    override val substitutionCountdownLabel = "Respond in %s"
    override val substitutionOriginalLabel = "Unavailable item"
    override val substitutionProposedLabel = "Shop's suggested substitute"
    override val substitutionTimeoutNote = "If you don't respond before the timer ends, this item will be removed automatically."
    override val approveSubstituteBtn = "Approve Substitute"
    override val declineRemoveItemBtn = "Decline & Remove"
    override val substitutionApprovedStatus = "Substitute approved and added to your order"
    override val substitutionDeclinedStatus = "Substitute declined — item removed from bill"
    override val substitutionTimedOutStatus = "Timed out — unavailable item was removed automatically"

    override val reorderReviewTitle = "Review Reorder Items"
    override val reorderIssuesSummary = "%d not available today • %d price updated"
    override val reorderAllGoodSummary = "All items are available at the same price."
    override val reorderPriceChangedFromTo = "Price changed: %s → %s"
    override val addSelectedToBasketBtn = "Add %d Items to Basket"

    override val profileTitle = "My Account"
    override val signedInAs = "Signed in as"
    override val languageSettingTitle = "App Language (தமிழ் / English)"
    override val savedAddressesSetting = "Saved Delivery Addresses"
    override val shopContactAndPolicy = "Shop Contact & Store Policy"
    override val supportHelpSetting = "Need Help? Call Sri Amman Stores"
    override val experimentControlsSetting = "UI/UX Test Lab (Demo States)"
    override val experimentControlsSub = "Simulate offline, closed, UJ-1, UJ-2, price changes, UPI"
    override val deleteAccountSetting = "Delete Account"
    override val deleteAccountDialogTitle = "Delete your account?"
    override val deleteAccountDialogBody = "This removes your saved addresses, basket, and signs you out of Sri Amman Stores on this device."
    override val deleteAccountConfirmBtn = "Delete Account"
    override val logoutSetting = "Log Out"
    override val cancelAction = "Cancel"
    override val retryAction = "Retry"
    override val dismissAction = "Dismiss"
    override val backAction = "Back"

    override val shopInfoTitle = "Shop Info & Policies"
    override val storeAddressLabel = "Store Address"
    override val storeHoursLabel = "Opening Hours"
    override val deliveryAreaLabel = "Delivery Radius"
    override val deliveryChargesLabel = "Delivery Charges"
    override val returnsPolicyTitle = "Returns & Replacements"
    override val returnsPolicyBody = "Please check items at delivery. If any item is damaged or wrong, call Sri Amman Stores the same day and our rider will replace or refund it."
    override val weighedPolicyTitle = "Loose & Weighed Items"
    override val weighedPolicyBody = "Rice, dals, and loose staples are weighed at the store counter. Prices shown in the app are estimates; the final bill reflects actual counter weight."
    override val paymentPolicyTitle = "Payments"
    override val paymentPolicyBody = "COD accepts Cash, UPI at doorstep, or POS card machine. You can also pay instantly via live UPI QR code. We never ask for payment screenshots."

    override val offlineBannerTitle = "You are offline"
    override val offlineBannerBody = "You can browse the saved catalog, but placing orders is disabled until connection returns."
    override val shopClosedBannerTitle = "Shop is currently closed (%s – %s)"
    override val shopClosedBannerBody = "You can browse and prepare your basket, but ordering opens when the shop reopens."
    override val shopPausedBannerTitle = "Shop has temporarily paused new orders"
    override val shopPausedBannerBody = "We are catching up on current orders. Browsing is open — please check back shortly or call us."
    override val maintenanceTitle = "Under Short Maintenance"
    override val maintenanceBody = "We are updating today's store catalog. Please try again in a few minutes or call Sri Amman Stores to order by phone."
    override val genericErrorTitle = "Something went wrong"
    override val genericErrorBody = "We couldn't load this right now. Please try again or call the shop."
    override val orderingDisabledReasonPrefix = "Ordering disabled: "
    override val dialerSimulatedToast = "Calling %s..."

    override val demoLabTitle = "UI/UX Experiment Controls"
    override val demoLabSubtitle = "Switch journeys, shop rules, and edge states live across all screens."
    override val demoJourneysSection = "User Journeys"
    override val demoScreenStateSection = "Screen & Network States"
    override val demoShopRulesSection = "Shop Rules & Payments"
    override val demoEdgeTriggersSection = "Checkout & Order Edge Cases"
    override val demoResetAll = "Reset Defaults"

    override val agentAccessTitle = "AI Assistant & Agent Access"
    override val agentAccessMenuTitle = "AI Assistant & Agent Ordering"
    override val agentAccessMenuSub = "Let Gemini or mobile AI check prices & place orders"
    override val agentReadyBadge = "Agent Ready"
    override val agentPausedBadge = "Paused"
    override val agentVerifiedAccountTitle = "Verified for AI Ordering"
    override val agentNotVerifiedTitle = "Sign in to enable AI Ordering"
    override val agentAllowOrdersLabel = "Allow AI Assistant to Place Orders"
    override val agentAllowOrdersSub = "Verified phone account can ask Gemini or mobile AI to check prices and order automatically"
    override val agentDefaultsSection = "Default Preferences & Safety"
    override val agentSpendCapLabel = "Maximum per automatic AI order"
    override val agentNoLimitLabel = "No limit"
    override val agentConfirmationHookLabel = "Order Confirmation Mode"
    override val agentConfirmationAutoActive = "Direct Auto-Order (Active)"
    override val agentConfirmationHookNote = "Step-up confirmation hook is built in and ready for future voice/PIN approval."
    override val agentSimulatorSection = "Try Mobile AI Assistant Live"
    override val agentSimulatorSubtitle = "Test how Gemini or an elder's mobile assistant checks prices, calculates totals, and places orders using the real tools."
    override val agentSimulatorInputHint = "Ask e.g. \"How much is Ponni rice & oil?\" or \"Order rice\""
    override val agentSimulatorSendBtn = "Ask"
    override val agentPromptPriceCheck = "Price of Ponni rice & oil"
    override val agentPromptQuoteTotal = "Total for 1 Ponni rice + 2 turmeric"
    override val agentPromptPlaceOrder = "Place order for Ponni rice & oil"
    override val agentPromptTrackOrder = "Where is my latest order?"
    override val agentShowJsonLabel = "View Agent Tool JSON"
    override val agentHideJsonLabel = "Hide Agent Tool JSON"
    override val agentViewPlacedOrderBtn = "View Placed Order"
    override val agentActivityLogTitle = "Recent AI Agent Activity"
    override val agentActivityEmpty = "No AI assistant calls yet. Tap a test prompt above or ask your phone's AI assistant."
    override val agentConnectedStandardsTitle = "How Mobile Agents Connect"
    override val agentConnectedStandardsBody = "Exposes 7 Android AppFunctions tools for Gemini (Android 16+), plus ammanstores://agent deep links and structured Android Intents for all devices."
    override val orderedViaAgentBadge = "Ordered via AI Assistant"
}

object TamilStrings : AppStrings {
    override val language = AppLanguage.TA
    override val shopName = "ஸ்ரீ அம்மன் ஸ்டோர்ஸ்"
    override val shopTagline = "சூப்பர் மார்க்கெட் • பெசன்ட் நகர், சென்னை"
    override val chooseLanguageTitle = "உங்கள் மொழியைத் தேர்ந்தெடுக்கவும்"
    override val chooseLanguageSubtitle = "எப்போது வேண்டுமானாலும் தமிழ் மற்றும் ஆங்கிலத்திற்கு மாறலாம்."
    override val languageChangeLaterHint = "இந்த போனில் தானாக சேமிக்கப்படும்"
    override val continueAction = "தொடரவும்"
    override val tamilLabel = "தமிழ்"
    override val englishLabel = "English"

    override val navHome = "முகப்பு"
    override val navCategories = "பிரிவுகள்"
    override val navCart = "கூடை"
    override val navOrders = "ஆர்டர்கள்"
    override val navAccount = "கணக்கு"

    override val loginTitle = "மொபைல் எண்ணுடன் உள்நுழையவும்"
    override val loginSubtitle = "உங்கள் +91 மொபைல் எண்ணை உள்ளிடவும். ஒருமுறை சரிபார்த்தால் போதும்."
    override val phoneNumberLabel = "மொபைல் எண்"
    override val phoneHint = "10 இலக்க மொபைல் எண்"
    override val sendOtp = "OTP அனுப்புக"
    override val enterOtpTitle = "6 இலக்க OTP ஐ உள்ளிடவும்"
    override val otpSentToPrefix = "+91 என்ற எண்ணுக்கு OTP அனுப்பப்பட்டது: "
    override val otpHint = "6 இலக்க குறியீடு"
    override val verifyAndContinue = "சரிபார்த்து தொடரவும்"
    override val resendOtp = "மீண்டும் OTP அனுப்புக"
    override val resendInSeconds = "%d வினாடிகளில் மீண்டும் அனுப்பலாம்"
    override val changeNumber = "எண்ணை மாற்று"
    override val invalidPhoneError = "சரியான 10 இலக்க மொபைல் எண்ணை உள்ளிடவும்."
    override val invalidOtpError = "தவறான OTP. இன்னும் %d முயற்சிகள் உள்ளன."
    override val tooManyAttemptsError = "அதிக தவறான முயற்சிகள். சிறிது நேரம் காத்திருக்கவும் அல்லது கடைக்கு அழைக்கவும்."
    override val loginUnavailableHint = "உள்நுழைவதில் சிக்கலா? கடைக்கு நேரடியாக அழைக்கவும்."
    override val blockedAccountTitle = "இந்த எண்ணுக்கு ஆர்டர் நிறுத்தப்பட்டுள்ளது"
    override val blockedAccountBody = "இந்த மொபைல் எண்ணில் ஆன்லைன் ஆர்டர் தற்காலிகமாக நிறுத்தப்பட்டுள்ளது. உதவிக்கு ஸ்ரீ அம்மன் ஸ்டோர்ஸ் கடைக்கு அழைக்கவும்."
    override val callTheShop = "கடைக்கு அழை"
    override val callShopForHelp = "ஸ்ரீ அம்மன் ஸ்டோர்ஸ் அழைக்கவும்"
    override val mockOtpTip = "சோதனை OTP: 123456 (3 முறை தவறான எண் போட்டால் பிழை வரும்)"
    override val demoLoginPresetsTitle = "விரைவு சோதனை ஓட்டங்கள்"
    override val presetLakshmiTa = "UJ-1: லக்ஷ்மி (தமிழ், மறுஆர்டர்)"
    override val presetKarthikNew = "UJ-2: கார்த்திக் (புதியவர் + UPI)"

    override val deliveryLocationTitle = "டெலிவரி முகவரி"
    override val savedAddressesTitle = "சேமித்த முகவரிகள்"
    override val addNewAddress = "புதிய முகவரி சேர்"
    override val editAddress = "முகவரி திருத்து"
    override val deleteAddress = "நீக்கு"
    override val maxAddressesHint = "அதிகபட்சம் 5 முகவரிகளை சேமிக்கலாம்."
    override val dropPinPrompt = "1. பெசன்ட் நகர் வரைபடத்தில் பின் வைக்கவும்"
    override val pinOnlyNoSearchNote = "வரைபடத்தில் தட்டி பின் வைத்து, உங்கள் வீட்டு முகவரியை தட்டச்சு செய்யவும்."
    override val tapMapToMovePin = "பின் மாற்ற வரைபடத்தில் தட்டவும்"
    override val quickLocationPins = "அருகிலுள்ள இடங்கள்"
    override val insideRadiusTitle = "இங்கு டெலிவரி உண்டு! (கடையிலிருந்து %.1f கி.மீ)"
    override val outsideRadiusTitle = "டெலிவரி பகுதிக்கு வெளியே (%.1f கி.மீ • வரம்பு %.1f கி.மீ)"
    override val outsideRadiusBody = "ஸ்ரீ அம்மன் ஸ்டோர்ஸ் இந்த தொலைவுக்குள் மட்டுமே டெலிவரி செய்கிறது. பொருட்களைப் பார்க்கலாம், ஆனால் இந்த முகவரிக்கு ஆர்டர் செய்ய முடியாது."
    override val addressLineLabel = "வீட்டு எண், தெரு & அபார்ட்மெண்ட்"
    override val addressLineHint = "உதா: எண் 14, 2வது அவென்யூ, பெசன்ட் நகர்"
    override val landmarkLabel = "அருகிலுள்ள அடையாளம்"
    override val landmarkHint = "உதா: அஷ்டலக்ஷ்மி கோவில் / பஸ் டிப்போ அருகில்"
    override val contactPhoneLabel = "தொடர்பு மொபைல் எண்"
    override val addressTagLabel = "முகவரி பெயர்"
    override val tagHome = "வீடு"
    override val tagWork = "அலுவலகம்"
    override val tagOther = "மற்றவை"
    override val saveAddress = "முகவரியை சேமி"
    override val saveAndStartShopping = "சேமித்து வாங்கத் தொடங்கு"
    override val saveEvenIfOutside = "சேமி (பார்க்க மட்டும்)"
    override val deliverTo = "டெலிவரி இடம்"
    override val selectDeliveryAddress = "டெலிவரி இடத்தைத் தேர்ந்தெடு"
    override val outOfAreaBadge = "பகுதிக்கு வெளியே"
    override val distanceAwayFormat = "%.1f கி.மீ"
    override val defaultBadge = "தேர்ந்தெடுக்கப்பட்டது"
    override val changeAction = "மாற்று"
    override val emptyAddressesTitle = "சேமித்த முகவரிகள் இல்லை"
    override val emptyAddressesSub = "வாங்கத் தொடங்கும் முன் உங்கள் தெருவில் டெலிவரி உள்ளதா எனப் பார்க்க பின் வைக்கவும்."

    override val shopOpenBadge = "திறந்துள்ளது"
    override val shopClosedBadge = "மூடப்பட்டுள்ளது"
    override val shopPausedBadge = "இடைநிறுத்தம்"
    override val searchPlaceholder = "என்ன வேண்டும்? (உதா: அரிசி, arisi, பருப்பு)"
    override val deliveryRuleFreeAll = "%.1f கி.மீ வரை இலவச வீட்டு டெலிவரி"
    override val deliveryRuleFreeAbove = "%.1f கி.மீ வரை %s+ ஆர்டருக்கு இலவச டெலிவரி"
    override val deliveryRuleFeeBelow = "குறைந்தபட்சத்திற்கு கீழ் %s டெலிவரி கட்டணம்"
    override val deliveryRuleMinBlock = "டெலிவரிக்கு குறைந்தபட்சம் %s ஆர்டர்"
    override val orderAgainTitle = "மீண்டும் ஆர்டர் செய்க"
    override val reorderOneTap = "மறுஆர்டர்"
    override val shopByCategoryTitle = "பிரிவு வாரியாக வாங்க"
    override val seeAll = "அனைத்தும்"
    override val allCategoriesChip = "அனைத்தும்"
    override val allProductsTitle = "அன்றாட மளிகைப் பொருட்கள்"
    override val productsCountFormat = "%d பொருட்கள்"
    override val sortLabel = "வரிசை"
    override val filterLabel = "வடிகட்டி"
    override val filterAndSortTitle = "வடிகட்டி & வரிசை"
    override val sortRelevance = "பொருத்தம்"
    override val sortPriceLow = "விலை: குறைவிலிருந்து அதிகம்"
    override val sortPriceHigh = "விலை: அதிகத்திலிருந்து குறைவு"
    override val filterInStockOnly = "இன்று கிடைப்பவை மட்டும்"
    override val filterWeighedOnly = "எடை போடும் பொருட்கள்"
    override val filterOffersOnly = "தள்ளுபடி உள்ளவை மட்டும்"
    override val clearFilters = "அழி"
    override val applyAction = "பயன்படுத்து"
    override val gridViewDesc = "கட்ட வடிவம்"
    override val listViewDesc = "பட்டியல் வடிவம்"
    override val promoCardFreeTitle = "கடை ஊழியர் டெலிவரி"
    override val promoCardFreeSub = "அருகிலேயே விரைவு சேவை"
    override val promoCardReorderTitle = "ஒரே தட்டில் மறுஆர்டர்"
    override val promoCardReorderSub = "கடந்த பட்டியலை மீண்டும் வாங்கு"
    override val promoCardLooseTitle = "புதிய எடை பொருட்கள்"
    override val promoCardLooseSub = "கடையில் எடை போட்டு தருவோம்"
    override val adBestOfferBadge = "சிறந்த சலுகை"
    override val adBestOfferKicker = "அதிகபட்சம்"
    override val adBestOfferHeadlineFormat = "%d%% தள்ளுபடி!"
    override val adBestOfferFallbackHeadline = "தினசரி சலுகை!"
    override val adBestOfferSub = "MRP விட குறைந்த விலை"
    override val adShopNowCta = "வாங்க"
    override val adLooseBadge = "புதிய எடை"
    override val adLooseKicker = "கடை கவுண்டரிலிருந்து"
    override val adLooseHeadline = "அரிசி & பருப்பு"
    override val adLooseSub = "250கி முதல் விருப்ப எடையில்"
    override val adDeliveryBadge = "கட்டணம் இல்லை"
    override val adDeliveryKicker = "கடை ஊழியர் சேவை"
    override val adDeliveryHeadlineFree = "இலவச டெலிவரி"
    override val adDeliveryHeadlinePaid = "விரைவு டெலிவரி"
    override val adDeliverySub = "COD, வாசல் UPI & QR வசதி"
    override val adReorderBadge = "விரைவு மறுஆர்டர்"
    override val adReorderKicker = "நேரத்தை சேமிக்க"
    override val adReorderHeadline = "மீண்டும் ஆர்டர்"
    override val adReorderSub = "கடந்த பட்டியலை ஒரே தட்டில் சேர்"
    override val adMidComboBadge = "சமையல் சிறப்பு"
    override val adMidComboTitle = "மசாலா & எண்ணெய் சலுகைகள்"
    override val adMidComboSub = "அன்றாட சமையல் பொருட்களில் சேமிப்பு"

    override val addBtn = "சேர்"
    override val addToCartBtn = "கூடையில் சேர்"
    override val notAvailableToday = "இன்று கிடைக்கவில்லை"
    override val mrpPrefix = "MRP "
    override val offBadgeFormat = "%d%% தள்ளுபடி"
    override val savePrefix = "சேமிப்பு "
    override val estimatedBadge = "மதிப்பீடு"
    override val finalPriceAfterWeighing = "எடை போட்ட பிறகு இறுதி விலை"
    override val weighedItemNoteTitle = "எடை போடும் பொருள்"
    override val weighedItemNoteBody = "தோராயமான எடையைத் தேர்ந்தெடுக்கவும். கடையில் எடை போட்ட பிறகு இறுதி விலை உறுதி செய்யப்படும்."
    override val chooseWeightLabel = "எடையைத் தேர்ந்தெடுக்கவும்"
    override val estimatedPriceLabel = "மதிப்பிடப்பட்ட விலை"
    override val homeDeliveryOnly = "வீட்டு டெலிவரி மட்டும்"
    override val otherSizesBrandsTitle = "மற்ற அளவுகள் & பிராண்டுகள்"
    override val itemNoteLabel = "கடைக்காரருக்கு குறிப்பு (விருப்பம்)"
    override val itemNoteHint = "உதா: பச்சை வாழைக்காய், காரம் குறைவு, நடுத்தர அளவு"
    override val saveNoteAction = "குறிப்பு சேமி"
    override val maxQtyReachedFormat = "ஒரு ஆர்டருக்கு அதிகபட்சம் %d மட்டும்"
    override val qtyPrefix = "அளவு: "
    override val viewBasketBar = "%d பொருட்கள் • %s"

    override val searchTitle = "பொருட்கள் தேடு"
    override val recentSearches = "சமீபத்திய தேடல்கள்"
    override val clearAll = "அனைத்தும் அழி"
    override val searchMinCharsHint = "தமிழ், ஆங்கிலம் அல்லது தங்க்லீஷில் தேடுங்கள் (உதா: அரிசி, arisi, paruppu, manjal)."
    override val searchTranslitHint = "முயற்சி: arisi, அரிசி, paruppu, manjal, ennai, sarkarai"
    override val searchEmptyTitle = "உங்கள் தேடலுக்கு பொருட்கள் இல்லை"
    override val searchEmptySub = "வேறு வார்த்தையில் தேடுங்கள் அல்லது ஸ்ரீ அம்மன் ஸ்டோர்ஸ் கடைக்கு அழைத்துக் கேளுங்கள்."
    override val searchCallShopPrompt = "தேடும் பொருள் கிடைக்கவில்லையா?"

    override val basketTitle = "உங்கள் கூடை"
    override val basketEmptyTitle = "உங்கள் கூடை காலியாக உள்ளது"
    override val basketEmptySub = "ஏதாவது வாங்க மறந்துவிட்டீர்களா? கவலை வேண்டாம்! பொருட்களைத் தேடுங்கள் அல்லது பழைய ஆர்டரை மறுஆர்டர் செய்யுங்கள்."
    override val startShopping = "வாங்கத் தொடங்கு"
    override val continueShopping = "தொடர்ந்து வாங்கு"
    override val proceedToCheckout = "ஆர்டர் செய்ய தொடரவும்"
    override val saveForLater = "பின்னர் வாங்க சேமி"
    override val moveToCart = "கூடைக்கு நகர்த்து"
    override val savedForLaterTitle = "பின்னர் வாங்க சேமித்தவை"
    override val removeAction = "நீக்கு"
    override val addNoteShort = "+ குறிப்பு சேர்"
    override val editNoteShort = "குறிப்பு திருத்து"
    override val billSummaryTitle = "பில் விவரம்"
    override val billMrpTotal = "மொத்த MRP"
    override val billProductSavings = "பொருள் சேமிப்பு"
    override val billDeliveryFee = "டெலிவரி கட்டணம்"
    override val freeLabel = "இலவசம்"
    override val billSubtotal = "துணை மொத்தம்"
    override val billTotalToPay = "செலுத்த வேண்டிய மொத்தம்"
    override val youSavedBanner = "இந்த ஆர்டரில் உங்கள் சேமிப்பு %s"
    override val estimatedTotalFootnote = "* எடை போடும் பொருட்கள் உள்ளன. கடையில் எடை போட்ட பிறகு இறுதி தொகை உறுதி செய்யப்படும்."
    override val forgotSomethingNudge = "ஏதாவது வாங்க மறந்துவிட்டீர்களா? கவலை வேண்டாம்!"
    override val priceUpdatedTag = "விலை மாறியுள்ளது: %s → %s"
    override val unavailableInBasketTag = "இன்று கிடைக்கவில்லை — தொடர இதை நீக்கவும்"

    override val checkoutTitle = "ஆர்டர் உறுதிப்படுத்தல்"
    override val deliveryAddressSection = "டெலிவரி முகவரி"
    override val deliveryInfoSection = "டெலிவரி விவரம்"
    override val paymentMethodSection = "பணம் செலுத்தும் முறை"
    override val paymentCodTitle = "பொருள் வரும்போது பணம் (COD)"
    override val paymentCodSub = "ரொக்கம், வீட்டு வாசலில் UPI அல்லது POS கார்டு மெஷின் மூலம் செலுத்தலாம்"
    override val paymentUpiDoorTitle = "வீட்டு வாசலில் UPI (பேக் செய்த பிறகு)"
    override val paymentUpiDoorSub = "எடை & பேக்கிங் முடிந்த பின் ஊழியரின் போனில் QR ஸ்கேன் செய்க"
    override val paymentPayNowUpiTitle = "UPI மூலம் செலுத்து (QR குறியீடு)"
    override val paymentPayNowUpiSub = "5 நிமிட கால அளவு கொண்ட நேரடி UPI QR குறியீட்டை உருவாக்கி திறக்கும்"
    override val noProofUploadNote = "ஸ்கிரீன்ஷாட் அல்லது ஆதாரம் பதிவேற்றத் தேவையில்லை."
    override val priceChangedAlertTitle = "கூடையில் சேர்த்த பிறகு விலை மாறியுள்ளது"
    override val priceChangedAlertBody = "சில பொருட்களின் விலை மாறியுள்ளது. புதிய மொத்தத்தை பார்த்து உறுதிப்படுத்தவும்."
    override val acceptUpdatedPricesCheckbox = "புதிய விலை மற்றும் மொத்த தொகையை உறுதி செய்கிறேன்"
    override val unavailableBlockerTitle = "சில பொருட்கள் இன்று கிடைக்கவில்லை"
    override val unavailableBlockerBody = "ஆர்டர் செய்வதற்கு முன் கிடைக்காத பொருட்களை நீக்கவும்."
    override val removeUnavailableBtn = "கிடைக்காதவற்றை நீக்கு"
    override val belowMinimumBlockTitle = "டெலிவரிக்கு இன்னும் %s மதிப்புள்ள பொருட்கள் சேர்க்கவும்"
    override val belowMinimumFeeNotice = "%s கீழ் உள்ள ஆர்டர்களுக்கு %s டெலிவரி கட்டணம்."
    override val tooManyOpenOrdersTitle = "அதிகபட்சம் %d நடப்பு ஆர்டர்கள் உள்ளன"
    override val tooManyOpenOrdersBody = "தற்போதைய ஆர்டர் டெலிவரி ஆகும் வரை காத்திருக்கவும் அல்லது கடைக்கு அழைக்கவும்."
    override val placeOrderBtn = "ஆர்டர் செய்"
    override val placingOrderBtn = "ஆர்டர் பதிவாகிறது..."
    override val payAndPlaceOrderBtn = "UPI QR உருவாக்கி செலுத்து"
    override val duplicateSubmitProtected = "இருமுறை தட்டினாலும் ஒரு ஆர்டர் மட்டுமே பதிவாகும்"
    override val cartAndCheckoutTitle = "கூடை & ஆர்டர் உறுதி"
    override val cartItemsSummaryTitle = "உங்கள் கூடை (%d)"
    override val manageFullBasketAction = "குறிப்பு & சேமித்தவை"
    override val fulfillmentMethodTitle = "பொருட்களை எவ்வாறு பெறுவது?"
    override val fulfillmentDeliveryTitle = "வீட்டு டெலிவரி"
    override val fulfillmentDeliverySub = "உங்கள் வீட்டு வாசலில் டெலிவரி"
    override val fulfillmentPickupTitle = "கடை பிக்கப்"
    override val fulfillmentPickupSub = "கடையில் பெறுக • இலவசம்"
    override val pickupLocationSection = "பிக்கப் கடை"
    override val pickupStoreAddress = "ஸ்ரீ அம்மன் ஸ்டோர்ஸ், 2வது அவென்யூ, பெசன்ட் நகர், சென்னை"
    override val pickupHoursFormat = "இன்று திறந்திருக்கும் நேரம்: %s – %s"
    override val pickupNoFeeBadge = "₹0 டெலிவரி கட்டணம்"
    override val deliveryTimeSection = "டெலிவரி நேரத்தைத் தேர்ந்தெடுக்கவும்"
    override val pickupTimeSection = "பிக்கப் நேரத்தைத் தேர்ந்தெடுக்கவும்"
    override val scheduleDayToday = "இன்று"
    override val scheduleDayTomorrow = "நாளை"
    override val contactInfoSection = "தொடர்பு விவரங்கள்"
    override val contactNameLabel = "முழுப் பெயர்"
    override val contactNameHint = "உதா: லக்ஷ்மி நாராயணன்"
    override val contactNameError = "உங்கள் பெயரை உள்ளிடவும் (குறைந்தது 2 எழுத்துகள்)"
    override val contactPhoneFieldLabel = "மொபைல் எண்"
    override val contactPhoneError = "சரியான 10 இலக்க மொபைல் எண்ணை உள்ளிடவும்"
    override val contactInstructionsLabel = "டெலிவரி / பிக்கப் குறிப்பு (விருப்பம்)"
    override val contactDeliveryInstructionsHint = "உதா: வந்தவுடன் அழைக்கவும், கேட்டில் வைக்கவும்"
    override val contactPickupInstructionsHint = "உதா: துணிப் பையில் கட்டவும், நேரில் வந்து வாங்குவேன்"
    override val paymentCounterCashTitle = "கடையில் பணம் செலுத்தவும் (COD)"
    override val paymentCounterCashSub = "ரொக்கம், கவுண்டர் UPI அல்லது POS கார்டு மெஷின் மூலம் செலுத்தலாம்"
    override val paymentCounterUpiTitle = "கடையில் UPI செலுத்தவும்"
    override val paymentCounterUpiSub = "பொருட்களைப் பெறும்போது கடையின் UPI QR ஸ்கேன் செய்க"
    override val orderFulfillmentLabel = "பெறும் முறை"
    override val orderScheduledTimeLabel = "தேர்ந்தெடுத்த நேரம்"
    override val orderContactLabel = "தொடர்பு"
    override val orderInstructionsLabel = "குறிப்பு"
    override val fillContactPrompt = "ஆர்டர் செய்ய உங்கள் பெயர் & 10 இலக்க மொபைல் எண்ணை உள்ளிடவும்"

    override val upiHandoffTitle = "UPI QR மூலம் செலுத்துக"
    override val upiExactAmountLabel = "செலுத்த வேண்டிய சரியான தொகை"
    override val upiMerchantLabel = "பெறுநர்: ஸ்ரீ அம்மன் ஸ்டோர்ஸ்"
    override val upiChooseAppTitle = "உங்கள் UPI செயலியைத் தேர்ந்தெடு"
    override val upiSimulateCompleteBtn = "UPI பணம் செலுத்திவிட்டேன்"
    override val upiCancelReturnBtn = "ரத்து செய்து வேறு முறை தேர்ந்தெடு"
    override val upiNoScreenshotBanner = "ஸ்கிரீன்ஷாட் எடுக்கவோ அனுப்பவோ தேவையில்லை. பணம் செலுத்திய பின் கீழே தட்டவும்; கடை உறுதிப்படுத்தும்."
    override val upiPendingShopConfirmation = "கடை உறுதிப்படுத்தலுக்காக காத்திருக்கிறது"
    override val codChipCash = "ரொக்கம்"
    override val codChipDoorstepUpi = "வாசலில் UPI"
    override val codChipCounterUpi = "கவுண்டர் UPI"
    override val codChipPosCards = "POS கார்டு மெஷின்"
    override val upiQrChipLiveQr = "நேரடி QR"
    override val upiQrChipTimer = "5 நிமிட நேரம்"
    override val upiQrChipAnyApp = "எந்த UPI செயலியும்"
    override val upiQrSubtitle = "GPay, PhonePe, Paytm, BHIM அல்லது எந்த UPI செயலியிலும் ஸ்கேன் செய்க"
    override val upiQrExpiresInFormat = "QR செல்லுபடியாகும் நேரம்: %s"
    override val upiQrExpiringSoonFormat = "விரைவில் முடியும் • %s"
    override val upiQrExpiredTitle = "QR குறியீடு காலாவதியானது"
    override val upiQrExpiredBody = "பாதுகாப்புக்காக UPI QR குறியீடுகள் 5 நிமிடங்களில் காலாவதியாகும். தொடர புதிய QR உருவாக்கவும்."
    override val upiQrRegenerateBtn = "புதிய QR உருவாக்கு"
    override val upiQrCopyIdBtn = "UPI ID நகலெடு"
    override val upiQrCopiedMsg = "UPI ID நகலெடுக்கப்பட்டது"
    override val upiQrOpenAppBtn = "இந்த போனில் UPI செயலி திற"
    override val upiQrAppUnavailableMsg = "இந்த போனில் UPI செயலி இல்லை. மேலே உள்ள QR குறியீட்டை எந்த UPI செயலியிலும் ஸ்கேன் செய்க."
    override val upiQrSupportedAppsLabel = "அனைத்து UPI செயலிகளிலும் செயல்படும்"
    override val upiQrScanHint = "ஸ்கேன் செய்ததும் சரியான தொகை தானாகவே நிரப்பப்படும்"

    override val ordersTitle = "என் ஆர்டர்கள்"
    override val activeOrdersTab = "நடப்பு"
    override val pastOrdersTab = "பழையவை"
    override val emptyOrdersTitle = "இதுவரை ஆர்டர்கள் இல்லை"
    override val emptyOrdersSub = "உங்கள் நடப்பு ஆர்டர்கள் மற்றும் ஒரே தட்டில் மறுஆர்டர் செய்ய பழைய பட்டியல்கள் இங்கு தோன்றும்."
    override val orderNumberPrefix = "ஆர்டர் #"
    override val statusNew = "புதியது"
    override val statusAccepted = "ஏற்றுக்கொள்ளப்பட்டது"
    override val statusPacking = "பேக்கிங் நடக்கிறது"
    override val statusOutForDelivery = "டெலிவரிக்கு புறப்பட்டது"
    override val statusDelivered = "டெலிவரி முடிந்தது"
    override val statusCancelled = "ரத்து செய்யப்பட்டது"
    override val paymentStateCod = "டெலிவரியில் செலுத்தவும்"
    override val paymentStatePending = "கடை உறுதிப்படுத்தல் நிலுவையில்"
    override val paymentStateConfirmed = "பணம் உறுதிப்படுத்தப்பட்டது"
    override val orderTrackingTitle = "ஆர்டர் விவரம்"
    override val orderReceivedBanner = "ஆர்டர் பெறப்பட்டது! கடை ஏற்றுக்கொண்டதும் அறிவிப்பு வரும்."
    override val orderTimelineTitle = "ஆர்டர் நிலை"
    override val orderedItemsTitle = "ஆர்டர் செய்த பொருட்கள்"
    override val cancelOrderBtn = "ஆர்டரை ரத்து செய்"
    override val cancelOrderConfirmTitle = "இந்த ஆர்டரை ரத்து செய்யவா?"
    override val cancelOrderConfirmBody = "'புதியது' நிலையில் மட்டுமே ஆர்டரை ரத்து செய்ய முடியும். தொடரவா?"
    override val cancelNotAllowedCallShop = "ஆர்டர் ஏற்கனவே செயல்பாட்டில் உள்ளது. மாற்றம் அல்லது ரத்து செய்ய கடைக்கு அழைக்கவும்."
    override val simulateNextStepBtn = "சோதனை: அடுத்த நிலைக்கு செல்"

    override val substitutionBannerTitle = "பொருள் இல்லை — மாற்றுப் பொருள் பரிந்துரை"
    override val substitutionCountdownLabel = "%s நேரத்தில் பதிலளிக்கவும்"
    override val substitutionOriginalLabel = "கிடைக்காத பொருள்"
    override val substitutionProposedLabel = "கடை பரிந்துரைக்கும் மாற்று"
    override val substitutionTimeoutNote = "நேரம் முடிவதற்குள் பதிலளிக்காவிட்டால், இந்தப் பொருள் தானாக நீக்கப்படும்."
    override val approveSubstituteBtn = "மாற்றை ஏற்றுக்கொள்"
    override val declineRemoveItemBtn = "வேண்டாம், நீக்கு"
    override val substitutionApprovedStatus = "மாற்றுப் பொருள் ஏற்றுக்கொள்ளப்பட்டு ஆர்டரில் சேர்க்கப்பட்டது"
    override val substitutionDeclinedStatus = "மாற்றுப் பொருள் நிராகரிக்கப்பட்டது — பில்லில் இருந்து நீக்கப்பட்டது"
    override val substitutionTimedOutStatus = "நேரம் முடிந்தது — கிடைக்காத பொருள் தானாக நீக்கப்பட்டது"

    override val reorderReviewTitle = "மறுஆர்டர் பொருட்களை சரிபார்க்கவும்"
    override val reorderIssuesSummary = "%d இன்று கிடைக்கவில்லை • %d விலை மாறியுள்ளது"
    override val reorderAllGoodSummary = "அனைத்து பொருட்களும் பழைய விலையிலேயே கிடைக்கின்றன."
    override val reorderPriceChangedFromTo = "விலை மாற்றம்: %s → %s"
    override val addSelectedToBasketBtn = "%d பொருட்களை கூடையில் சேர்"

    override val profileTitle = "என் கணக்கு"
    override val signedInAs = "உள்நுழைந்த எண்"
    override val languageSettingTitle = "செயலி மொழி (தமிழ் / English)"
    override val savedAddressesSetting = "சேமித்த டெலிவரி முகவரிகள்"
    override val shopContactAndPolicy = "கடை தொடர்பு & விதிமுறைகள்"
    override val supportHelpSetting = "உதவி வேண்டுமா? கடைக்கு அழைக்கவும்"
    override val experimentControlsSetting = "UI/UX சோதனை அமைப்புகள்"
    override val experimentControlsSub = "ஆஃப்லைன், கடை மூடல், UJ-1, UJ-2, விலை மாற்றம், UPI சோதிக்க"
    override val deleteAccountSetting = "கணக்கை நீக்கு"
    override val deleteAccountDialogTitle = "உங்கள் கணக்கை நீக்கவா?"
    override val deleteAccountDialogBody = "சேமித்த முகவரிகள் மற்றும் கூடை நீக்கப்பட்டு இந்த போனில் இருந்து வெளியேற்றப்படுவீர்கள்."
    override val deleteAccountConfirmBtn = "கணக்கை நீக்கு"
    override val logoutSetting = "வெளியேறு"
    override val cancelAction = "ரத்து"
    override val retryAction = "மீண்டும் முயற்சி"
    override val dismissAction = "மூடு"
    override val backAction = "பின்செல்"

    override val shopInfoTitle = "கடை விவரம் & விதிமுறைகள்"
    override val storeAddressLabel = "கடை முகவரி"
    override val storeHoursLabel = "திறந்திருக்கும் நேரம்"
    override val deliveryAreaLabel = "டெலிவரி தொலைவு"
    override val deliveryChargesLabel = "டெலிவரி கட்டணம்"
    override val returnsPolicyTitle = "திரும்பப் பெறுதல் & மாற்றம்"
    override val returnsPolicyBody = "டெலிவரியின் போது பொருட்களை சரிபார்க்கவும். சேதம் அல்லது தவறான பொருள் இருந்தால் அன்றே ஸ்ரீ அம்மன் ஸ்டோர்ஸ் கடைக்கு அழைக்கவும்; உடனே மாற்றித் தருவோம்."
    override val weighedPolicyTitle = "எடை போடும் பொருட்கள்"
    override val weighedPolicyBody = "அரிசி, பருப்பு போன்ற எடை பொருட்கள் கடையில் எடை போடப்படும். செயலியில் காட்டும் விலை மதிப்பீடு மட்டுமே; எடை போட்ட பின் இறுதி பில் வரும்."
    override val paymentPolicyTitle = "பணம் செலுத்துதல்"
    override val paymentPolicyBody = "COD முறையில் ரொக்கம், வீட்டு வாசலில் UPI அல்லது POS கார்டு மெஷின் மூலம் செலுத்தலாம். அல்லது நேரடி UPI QR மூலமும் செலுத்தலாம். ஸ்கிரீன்ஷாட் கேட்கப்படாது."

    override val offlineBannerTitle = "இணைய இணைப்பு இல்லை"
    override val offlineBannerBody = "சேமித்த பொருட்களைப் பார்க்கலாம், ஆனால் இணையம் வரும் வரை ஆர்டர் செய்ய முடியாது."
    override val shopClosedBannerTitle = "கடை தற்போது மூடப்பட்டுள்ளது (%s – %s)"
    override val shopClosedBannerBody = "பொருட்களைப் பார்த்து கூடையில் சேர்க்கலாம், ஆனால் கடை திறந்த பிறகே ஆர்டர் செய்ய முடியும்."
    override val shopPausedBannerTitle = "புதிய ஆர்டர்கள் தற்காலிகமாக நிறுத்தப்பட்டுள்ளன"
    override val shopPausedBannerBody = "தற்போதைய ஆர்டர்களை பேக் செய்கிறோம். சிறிது நேரம் கழித்து முயற்சிக்கவும் அல்லது கடைக்கு அழைக்கவும்."
    override val maintenanceTitle = "குறுகிய பராமரிப்பு பணி"
    override val maintenanceBody = "இன்றைய பொருள் பட்டியலைப் புதுப்பிக்கிறோம். சில நிமிடங்களில் முயற்சிக்கவும் அல்லது கடைக்கு அழைத்து ஆர்டர் செய்யவும்."
    override val genericErrorTitle = "சிறு சிக்கல் ஏற்பட்டுள்ளது"
    override val genericErrorBody = "தற்போது தகவலை ஏற்ற முடியவில்லை. மீண்டும் முயற்சிக்கவும் அல்லது கடைக்கு அழைக்கவும்."
    override val orderingDisabledReasonPrefix = "ஆர்டர் நிறுத்தம்: "
    override val dialerSimulatedToast = "%s எண்ணுக்கு அழைக்கிறது..."

    override val demoLabTitle = "UI/UX சோதனை கட்டுப்பாடுகள்"
    override val demoLabSubtitle = "அனைத்து திரைகளிலும் பயனர் ஓட்டங்கள் & சிறப்பு நிலைகளை உடனே சோதிக்கவும்."
    override val demoJourneysSection = "பயனர் ஓட்டங்கள்"
    override val demoScreenStateSection = "திரை & இணைய நிலைகள்"
    override val demoShopRulesSection = "கடை விதிகள் & பணம்"
    override val demoEdgeTriggersSection = "ஆர்டர் சிறப்பு நிலைகள்"
    override val demoResetAll = "இயல்புநிலைக்கு மீட்டமை"

    override val agentAccessTitle = "AI உதவியாளர் & ஏஜென்ட் அணுகல்"
    override val agentAccessMenuTitle = "AI உதவியாளர் ஆர்டர் சேவை"
    override val agentAccessMenuSub = "Gemini அல்லது மொபைல் AI மூலம் விலை கேட்டு ஆர்டர் செய்ய"
    override val agentReadyBadge = "தயாராக உள்ளது"
    override val agentPausedBadge = "நிறுத்தப்பட்டது"
    override val agentVerifiedAccountTitle = "AI ஆர்டருக்கு சரிபார்க்கப்பட்டது"
    override val agentNotVerifiedTitle = "AI ஆர்டருக்கு உள்நுழையவும்"
    override val agentAllowOrdersLabel = "AI உதவியாளர் தானாக ஆர்டர் செய்ய அனுமதி"
    override val agentAllowOrdersSub = "சரிபார்க்கப்பட்ட இந்த எண்ணிலிருந்து Gemini அல்லது மொபைல் AI விலை பார்த்து ஆர்டர் செய்யலாம்"
    override val agentDefaultsSection = "இயல்புநிலை விருப்பங்கள் & பாதுகாப்பு"
    override val agentSpendCapLabel = "ஒரு தானியங்கி AI ஆர்டருக்கான அதிகபட்ச வரம்பு"
    override val agentNoLimitLabel = "வரம்பு இல்லை"
    override val agentConfirmationHookLabel = "ஆர்டர் உறுதிப்படுத்தல் முறை"
    override val agentConfirmationAutoActive = "நேரடி தானியங்கி ஆர்டர் (செயலில்)"
    override val agentConfirmationHookNote = "எதிர்காலத்தில் குரல்/PIN உறுதிப்படுத்தல் சேர்க்கத் தயாராக வடிவமைக்கப்பட்டுள்ளது."
    override val agentSimulatorSection = "மொபைல் AI உதவியாளரை நேரடியாக சோதிக்கவும்"
    override val agentSimulatorSubtitle = "முதியவர்கள் மொபைல் AI-யிடம் விலை கேட்பதும் ஆர்டர் செய்வதும் எப்படி வேலை செய்கிறது என்பதைச் சோதிக்கவும்."
    override val agentSimulatorInputHint = "கேளுங்கள்: \"பொன்னி அரிசி விலை என்ன?\" அல்லது \"அரிசி ஆர்டர் செய்\""
    override val agentSimulatorSendBtn = "கேள்"
    override val agentPromptPriceCheck = "பொன்னி அரிசி & எண்ணெய் விலை"
    override val agentPromptQuoteTotal = "1 பொன்னி அரிசி + 2 மஞ்சள் மொத்தம்"
    override val agentPromptPlaceOrder = "பொன்னி அரிசி & எண்ணெய் ஆர்டர் செய்"
    override val agentPromptTrackOrder = "என் கடைசி ஆர்டர் எங்கே?"
    override val agentShowJsonLabel = "ஏஜென்ட் JSON விவரம் பார்"
    override val agentHideJsonLabel = "ஏஜென்ட் JSON மறை"
    override val agentViewPlacedOrderBtn = "பதிவான ஆர்டரைப் பார்"
    override val agentActivityLogTitle = "சமீபத்திய AI ஏஜென்ட் செயல்பாடுகள்"
    override val agentActivityEmpty = "இதுவரை AI உதவியாளர் அழைப்புகள் இல்லை. மேலே உள்ள பொத்தானைத் தட்டி சோதிக்கவும்."
    override val agentConnectedStandardsTitle = "மொபைல் ஏஜென்ட்கள் இணைக்கும் விதம்"
    override val agentConnectedStandardsBody = "Gemini-க்கான 7 Android AppFunctions கருவிகள், ammanstores://agent இணைப்புகள் மற்றும் Android Intent ஆதரவுடன் இணைக்கப்பட்டுள்ளது."
    override val orderedViaAgentBadge = "AI உதவியாளர் ஆர்டர்"
}

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.TA) TamilStrings else EnglishStrings

val LocalStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }
