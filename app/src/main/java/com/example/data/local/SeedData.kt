package com.example.data.local

data class ReviewItem(
    val name: String,
    val city: String,
    val rating: Int,
    val comment: String,
    val commentHi: String,
    val verifiedModel: String
)

data class FaqItem(
    val question: String,
    val questionHi: String,
    val answer: String,
    val answerHi: String
)

data class ComparisonRow(
    val feature: String,
    val featureHi: String,
    val lifepo4Value: String,
    val leadAcidValue: String
)

object SeedData {
    const val FLAGSHIP_ID = "uv-powerpack-2s-60ah"

    val products: List<ProductEntity> = listOf(
        ProductEntity(
            id = FLAGSHIP_ID,
            name = "Urjavriksh PowerPack 2S 60Ah LiFePO4 Portable Battery",
            nameHi = "ऊर्जा वृक्ष पावरपैक 2S 60Ah LiFePO4 पोर्टेबल बैटरी",
            shortTag = "6.4V • 384Wh • 60A BMS",
            shortTagHi = "6.4V • 384Wh • 60A BMS",
            categoryKey = ProductCategory.POWER_PACKS.key,
            priceInr = 8999,
            mrpInr = 10000,
            stockStatus = "In Stock",
            isInStock = true,
            isComingSoon = false,
            isFeatured = true,
            rating = 4.9f,
            reviewCount = 128,
            capacityWh = 384,
            summary = "Engineered in Kashipur, Uttarakhand with prismatic LiFePO4 cells, heavy-duty 60A BMS, XH-M604 voltage cut-off protection, DC-DC converter, and fast USB charging.",
            summaryHi = "काशीपुर, उत्तराखंड में निर्मित — प्रिज्मेटिक LiFePO4 सेल, 60A BMS, XH-M604 वोल्टेज कट-ऑफ प्रोटेक्शन, DC-DC कन्वर्टर और फास्ट USB चार्जिंग के साथ।",
            imageUrisPipe = listOf(
                "drawable://img_powerpack_front",
                "drawable://img_powerpack_ports",
                "drawable://img_powerpack_bms",
                "drawable://img_hero_solar"
            ).joinToString("||"),
            imageLabelsPipe = listOf(
                "Front View",
                "Ports & Display View",
                "Internal 60A BMS Protection",
                "Size & Field Kit View"
            ).joinToString("||"),
            specsJsonPipe = listOf(
                "Battery Chemistry::LiFePO4 (Lithium Iron Phosphate) Prismatic Cells",
                "Configuration::2S (2 Cells in Series)",
                "Nominal Voltage::6.4V",
                "Full Charge Voltage::7.3V",
                "Low Cut-off Voltage::5.6V",
                "Capacity::60Ah",
                "Total Energy::384Wh",
                "BMS::Built-in 60A Heavy-Duty BMS",
                "Protection Module::XH-M604 Voltage Cut-off Protection Module",
                "Output Modules::DC-DC Buck/Boost Converter + USB Fast Charging Module",
                "Life Cycle::2000+ Charge/Discharge Cycles",
                "Standard Warranty::12 Months"
            ).joinToString("||"),
            dispatchNote = "Ready to Dispatch from Kashipur, Uttarakhand"
        ),
        ProductEntity(
            id = "uv-solar-12v-100ah",
            name = "Urjavriksh SolarPack 12.8V 100Ah 4S LiFePO4",
            nameHi = "ऊर्जा वृक्ष सोलरपैक 12.8V 100Ah 4S LiFePO4",
            shortTag = "12.8V • 1280Wh • Solar Ready",
            shortTagHi = "12.8V • 1280Wh • सोलर रेडी",
            categoryKey = ProductCategory.SOLAR_BATTERIES.key,
            priceInr = 21999,
            mrpInr = 24999,
            stockStatus = "Coming Soon",
            isInStock = false,
            isComingSoon = true,
            isFeatured = false,
            rating = 4.8f,
            reviewCount = 42,
            capacityWh = 1280,
            summary = "High-capacity 4S inverter & solar battery pack ideal for home backup, rural shops, and off-grid solar systems across India.",
            summaryHi = "घर के इनवर्टर, दुकान और ऑफ-ग्रिड सोलर सिस्टम के लिए 1280Wh की पावरफुल 4S लिथियम बैटरी।",
            imageUrisPipe = listOf("drawable://img_hero_solar", "drawable://img_powerpack_bms").joinToString("||"),
            imageLabelsPipe = listOf("Solar Setup Preview", "Prismatic Cell Architecture").joinToString("||"),
            specsJsonPipe = listOf(
                "Battery Chemistry::LiFePO4 Prismatic Cells",
                "Configuration::4S (4 Cells in Series)",
                "Nominal Voltage::12.8V",
                "Total Energy::1280Wh",
                "BMS::Built-in 100A Smart BMS",
                "Life Cycle::3000+ Cycles",
                "Availability::Pre-book / Enquire on WhatsApp"
            ).joinToString("||"),
            dispatchNote = "Accepting early enquiries on WhatsApp"
        ),
        ProductEntity(
            id = "uv-homegrid-51v-100ah",
            name = "Urjavriksh HomeGrid 51.2V 100Ah 16S LiFePO4",
            nameHi = "ऊर्जा वृक्ष होमग्रिड 51.2V 100Ah 16S LiFePO4",
            shortTag = "51.2V • 5.12kWh • Wall/Rack",
            shortTagHi = "51.2V • 5.12kWh • होम/ऑफिस",
            categoryKey = ProductCategory.SOLAR_BATTERIES.key,
            priceInr = 74999,
            mrpInr = 84999,
            stockStatus = "Coming Soon",
            isInStock = false,
            isComingSoon = true,
            isFeatured = false,
            rating = 5.0f,
            reviewCount = 19,
            capacityWh = 5120,
            summary = "Commercial-grade 16S energy storage bank for hybrid solar inverters, homestays, clinics, and agricultural cold storage.",
            summaryHi = "हाइब्रिड सोलर इनवर्टर, होमस्टे और ऑफिस के लिए कमर्शियल ग्रेड 5.12kWh 16S बैटरी बैंक।",
            imageUrisPipe = listOf("drawable://img_hero_solar", "drawable://img_powerpack_bms").joinToString("||"),
            imageLabelsPipe = listOf("Hybrid Solar Bank", "16S Protection Preview").joinToString("||"),
            specsJsonPipe = listOf(
                "Battery Chemistry::Grade-A LiFePO4 Prismatic",
                "Configuration::16S (16 Cells in Series)",
                "Nominal Voltage::51.2V",
                "Total Energy::5120Wh (5.12kWh)",
                "BMS::100A Heavy-Duty Smart BMS",
                "Life Cycle::4000+ Cycles",
                "Availability::Pre-book / Enquire on WhatsApp"
            ).joinToString("||"),
            dispatchNote = "Custom build enquiries open on WhatsApp"
        ),
        ProductEntity(
            id = "uv-bms-60a-2s",
            name = "60A Heavy-Duty 2S LiFePO4 BMS Board",
            nameHi = "60A हेवी-ड्यूटी 2S LiFePO4 BMS बोर्ड",
            shortTag = "2S 6.4V • Cell Balancing",
            shortTagHi = "2S 6.4V • सेल बैलेंसिंग",
            categoryKey = ProductCategory.BMS_MODULES.key,
            priceInr = 699,
            mrpInr = 899,
            stockStatus = "In Stock",
            isInStock = true,
            isComingSoon = false,
            isFeatured = false,
            rating = 4.8f,
            reviewCount = 64,
            capacityWh = 0,
            summary = "High-current overcharge, over-discharge, short-circuit, and balance protection board built specifically for 2S 6.4V LiFePO4 packs.",
            summaryHi = "2S 6.4V LiFePO4 पैक के लिए ओवरचार्ज, ओवर-डिस्चार्ज और शॉर्ट-सर्किट प्रोटेक्शन बोर्ड।",
            imageUrisPipe = "drawable://img_powerpack_bms",
            imageLabelsPipe = "BMS Circuit Board",
            specsJsonPipe = listOf(
                "Series Support::2S LiFePO4 (6.4V Nominal)",
                "Continuous Current::60A Heavy-Duty",
                "Protection::Overcharge / Over-discharge / Short-circuit",
                "Cooling::Aluminum Heatsink Ready"
            ).joinToString("||"),
            dispatchNote = "Ships within 24 hrs from Kashipur"
        ),
        ProductEntity(
            id = "uv-mod-xhm604",
            name = "XH-M604 Voltage Cut-off Protection Module",
            nameHi = "XH-M604 वोल्टेज कट-ऑफ प्रोटेक्शन मॉड्यूल",
            shortTag = "6–60V Digital Relay",
            shortTagHi = "6–60V डिजिटल रिले",
            categoryKey = ProductCategory.BMS_MODULES.key,
            priceInr = 349,
            mrpInr = 499,
            stockStatus = "In Stock",
            isInStock = true,
            isComingSoon = false,
            isFeatured = false,
            rating = 4.7f,
            reviewCount = 51,
            capacityWh = 0,
            summary = "Programmable LED voltage cut-off relay controller to protect lithium and solar batteries from overcharging or deep discharge.",
            summaryHi = "बैटरी को ओवरचार्ज और डीप डिस्चार्ज से बचाने के लिए डिजिटल वोल्टेज कट-ऑफ रिले मॉड्यूल।",
            imageUrisPipe = "drawable://img_powerpack_bms",
            imageLabelsPipe = "XH-M604 Module",
            specsJsonPipe = listOf(
                "Input Voltage::DC 6V – 60V",
                "Display::3-Digit LED Voltmeter",
                "Accuracy::0.1V Control Precision",
                "Application::Auto Charge Cut-off / Load Protection"
            ).joinToString("||"),
            dispatchNote = "Ships within 24 hrs from Kashipur"
        ),
        ProductEntity(
            id = "uv-mod-buckboost",
            name = "DC-DC Buck/Boost Converter Module",
            nameHi = "DC-DC बक/बूस्ट कन्वर्टर मॉड्यूल",
            shortTag = "Stable 12V / 5V Output",
            shortTagHi = "स्थिर 12V / 5V आउटपुट",
            categoryKey = ProductCategory.BMS_MODULES.key,
            priceInr = 499,
            mrpInr = 650,
            stockStatus = "In Stock",
            isInStock = true,
            isComingSoon = false,
            isFeatured = false,
            rating = 4.8f,
            reviewCount = 38,
            capacityWh = 0,
            summary = "High-efficiency regulated step-up/step-down converter ideal for running 12V Wi-Fi routers, LED lights, and fans cleanly from 6.4V packs.",
            summaryHi = "6.4V बैटरी से 12V राउटर, पंखा और LED लाइट्स को स्थिर पावर देने के लिए एफिशिएंट कन्वर्टर।",
            imageUrisPipe = "drawable://img_powerpack_ports",
            imageLabelsPipe = "Output Converter Module",
            specsJsonPipe = listOf(
                "Function::Step-Up / Step-Down Regulated",
                "Efficiency::Up to 93%",
                "Protection::Over-current & Thermal Safeguard"
            ).joinToString("||"),
            dispatchNote = "Ships within 24 hrs from Kashipur"
        ),
        ProductEntity(
            id = "uv-mod-usb-fast",
            name = "USB Fast Charging Module (QC3.0 / PD)",
            nameHi = "USB फास्ट चार्जिंग मॉड्यूल (QC3.0 / PD)",
            shortTag = "Dual Port • Fast Charge",
            shortTagHi = "डुअल पोर्ट • फास्ट चार्ज",
            categoryKey = ProductCategory.BMS_MODULES.key,
            priceInr = 249,
            mrpInr = 399,
            stockStatus = "In Stock",
            isInStock = true,
            isComingSoon = false,
            isFeatured = false,
            rating = 4.7f,
            reviewCount = 46,
            capacityWh = 0,
            summary = "Compact dual USB fast-charging buck module supporting smartphones, power banks, and emergency LED lanterns.",
            summaryHi = "स्मार्टफोन और LED लैंटर्न को तेजी से चार्ज करने के लिए कॉम्पैक्ट डुअल USB मॉड्यूल।",
            imageUrisPipe = "drawable://img_powerpack_ports",
            imageLabelsPipe = "USB Fast Charge Module",
            specsJsonPipe = listOf(
                "Protocols::QC3.0 / Fast Charge Compatible",
                "Output::5V / 9V / 12V Adaptive",
                "Build::High-efficiency PCB with Heat Dissipation"
            ).joinToString("||"),
            dispatchNote = "Ships within 24 hrs from Kashipur"
        ),
        ProductEntity(
            id = "uv-charger-7v3",
            name = "7.3V LiFePO4 Smart Fast Charger",
            nameHi = "7.3V LiFePO4 स्मार्ट फास्ट चार्जर",
            shortTag = "CC/CV • Auto Cut-off",
            shortTagHi = "CC/CV • ऑटो कट-ऑफ",
            categoryKey = ProductCategory.CHARGERS_ACCESSORIES.key,
            priceInr = 1199,
            mrpInr = 1499,
            stockStatus = "In Stock",
            isInStock = true,
            isComingSoon = false,
            isFeatured = false,
            rating = 4.9f,
            reviewCount = 73,
            capacityWh = 0,
            summary = "Dedicated 7.3V CC/CV LiFePO4 charger engineered specifically for Urjavriksh 2S 6.4V 60Ah battery packs with LED status indicator.",
            summaryHi = "ऊर्जा वृक्ष 2S 6.4V 60Ah बैटरी पैक के लिए खास 7.3V CC/CV ऑटो कट-ऑफ स्मार्ट चार्जर।",
            imageUrisPipe = "drawable://img_powerpack_front",
            imageLabelsPipe = "7.3V Smart Charger Pair",
            specsJsonPipe = listOf(
                "Output Voltage::7.3V DC (Exact 2S LiFePO4)",
                "Charging Mode::CC/CV with Auto Cut-off",
                "Input Voltage::180V–265V AC (India Grid)",
                "Indicator::Red (Charging) / Green (Full)"
            ).joinToString("||"),
            dispatchNote = "Recommended official charger"
        ),
        ProductEntity(
            id = "uv-cables-14awg",
            name = "Heavy-Duty 14 AWG Silicon Cable Kit",
            nameHi = "हेवी-ड्यूटी 14 AWG सिलिकॉन केबल किट",
            shortTag = "Pure Copper • Heat Safe",
            shortTagHi = "शुद्ध कॉपर • हीट सेफ",
            categoryKey = ProductCategory.CHARGERS_ACCESSORIES.key,
            priceInr = 399,
            mrpInr = 550,
            stockStatus = "In Stock",
            isInStock = true,
            isComingSoon = false,
            isFeatured = false,
            rating = 4.8f,
            reviewCount = 29,
            capacityWh = 0,
            summary = "Thick insulated copper wire set with heavy-duty terminals for low voltage drop and safe high-current DC loads.",
            summaryHi = "कम वोल्टेज ड्रॉप और सुरक्षित हाई-करंट लोड के लिए मोटी कॉपर इंसुलेटेड केबल किट।",
            imageUrisPipe = "drawable://img_powerpack_ports",
            imageLabelsPipe = "Terminal & Cable Kit",
            specsJsonPipe = listOf(
                "Wire Gauge::14 AWG Pure Copper (Insulated)",
                "Connectors::Heavy-Duty Lugs / XT60 Ready",
                "Max Temp Rating::High-Heat Flexible Jacket"
            ).joinToString("||"),
            dispatchNote = "Essential safety accessory"
        )
    )

    val warranties: List<WarrantyRecordEntity> = listOf(
        WarrantyRecordEntity(
            serialNumber = "UV-2S60-001",
            modelName = "6.4V 60Ah 2S LiFePO4",
            status = "Active",
            manufacturingDate = "12 Aug 2026",
            saleDate = "05 Sep 2026",
            expiryDate = "05 Sep 2027",
            batchCode = "KSP-2026-B01"
        ),
        WarrantyRecordEntity(
            serialNumber = "UV-2S60-002",
            modelName = "6.4V 60Ah 2S LiFePO4",
            status = "Active",
            manufacturingDate = "28 Sep 2026",
            saleDate = "18 Oct 2026",
            expiryDate = "18 Oct 2027",
            batchCode = "KSP-2026-B02"
        ),
        WarrantyRecordEntity(
            serialNumber = "UV-2S60-003",
            modelName = "6.4V 60Ah 2S LiFePO4",
            status = "Active",
            manufacturingDate = "04 Nov 2026",
            saleDate = "22 Nov 2026",
            expiryDate = "22 Nov 2027",
            batchCode = "KSP-2026-B03"
        ),
        WarrantyRecordEntity(
            serialNumber = "UV-2S60-004",
            modelName = "6.4V 60Ah 2S LiFePO4",
            status = "Expired",
            manufacturingDate = "10 Sep 2025",
            saleDate = "01 Oct 2025",
            expiryDate = "01 Oct 2026",
            batchCode = "KSP-2025-A04"
        )
    )

    val comparisonRows: List<ComparisonRow> = listOf(
        ComparisonRow(
            feature = "Cycle Life",
            featureHi = "लाइफ साइकिल",
            lifepo4Value = "2000+ Cycles",
            leadAcidValue = "300–500 Cycles"
        ),
        ComparisonRow(
            feature = "Weight",
            featureHi = "वज़न (Weight)",
            lifepo4Value = "Ultra-Light & Portable",
            leadAcidValue = "3× Heavier & Bulky"
        ),
        ComparisonRow(
            feature = "Charging Speed",
            featureHi = "चार्जिंग स्पीड",
            lifepo4Value = "Fast CC/CV (3–5 hrs)",
            leadAcidValue = "Slow (8–12 hrs)"
        ),
        ComparisonRow(
            feature = "Usable Capacity",
            featureHi = "उपयोगी क्षमता",
            lifepo4Value = "85–90% Safe DoD",
            leadAcidValue = "Only ~50% Safe"
        ),
        ComparisonRow(
            feature = "Standard Warranty",
            featureHi = "वारंटी",
            lifepo4Value = "12 Months Official",
            leadAcidValue = "Limited / Prorata"
        ),
        ComparisonRow(
            feature = "Maintenance",
            featureHi = "मेंटेनेंस",
            lifepo4Value = "Zero • No Acid Fumes",
            leadAcidValue = "Water Top-up Needed"
        )
    )

    val reviews: List<ReviewItem> = listOf(
        ReviewItem(
            name = "Rajesh Bisht",
            city = "Haldwani, UK",
            rating = 5,
            comment = "Running my Wi-Fi router, LED bulbs, and table fan easily during power cuts. Solid build and genuine 60A BMS protection.",
            commentHi = "बिजली कटने पर राउटर, LED बल्ब और पंखा आराम से चलता है। बहुत मजबूत बिल्ड और असली 60A BMS।",
            verifiedModel = "PowerPack 2S 60Ah"
        ),
        ReviewItem(
            name = "Sandeep Verma",
            city = "Kashipur, UK",
            rating = 5,
            comment = "Visited their team in Kashipur before ordering. Voltage stays rock steady and USB fast charging is super handy on field trips.",
            commentHi = "काशीपुर में प्रोडक्ट देखकर लिया। वोल्टेज बिल्कुल स्थिर रहता है और USB फास्ट चार्जिंग बहुत काम आता है।",
            verifiedModel = "PowerPack 2S 60Ah"
        ),
        ReviewItem(
            name = "Anita Rawat",
            city = "Dehradun, UK",
            rating = 5,
            comment = "Much lighter than our old lead-acid battery. Zero smell indoors and digital warranty verification gave me full trust.",
            commentHi = "पुरानी लेड-एसिड बैटरी से बहुत हल्की है। घर के अंदर कोई गंध नहीं और ऑनलाइन वारंटी चेक भी बढ़िया है।",
            verifiedModel = "PowerPack 2S 60Ah"
        )
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            question = "How do I claim the 12-Month Standard Warranty?",
            questionHi = "12 महीने की वारंटी कैसे क्लेम करें?",
            answer = "First check your serial number (e.g., UV-2S60-001) in the Warranty tab. If active, tap WhatsApp Support with your serial number and a short issue video. Our Kashipur team responds promptly.",
            answerHi = "सबसे पहले Warranty टैब में अपना सीरियल नंबर चेक करें। Active होने पर सीरियल नंबर और समस्या का छोटा वीडियो WhatsApp सपोर्ट पर भेजें।"
        ),
        FaqItem(
            question = "How long does the 2S 60Ah pack take to charge?",
            questionHi = "2S 60Ah बैटरी को फुल चार्ज होने में कितना समय लगता है?",
            answer = "Using the recommended 7.3V CC/CV LiFePO4 charger (10A), it charges from low cut-off (5.6V) to full (7.3V) in approximately 6 hours. Never use a 12V lead-acid charger directly.",
            answerHi = "सही 7.3V CC/CV चार्जर (10A) से लगभग 6 घंटे में फुल चार्ज हो जाती है। कभी भी 12V लेड-एसिड चार्जर सीधे न लगाएं।"
        ),
        FaqItem(
            question = "Can I run LED lights, fans, and Wi-Fi routers safely?",
            questionHi = "क्या मैं LED बल्ब, पंखा और वाई-फाई राउटर चला सकता हूँ?",
            answer = "Yes! Use the DC-DC Buck/Boost converter or USB fast charge ports for smooth voltage. Use our interactive Backup Calculator on the Product page to estimate exact runtime.",
            answerHi = "हाँ! स्थिर वोल्टेज के लिए DC-DC कन्वर्टर या USB पोर्ट का उपयोग करें। सही बैकअप समय जानने के लिए प्रोडक्ट पेज का कैलकुलेटर इस्तेमाल करें।"
        ),
        FaqItem(
            question = "Do you ship across India?",
            questionHi = "क्या पूरे भारत में डिलीवरी उपलब्ध है?",
            answer = "Yes, we dispatch directly from Kashipur, Udham Singh Nagar, Uttarakhand. Delivery within Uttarakhand & NCR typically takes 2–4 days; Pan-India takes 5–8 working days.",
            answerHi = "हाँ, हम काशीपुर, उत्तराखंड से पूरे भारत में डिस्पैच करते हैं। उत्तराखंड/NCR में 2–4 दिन और अन्य राज्यों में 5–8 दिन लगते हैं।"
        )
    )
}
