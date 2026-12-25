package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class AppTab {
    CITY, BUSINESSES, MANAGERS, MISSIONS, SHOP
}

enum class Rarity(val labelEn: String, val labelTr: String, val baseMultiplier: Double) {
    COMMON("Common", "Yaygın", 1.5),
    RARE("Rare", "Nadir", 2.1),
    EPIC("Epic", "Epik", 3.0),
    LEGENDARY("Legendary", "Efsanevi", 4.5)
}

enum class ManagerSkill(
    val labelEn: String,
    val labelTr: String,
    val shortEn: String,
    val shortTr: String
) {
    INCOME_SURGE("Revenue Surge", "Gelir Patlaması", "+20% Income", "+%20 Gelir"),
    COST_DISCOUNT("Cost Optimizer", "Maliyet Uzmanı", "-12% Upgrade", "-%12 Yükseltme"),
    STAFF_BOOST("Team Mentor", "Ekip Lideri", "+35% Staff Eff.", "+%35 Çalışan"),
    XP_MENTOR("Growth Strategist", "Büyüme Stratejisti", "+35% XP Gain", "+%35 XP")
}

enum class DistrictId(
    val order: Int,
    val nameEn: String,
    val nameTr: String,
    val unlockLevel: Int,
    val unlockCash: Double,
    val groundTop: Color,
    val groundAlt: Color,
    val accent: Color,
    val centerGx: Float,
    val centerGy: Float
) {
    DOWNTOWN(
        0, "Downtown", "Şehir Merkezi", 1, 0.0,
        Color(0xFF8CC973), Color(0xFF7FB966), Color(0xFF10B981),
        1.5f, 1.5f
    ),
    BUSINESS(
        1, "Business District", "İş Bölgesi", 2, 1_500.0,
        Color(0xFF89BEA0), Color(0xFF78AF90), Color(0xFF3B82F6),
        4.5f, 1.5f
    ),
    SHOPPING(
        2, "Shopping District", "Alışveriş Bölgesi", 3, 25_000.0,
        Color(0xFFB5CC87), Color(0xFFA2BA75), Color(0xFFEC4899),
        1.5f, 4.5f
    ),
    INDUSTRIAL(
        3, "Industrial Zone", "Sanayi Bölgesi", 5, 250_000.0,
        Color(0xFFB8B69E), Color(0xFFA6A48C), Color(0xFFF97316),
        4.5f, 4.5f
    ),
    LUXURY(
        4, "Luxury District", "Lüks Bölge", 7, 5_000_000.0,
        Color(0xFF91D1AC), Color(0xFF79C198), Color(0xFFF59E0B),
        7.5f, 1.5f
    ),
    FINANCIAL(
        5, "Financial District", "Finans Merkezi", 10, 120_000_000.0,
        Color(0xFF8FB8CC), Color(0xFF7AA6BC), Color(0xFF6366F1),
        7.5f, 4.5f
    ),
    FUTURE(
        6, "Future City", "Gelecek Şehri", 13, 5_000_000_000.0,
        Color(0xFF7FD1CF), Color(0xFF68BDBC), Color(0xFF22D3EE),
        4.5f, 7.5f
    )
}

enum class BuildingStyle {
    COFFEE_SHOP,
    MINI_MARKET,
    RESTAURANT,
    BAKERY,
    GAME_CENTER,
    HOTEL,
    SHOPPING_MALL,
    CINEMA,
    SUPERMARKET,
    CAR_DEALERSHIP,
    FACTORY,
    TECH_COMPANY,
    CONSTRUCTION,
    LOGISTICS,
    FINANCIAL_CORP,
    SKYSCRAPER,
    LUXURY_HOTEL,
    AIRPORT,
    GLOBAL_CORP,
    METROPOLIS_HQ
}

data class BusinessDef(
    val id: String,
    val index: Int,
    val nameEn: String,
    val nameTr: String,
    val sectorEn: String,
    val sectorTr: String,
    val district: DistrictId,
    val style: BuildingStyle,
    val baseCost: Double,
    val baseIncomePerSec: Double,
    val costGrowth: Double,
    val unlockLevel: Int,
    val gridX: Int,
    val gridY: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val roofColor: Color,
    val baseCapacity: Int,
    val upgradeNameEn: String,
    val upgradeNameTr: String
)

data class BusinessRuntime(
    val def: BusinessDef,
    val owned: Boolean,
    val level: Int,
    val staffCount: Int,
    val assignedManagerId: String?,
    val totalEarned: Double,
    val currentIncomePerSec: Double,
    val nextLevelCost: Double,
    val staffHireCost: Double,
    val stage: Int,
    val isDistrictUnlocked: Boolean
)

data class ManagerDef(
    val id: String,
    val name: String,
    val roleEn: String,
    val roleTr: String,
    val specialtyBusinessId: String,
    val rarity: Rarity,
    val skill: ManagerSkill,
    val skinTone: Color,
    val hairColor: Color,
    val suitColor: Color,
    val accentColor: Color,
    val recruitCostGems: Int,
    val recruitCostCash: Double,
    val speedBonusPct: Int
)

data class ManagerRuntime(
    val def: ManagerDef,
    val unlocked: Boolean,
    val level: Int,
    val assignedBusinessId: String?,
    val effectiveMultiplier: Double,
    val upgradeCostCash: Double
)

enum class ResearchId(
    val maxLevel: Int,
    val baseCostCash: Double,
    val costGrowth: Double,
    val nameEn: String,
    val nameTr: String,
    val effectEn: String,
    val effectTr: String,
    val accent: Color
) {
    AUTOMATION(10, 400.0, 2.25, "Automation", "Otomasyon", "+12% global auto income / lv", "+%12 genel otomatik gelir / sv", Color(0xFF10B981)),
    MARKETING(10, 350.0, 2.15, "Marketing", "Pazarlama", "+15% tap & combo bonus / lv", "+%15 dokunuş ve combo bonusu / sv", Color(0xFFF59E0B)),
    LOGISTICS(8, 1_200.0, 2.45, "Logistics", "Lojistik", "-4% upgrade costs / lv", "-%4 yükseltme maliyeti / sv", Color(0xFF38BDF8)),
    PRODUCTION(10, 900.0, 2.30, "Production Tech", "Üretim Teknolojisi", "+18% staff efficiency / lv", "+%18 çalışan verimliliği / sv", Color(0xFFF97316)),
    FINANCE(8, 2_500.0, 2.55, "Finance Ops", "Finans Yönetimi", "+10% offline earnings / lv", "+%10 çevrimdışı kazanç / sv", Color(0xFF818CF8)),
    AI_OPS(6, 12_000.0, 3.10, "AI Management", "Yapay Zekâ Yönetimi", "+20% manager power & +10% XP / lv", "+%20 yönetici gücü & +%10 XP / sv", Color(0xFF22D3EE))
}

data class ResearchRuntime(
    val id: ResearchId,
    val level: Int,
    val nextCostCash: Double
) {
    val isMaxed: Boolean get() = level >= id.maxLevel
}

enum class ExpansionPlotId(
    val nameEn: String,
    val nameTr: String,
    val bonusEn: String,
    val bonusTr: String,
    val costCash: Double,
    val unlockLevel: Int,
    val gridX: Int,
    val gridY: Int,
    val accent: Color
) {
    METRO_HUB("Metro Transit Hub", "Metro Aktarma Merkezi", "+20% City Income", "+%20 Şehir Geliri", 8_500.0, 2, 1, 2, Color(0xFF3B82F6)),
    SOLAR_PARK("Central Solar Park", "Merkez Güneş Parkı", "-8% All Upgrade Costs", "-%8 Yükseltme Maliyeti", 65_000.0, 4, 3, 2, Color(0xFF10B981)),
    HARBOR_PIER("Harbor Logistics Pier", "Liman İskelesi", "+25% Offline Earnings", "+%25 Çevrimdışı Gelir", 420_000.0, 6, 0, 5, Color(0xFF0EA5E9)),
    OBSERVATORY("Skyline Observatory", "Metropolis Gözlemevi", "+20% XP & Bonus Gems", "+%20 XP & Bonus Elmas", 3_200_000.0, 8, 6, 2, Color(0xFFF59E0B))
}

enum class MissionType {
    DAILY, WEEKLY, CORPORATE, EVENT, ACHIEVEMENT
}

enum class MissionMetric {
    TOTAL_TAPS,
    BUSINESSES_OWNED,
    TOTAL_LEVELS,
    LIFETIME_CASH,
    DISTRICTS_UNLOCKED,
    MANAGERS_HIRED,
    STAFF_HIRED,
    MAX_BUSINESS_LEVEL,
    PRESTIGE_COUNT,
    COMPANY_LEVEL,
    RESEARCH_LEVELS,
    EXPANSIONS_OWNED
}

data class MissionDef(
    val id: String,
    val type: MissionType,
    val metric: MissionMetric,
    val titleEn: String,
    val titleTr: String,
    val descEn: String,
    val descTr: String,
    val target: Double,
    val rewardCash: Double,
    val rewardGems: Int,
    val rewardXp: Int
)

data class MissionRuntime(
    val def: MissionDef,
    val current: Double,
    val claimed: Boolean
) {
    val isCompleted: Boolean get() = current >= def.target
    val progressFraction: Float get() = (current / def.target).toFloat().coerceIn(0f, 1f)
}

data class SkylineThemeDef(
    val id: String,
    val nameEn: String,
    val nameTr: String,
    val costGems: Int,
    val previewTop: Color,
    val previewMid: Color,
    val previewAccent: Color,
    val unlockByPrestigeCount: Int = 0
)

data class DailyRewardDef(
    val day: Int,
    val gems: Int,
    val cashMinutes: Int
)

data class DailyRevenuePoint(
    val epochDay: Long,
    val label: String,
    val amount: Double
)

data class FloatingPopup(
    val id: Long,
    val gridX: Float,
    val gridY: Float,
    val text: String,
    val color: Color,
    val createdAtMs: Long,
    val isLevelUp: Boolean = false
)

data class OfflineSummary(
    val elapsedSeconds: Long,
    val earnedCash: Double,
    val clockAdjusted: Boolean
)

data class GameUiState(
    val isLoaded: Boolean = false,
    val showSplash: Boolean = true,
    val activeTab: AppTab = AppTab.CITY,
    val cash: Double = 50.0,
    val lifetimeCash: Double = 50.0,
    val totalSpent: Double = 0.0,
    val incomePerSec: Double = 0.0,
    val gems: Int = 60,
    val xp: Double = 0.0,
    val xpForNextLevel: Double = 100.0,
    val companyLevel: Int = 1,
    val prestigeTokens: Int = 0,
    val pendingPrestigeTokens: Int = 0,
    val prestigeCount: Int = 0,
    val prestigeMultiplier: Double = 1.0,
    val activeBoostMultiplier: Double = 1.0,
    val activeBoostEndMs: Long = 0L,
    val boostRemainingSec: Long = 0L,
    val activeThemeId: String = "sunlit_day",
    val unlockedThemeIds: Set<String> = setOf("sunlit_day"),
    val unlockedDistricts: Set<DistrictId> = setOf(DistrictId.DOWNTOWN),
    val ownedExpansions: Set<ExpansionPlotId> = emptySet(),
    val researchNodes: List<ResearchRuntime> = emptyList(),
    val dailyRevenueHistory: List<DailyRevenuePoint> = emptyList(),
    val selectedDistrict: DistrictId = DistrictId.DOWNTOWN,
    val selectedBusinessId: String? = null,
    val businesses: List<BusinessRuntime> = emptyList(),
    val managers: List<ManagerRuntime> = emptyList(),
    val missions: List<MissionRuntime> = emptyList(),
    val totalTaps: Int = 0,
    val dailyStreak: Int = 0,
    val canClaimDailyReward: Boolean = true,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val ecoMode: Boolean = false,
    val languageCode: String = "en",
    val tapComboCount: Int = 0,
    val tapComboMultiplier: Double = 1.0,
    val lastTappedBusinessPulse: Pair<String, Long>? = null,
    val showSettings: Boolean = false,
    val showPrestigeDialog: Boolean = false,
    val showDailyDialog: Boolean = false,
    val showResearchDialog: Boolean = false,
    val showStatsDialog: Boolean = false,
    val offlineSummary: OfflineSummary? = null,
    val snackMessage: String? = null,
    val popups: List<FloatingPopup> = emptyList(),
    val focusCameraRequest: Pair<DistrictId, Long>? = null,
    val resetCameraToken: Long = 0L,
    val boostActivePulse: Long = 0L
) {
    val isTr: Boolean get() = languageCode == "tr"
}

enum class BuyMode(val label: String) {
    X1("×1"), X10("×10"), MAX("MAX")
}
