package com.example.data.mock

import com.example.core.model.*

object MockCatalogData {

    val defaultShopSettings = ShopSettings(
        nameEn = "Sri Amman Stores",
        nameTa = "ஸ்ரீ அம்மன் ஸ்டோர்ஸ்",
        areaEn = "2nd Avenue, Besant Nagar, Chennai 600090",
        areaTa = "2வது அவென்யூ, பெசன்ட் நகர், சென்னை 600090",
        phone = "+91 44 2491 5678",
        openFrom = "8:00 AM",
        openTo = "10:00 PM",
        isOpenNow = true,
        paused = false,
        maintenanceMode = false,
        deliveryRadiusKm = 3.0,
        freeDeliveryMinPaise = 0, // Default per handoff section 10: Minimum 0 (all free)
        belowMinimumRule = BelowMinimumRule.FREE_ALL,
        deliveryFeePaise = 3000, // ₹30 when CHARGE_FEE rule is enabled
        payNowUpiEnabled = true, // Enabled by default so Pay with UPI (QR Code) is immediately available
        maxOpenOrdersPerCustomer = 2,
        substitutionTimeoutSeconds = 300, // 5 minutes
        codNoticeEn = null,
        codNoticeTa = null
    )

    val categories: List<Category> = listOf(
        Category("c_rice", "Rice & Grains", "அரிசி & தானியங்கள்", 1, "rice"),
        Category("c_dals", "Dals & Pulses", "பருப்பு வகைகள்", 2, "dal"),
        Category("c_spices", "Spices & Masala", "மசாலா & பொடிகள்", 3, "spice"),
        Category("c_oils", "Oils & Ghee", "எண்ணெய் & நெய்", 4, "oil"),
        Category("c_flour", "Flours & Sooji", "மாவு & ரவை", 5, "flour"),
        Category("c_dairy", "Milk & Dairy", "பால் & தயிர்", 6, "dairy"),
        Category("c_snacks", "Snacks & Tea", "டீ & தின்பண்டம்", 7, "tea"),
        Category("c_household", "Household", "வீட்டு உபயோகம்", 8, "home"),
        Category("c_personal", "Personal Care", "தனிப்பட்ட பராமரிப்பு", 9, "care"),
        Category("c_fresh", "Fresh & Loose", "புதிய எடை பொருள்", 10, "fresh"),
        Category("c_salt_sugar", "Salt & Sugar", "உப்பு & சர்க்கரை", 11, "sugar"),
        Category("c_beverages", "Beverages", "பானங்கள்", 12, "drink"),
        Category("c_baby", "Baby & Health", "குழந்தை பராமரிப்பு", 13, "baby"),
        Category("c_pooja", "Pooja Needs", "பூஜை பொருட்கள்", 14, "pooja")
    )

    /**
     * Realistic Tamil/English catalog covering:
     * - Multiple categories with 22 listed products (+ 1 unlisted product that MUST NOT appear)
     * - Products with no image (imageUrl = null)
     * - Products with no Tamil name (nameTa = null -> falls back to English)
     * - Weighed (loose) items in 250g fixed steps
     * - Unavailable today items (shown, not hidden)
     * - Transliterated Tamil search keywords ("arisi", "paruppu", "manjal", "ennai", "sarkarai", "puli")
     * - Related size/brand variants via variantGroupId
     */
    val initialProducts: List<Product> = listOf(
        // Rice & Grains
        Product(
            id = "p_ponni_loose",
            nameEn = "Ponni Raw Rice (Loose)",
            nameTa = "பொன்னி பச்சரிசி (எடை)",
            categoryId = "c_rice",
            brandEn = "Sri Amman Loose",
            packSize = "250 g step",
            pricePaise = 1850, // ₹18.50 per 250g (~₹74/kg)
            mrpPaise = 2000,
            imageUrl = null,
            isWeighed = true,
            weighedStepGrams = 250,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("arisi", "pacharisi", "ponni", "rice", "loose", "அரிசி"),
            variantGroupId = "vg_ponni",
            accentHex = 0xFFDBEAFE
        ),
        Product(
            id = "p_ponni_5kg",
            nameEn = "India Gate Sona Masoori Rice 5 kg",
            nameTa = "சோனா மசூரி அரிசி 5 கிலோ",
            categoryId = "c_rice",
            brandEn = "India Gate",
            packSize = "5 kg",
            pricePaise = 36500,
            mrpPaise = 41000,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("arisi", "sona", "masoori", "rice", "bag", "அரிசி"),
            variantGroupId = "vg_ponni",
            accentHex = 0xFFDBEAFE
        ),
        Product(
            id = "p_idli_rice_2kg",
            nameEn = "Kaveri Idli Rice 2 kg",
            nameTa = "காவேரி இட்லி அரிசி 2 கிலோ",
            categoryId = "c_rice",
            brandEn = "Kaveri",
            packSize = "2 kg",
            pricePaise = 13200,
            mrpPaise = 14800,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("arisi", "idli", "idly", "rice", "இட்லி", "அரிசி"),
            variantGroupId = "vg_ponni",
            accentHex = 0xFFE0E7FF
        ),
        Product(
            id = "p_basmati_1kg",
            nameEn = "Daawat Rozana Basmati Rice 1 kg",
            nameTa = null, // Intentionally null to test English fallback in Tamil mode!
            categoryId = "c_rice",
            brandEn = "Daawat",
            packSize = "1 kg",
            pricePaise = 11500,
            mrpPaise = 13500,
            imageUrl = null,
            isWeighed = false,
            availableToday = false, // Unavailable today (for UJ-1 reorder test!)
            listed = true,
            searchKeywords = listOf("arisi", "basmati", "biryani", "rice", "பாஸ்மதி"),
            accentHex = 0xFFEFF6FF
        ),

        // Dals & Pulses
        Product(
            id = "p_toor_dal_loose",
            nameEn = "Toor Dal Premium (Loose)",
            nameTa = "துவரம் பருப்பு (எடை)",
            categoryId = "c_dals",
            brandEn = "Sri Amman Loose",
            packSize = "250 g step",
            pricePaise = 4400, // ₹44 per 250g
            mrpPaise = 4800,
            imageUrl = null,
            isWeighed = true,
            weighedStepGrams = 250,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("paruppu", "thuvaram", "toor", "dal", "sambar", "பருப்பு"),
            variantGroupId = "vg_toor",
            accentHex = 0xFFFEF3C7
        ),
        Product(
            id = "p_toor_dal_1kg",
            nameEn = "Tata Sampann Toor Dal 1 kg",
            nameTa = "டாடா சம்பன் துவரம் பருப்பு 1 கிலோ",
            categoryId = "c_dals",
            brandEn = "Tata Sampann",
            packSize = "1 kg",
            pricePaise = 18900,
            mrpPaise = 21500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("paruppu", "thuvaram", "toor", "dal", "tata", "பருப்பு"),
            variantGroupId = "vg_toor",
            accentHex = 0xFFFEF3C7
        ),
        Product(
            id = "p_urad_dal_1kg",
            nameEn = "Udhaiyam Orid Dal Whole 1 kg",
            nameTa = "உதயம் உளுத்தம் பருப்பு 1 கிலோ",
            categoryId = "c_dals",
            brandEn = "Udhaiyam",
            packSize = "1 kg",
            pricePaise = 16800,
            mrpPaise = 18500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("ulundhu", "ulutham", "paruppu", "urad", "orid", "idli", "உளுந்து"),
            accentHex = 0xFFF1F5F9
        ),
        Product(
            id = "p_moong_dal_500g",
            nameEn = "Udhaiyam Moong Dal 500 g",
            nameTa = "உதயம் பாசிப் பருப்பு 500 கி",
            categoryId = "c_dals",
            brandEn = "Udhaiyam",
            packSize = "500 g",
            pricePaise = 7800,
            mrpPaise = 8600,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("pasi", "paasi", "paruppu", "moong", "pongal", "பாசிப்பருப்பு"),
            accentHex = 0xFFFEF9C3
        ),

        // Spices & Masala
        Product(
            id = "p_00123",
            nameEn = "Aachi Turmeric Powder 100 g",
            nameTa = "ஆச்சி மஞ்சள் தூள் 100 கி",
            categoryId = "c_spices",
            brandEn = "Aachi",
            packSize = "100 g",
            pricePaise = 4500,
            mrpPaise = 5000,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("manjal", "thool", "turmeric", "aachi", "masala", "மஞ்சள்"),
            variantGroupId = "vg_turmeric",
            accentHex = 0xFFFEF3C7
        ),
        Product(
            id = "p_sakthi_turmeric_200g",
            nameEn = "Sakthi Turmeric Powder 200 g",
            nameTa = "சக்தி மஞ்சள் தூள் 200 கி",
            categoryId = "c_spices",
            brandEn = "Sakthi",
            packSize = "200 g",
            pricePaise = 8400,
            mrpPaise = 9500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("manjal", "thool", "turmeric", "sakthi", "மஞ்சள்"),
            variantGroupId = "vg_turmeric",
            accentHex = 0xFFFEF3C7
        ),
        Product(
            id = "p_aachi_sambar_200g",
            nameEn = "Aachi Sambar Powder 200 g",
            nameTa = "ஆச்சி சாம்பார் பொடி 200 கி",
            categoryId = "c_spices",
            brandEn = "Aachi",
            packSize = "200 g",
            pricePaise = 9200,
            mrpPaise = 10500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("sambar", "podi", "thool", "masala", "aachi", "சாம்பார்"),
            accentHex = 0xFFFFEDD5
        ),
        Product(
            id = "p_sakthi_chilli_100g",
            nameEn = "Sakthi Chilli Powder 100 g",
            nameTa = "சக்தி மிளகாய் தூள் 100 கி",
            categoryId = "c_spices",
            brandEn = "Sakthi",
            packSize = "100 g",
            pricePaise = 4800,
            mrpPaise = 5400,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("milagai", "thool", "chilli", "karam", "மிளகாய்"),
            accentHex = 0xFFFEE2E2
        ),
        Product(
            id = "p_tamarind_loose",
            nameEn = "New Crop Tamarind (Loose)",
            nameTa = "புதிய புளி (எடை)",
            categoryId = "c_spices",
            brandEn = "Sri Amman Loose",
            packSize = "250 g step",
            pricePaise = 5500,
            mrpPaise = null,
            imageUrl = null,
            isWeighed = true,
            weighedStepGrams = 250,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("puli", "tamarind", "loose", "புளி"),
            accentHex = 0xFFFFF1E4
        ),

        // Oils & Ghee
        Product(
            id = "p_gold_winner_1l",
            nameEn = "Gold Winner Refined Sunflower Oil 1 L",
            nameTa = "கோல்ட் வின்னர் சன்ஃபிளவர் எண்ணெய் 1 லி",
            categoryId = "c_oils",
            brandEn = "Gold Winner",
            packSize = "1 L",
            pricePaise = 14800, // Changed from ₹138 in Lakshmi's old order -> UJ-1 price change!
            mrpPaise = 16500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("ennai", "oil", "sunflower", "gold", "winner", "எண்ணெய்"),
            variantGroupId = "vg_oil",
            accentHex = 0xFFFEF9C3
        ),
        Product(
            id = "p_idhayam_500ml",
            nameEn = "Idhayam Gingelly Oil 500 ml",
            nameTa = "இதயம் நல்லெண்ணெய் 500 மி.லி",
            categoryId = "c_oils",
            brandEn = "Idhayam",
            packSize = "500 ml",
            pricePaise = 19500,
            mrpPaise = 21500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("nallennai", "ennai", "gingelly", "sesame", "idhayam", "நல்லெண்ணெய்"),
            variantGroupId = "vg_oil",
            accentHex = 0xFFFFEDD5
        ),
        Product(
            id = "p_aavin_ghee_500ml",
            nameEn = "Aavin Agmark Ghee 500 ml",
            nameTa = "ஆவின் நெய் 500 மி.லி",
            categoryId = "c_oils",
            brandEn = "Aavin",
            packSize = "500 ml",
            pricePaise = 35500,
            mrpPaise = 36500,
            imageUrl = null,
            isWeighed = false,
            availableToday = false, // Unavailable today (second unavailable item for UJ-1!)
            listed = true,
            searchKeywords = listOf("ney", "nei", "ghee", "aavin", "நெய்"),
            accentHex = 0xFFFEF3C7
        ),

        // Flours, Salt & Sugar, Dairy, Tea, Household, Personal Care
        Product(
            id = "p_aashirvaad_atta_1kg",
            nameEn = "Aashirvaad Whole Wheat Atta 1 kg",
            nameTa = "ஆசீர்வாத் கோதுமை மாவு 1 கிலோ",
            categoryId = "c_flour",
            brandEn = "Aashirvaad",
            packSize = "1 kg",
            pricePaise = 6200,
            mrpPaise = 6800,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("maavu", "godhumai", "atta", "wheat", "chapathi", "மாவு"),
            accentHex = 0xFFFFF1E4
        ),
        Product(
            id = "p_naga_rava_500g",
            nameEn = "Naga Roasted Sooji Rava 500 g",
            nameTa = "நாகா ரவை 500 கி",
            categoryId = "c_flour",
            brandEn = "Naga",
            packSize = "500 g",
            pricePaise = 3600,
            mrpPaise = 4200,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("ravai", "rava", "sooji", "upma", "ரவை"),
            accentHex = 0xFFF1F5F9
        ),
        Product(
            id = "p_tata_salt_1kg",
            nameEn = "Tata Iodised Salt 1 kg",
            nameTa = "டாடா உப்பு 1 கிலோ",
            categoryId = "c_salt_sugar",
            brandEn = "Tata",
            packSize = "1 kg",
            pricePaise = 2700,
            mrpPaise = 2800,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("uppu", "salt", "tata", "உப்பு"),
            accentHex = 0xFFE0F2FE
        ),
        Product(
            id = "p_sugar_1kg",
            nameEn = "Parry's White Sugar 1 kg",
            nameTa = "பாரிஸ் சர்க்கரை 1 கிலோ",
            categoryId = "c_salt_sugar",
            brandEn = "Parry's",
            packSize = "1 kg",
            pricePaise = 4900,
            mrpPaise = 5400,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("sarkarai", "sakkarai", "cheeni", "sugar", "சர்க்கரை"),
            accentHex = 0xFFF8FAFC
        ),
        Product(
            id = "p_3roses_tea_250g",
            nameEn = "Brooke Bond 3 Roses Tea 250 g",
            nameTa = "3 ரோசஸ் டீ தூள் 250 கி",
            categoryId = "c_snacks",
            brandEn = "3 Roses",
            packSize = "250 g",
            pricePaise = 18500,
            mrpPaise = 20500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("tea", "thool", "chai", "3 roses", "டீ"),
            accentHex = 0xFFFCE7F3
        ),
        Product(
            id = "p_surf_excel_1kg",
            nameEn = "Surf Excel Easy Wash 1 kg",
            nameTa = null, // Intentionally null to test English fallback!
            categoryId = "c_household",
            brandEn = "Surf Excel",
            packSize = "1 kg",
            pricePaise = 13800,
            mrpPaise = 15200,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("surf", "detergent", "washing", "powder", "soap"),
            accentHex = 0xFFDBEAFE
        ),
        Product(
            id = "p_vim_gel_500ml",
            nameEn = "Vim Dishwash Gel Lemon 500 ml",
            nameTa = "விம் பாத்திரம் கழுவும் ஜெல் 500 மி.லி",
            categoryId = "c_household",
            brandEn = "Vim",
            packSize = "500 ml",
            pricePaise = 11200,
            mrpPaise = 12500,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("vim", "dishwash", "paathiram", "liquid"),
            accentHex = 0xFFFEF9C3
        ),
        Product(
            id = "p_hamam_soap_pack",
            nameEn = "Hamam Neem Soap (Pack of 4)",
            nameTa = "ஹமாம் சோப்பு (4 எண்ணிக்கை)",
            categoryId = "c_personal",
            brandEn = "Hamam",
            packSize = "4 × 100 g",
            pricePaise = 13600,
            mrpPaise = 14800,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("soap", "hamam", "neem", "bath", "சோப்பு"),
            accentHex = 0xFFDCFCE7
        ),
        Product(
            id = "p_onions_loose",
            nameEn = "Small Sambar Onion (Loose)",
            nameTa = "சின்ன வெங்காயம் (எடை)",
            categoryId = "c_fresh",
            brandEn = "Sri Amman Loose",
            packSize = "250 g step",
            pricePaise = 2200,
            mrpPaise = null,
            imageUrl = null,
            isWeighed = true,
            weighedStepGrams = 250,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("vengayam", "chinna", "onion", "sambar", "வெங்காயம்"),
            accentHex = 0xFFFCE7F3
        ),
        Product(
            id = "p_aavin_milk_500ml",
            nameEn = "Aavin Green Magic Milk 500 ml",
            nameTa = "ஆவின் பால் 500 மி.லி",
            categoryId = "c_dairy",
            brandEn = "Aavin",
            packSize = "500 ml",
            pricePaise = 2200,
            mrpPaise = 2200,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = true,
            searchKeywords = listOf("paal", "milk", "aavin", "பால்"),
            accentHex = 0xFFDCFCE7
        ),
        // Unlisted product: MUST NEVER appear anywhere in catalog/search per FR-6!
        Product(
            id = "p_unlisted_internal",
            nameEn = "Internal Bulk Sack 50 kg (Unlisted)",
            nameTa = null,
            categoryId = "c_rice",
            brandEn = "Wholesale",
            packSize = "50 kg",
            pricePaise = 320000,
            mrpPaise = null,
            imageUrl = null,
            isWeighed = false,
            availableToday = true,
            listed = false
        )
    )

    val lakshmiAddress = Address(
        id = "addr_lakshmi_1",
        label = "Home",
        addressLine = "No. 14, 4th Main Road, Besant Nagar",
        landmark = "Near Ashtalakshmi Kovil",
        contactPhone = "9840123456",
        lat = 12.9992,
        lng = 80.2685,
        distanceKm = 0.8,
        isWithinRadius = true,
        isDefault = true
    )

    val outOfRadiusAddressExample = Address(
        id = "addr_out_1",
        label = "Other",
        addressLine = "Flat 4B, Perungudi OMR Link Road",
        landmark = "Near Taramani Railway Station",
        contactPhone = "9840123456",
        lat = 12.9715,
        lng = 80.2440,
        distanceKm = 3.4,
        isWithinRadius = false,
        isDefault = false
    )

    /**
     * Lakshmi's previous delivered order for UJ-1:
     * Contains 2 unavailable items (Daawat Basmati Rice + Aavin Ghee),
     * 1 price-changed item (Gold Winner Sunflower Oil: was ₹138, now ₹148),
     * and 2 available unchanged items (Aachi Turmeric Powder + Udhaiyam Orid Dal).
     */
    fun createLakshmiPastOrder(): Order = Order(
        id = "SAS-1042",
        status = OrderStatus.DELIVERED,
        items = listOf(
            OrderItem(
                productId = "p_00123",
                nameSnapshotEn = "Aachi Turmeric Powder 100 g",
                nameSnapshotTa = "ஆச்சி மஞ்சள் தூள் 100 கி",
                packSize = "100 g",
                qty = 1,
                unitPricePaise = 4500,
                lineTotalPaise = 4500,
                isWeighed = false
            ),
            OrderItem(
                productId = "p_gold_winner_1l",
                nameSnapshotEn = "Gold Winner Refined Sunflower Oil 1 L",
                nameSnapshotTa = "கோல்ட் வின்னர் சன்ஃபிளவர் எண்ணெய் 1 லி",
                packSize = "1 L",
                qty = 1,
                unitPricePaise = 13800, // Old price ₹138 -> current price ₹148!
                lineTotalPaise = 13800,
                isWeighed = false
            ),
            OrderItem(
                productId = "p_urad_dal_1kg",
                nameSnapshotEn = "Udhaiyam Orid Dal Whole 1 kg",
                nameSnapshotTa = "உதயம் உளுத்தம் பருப்பு 1 கிலோ",
                packSize = "1 kg",
                qty = 1,
                unitPricePaise = 16800,
                lineTotalPaise = 16800,
                isWeighed = false
            ),
            OrderItem(
                productId = "p_basmati_1kg",
                nameSnapshotEn = "Daawat Rozana Basmati Rice 1 kg",
                nameSnapshotTa = null,
                packSize = "1 kg",
                qty = 1,
                unitPricePaise = 11500,
                lineTotalPaise = 11500,
                isWeighed = false
            ),
            OrderItem(
                productId = "p_aavin_ghee_500ml",
                nameSnapshotEn = "Aavin Agmark Ghee 500 ml",
                nameSnapshotTa = "ஆவின் நெய் 500 மி.லி",
                packSize = "500 ml",
                qty = 1,
                unitPricePaise = 35500,
                lineTotalPaise = 35500,
                isWeighed = false
            )
        ),
        mrpTotalPaise = 88500,
        subtotalPaise = 82100,
        savingsPaise = 6400,
        deliveryFeePaise = 0,
        totalPaise = 82100,
        hasEstimatedItems = false,
        paymentMethod = PaymentMethod.COD,
        paymentState = PaymentState.CONFIRMED,
        addressSnapshot = lakshmiAddress,
        createdAtLabel = "14 Nov • 10:15 AM",
        statusHistory = listOf(
            StatusHistoryEntry(OrderStatus.NEW, "10:15 AM", "Order placed", "ஆர்டர் பதிவானது"),
            StatusHistoryEntry(OrderStatus.ACCEPTED, "10:18 AM", "Accepted by shop", "கடை ஏற்றுக்கொண்டது"),
            StatusHistoryEntry(OrderStatus.PACKING, "10:24 AM", "Packed at counter", "பேக்கிங் முடிந்தது"),
            StatusHistoryEntry(OrderStatus.OUT_FOR_DELIVERY, "10:35 AM", "Rider left shop", "ஊழியர் புறப்பட்டார்"),
            StatusHistoryEntry(OrderStatus.DELIVERED, "10:52 AM", "Delivered & paid", "டெலிவரி முடிந்தது")
        )
    )
}
