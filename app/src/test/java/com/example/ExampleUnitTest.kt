package com.example

import com.example.game.engine.EconomyEngine
import com.example.game.engine.NumberFormatter
import com.example.game.model.DistrictId
import com.example.game.model.ExpansionPlotId
import com.example.game.model.GameCatalog
import com.example.game.model.ManagerSkill
import com.example.game.model.MissionType
import com.example.game.model.ResearchId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyAndFormatterUnitTest {

    @Test
    fun formatMoney_formatsAllScaleSuffixes() {
        assertEquals("$0", NumberFormatter.formatMoney(0.0))
        assertEquals("$500", NumberFormatter.formatMoney(500.0))
        assertEquals("$1K", NumberFormatter.formatMoney(1_000.0))
        assertEquals("$10K", NumberFormatter.formatMoney(10_000.0))
        assertEquals("$100K", NumberFormatter.formatMoney(100_000.0))
        assertEquals("$1M", NumberFormatter.formatMoney(1_000_000.0))
        assertEquals("$1B", NumberFormatter.formatMoney(1_000_000_000.0))
        assertEquals("$1T", NumberFormatter.formatMoney(1_000_000_000_000.0))
        assertEquals("$1Qa", NumberFormatter.formatMoney(1_000_000_000_000_000.0))
    }

    @Test
    fun catalog_containsTwentyUniqueBusinessesAndSevenDistricts() {
        assertEquals(20, GameCatalog.businesses.size)
        assertEquals(20, GameCatalog.businesses.map { it.id }.toSet().size)
        assertEquals(7, DistrictId.entries.size)
        assertEquals(6, ResearchId.entries.size)
        assertEquals(4, ExpansionPlotId.entries.size)
        assertTrue(GameCatalog.missions.any { it.type == MissionType.CORPORATE })
        assertTrue(GameCatalog.themes.any { it.id == "imperial_gold" && it.unlockByPrestigeCount == 1 })
    }

    @Test
    fun offlineEarnings_rejectsNegativeClockJumpAndCapsAtEightHours() {
        // Negative jump rejected
        assertNull(EconomyEngine.computeOfflineSummary(10_000_000L, 9_000_000L, 100.0))
        // Too short (< 30s) ignored
        assertNull(EconomyEngine.computeOfflineSummary(10_000L, 25_000L, 100.0))
        // Normal 10-minute absence
        val normal = EconomyEngine.computeOfflineSummary(1_000_000L, 1_600_000L, 10.0)
        assertNotNull(normal)
        assertEquals(600L, normal!!.elapsedSeconds)
        assertEquals(4_500.0, normal.earnedCash, 0.01)
        // Massive clock jump capped at 8h and flagged
        val jumped = EconomyEngine.computeOfflineSummary(1_000L, 1_000L + 40L * 24L * 3600L * 1000L, 10.0)
        assertNotNull(jumped)
        assertEquals(EconomyEngine.MAX_OFFLINE_SECONDS, jumped!!.elapsedSeconds)
        assertTrue(jumped.clockAdjusted)
    }

    @Test
    fun economy_evolutionStagesAndBulkCostsScaleCorrectly() {
        val coffee = GameCatalog.businessById("coffee_shop")!!
        assertEquals(0, EconomyEngine.evolutionStage(1))
        assertEquals(1, EconomyEngine.evolutionStage(8))
        assertEquals(2, EconomyEngine.evolutionStage(20))
        assertEquals(3, EconomyEngine.evolutionStage(40))
        assertEquals(4, EconomyEngine.evolutionStage(75))

        val x1 = EconomyEngine.levelUpgradeCost(coffee, 1, 1)
        val x10 = EconomyEngine.levelUpgradeCost(coffee, 1, 10)
        assertTrue(x10 > x1 * 10.0)
    }

    @Test
    fun prestige_calculatesPermanentBlueprintsAndEarlierDistricts() {
        assertEquals(0, EconomyEngine.totalPrestigeTokensForLifetime(50_000.0))
        assertTrue(EconomyEngine.totalPrestigeTokensForLifetime(200_000.0) >= 1)
        assertEquals(1.45, EconomyEngine.prestigeMultiplier(3), 0.001)
        assertEquals(DistrictId.LUXURY.unlockLevel, EconomyEngine.effectiveDistrictUnlockLevel(DistrictId.LUXURY, 0))
        assertTrue(EconomyEngine.effectiveDistrictUnlockLevel(DistrictId.LUXURY, 3) < DistrictId.LUXURY.unlockLevel)
    }

    @Test
    fun researchAndExpansions_applyRealMultipliersAndDiscountCap() {
        val research = mapOf(
            ResearchId.AUTOMATION to 5,
            ResearchId.MARKETING to 4,
            ResearchId.LOGISTICS to 8,
            ResearchId.PRODUCTION to 5,
            ResearchId.FINANCE to 4,
            ResearchId.AI_OPS to 3
        )
        val expansions = setOf(
            ExpansionPlotId.METRO_HUB,
            ExpansionPlotId.SOLAR_PARK,
            ExpansionPlotId.HARBOR_PIER,
            ExpansionPlotId.OBSERVATORY
        )
        assertEquals(1.80, EconomyEngine.automationBonusMultiplier(research, expansions), 0.001)
        assertEquals(1.60, EconomyEngine.marketingTapMultiplier(research), 0.001)

        // Logistics 8*4%=32% + Solar Park 8% + Cost Optimizer 12% = 52% -> capped at 50% (mult = 0.50)
        val discountMgr = GameCatalog.managers.first { it.skill == ManagerSkill.COST_DISCOUNT }
        assertEquals(0.50, EconomyEngine.upgradeCostDiscountMultiplier(research, expansions, discountMgr), 0.001)

        // Production Tech & Staff Boost skill increase staff efficiency
        val staffMgr = GameCatalog.managers.first { it.skill == ManagerSkill.STAFF_BOOST }
        val baseStaff = EconomyEngine.staffMultiplier(5)
        val boostedStaff = EconomyEngine.staffMultiplier(5, research, staffMgr)
        assertTrue(boostedStaff > baseStaff)

        // AI Ops & Income Surge boost manager power
        val surgeMgr = GameCatalog.managers.first { it.skill == ManagerSkill.INCOME_SURGE }
        val normalMgrPower = EconomyEngine.managerMultiplier(surgeMgr, 1, emptyMap())
        val aiMgrPower = EconomyEngine.managerMultiplier(surgeMgr, 1, research)
        assertEquals(normalMgrPower * 1.60, aiMgrPower, 0.001)

        // Finance & Harbor Pier boost offline efficiency
        val offlineEff = EconomyEngine.offlineEfficiencyMultiplier(research, expansions)
        assertEquals(0.75 * 1.65, offlineEff, 0.001)

        // XP multiplier combines AI Ops, Observatory, Prestige 2+, and XP Mentor
        val xpMult = EconomyEngine.xpGainMultiplier(research, expansions, prestigeCount = 2, hasXpMentor = true)
        assertEquals(2.10, xpMult, 0.001)
    }

    @Test
    fun economyCurve_noNaNOrNegativeValuesAcrossAllBusinessesAndStages() {
        for (def in GameCatalog.businesses) {
            assertTrue("Base cost must be positive for ${def.id}", def.baseCost > 0.0 && def.baseCost.isFinite())
            assertTrue("Base income must be positive for ${def.id}", def.baseIncomePerSec > 0.0 && def.baseIncomePerSec.isFinite())
            var prevCost = 0.0
            for (lvl in listOf(1, 5, 10, 25, 50, 75, 100)) {
                val c = EconomyEngine.levelUpgradeCost(def, lvl, 1, 0.85)
                assertTrue("Upgrade cost invalid for ${def.id} lv $lvl", c > 0.0 && c.isFinite())
                assertTrue("Upgrade cost must increase monotonically for ${def.id}", c > prevCost)
                prevCost = c

                val inc = EconomyEngine.computeBusinessIncomePerSec(
                    def = def,
                    owned = true,
                    level = lvl,
                    staffCount = 3,
                    managerMultiplier = 2.0,
                    districtSynergy = 1.3,
                    prestigeMult = 1.45,
                    boostMult = 2.0,
                    automationMult = 1.4
                )
                assertTrue("Income invalid for ${def.id} lv $lvl", inc > 0.0 && inc.isFinite())
                val formatted = NumberFormatter.formatMoney(inc)
                assertTrue("Formatted income must not contain NaN/Infinity", !formatted.contains("NaN") && !formatted.contains("Inf"))
            }
        }
    }
}
