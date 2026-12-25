package com.example.game.model

import androidx.compose.ui.graphics.Color

object GameCatalog {

    val businesses: List<BusinessDef> = listOf(
        // DOWNTOWN (0..4)
        BusinessDef(
            id = "coffee_shop", index = 0,
            nameEn = "Coffee Shop", nameTr = "Kahve Dükkânı",
            sectorEn = "Café", sectorTr = "Kafe",
            district = DistrictId.DOWNTOWN, style = BuildingStyle.COFFEE_SHOP,
            baseCost = 20.0, baseIncomePerSec = 2.0, costGrowth = 1.15, unlockLevel = 1,
            gridX = 0, gridY = 0,
            primaryColor = Color(0xFFFFF4E6), secondaryColor = Color(0xFFB45309), roofColor = Color(0xFF92400E),
            baseCapacity = 12, upgradeNameEn = "Espresso Bar", upgradeNameTr = "Espresso Barı"
        ),
        BusinessDef(
            id = "mini_market", index = 1,
            nameEn = "Mini Market", nameTr = "Mini Market",
            sectorEn = "Retail", sectorTr = "Perakende",
            district = DistrictId.DOWNTOWN, style = BuildingStyle.MINI_MARKET,
            baseCost = 85.0, baseIncomePerSec = 7.5, costGrowth = 1.15, unlockLevel = 1,
            gridX = 1, gridY = 0,
            primaryColor = Color(0xFFE0F2FE), secondaryColor = Color(0xFF0284C7), roofColor = Color(0xFF0369A1),
            baseCapacity = 20, upgradeNameEn = "Express Checkout", upgradeNameTr = "Hızlı Kasa"
        ),
        BusinessDef(
            id = "bakery", index = 2,
            nameEn = "Bakery", nameTr = "Fırın",
            sectorEn = "Food", sectorTr = "Gıda",
            district = DistrictId.DOWNTOWN, style = BuildingStyle.BAKERY,
            baseCost = 260.0, baseIncomePerSec = 19.0, costGrowth = 1.155, unlockLevel = 1,
            gridX = 2, gridY = 0,
            primaryColor = Color(0xFFFEF3C7), secondaryColor = Color(0xFFD97706), roofColor = Color(0xFFB45309),
            baseCapacity = 16, upgradeNameEn = "Artisan Oven", upgradeNameTr = "Taş Fırın"
        ),
        BusinessDef(
            id = "restaurant", index = 3,
            nameEn = "Restaurant", nameTr = "Restoran",
            sectorEn = "Dining", sectorTr = "Yeme-İçme",
            district = DistrictId.DOWNTOWN, style = BuildingStyle.RESTAURANT,
            baseCost = 720.0, baseIncomePerSec = 48.0, costGrowth = 1.16, unlockLevel = 1,
            gridX = 0, gridY = 2,
            primaryColor = Color(0xFFFFE4E6), secondaryColor = Color(0xFFE11D48), roofColor = Color(0xFF9F1239),
            baseCapacity = 30, upgradeNameEn = "Rooftop Terrace", upgradeNameTr = "Çatı Terası"
        ),
        BusinessDef(
            id = "game_center", index = 4,
            nameEn = "Game Center", nameTr = "Oyun Merkezi",
            sectorEn = "Entertainment", sectorTr = "Eğlence",
            district = DistrictId.DOWNTOWN, style = BuildingStyle.GAME_CENTER,
            baseCost = 1_850.0, baseIncomePerSec = 115.0, costGrowth = 1.16, unlockLevel = 2,
            gridX = 2, gridY = 2,
            primaryColor = Color(0xFFEDE9FE), secondaryColor = Color(0xFF7C3AED), roofColor = Color(0xFF5B21B6),
            baseCapacity = 40, upgradeNameEn = "VR Arena", upgradeNameTr = "VR Arenası"
        ),

        // BUSINESS DISTRICT (5..7)
        BusinessDef(
            id = "hotel", index = 5,
            nameEn = "Hotel", nameTr = "Otel",
            sectorEn = "Hospitality", sectorTr = "Konaklama",
            district = DistrictId.BUSINESS, style = BuildingStyle.HOTEL,
            baseCost = 5_500.0, baseIncomePerSec = 310.0, costGrowth = 1.165, unlockLevel = 2,
            gridX = 3, gridY = 0,
            primaryColor = Color(0xFFF1F5F9), secondaryColor = Color(0xFF2563EB), roofColor = Color(0xFF1E3A8A),
            baseCapacity = 60, upgradeNameEn = "Executive Suites", upgradeNameTr = "VIP Süitler"
        ),
        BusinessDef(
            id = "car_dealership", index = 6,
            nameEn = "Car Dealership", nameTr = "Oto Galeri",
            sectorEn = "Automotive", sectorTr = "Otomotiv",
            district = DistrictId.BUSINESS, style = BuildingStyle.CAR_DEALERSHIP,
            baseCost = 16_000.0, baseIncomePerSec = 820.0, costGrowth = 1.165, unlockLevel = 2,
            gridX = 5, gridY = 0,
            primaryColor = Color(0xFFE2E8F0), secondaryColor = Color(0xFF0EA5E9), roofColor = Color(0xFF0F172A),
            baseCapacity = 45, upgradeNameEn = "EV Showroom", upgradeNameTr = "Elektrikli Vitrin"
        ),
        BusinessDef(
            id = "tech_company", index = 7,
            nameEn = "Technology Company", nameTr = "Teknoloji Şirketi",
            sectorEn = "Tech", sectorTr = "Teknoloji",
            district = DistrictId.BUSINESS, style = BuildingStyle.TECH_COMPANY,
            baseCost = 48_000.0, baseIncomePerSec = 2_200.0, costGrowth = 1.17, unlockLevel = 3,
            gridX = 4, gridY = 2,
            primaryColor = Color(0xFFECFEFF), secondaryColor = Color(0xFF06B6D4), roofColor = Color(0xFF155E75),
            baseCapacity = 80, upgradeNameEn = "Cloud Lab", upgradeNameTr = "Bulut Merkezi"
        ),

        // SHOPPING DISTRICT (8..10)
        BusinessDef(
            id = "supermarket", index = 8,
            nameEn = "Supermarket", nameTr = "Süpermarket",
            sectorEn = "Retail", sectorTr = "Perakende",
            district = DistrictId.SHOPPING, style = BuildingStyle.SUPERMARKET,
            baseCost = 110_000.0, baseIncomePerSec = 5_400.0, costGrowth = 1.17, unlockLevel = 3,
            gridX = 0, gridY = 3,
            primaryColor = Color(0xFFECFDF5), secondaryColor = Color(0xFF10B981), roofColor = Color(0xFF047857),
            baseCapacity = 90, upgradeNameEn = "Smart Aisles", upgradeNameTr = "Akıllı Reyonlar"
        ),
        BusinessDef(
            id = "cinema", index = 9,
            nameEn = "Cinema", nameTr = "Sinema",
            sectorEn = "Media", sectorTr = "Medya",
            district = DistrictId.SHOPPING, style = BuildingStyle.CINEMA,
            baseCost = 290_000.0, baseIncomePerSec = 13_500.0, costGrowth = 1.17, unlockLevel = 4,
            gridX = 2, gridY = 3,
            primaryColor = Color(0xFFFCE7F3), secondaryColor = Color(0xFFDB2777), roofColor = Color(0xFF831843),
            baseCapacity = 120, upgradeNameEn = "IMAX Dome", upgradeNameTr = "IMAX Salon"
        ),
        BusinessDef(
            id = "shopping_mall", index = 10,
            nameEn = "Shopping Mall", nameTr = "Alışveriş Merkezi",
            sectorEn = "Commerce", sectorTr = "Ticaret",
            district = DistrictId.SHOPPING, style = BuildingStyle.SHOPPING_MALL,
            baseCost = 760_000.0, baseIncomePerSec = 34_000.0, costGrowth = 1.175, unlockLevel = 4,
            gridX = 1, gridY = 5,
            primaryColor = Color(0xFFFAF5FF), secondaryColor = Color(0xFF9333EA), roofColor = Color(0xFF581C87),
            baseCapacity = 220, upgradeNameEn = "Sky Atrium", upgradeNameTr = "Cam Avlu"
        ),

        // INDUSTRIAL ZONE (11..13)
        BusinessDef(
            id = "factory", index = 11,
            nameEn = "Factory", nameTr = "Fabrika",
            sectorEn = "Industry", sectorTr = "Sanayi",
            district = DistrictId.INDUSTRIAL, style = BuildingStyle.FACTORY,
            baseCost = 2_100_000.0, baseIncomePerSec = 92_000.0, costGrowth = 1.175, unlockLevel = 5,
            gridX = 3, gridY = 3,
            primaryColor = Color(0xFFF3F4F6), secondaryColor = Color(0xFFF97316), roofColor = Color(0xFF475569),
            baseCapacity = 180, upgradeNameEn = "Automated Line", upgradeNameTr = "Robotik Bant"
        ),
        BusinessDef(
            id = "construction_company", index = 12,
            nameEn = "Construction Company", nameTr = "İnşaat Şirketi",
            sectorEn = "Infrastructure", sectorTr = "Altyapı",
            district = DistrictId.INDUSTRIAL, style = BuildingStyle.CONSTRUCTION,
            baseCost = 6_400_000.0, baseIncomePerSec = 260_000.0, costGrowth = 1.175, unlockLevel = 6,
            gridX = 5, gridY = 3,
            primaryColor = Color(0xFFFEF9C3), secondaryColor = Color(0xFFEAB308), roofColor = Color(0xFF713F12),
            baseCapacity = 160, upgradeNameEn = "Tower Cranes", upgradeNameTr = "Kule Vinçler"
        ),
        BusinessDef(
            id = "logistics_company", index = 13,
            nameEn = "Logistics Company", nameTr = "Lojistik Şirketi",
            sectorEn = "Supply Chain", sectorTr = "Lojistik",
            district = DistrictId.INDUSTRIAL, style = BuildingStyle.LOGISTICS,
            baseCost = 19_000_000.0, baseIncomePerSec = 740_000.0, costGrowth = 1.18, unlockLevel = 6,
            gridX = 4, gridY = 5,
            primaryColor = Color(0xFFE0F2FE), secondaryColor = Color(0xFF0284C7), roofColor = Color(0xFF334155),
            baseCapacity = 240, upgradeNameEn = "Drone Hub", upgradeNameTr = "Drone Deposu"
        ),

        // LUXURY DISTRICT (14..15)
        BusinessDef(
            id = "luxury_hotel", index = 14,
            nameEn = "Luxury Hotel", nameTr = "Lüks Otel",
            sectorEn = "Prestige", sectorTr = "Prestij",
            district = DistrictId.LUXURY, style = BuildingStyle.LUXURY_HOTEL,
            baseCost = 58_000_000.0, baseIncomePerSec = 2_100_000.0, costGrowth = 1.18, unlockLevel = 7,
            gridX = 6, gridY = 0,
            primaryColor = Color(0xFFFFFBEB), secondaryColor = Color(0xFFF59E0B), roofColor = Color(0xFF78350F),
            baseCapacity = 300, upgradeNameEn = "Infinity Sky Pool", upgradeNameTr = "Sonsuzluk Havuzu"
        ),
        BusinessDef(
            id = "skyscraper", index = 15,
            nameEn = "Skyscraper", nameTr = "Gökdelen",
            sectorEn = "Real Estate", sectorTr = "Gayrimenkul",
            district = DistrictId.LUXURY, style = BuildingStyle.SKYSCRAPER,
            baseCost = 195_000_000.0, baseIncomePerSec = 6_800_000.0, costGrowth = 1.18, unlockLevel = 8,
            gridX = 8, gridY = 1,
            primaryColor = Color(0xFFE0F2FE), secondaryColor = Color(0xFF38BDF8), roofColor = Color(0xFF0C4A6E),
            baseCapacity = 420, upgradeNameEn = "Helipad Crown", upgradeNameTr = "Helikopter Pisti"
        ),

        // FINANCIAL DISTRICT (16..17)
        BusinessDef(
            id = "financial_company", index = 16,
            nameEn = "Financial Company", nameTr = "Finans Şirketi",
            sectorEn = "Finance", sectorTr = "Finans",
            district = DistrictId.FINANCIAL, style = BuildingStyle.FINANCIAL_CORP,
            baseCost = 680_000_000.0, baseIncomePerSec = 22_000_000.0, costGrowth = 1.185, unlockLevel = 10,
            gridX = 6, gridY = 3,
            primaryColor = Color(0xFFEEF2FF), secondaryColor = Color(0xFF4F46E5), roofColor = Color(0xFF312E81),
            baseCapacity = 500, upgradeNameEn = "Trading Floor", upgradeNameTr = "Borsa Katı"
        ),
        BusinessDef(
            id = "global_corporation", index = 17,
            nameEn = "Global Corporation", nameTr = "Küresel Şirket",
            sectorEn = "Conglomerate", sectorTr = "Holding",
            district = DistrictId.FINANCIAL, style = BuildingStyle.GLOBAL_CORP,
            baseCost = 2_400_000_000.0, baseIncomePerSec = 74_000_000.0, costGrowth = 1.185, unlockLevel = 11,
            gridX = 8, gridY = 4,
            primaryColor = Color(0xFFF8FAFC), secondaryColor = Color(0xFF0EA5E9), roofColor = Color(0xFF1E293B),
            baseCapacity = 700, upgradeNameEn = "World Boardroom", upgradeNameTr = "Küresel Merkez"
        ),

        // FUTURE CITY (18..19)
        BusinessDef(
            id = "international_airport", index = 18,
            nameEn = "International Airport", nameTr = "Uluslararası Havalimanı",
            sectorEn = "Aviation", sectorTr = "Havacılık",
            district = DistrictId.FUTURE, style = BuildingStyle.AIRPORT,
            baseCost = 12_000_000_000.0, baseIncomePerSec = 320_000_000.0, costGrowth = 1.19, unlockLevel = 13,
            gridX = 3, gridY = 6,
            primaryColor = Color(0xFFE0F2FE), secondaryColor = Color(0xFF14B8A6), roofColor = Color(0xFF134E4A),
            baseCapacity = 1000, upgradeNameEn = "Orbital Terminal", upgradeNameTr = "Mega Terminal"
        ),
        BusinessDef(
            id = "metropolis_hq", index = 19,
            nameEn = "Metropolis Headquarters", nameTr = "Metropolis Genel Merkezi",
            sectorEn = "Empire Core", sectorTr = "İmparatorluk",
            district = DistrictId.FUTURE, style = BuildingStyle.METROPOLIS_HQ,
            baseCost = 65_000_000_000.0, baseIncomePerSec = 1_650_000_000.0, costGrowth = 1.19, unlockLevel = 15,
            gridX = 5, gridY = 7,
            primaryColor = Color(0xFFFFFBEB), secondaryColor = Color(0xFFF59E0B), roofColor = Color(0xFF0E2340),
            baseCapacity = 2000, upgradeNameEn = "Imperial Spire", upgradeNameTr = "İmparatorluk Kulesi"
        )
    )

    val managers: List<ManagerDef> = listOf(
        ManagerDef("mgr_defne", "Defne Kaya", "Head Barista", "Baş Barista", "coffee_shop", Rarity.COMMON, ManagerSkill.INCOME_SURGE,
            Color(0xFFF1C27D), Color(0xFF3E2723), Color(0xFF92400E), Color(0xFFF59E0B), 0, 150.0, 20),
        ManagerDef("mgr_leo", "Leo Martinez", "Store Lead", "Mağaza Şefi", "mini_market", Rarity.COMMON, ManagerSkill.COST_DISCOUNT,
            Color(0xFFE0AC69), Color(0xFF212121), Color(0xFF0284C7), Color(0xFF38BDF8), 0, 600.0, 20),
        ManagerDef("mgr_claire", "Claire Dubois", "Master Baker", "Usta Fırıncı", "bakery", Rarity.COMMON, ManagerSkill.STAFF_BOOST,
            Color(0xFFFFDBAC), Color(0xFF795548), Color(0xFFD97706), Color(0xFFFDE047), 0, 1_400.0, 25),
        ManagerDef("mgr_marco", "Marco Rossi", "Executive Chef", "Şef Aşçı", "restaurant", Rarity.RARE, ManagerSkill.INCOME_SURGE,
            Color(0xFFF1C27D), Color(0xFF1A1A1A), Color(0xFFBE123C), Color(0xFFFDA4AF), 25, 4_500.0, 35),
        ManagerDef("mgr_yuki", "Yuki Tanaka", "Arcade Producer", "Eğlence Lideri", "game_center", Rarity.RARE, ManagerSkill.XP_MENTOR,
            Color(0xFFFFE0BD), Color(0xFF311B92), Color(0xFF7C3AED), Color(0xFFC4B5FD), 30, 11_000.0, 35),
        ManagerDef("mgr_omar", "Omar Al-Mansoor", "Hotel Director", "Otel Direktörü", "hotel", Rarity.RARE, ManagerSkill.COST_DISCOUNT,
            Color(0xFFC68642), Color(0xFF1F1F1F), Color(0xFF1E3A8A), Color(0xFF60A5FA), 35, 32_000.0, 40),
        ManagerDef("mgr_sofia", "Sofia Novak", "Fleet Manager", "Filo Müdürü", "car_dealership", Rarity.RARE, ManagerSkill.STAFF_BOOST,
            Color(0xFFF1C27D), Color(0xFF6D4C41), Color(0xFF0F172A), Color(0xFF38BDF8), 35, 85_000.0, 40),
        ManagerDef("mgr_ethan", "Ethan Brooks", "CTO", "Teknoloji Lideri", "tech_company", Rarity.EPIC, ManagerSkill.XP_MENTOR,
            Color(0xFFFFDBAC), Color(0xFF5D4037), Color(0xFF0E7490), Color(0xFF22D3EE), 60, 260_000.0, 55),
        ManagerDef("mgr_maya", "Maya Patel", "Retail VP", "Perakende Md.", "supermarket", Rarity.EPIC, ManagerSkill.STAFF_BOOST,
            Color(0xFFC68642), Color(0xFF1A1A1A), Color(0xFF047857), Color(0xFF34D399), 60, 620_000.0, 55),
        ManagerDef("mgr_lucas", "Lucas Meyer", "Cinema Curator", "Sinema Yön.", "cinema", Rarity.EPIC, ManagerSkill.INCOME_SURGE,
            Color(0xFFFFDBAC), Color(0xFF8D6E63), Color(0xFF9D174D), Color(0xFFF472B6), 65, 1_500_000.0, 60),
        ManagerDef("mgr_amara", "Amara Okafor", "Mall Mogul", "AVM Lideri", "shopping_mall", Rarity.EPIC, ManagerSkill.COST_DISCOUNT,
            Color(0xFF8D5524), Color(0xFF1A1A1A), Color(0xFF6B21A8), Color(0xFFD8B4FE), 70, 4_200_000.0, 65),
        ManagerDef("mgr_kerem", "Kerem Demir", "Plant Chief", "Fabrika Şefi", "factory", Rarity.EPIC, ManagerSkill.STAFF_BOOST,
            Color(0xFFE0AC69), Color(0xFF263238), Color(0xFFC2410C), Color(0xFFFDBA74), 75, 12_000_000.0, 65),
        ManagerDef("mgr_elena", "Elena Volkov", "Logistics Architect", "Lojistik Mimarı", "logistics_company", Rarity.LEGENDARY, ManagerSkill.COST_DISCOUNT,
            Color(0xFFFFE0BD), Color(0xFF4E342E), Color(0xFF0369A1), Color(0xFF7DD3FC), 110, 95_000_000.0, 85),
        ManagerDef("mgr_victoria", "Victoria Sterling", "Hotel Empress", "Lüks Otel Lideri", "luxury_hotel", Rarity.LEGENDARY, ManagerSkill.INCOME_SURGE,
            Color(0xFFFFDBAC), Color(0xFFD4A373), Color(0xFF78350F), Color(0xFFFBBF24), 120, 320_000_000.0, 95),
        ManagerDef("mgr_julian", "Julian Mercer", "Global Strategist", "Finans Lideri", "financial_company", Rarity.LEGENDARY, ManagerSkill.XP_MENTOR,
            Color(0xFFE0AC69), Color(0xFF374151), Color(0xFF312E81), Color(0xFFA5B4FC), 140, 2_800_000_000.0, 100),
        ManagerDef("mgr_aria", "Aria Vance", "Metropolis CEO", "İmparatorluk CEO", "metropolis_hq", Rarity.LEGENDARY, ManagerSkill.INCOME_SURGE,
            Color(0xFFF1C27D), Color(0xFF1F2937), Color(0xFF0E2340), Color(0xFFFBBF24), 180, 180_000_000_000.0, 120)
    )

    val missions: List<MissionDef> = listOf(
        // DAILY
        MissionDef("d_tap_25", MissionType.DAILY, MissionMetric.TOTAL_TAPS,
            "City Pulse", "Şehir Nabzı",
            "Tap businesses 25 times to collect bonus revenue.", "Bonus gelir için işletmelere 25 kez dokun.",
            25.0, 180.0, 12, 40),
        MissionDef("d_upgrade_10", MissionType.DAILY, MissionMetric.TOTAL_LEVELS,
            "Rising Skyline", "Yükselen Şehir",
            "Reach 10 combined business levels.", "Toplam 10 işletme seviyesine ulaş.",
            10.0, 320.0, 15, 55),
        MissionDef("d_hire_staff", MissionType.DAILY, MissionMetric.STAFF_HIRED,
            "Growing Team", "Büyüyen Ekip",
            "Hire 5 employees across your businesses.", "İşletmelerine 5 çalışan işe al.",
            5.0, 450.0, 18, 60),
        // WEEKLY
        MissionDef("w_own_6", MissionType.WEEKLY, MissionMetric.BUSINESSES_OWNED,
            "District Builder", "Bölge Kurucusu",
            "Own 6 different businesses in your city.", "Şehrinde 6 farklı işletmeye sahip ol.",
            6.0, 2_500.0, 35, 180),
        MissionDef("w_lvl_25", MissionType.WEEKLY, MissionMetric.MAX_BUSINESS_LEVEL,
            "Architectural Upgrade", "Mimari Dönüşüm",
            "Upgrade any business to Level 25.", "Herhangi bir işletmeyi 25. seviyeye çıkar.",
            25.0, 8_000.0, 45, 220),
        MissionDef("w_managers_4", MissionType.WEEKLY, MissionMetric.MANAGERS_HIRED,
            "Executive Board", "Yönetim Kurulu",
            "Recruit 4 managers to automate boosts.", "4 yönetici işe alarak gelirleri katla.",
            4.0, 6_000.0, 40, 200),
        // LONG-TERM CORPORATE GOALS
        MissionDef("c_research_5", MissionType.CORPORATE, MissionMetric.RESEARCH_LEVELS,
            "Innovation Lab", "İnovasyon Laboratuvarı",
            "Complete 5 total technology research levels.", "Toplam 5 teknoloji araştırma seviyesine ulaş.",
            5.0, 14_000.0, 50, 260),
        MissionDef("c_expansions_2", MissionType.CORPORATE, MissionMetric.EXPANSIONS_OWNED,
            "Urban Expansion", "Kentsel Genişleme",
            "Purchase 2 special city expansion plots.", "2 özel şehir genişletme arsası satın al.",
            2.0, 45_000.0, 65, 340),
        MissionDef("c_levels_100", MissionType.CORPORATE, MissionMetric.TOTAL_LEVELS,
            "Corporate Conglomerate", "Şirketler Topluluğu",
            "Reach 100 combined business levels.", "Toplam 100 işletme seviyesine ulaş.",
            100.0, 250_000.0, 90, 480),
        // LIMITED-TIME EVENT
        MissionDef("e_festival", MissionType.EVENT, MissionMetric.LIFETIME_CASH,
            "Metropolis Founders Week", "Metropolis Kurucu Haftası",
            "Generate $50K total city revenue for a founders chest.", "Kurucu sandığı için toplam $50K gelir üret.",
            50_000.0, 12_000.0, 75, 320),
        // ACHIEVEMENTS
        MissionDef("a_districts_3", MissionType.ACHIEVEMENT, MissionMetric.DISTRICTS_UNLOCKED,
            "City Expansion", "Şehir Genişlemesi",
            "Unlock 3 city districts.", "3 şehir bölgesinin kilidini aç.",
            3.0, 15_000.0, 50, 250),
        MissionDef("a_own_12", MissionType.ACHIEVEMENT, MissionMetric.BUSINESSES_OWNED,
            "Industry Titan", "Sanayi Devi",
            "Own 12 businesses across Metropolis.", "Metropolis genelinde 12 işletmeye sahip ol.",
            12.0, 120_000.0, 90, 500),
        MissionDef("a_lvl_10", MissionType.ACHIEVEMENT, MissionMetric.COMPANY_LEVEL,
            "Metropolitan Icon", "Metropol İkonu",
            "Reach Company Level 10.", "10. Şirket Seviyesine ulaş.",
            10.0, 500_000.0, 120, 600),
        MissionDef("a_prestige_1", MissionType.ACHIEVEMENT, MissionMetric.PRESTIGE_COUNT,
            "New Charter", "Yeni Tüzük",
            "Complete your first Prestige Charter.", "İlk Prestij Tüzüğünü tamamla.",
            1.0, 0.0, 150, 400)
    )

    val themes: List<SkylineThemeDef> = listOf(
        SkylineThemeDef("sunlit_day", "Sunlit Day", "Güneşli Gün", 0, Color(0xFF6EC6F0), Color(0xFFBFE7FA), Color(0xFF10B981)),
        SkylineThemeDef("golden_sunset", "Golden Sunset", "Altın Günbatımı", 40, Color(0xFF3B3678), Color(0xFFC06C84), Color(0xFFF59E0B)),
        SkylineThemeDef("emerald_garden", "Emerald Park", "Zümrüt Park", 65, Color(0xFF2DD4BF), Color(0xFF99F6E4), Color(0xFF047857)),
        SkylineThemeDef("cyber_night", "Cyber Night", "Gece Işıkları", 90, Color(0xFF070C1A), Color(0xFF1F2A56), Color(0xFF38BDF8)),
        SkylineThemeDef("imperial_gold", "Imperial Gold", "İmparatorluk Altını", 120, Color(0xFF451A03), Color(0xFFF59E0B), Color(0xFFFDE047), unlockByPrestigeCount = 1)
    )

    val dailyRewards: List<DailyRewardDef> = listOf(
        DailyRewardDef(1, 15, 5),
        DailyRewardDef(2, 20, 10),
        DailyRewardDef(3, 25, 15),
        DailyRewardDef(4, 35, 20),
        DailyRewardDef(5, 45, 30),
        DailyRewardDef(6, 60, 45),
        DailyRewardDef(7, 100, 90)
    )

    fun businessById(id: String): BusinessDef? = businesses.firstOrNull { it.id == id }
    fun managerById(id: String): ManagerDef? = managers.firstOrNull { it.id == id }
    fun businessesInDistrict(district: DistrictId): List<BusinessDef> =
        businesses.filter { it.district == district }
}
