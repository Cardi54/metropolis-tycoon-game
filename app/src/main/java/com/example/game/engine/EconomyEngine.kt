package com.example.game.engine

import com.example.game.model.BusinessDef
import com.example.game.model.DistrictId
import com.example.game.model.ExpansionPlotId
import com.example.game.model.GameCatalog
import com.example.game.model.ManagerDef
import com.example.game.model.ManagerSkill
import com.example.game.model.OfflineSummary
import com.example.game.model.ResearchId
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

object EconomyEngine {
    const val MAX_OFFLINE_SECONDS = 8L * 3600L // Fair 8-hour base cap
    const val MAX_PLAUSIBLE_AWAY_SECONDS = 30L * 24L * 3600L // Anti-cheat clock jump clamp
    const val PRESTIGE_MIN_LIFETIME_CASH = 150_000.0

    fun evolutionStage(level: Int): Int = when {
        level >= 75 -> 4
        level >= 40 -> 3
        level >= 20 -> 2
        level >= 8 -> 1
        else -> 0
    }

    fun nextMilestoneLevel(level: Int): Int = when {
        level < 10 -> 10
        level < 25 -> 25
        level < 50 -> 50
        level < 100 -> 100
        else -> ((level / 50) + 1) * 50
    }

    fun milestoneMultiplier(level: Int): Double {
        var mult = 1.0
        if (level >= 10) mult *= 1.5
        if (level >= 25) mult *= 2.0
        if (level >= 50) mult *= 2.5
        if (level >= 100) mult *= 3.0
        return mult
    }

    fun researchCost(id: ResearchId, currentLevel: Int): Double {
        return id.baseCostCash * id.costGrowth.pow(currentLevel.toDouble())
    }

    fun automationBonusMultiplier(researchLevels: Map<ResearchId, Int>, ownedExpansions: Set<ExpansionPlotId>): Double {
        val autoLv = researchLevels[ResearchId.AUTOMATION] ?: 0
        val metroBonus = if (ExpansionPlotId.METRO_HUB in ownedExpansions) 0.20 else 0.0
        return 1.0 + autoLv * 0.12 + metroBonus
    }

    fun marketingTapMultiplier(researchLevels: Map<ResearchId, Int>): Double {
        val lv = researchLevels[ResearchId.MARKETING] ?: 0
        return 1.0 + lv * 0.15
    }

    fun upgradeCostDiscountMultiplier(
        researchLevels: Map<ResearchId, Int>,
        ownedExpansions: Set<ExpansionPlotId>,
        assignedManager: ManagerDef?
    ): Double {
        val logLv = researchLevels[ResearchId.LOGISTICS] ?: 0
        var discount = logLv * 0.04
        if (ExpansionPlotId.SOLAR_PARK in ownedExpansions) discount += 0.08
        if (assignedManager?.skill == ManagerSkill.COST_DISCOUNT) discount += 0.12
        return (1.0 - discount.coerceAtMost(0.50))
    }

    fun staffMultiplier(
        staffCount: Int,
        researchLevels: Map<ResearchId, Int> = emptyMap(),
        assignedManager: ManagerDef? = null
    ): Double {
        val prodLv = researchLevels[ResearchId.PRODUCTION] ?: 0
        val skillBoost = if (assignedManager?.skill == ManagerSkill.STAFF_BOOST) 1.35 else 1.0
        val perStaff = 0.12 * (1.0 + prodLv * 0.18) * skillBoost
        return 1.0 + (staffCount * perStaff)
    }

    fun managerMultiplier(
        def: ManagerDef,
        level: Int,
        researchLevels: Map<ResearchId, Int> = emptyMap()
    ): Double {
        val aiLv = researchLevels[ResearchId.AI_OPS] ?: 0
        val surgeBonus = if (def.skill == ManagerSkill.INCOME_SURGE) 1.20 else 1.0
        val aiBoost = 1.0 + aiLv * 0.20
        return def.rarity.baseMultiplier * (1.0 + (level - 1) * 0.25) * surgeBonus * aiBoost
    }

    fun xpGainMultiplier(
        researchLevels: Map<ResearchId, Int>,
        ownedExpansions: Set<ExpansionPlotId>,
        prestigeCount: Int,
        hasXpMentor: Boolean
    ): Double {
        val aiLv = researchLevels[ResearchId.AI_OPS] ?: 0
        var mult = 1.0 + aiLv * 0.10
        if (ExpansionPlotId.OBSERVATORY in ownedExpansions) mult += 0.20
        if (prestigeCount >= 2) mult += 0.25
        if (hasXpMentor) mult += 0.35
        return mult
    }

    fun offlineEfficiencyMultiplier(
        researchLevels: Map<ResearchId, Int>,
        ownedExpansions: Set<ExpansionPlotId>
    ): Double {
        val finLv = researchLevels[ResearchId.FINANCE] ?: 0
        val harbor = if (ExpansionPlotId.HARBOR_PIER in ownedExpansions) 0.25 else 0.0
        return 0.75 * (1.0 + finLv * 0.10 + harbor)
    }

    fun effectiveDistrictUnlockLevel(district: DistrictId, prestigeCount: Int): Int {
        // Prestige 3+ grants earlier access to districts
        val reduction = (prestigeCount - 1).coerceAtLeast(0)
        return (district.unlockLevel - reduction).coerceAtLeast(1)
    }

    fun levelUpgradeCost(
        def: BusinessDef,
        currentLevel: Int,
        count: Int = 1,
        discountMultiplier: Double = 1.0
    ): Double {
        if (count <= 0) return 0.0
        val firstCost = def.baseCost * 0.72 * def.costGrowth.pow(currentLevel.toDouble()) * discountMultiplier
        if (count == 1) return firstCost
        val r = def.costGrowth
        return firstCost * (r.pow(count.toDouble()) - 1.0) / (r - 1.0)
    }

    fun maxAffordableLevels(
        def: BusinessDef,
        currentLevel: Int,
        cash: Double,
        cap: Int = 100,
        discountMultiplier: Double = 1.0
    ): Int {
        var total = 0.0
        var lvl = currentLevel
        var bought = 0
        while (bought < cap) {
            val c = levelUpgradeCost(def, lvl, 1, discountMultiplier)
            if (total + c > cash) break
            total += c
            lvl++
            bought++
        }
        return bought
    }

    fun staffHireCost(def: BusinessDef, currentStaff: Int): Double {
        return def.baseCost * 0.85 * 1.38.pow(currentStaff.toDouble())
    }

    fun managerUpgradeCost(def: ManagerDef, currentLevel: Int): Double {
        return (def.recruitCostCash.coerceAtLeast(350.0)) * 0.75 * 1.65.pow((currentLevel - 1).toDouble())
    }

    fun districtSynergyMultiplier(district: DistrictId, ownedIds: Set<String>): Double {
        val totalInDistrict = GameCatalog.businessesInDistrict(district)
        if (totalInDistrict.isEmpty()) return 1.0
        val ownedCount = totalInDistrict.count { it.id in ownedIds }
        return if (ownedCount <= 1) 1.0 else 1.0 + (ownedCount - 1) * 0.15
    }

    fun prestigeMultiplier(tokens: Int): Double = 1.0 + (tokens * 0.15)

    fun totalPrestigeTokensForLifetime(lifetimeCash: Double): Int {
        if (lifetimeCash < PRESTIGE_MIN_LIFETIME_CASH) return 0
        return floor(sqrt(lifetimeCash / 120_000.0) * 3.0).toInt().coerceAtLeast(1)
    }

    fun xpForLevel(level: Int): Double = 90.0 * 1.48.pow((level - 1).toDouble())

    fun computeBusinessIncomePerSec(
        def: BusinessDef,
        owned: Boolean,
        level: Int,
        staffCount: Int,
        managerMultiplier: Double,
        districtSynergy: Double,
        prestigeMult: Double,
        boostMult: Double,
        automationMult: Double = 1.0,
        staffMultOverride: Double? = null
    ): Double {
        if (!owned || level <= 0) return 0.0
        val levelFactor = level.toDouble()
        val milestone = milestoneMultiplier(level)
        val staff = staffMultOverride ?: staffMultiplier(staffCount)
        return def.baseIncomePerSec * levelFactor * milestone * staff * managerMultiplier * districtSynergy * prestigeMult * boostMult * automationMult
    }

    fun computeOfflineSummary(
        lastSavedWallTimeMs: Long,
        nowWallTimeMs: Long,
        baseIncomePerSecWithoutBoost: Double,
        efficiencyMultiplier: Double = 0.75
    ): OfflineSummary? {
        if (lastSavedWallTimeMs <= 0L || baseIncomePerSecWithoutBoost <= 0.0) return null
        val rawDiffSec = (nowWallTimeMs - lastSavedWallTimeMs) / 1000L
        if (rawDiffSec < 0L || rawDiffSec < 30L) return null
        val clockAdjusted = rawDiffSec > MAX_PLAUSIBLE_AWAY_SECONDS
        val effectiveSeconds = rawDiffSec.coerceAtMost(MAX_OFFLINE_SECONDS)
        val earned = baseIncomePerSecWithoutBoost * effectiveSeconds * efficiencyMultiplier
        if (earned < 1.0) return null
        return OfflineSummary(
            elapsedSeconds = effectiveSeconds,
            earnedCash = earned,
            clockAdjusted = clockAdjusted
        )
    }
}
