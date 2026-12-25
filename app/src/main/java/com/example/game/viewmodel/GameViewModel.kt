package com.example.game.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.data.BusinessEntity
import com.example.game.data.DailyRevenueEntity
import com.example.game.data.EmpireMetaEntity
import com.example.game.data.GameRepository
import com.example.game.data.GameSnapshot
import com.example.game.data.GameStateEntity
import com.example.game.data.ManagerEntity
import com.example.game.data.MetropolisDatabase
import com.example.game.data.MissionEntity
import com.example.game.data.ResearchNodeEntity
import com.example.game.engine.EconomyEngine
import com.example.game.engine.NumberFormatter
import com.example.game.engine.SoundManager
import com.example.game.model.AppTab
import com.example.game.model.BusinessRuntime
import com.example.game.model.BuyMode
import com.example.game.model.DailyRevenuePoint
import com.example.game.model.DistrictId
import com.example.game.model.ExpansionPlotId
import com.example.game.model.FloatingPopup
import com.example.game.model.GameCatalog
import com.example.game.model.GameUiState
import com.example.game.model.ManagerRuntime
import com.example.game.model.ManagerSkill
import com.example.game.model.MissionMetric
import com.example.game.model.MissionRuntime
import com.example.game.model.MissionType
import com.example.game.model.ResearchId
import com.example.game.model.ResearchRuntime
import com.example.game.monetization.AdService
import com.example.game.monetization.AnalyticsPort
import com.example.game.monetization.BillingService
import com.example.game.monetization.DisabledAdService
import com.example.game.monetization.InterstitialPlacement
import com.example.game.monetization.LocalAnalyticsPort
import com.example.game.monetization.NotConnectedBillingService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(MetropolisDatabase.getInstance(application).gameDao())
    val soundManager = SoundManager()

    // Standard Google Play monetization & telemetry ports (v1 ad-free)
    val adService: AdService = DisabledAdService()
    val billingService: BillingService = NotConnectedBillingService()
    private val analytics: AnalyticsPort = LocalAnalyticsPort()
    private val sessionStartMs: Long = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var cash: Double = 65.0
    private var lifetimeCash: Double = 65.0
    private var totalSpent: Double = 0.0
    private var gems: Int = 60
    private var xp: Double = 0.0
    private var companyLevel: Int = 1
    private var prestigeTokens: Int = 0
    private var prestigeCount: Int = 0
    private var activeBoostMultiplier: Double = 1.0
    private var activeBoostEndMs: Long = 0L
    private var activeThemeId: String = "sunlit_day"
    private var unlockedThemes: MutableSet<String> = mutableSetOf("sunlit_day")
    private var unlockedDistricts: MutableSet<DistrictId> = mutableSetOf(DistrictId.DOWNTOWN)
    private var ownedExpansions: MutableSet<ExpansionPlotId> = mutableSetOf()
    private val researchLevels = mutableMapOf<ResearchId, Int>()
    private val dailyRevenueMap = mutableMapOf<Long, Double>()
    private var totalTaps: Int = 0
    private var totalStaffHired: Int = 0
    private var dailyStreak: Int = 0
    private var lastDailyClaimEpochDay: Long = -1L
    private var lastMissionResetEpochDay: Long = -1L
    private var soundEnabled: Boolean = true
    private var musicEnabled: Boolean = false
    private var hapticsEnabled: Boolean = true
    private var ecoMode: Boolean = false
    private val prefs = application.getSharedPreferences("metropolis_display_prefs", Context.MODE_PRIVATE)
    private var tapComboCount: Int = 0
    private var lastTapWallMs: Long = 0L
    private var lastTappedPulse: Pair<String, Long>? = null
    private var languageCode: String = if (Locale.getDefault().language == "tr") "tr" else "en"

    private val businessStates = mutableMapOf<String, BusinessEntity>()
    private val managerStates = mutableMapOf<String, ManagerEntity>()
    private val claimedMissions = mutableSetOf<String>()
    private val popups = mutableListOf<FloatingPopup>()
    private var popupSeq = 1L

    private var cachedChartDay: Long = -1L
    private var cachedChartLang: String = ""
    private var cachedChartPoints: List<DailyRevenuePoint> = emptyList()
    private var cachedChartTodayVal: Double = -1.0

    private var saveAccumulatorMs = 0L
    private var dirty = false
    private var isForeground = true

    init {
        ecoMode = prefs.getBoolean("eco_mode", false)
        adService.initialize()
        billingService.initialize()
        analytics.logEvent("session_start")
        viewModelScope.launch {
            loadOrInitialize()
            startTickLoop()
        }
    }

    private suspend fun loadOrInitialize() {
        val snapshot = repository.loadSnapshot()
        val now = System.currentTimeMillis()
        val today = now / 86_400_000L

        if (snapshot == null) {
            seedFreshWorld()
            lastMissionResetEpochDay = today
            saveNow()
        } else {
            val s = snapshot.state
            cash = s.cash
            lifetimeCash = s.lifetimeCash
            gems = s.gems
            xp = s.xp
            companyLevel = s.companyLevel.coerceAtLeast(1)
            prestigeTokens = s.prestigeTokens
            prestigeCount = s.prestigeCount
            activeBoostMultiplier = if (s.activeBoostEndMs > now) s.activeBoostMultiplier else 1.0
            activeBoostEndMs = if (s.activeBoostEndMs > now) s.activeBoostEndMs else 0L
            activeThemeId = s.activeThemeId
            unlockedThemes = s.unlockedThemesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (unlockedThemes.isEmpty()) unlockedThemes.add("sunlit_day")
            if (prestigeCount >= 1) unlockedThemes.add("imperial_gold")
            unlockedDistricts = s.unlockedDistrictsCsv.split(",")
                .mapNotNull { runCatching { DistrictId.valueOf(it) }.getOrNull() }
                .toMutableSet()
            if (unlockedDistricts.isEmpty()) unlockedDistricts.add(DistrictId.DOWNTOWN)
            totalTaps = s.totalTaps
            totalStaffHired = s.totalStaffHired
            dailyStreak = s.dailyStreak
            lastDailyClaimEpochDay = s.lastDailyClaimEpochDay
            lastMissionResetEpochDay = s.lastMissionResetEpochDay
            soundEnabled = s.soundEnabled
            musicEnabled = s.musicEnabled
            hapticsEnabled = s.hapticsEnabled
            languageCode = s.languageCode.ifBlank { languageCode }

            // Load v2 tables safely (empty on freshly migrated v1 saves)
            totalSpent = snapshot.empireMeta.totalSpent
            ownedExpansions = snapshot.empireMeta.ownedExpansionsCsv.split(",")
                .mapNotNull { runCatching { ExpansionPlotId.valueOf(it) }.getOrNull() }
                .toMutableSet()
            snapshot.researchNodes.forEach { n ->
                runCatching { ResearchId.valueOf(n.id) }.getOrNull()?.let { rid ->
                    researchLevels[rid] = n.level.coerceIn(0, rid.maxLevel)
                }
            }
            snapshot.dailyRevenue.forEach { d ->
                dailyRevenueMap[d.epochDay] = d.earnedCash
            }

            snapshot.businesses.forEach { businessStates[it.id] = it }
            snapshot.managers.forEach { managerStates[it.id] = it }
            snapshot.missions.filter { it.claimed }.forEach { claimedMissions.add(it.id) }
            ensureCatalogCoverage()

            if (today > lastMissionResetEpochDay) {
                GameCatalog.missions
                    .filter { it.type == MissionType.DAILY }
                    .forEach { claimedMissions.remove(it.id) }
                lastMissionResetEpochDay = today
                dirty = true
            }

            val baseIncome = computeTotalIncomePerSec(includeBoost = false)
            val offEff = EconomyEngine.offlineEfficiencyMultiplier(researchLevels, ownedExpansions)
            val offline = EconomyEngine.computeOfflineSummary(s.lastSavedWallTimeMs, now, baseIncome, offEff)
            if (offline != null) {
                _uiState.update { it.copy(offlineSummary = offline) }
            }
        }

        soundManager.soundEnabled = soundEnabled
        soundManager.updateMusicState(musicEnabled)
        publishState(isLoaded = true)
    }

    private fun seedFreshWorld() {
        cash = 65.0
        lifetimeCash = 65.0
        totalSpent = 0.0
        gems = 60
        xp = 0.0
        companyLevel = 1
        activeBoostMultiplier = 1.0
        activeBoostEndMs = 0L
        unlockedDistricts = mutableSetOf(DistrictId.DOWNTOWN)
        ownedExpansions.clear()
        researchLevels.clear()
        dailyRevenueMap.clear()
        businessStates.clear()
        managerStates.clear()
        claimedMissions.clear()
        ensureCatalogCoverage()
        businessStates["coffee_shop"] = BusinessEntity(
            id = "coffee_shop", owned = true, level = 1, staffCount = 1, assignedManagerId = null, totalEarned = 0.0
        )
        totalTaps = 0
        totalStaffHired = 1
        dailyRevenueMap[System.currentTimeMillis() / 86_400_000L] = 65.0
    }

    private fun ensureCatalogCoverage() {
        GameCatalog.businesses.forEach { def ->
            businessStates.putIfAbsent(
                def.id,
                BusinessEntity(def.id, owned = false, level = 0, staffCount = 0, assignedManagerId = null, totalEarned = 0.0)
            )
        }
        GameCatalog.managers.forEach { def ->
            managerStates.putIfAbsent(
                def.id,
                ManagerEntity(def.id, unlocked = false, level = 1, assignedBusinessId = null)
            )
        }
        ResearchId.entries.forEach { rid ->
            researchLevels.putIfAbsent(rid, 0)
        }
    }

    private fun recordEarnings(amount: Double) {
        if (amount <= 0.0 || amount.isNaN() || amount.isInfinite()) return
        cash += amount
        lifetimeCash += amount
        val today = System.currentTimeMillis() / 86_400_000L
        dailyRevenueMap[today] = (dailyRevenueMap[today] ?: 0.0) + amount
    }

    private fun recordSpending(amount: Double) {
        if (amount <= 0.0 || amount.isNaN() || amount.isInfinite()) return
        cash = (cash - amount).coerceAtLeast(0.0)
        totalSpent += amount
    }

    private fun pruneOldDailyRevenue(today: Long) {
        val cutoff = today - 14L
        val it = dailyRevenueMap.keys.iterator()
        while (it.hasNext()) {
            if (it.next() < cutoff) it.remove()
        }
    }

    private fun startTickLoop() {
        viewModelScope.launch {
            var lastMs = System.currentTimeMillis()
            while (isActive) {
                delay(150L)
                val now = System.currentTimeMillis()
                val dtSec = ((now - lastMs).coerceIn(0L, 2000L)) / 1000.0
                lastMs = now

                if (activeBoostEndMs > 0L && now >= activeBoostEndMs) {
                    activeBoostEndMs = 0L
                    activeBoostMultiplier = 1.0
                    dirty = true
                }

                popups.removeAll { now - it.createdAtMs > 1250L }
                if (tapComboCount > 0 && now - lastTapWallMs > 2400L) {
                    tapComboCount = 0
                }

                if (isForeground) {
                    if (dtSec > 0.0) {
                        val ownedIds = businessStates.values.filter { it.owned }.map { it.id }.toSet()
                        if (ownedIds.isNotEmpty()) {
                            val prestigeMult = EconomyEngine.prestigeMultiplier(prestigeTokens)
                            val boostMult = if (activeBoostEndMs > now) activeBoostMultiplier else 1.0
                            val autoMult = EconomyEngine.automationBonusMultiplier(researchLevels, ownedExpansions)
                            var tickEarned = 0.0
                            for (id in ownedIds) {
                                val entity = businessStates[id] ?: continue
                                val def = GameCatalog.businessById(id) ?: continue
                                val mgrDef = entity.assignedManagerId?.let { GameCatalog.managerById(it) }
                                val mgrState = entity.assignedManagerId?.let { managerStates[it] }
                                val mgrMult = if (mgrDef != null && mgrState?.unlocked == true) {
                                    EconomyEngine.managerMultiplier(mgrDef, mgrState.level, researchLevels)
                                } else 1.0
                                val synergy = EconomyEngine.districtSynergyMultiplier(def.district, ownedIds)
                                val staffMult = EconomyEngine.staffMultiplier(entity.staffCount, researchLevels, mgrDef)
                                val bInc = EconomyEngine.computeBusinessIncomePerSec(
                                    def, true, entity.level, entity.staffCount, mgrMult, synergy, prestigeMult, boostMult, autoMult, staffMult
                                )
                                val delta = bInc * dtSec
                                tickEarned += delta
                                businessStates[id] = entity.copy(totalEarned = entity.totalEarned + delta)
                            }
                            if (tickEarned > 0.0) {
                                recordEarnings(tickEarned)
                                dirty = true
                            }
                        }
                    }
                    publishState(isLoaded = true)
                }

                saveAccumulatorMs += 150L
                if (dirty && saveAccumulatorMs >= 5000L) {
                    saveAccumulatorMs = 0L
                    dirty = false
                    saveNow()
                }
            }
        }
    }

    fun onAppResume() {
        isForeground = true
        soundManager.updateMusicState(musicEnabled)
    }

    fun onAppPause() {
        isForeground = false
        soundManager.updateMusicState(false)
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }

    private suspend fun saveNow() {
        val now = System.currentTimeMillis()
        pruneOldDailyRevenue(now / 86_400_000L)
        val snapshot = GameSnapshot(
            state = GameStateEntity(
                id = 1,
                cash = cash,
                lifetimeCash = lifetimeCash,
                gems = gems,
                xp = xp,
                companyLevel = companyLevel,
                prestigeTokens = prestigeTokens,
                prestigeCount = prestigeCount,
                activeBoostMultiplier = activeBoostMultiplier,
                activeBoostEndMs = activeBoostEndMs,
                activeThemeId = activeThemeId,
                unlockedThemesCsv = unlockedThemes.joinToString(","),
                unlockedDistrictsCsv = unlockedDistricts.joinToString(",") { it.name },
                totalTaps = totalTaps,
                totalStaffHired = totalStaffHired,
                dailyStreak = dailyStreak,
                lastDailyClaimEpochDay = lastDailyClaimEpochDay,
                lastMissionResetEpochDay = lastMissionResetEpochDay,
                lastSavedWallTimeMs = now,
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                hapticsEnabled = hapticsEnabled,
                languageCode = languageCode
            ),
            businesses = businessStates.values.toList(),
            managers = managerStates.values.toList(),
            missions = claimedMissions.map { MissionEntity(it, claimed = true) },
            researchNodes = researchLevels.entries.map { ResearchNodeEntity(it.key.name, it.value) },
            dailyRevenue = dailyRevenueMap.entries.map { DailyRevenueEntity(it.key, it.value) },
            empireMeta = EmpireMetaEntity(
                id = 1,
                totalSpent = totalSpent,
                ownedExpansionsCsv = ownedExpansions.joinToString(",") { it.name }
            )
        )
        repository.saveSnapshot(snapshot)
    }

    private fun computeTotalIncomePerSec(includeBoost: Boolean): Double {
        val now = System.currentTimeMillis()
        val ownedIds = businessStates.values.filter { it.owned }.map { it.id }.toSet()
        val prestigeMult = EconomyEngine.prestigeMultiplier(prestigeTokens)
        val boostMult = if (includeBoost && activeBoostEndMs > now) activeBoostMultiplier else 1.0
        val autoMult = EconomyEngine.automationBonusMultiplier(researchLevels, ownedExpansions)
        var sum = 0.0
        for (entity in businessStates.values) {
            if (!entity.owned) continue
            val def = GameCatalog.businessById(entity.id) ?: continue
            val mgrDef = entity.assignedManagerId?.let { GameCatalog.managerById(it) }
            val mgrState = entity.assignedManagerId?.let { managerStates[it] }
            val mgrMult = if (mgrDef != null && mgrState?.unlocked == true) {
                EconomyEngine.managerMultiplier(mgrDef, mgrState.level, researchLevels)
            } else 1.0
            val synergy = EconomyEngine.districtSynergyMultiplier(def.district, ownedIds)
            val staffMult = EconomyEngine.staffMultiplier(entity.staffCount, researchLevels, mgrDef)
            sum += EconomyEngine.computeBusinessIncomePerSec(
                def, true, entity.level, entity.staffCount, mgrMult, synergy, prestigeMult, boostMult, autoMult, staffMult
            )
        }
        return sum
    }

    private fun grantXp(baseAmount: Double, hasXpMentor: Boolean = false) {
        val mult = EconomyEngine.xpGainMultiplier(researchLevels, ownedExpansions, prestigeCount, hasXpMentor)
        xp += baseAmount * mult
        var needed = EconomyEngine.xpForLevel(companyLevel)
        while (xp >= needed) {
            xp -= needed
            companyLevel++
            val gemBonus = if (ExpansionPlotId.OBSERVATORY in ownedExpansions) 15 else 10
            gems += gemBonus
            soundManager.playLevelUp()
            showSnack(
                if (languageCode == "tr") "Şirket Seviyesi $companyLevel! +$gemBonus Elmas"
                else "Company Level $companyLevel! +$gemBonus Gems"
            )
            needed = EconomyEngine.xpForLevel(companyLevel)
        }
    }

    private fun pushPopup(gx: Float, gy: Float, text: String, color: Color, isLevelUp: Boolean = false) {
        if (popups.size > 24) popups.removeAt(0)
        popups.add(
            FloatingPopup(
                id = popupSeq++,
                gridX = gx,
                gridY = gy,
                text = text,
                color = color,
                createdAtMs = System.currentTimeMillis(),
                isLevelUp = isLevelUp
            )
        )
    }

    private fun showSnack(msg: String) {
        _uiState.update { it.copy(snackMessage = msg) }
    }

    fun clearSnack() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    // ---- Navigation & UI actions ----

    fun dismissSplash() {
        soundManager.playButton()
        _uiState.update { it.copy(showSplash = false) }
    }

    fun selectTab(tab: AppTab) {
        soundManager.playButton()
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectDistrict(district: DistrictId, focusCamera: Boolean = true) {
        soundManager.playButton()
        _uiState.update {
            it.copy(
                selectedDistrict = district,
                focusCameraRequest = if (focusCamera) district to System.currentTimeMillis() else it.focusCameraRequest
            )
        }
    }

    fun resetCamera() {
        soundManager.playButton()
        _uiState.update { it.copy(resetCameraToken = System.currentTimeMillis()) }
    }

    fun openBusinessDetail(businessId: String) {
        soundManager.playButton()
        _uiState.update { it.copy(selectedBusinessId = businessId) }
    }

    fun closeBusinessDetail() {
        _uiState.update { it.copy(selectedBusinessId = null) }
    }

    fun setSettingsVisible(visible: Boolean) {
        soundManager.playButton()
        _uiState.update { it.copy(showSettings = visible) }
    }

    fun setPrestigeDialogVisible(visible: Boolean) {
        soundManager.playButton()
        _uiState.update { it.copy(showPrestigeDialog = visible) }
    }

    fun setDailyDialogVisible(visible: Boolean) {
        soundManager.playButton()
        _uiState.update { it.copy(showDailyDialog = visible) }
    }

    fun setResearchDialogVisible(visible: Boolean) {
        soundManager.playButton()
        _uiState.update { it.copy(showResearchDialog = visible) }
    }

    fun setStatsDialogVisible(visible: Boolean) {
        soundManager.playButton()
        _uiState.update { it.copy(showStatsDialog = visible) }
    }

    // ---- Core Gameplay Actions ----

    fun tapBusinessOnMap(businessId: String) {
        val def = GameCatalog.businessById(businessId) ?: return
        val entity = businessStates[businessId] ?: return
        if (!entity.owned) {
            openBusinessDetail(businessId)
            return
        }
        val ownedIds = businessStates.values.filter { it.owned }.map { it.id }.toSet()
        val mgrDef = entity.assignedManagerId?.let { GameCatalog.managerById(it) }
        val mgrState = entity.assignedManagerId?.let { managerStates[it] }
        val mgrMult = if (mgrDef != null && mgrState?.unlocked == true) {
            EconomyEngine.managerMultiplier(mgrDef, mgrState.level, researchLevels)
        } else 1.0
        val synergy = EconomyEngine.districtSynergyMultiplier(def.district, ownedIds)
        val prestigeMult = EconomyEngine.prestigeMultiplier(prestigeTokens)
        val boostMult = if (activeBoostEndMs > System.currentTimeMillis()) activeBoostMultiplier else 1.0
        val autoMult = EconomyEngine.automationBonusMultiplier(researchLevels, ownedExpansions)
        val staffMult = EconomyEngine.staffMultiplier(entity.staffCount, researchLevels, mgrDef)
        val marketingMult = EconomyEngine.marketingTapMultiplier(researchLevels)

        val nowTap = System.currentTimeMillis()
        tapComboCount = if (nowTap - lastTapWallMs <= 1600L) (tapComboCount + 1).coerceAtMost(20) else 1
        lastTapWallMs = nowTap
        val comboMult = currentTapComboMultiplier()

        val tapBonus = (EconomyEngine.computeBusinessIncomePerSec(
            def, true, entity.level, entity.staffCount, mgrMult, synergy, prestigeMult, boostMult, autoMult, staffMult
        ) * 1.45 * comboMult * marketingMult).coerceAtLeast(3.0 * comboMult)

        recordEarnings(tapBonus)
        totalTaps++
        lastTappedPulse = businessId to nowTap
        businessStates[businessId] = entity.copy(totalEarned = entity.totalEarned + tapBonus)
        grantXp(1.5, hasXpMentor = mgrDef?.skill == ManagerSkill.XP_MENTOR)
        soundManager.playTap(comboLevel = (tapComboCount / 4) + 1)
        val label = if (comboMult >= 1.5) {
            "+${NumberFormatter.formatMoney(tapBonus)} ×${String.format(Locale.US, "%.1f", comboMult)}"
        } else {
            "+${NumberFormatter.formatMoney(tapBonus)}"
        }
        val pColor = if (comboMult >= 2.0) Color(0xFFFBBF24) else Color(0xFF34D399)
        pushPopup(def.gridX.toFloat(), def.gridY.toFloat(), label, pColor)
        dirty = true
        publishState()
    }

    fun buyOrUpgradeBusiness(businessId: String, mode: BuyMode) {
        val def = GameCatalog.businessById(businessId) ?: return
        val entity = businessStates[businessId] ?: return

        if (def.district !in unlockedDistricts) {
            showSnack(
                if (languageCode == "tr") "Önce ${def.district.nameTr} bölgesini aç!"
                else "Unlock ${def.district.nameEn} first!"
            )
            return
        }

        val mgrDef = entity.assignedManagerId?.let { GameCatalog.managerById(it) }
        val discount = EconomyEngine.upgradeCostDiscountMultiplier(researchLevels, ownedExpansions, mgrDef)

        if (!entity.owned) {
            val buildCost = def.baseCost * discount
            if (cash < buildCost) {
                showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
                return
            }
            recordSpending(buildCost)
            businessStates[businessId] = entity.copy(owned = true, level = 1, staffCount = 1)
            totalStaffHired++
            grantXp(22.0 + def.index * 6.0, hasXpMentor = mgrDef?.skill == ManagerSkill.XP_MENTOR)
            soundManager.playPurchase()
            analytics.logEvent("business_built", mapOf("id" to businessId))
            pushPopup(def.gridX.toFloat(), def.gridY.toFloat(), if (languageCode == "tr") "YENİ!" else "BUILT!", Color(0xFFFBBF24), isLevelUp = true)
            dirty = true
            publishState()
            viewModelScope.launch(Dispatchers.IO) { saveNow() }
            return
        }

        val count = when (mode) {
            BuyMode.X1 -> 1
            BuyMode.X10 -> 10
            BuyMode.MAX -> EconomyEngine.maxAffordableLevels(def, entity.level, cash, cap = 50, discountMultiplier = discount).coerceAtLeast(1)
        }
        val cost = EconomyEngine.levelUpgradeCost(def, entity.level, count, discountMultiplier = discount)
        if (cash < cost) {
            showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
            return
        }
        val oldStage = EconomyEngine.evolutionStage(entity.level)
        val newLevel = entity.level + count
        val newStage = EconomyEngine.evolutionStage(newLevel)
        recordSpending(cost)
        businessStates[businessId] = entity.copy(level = newLevel)
        grantXp(count * (5.0 + def.index * 1.4), hasXpMentor = mgrDef?.skill == ManagerSkill.XP_MENTOR)
        if (newStage > oldStage) {
            soundManager.playDistrictUnlock()
            pushPopup(def.gridX.toFloat(), def.gridY.toFloat(), if (languageCode == "tr") "EVRİM ★" else "EVOLVED ★", Color(0xFFFBBF24), isLevelUp = true)
        } else {
            soundManager.playLevelUp()
            pushPopup(def.gridX.toFloat(), def.gridY.toFloat(), "LV $newLevel", Color(0xFF60A5FA), isLevelUp = true)
        }
        dirty = true
        publishState()
    }

    fun hireStaff(businessId: String) {
        val def = GameCatalog.businessById(businessId) ?: return
        val entity = businessStates[businessId] ?: return
        if (!entity.owned) return
        val cost = EconomyEngine.staffHireCost(def, entity.staffCount)
        if (cash < cost) {
            showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
            return
        }
        recordSpending(cost)
        businessStates[businessId] = entity.copy(staffCount = entity.staffCount + 1)
        totalStaffHired++
        grantXp(8.0)
        soundManager.playPurchase()
        pushPopup(def.gridX.toFloat(), def.gridY.toFloat(), "+1 STAFF", Color(0xFF22D3EE))
        dirty = true
        publishState()
    }

    fun unlockDistrict(district: DistrictId) {
        if (district in unlockedDistricts) {
            selectDistrict(district, focusCamera = true)
            return
        }
        val reqLevel = EconomyEngine.effectiveDistrictUnlockLevel(district, prestigeCount)
        if (companyLevel < reqLevel) {
            showSnack(
                if (languageCode == "tr") "Şirket Seviyesi $reqLevel gerekli!"
                else "Requires Company Level $reqLevel!"
            )
            return
        }
        if (cash < district.unlockCash) {
            showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
            return
        }
        recordSpending(district.unlockCash)
        unlockedDistricts.add(district)
        grantXp(60.0 + district.order * 35.0)
        soundManager.playDistrictUnlock()
        analytics.logEvent("district_unlocked", mapOf("district" to district.name, "level" to companyLevel.toString()))
        adService.maybeShowInterstitial(
            placement = InterstitialPlacement.DISTRICT_UNLOCK_RETURN,
            companyLevel = companyLevel,
            sessionSeconds = (System.currentTimeMillis() - sessionStartMs) / 1000L
        )
        showSnack(if (languageCode == "tr") "${district.nameTr} açıldı!" else "${district.nameEn} unlocked!")
        dirty = true
        _uiState.update {
            it.copy(
                activeTab = AppTab.CITY,
                selectedDistrict = district,
                focusCameraRequest = district to System.currentTimeMillis()
            )
        }
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    // ---- Research Tech Tree & City Expansion Plots ----

    fun upgradeResearch(id: ResearchId) {
        val current = researchLevels[id] ?: 0
        if (current >= id.maxLevel) return
        val cost = EconomyEngine.researchCost(id, current)
        if (cash < cost) {
            showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
            return
        }
        recordSpending(cost)
        researchLevels[id] = current + 1
        grantXp(28.0 + current * 8.0)
        soundManager.playLevelUp()
        analytics.logEvent("research_upgraded", mapOf("tech" to id.name, "level" to (current + 1).toString()))
        showSnack(
            if (languageCode == "tr") "${id.nameTr} SV ${current + 1}!"
            else "${id.nameEn} LV ${current + 1}!"
        )
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    fun buyExpansionPlot(plot: ExpansionPlotId) {
        if (plot in ownedExpansions) return
        if (companyLevel < plot.unlockLevel) {
            showSnack(
                if (languageCode == "tr") "Şirket Seviyesi ${plot.unlockLevel} gerekli!"
                else "Requires Company Level ${plot.unlockLevel}!"
            )
            return
        }
        if (cash < plot.costCash) {
            showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
            return
        }
        recordSpending(plot.costCash)
        ownedExpansions.add(plot)
        grantXp(55.0)
        soundManager.playDistrictUnlock()
        analytics.logEvent("expansion_purchased", mapOf("plot" to plot.name))
        pushPopup(plot.gridX.toFloat(), plot.gridY.toFloat(), if (languageCode == "tr") "ARSA ★" else "BUILT ★", Color(0xFFFBBF24), isLevelUp = true)
        showSnack(
            if (languageCode == "tr") "${plot.nameTr} tamamlandı! (${plot.bonusTr})"
            else "${plot.nameEn} built! (${plot.bonusEn})"
        )
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    // ---- Managers ----

    fun recruitManagerWithCash(managerId: String) {
        val def = GameCatalog.managerById(managerId) ?: return
        val entity = managerStates[managerId] ?: return
        if (entity.unlocked) return
        if (cash < def.recruitCostCash) {
            showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
            return
        }
        recordSpending(def.recruitCostCash)
        unlockAndAutoAssignManager(def.id, def.specialtyBusinessId)
    }

    fun recruitManagerWithGems(managerId: String) {
        val def = GameCatalog.managerById(managerId) ?: return
        val entity = managerStates[managerId] ?: return
        if (entity.unlocked || def.recruitCostGems <= 0) return
        if (gems < def.recruitCostGems) {
            showSnack(if (languageCode == "tr") "Yetersiz elmas!" else "Not enough gems!")
            return
        }
        gems -= def.recruitCostGems
        unlockAndAutoAssignManager(def.id, def.specialtyBusinessId)
    }

    private fun unlockAndAutoAssignManager(managerId: String, specialtyBusinessId: String) {
        val targetBiz = businessStates[specialtyBusinessId]
        val autoAssign = if (targetBiz != null && targetBiz.owned && targetBiz.assignedManagerId == null) {
            businessStates[specialtyBusinessId] = targetBiz.copy(assignedManagerId = managerId)
            specialtyBusinessId
        } else null
        managerStates[managerId] = ManagerEntity(managerId, unlocked = true, level = 1, assignedBusinessId = autoAssign)
        grantXp(25.0)
        soundManager.playReward()
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    fun assignManager(managerId: String, businessId: String?) {
        val mState = managerStates[managerId] ?: return
        if (!mState.unlocked) return
        mState.assignedBusinessId?.let { oldId ->
            businessStates[oldId]?.let { oldBiz ->
                if (oldBiz.assignedManagerId == managerId) {
                    businessStates[oldId] = oldBiz.copy(assignedManagerId = null)
                }
            }
        }
        if (businessId != null) {
            val target = businessStates[businessId] ?: return
            target.assignedManagerId?.let { prevMid ->
                managerStates[prevMid]?.let { prevM ->
                    managerStates[prevMid] = prevM.copy(assignedBusinessId = null)
                }
            }
            businessStates[businessId] = target.copy(assignedManagerId = managerId)
        }
        managerStates[managerId] = mState.copy(assignedBusinessId = businessId)
        soundManager.playButton()
        dirty = true
        publishState()
    }

    fun upgradeManager(managerId: String) {
        val def = GameCatalog.managerById(managerId) ?: return
        val mState = managerStates[managerId] ?: return
        if (!mState.unlocked) return
        val cost = EconomyEngine.managerUpgradeCost(def, mState.level)
        if (cash < cost) {
            showSnack(if (languageCode == "tr") "Yetersiz nakit!" else "Not enough cash!")
            return
        }
        recordSpending(cost)
        managerStates[managerId] = mState.copy(level = mState.level + 1)
        grantXp(16.0)
        soundManager.playLevelUp()
        dirty = true
        publishState()
    }

    // ---- Missions & Daily Rewards ----

    fun claimMission(missionId: String) {
        val def = GameCatalog.missions.firstOrNull { it.id == missionId } ?: return
        if (missionId in claimedMissions) return
        if (computeMetricValue(def.metric) < def.target) return
        claimedMissions.add(missionId)
        recordEarnings(def.rewardCash)
        gems += def.rewardGems
        grantXp(def.rewardXp.toDouble())
        soundManager.playReward()
        showSnack(
            if (languageCode == "tr") "+${def.rewardGems} Elmas & +${NumberFormatter.formatMoney(def.rewardCash)}!"
            else "+${def.rewardGems} Gems & +${NumberFormatter.formatMoney(def.rewardCash)}!"
        )
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    fun claimDailyReward() {
        val today = System.currentTimeMillis() / 86_400_000L
        if (today == lastDailyClaimEpochDay) return
        val nextStreak = if (lastDailyClaimEpochDay == today - 1L) (dailyStreak % 7) + 1 else 1
        val reward = GameCatalog.dailyRewards[(nextStreak - 1).coerceIn(0, 6)]
        val cashBonus = (computeTotalIncomePerSec(false) * 60.0 * reward.cashMinutes).coerceAtLeast(250.0 * nextStreak)
        dailyStreak = nextStreak
        lastDailyClaimEpochDay = today
        gems += reward.gems
        recordEarnings(cashBonus)
        grantXp(30.0)
        soundManager.playReward()
        showSnack(
            if (languageCode == "tr") "Gün $nextStreak ödülü: +${reward.gems} Elmas!"
            else "Day $nextStreak reward: +${reward.gems} Gems!"
        )
        dirty = true
        _uiState.update { it.copy(showDailyDialog = false) }
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    // ---- Shop (v1 Ad-Free) ----

    fun activateBoost(multiplier: Double, durationMinutes: Int, costGems: Int) {
        if (gems < costGems) {
            showSnack(if (languageCode == "tr") "Yetersiz elmas!" else "Not enough gems!")
            return
        }
        gems -= costGems
        val now = System.currentTimeMillis()
        val addMs = durationMinutes * 60_000L
        activeBoostEndMs = if (activeBoostEndMs > now && activeBoostMultiplier == multiplier) {
            activeBoostEndMs + addMs
        } else now + addMs
        activeBoostMultiplier = multiplier
        soundManager.playDistrictUnlock()
        _uiState.update { it.copy(boostActivePulse = now) }
        showSnack(if (languageCode == "tr") "${multiplier.toInt()}× Gelir Takviyesi aktif!" else "${multiplier.toInt()}× Income Boost active!")
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    fun buyInstantCashVault(hours: Int, costGems: Int) {
        if (gems < costGems) {
            showSnack(if (languageCode == "tr") "Yetersiz elmas!" else "Not enough gems!")
            return
        }
        val baseInc = computeTotalIncomePerSec(false).coerceAtLeast(10.0)
        val grant = baseInc * 3600.0 * hours * 0.65
        gems -= costGems
        recordEarnings(grant)
        soundManager.playReward()
        showSnack("+${NumberFormatter.formatMoney(grant)}!")
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    fun buyOrSelectTheme(themeId: String) {
        val def = GameCatalog.themes.firstOrNull { it.id == themeId } ?: return
        if (themeId in unlockedThemes || (def.unlockByPrestigeCount > 0 && prestigeCount >= def.unlockByPrestigeCount)) {
            unlockedThemes.add(themeId)
            activeThemeId = themeId
            soundManager.playButton()
            dirty = true
            publishState()
            return
        }
        if (gems < def.costGems) {
            showSnack(if (languageCode == "tr") "Yetersiz elmas!" else "Not enough gems!")
            return
        }
        gems -= def.costGems
        unlockedThemes.add(themeId)
        activeThemeId = themeId
        soundManager.playReward()
        showSnack(if (languageCode == "tr") "${def.nameTr} teması açıldı!" else "${def.nameEn} theme unlocked!")
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    // ---- Offline & Prestige ----

    fun claimOfflineEarnings(doubleWithGems: Boolean) {
        val summary = _uiState.value.offlineSummary ?: return
        val gemCost = 15
        val finalAmount = if (doubleWithGems) {
            if (gems < gemCost) {
                showSnack(if (languageCode == "tr") "Yetersiz elmas!" else "Not enough gems!")
                return
            }
            gems -= gemCost
            summary.earnedCash * 2.0
        } else summary.earnedCash
        recordEarnings(finalAmount)
        soundManager.playReward()
        _uiState.update { it.copy(offlineSummary = null) }
        showSnack("+${NumberFormatter.formatMoney(finalAmount)}!")
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    fun executePrestigeCharter() {
        val totalEligible = EconomyEngine.totalPrestigeTokensForLifetime(lifetimeCash)
        val pending = (totalEligible - prestigeTokens).coerceAtLeast(0)
        if (pending <= 0) {
            showSnack(if (languageCode == "tr") "Henüz yeni Prestij Planı yok!" else "No new Prestige Blueprints ready yet!")
            return
        }
        prestigeTokens += pending
        prestigeCount++
        // Unlock Imperial Gold skyline theme automatically on first Prestige!
        unlockedThemes.add("imperial_gold")
        cash = 120.0 + prestigeCount * 80.0
        xp = 0.0
        companyLevel = 1
        unlockedDistricts = mutableSetOf(DistrictId.DOWNTOWN)
        // Reset businesses while KEEPING Gems, Themes, Achievements, Managers, Research Tree & Expansion Permits!
        businessStates.keys.toList().forEach { id ->
            businessStates[id] = BusinessEntity(id, owned = false, level = 0, staffCount = 0, assignedManagerId = null, totalEarned = 0.0)
        }
        businessStates["coffee_shop"] = BusinessEntity("coffee_shop", owned = true, level = 1, staffCount = 1, assignedManagerId = null, totalEarned = 0.0)
        managerStates.keys.toList().forEach { mid ->
            managerStates[mid]?.let { managerStates[mid] = it.copy(assignedBusinessId = null) }
        }
        soundManager.playDistrictUnlock()
        popups.clear()
        tapComboCount = 0
        lastTapWallMs = 0L
        lastTappedPulse = null
        pushPopup(0f, 0f, if (languageCode == "tr") "PRESTİJ ★" else "CHARTER ★", Color(0xFFFBBF24), isLevelUp = true)
        analytics.logEvent("prestige_executed", mapOf("count" to prestigeCount.toString(), "tokens" to prestigeTokens.toString()))
        adService.maybeShowInterstitial(
            placement = InterstitialPlacement.PRESTIGE_COMPLETE,
            companyLevel = companyLevel,
            sessionSeconds = (System.currentTimeMillis() - sessionStartMs) / 1000L
        )
        _uiState.update { it.copy(showPrestigeDialog = false, activeTab = AppTab.CITY, selectedDistrict = DistrictId.DOWNTOWN) }
        showSnack(
            if (languageCode == "tr") "Prestij! +$pending Altın Plan (+${prestigeTokens * 15}% kalıcı) & Altın Tema!"
            else "Prestige! +$pending Blueprints (+${prestigeTokens * 15}% perm.) & Gold Theme!"
        )
        dirty = true
        publishState()
        viewModelScope.launch(Dispatchers.IO) { saveNow() }
    }

    // ---- Settings ----

    fun toggleSound() {
        soundEnabled = !soundEnabled
        soundManager.soundEnabled = soundEnabled
        if (soundEnabled) soundManager.playButton()
        dirty = true
        publishState()
    }

    fun toggleMusic() {
        musicEnabled = !musicEnabled
        soundManager.updateMusicState(musicEnabled)
        dirty = true
        publishState()
    }

    fun toggleHaptics() {
        hapticsEnabled = !hapticsEnabled
        dirty = true
        publishState()
    }

    fun toggleEcoMode() {
        ecoMode = !ecoMode
        prefs.edit().putBoolean("eco_mode", ecoMode).apply()
        soundManager.playButton()
        publishState()
    }

    private fun currentTapComboMultiplier(): Double = when {
        tapComboCount >= 16 -> 3.0
        tapComboCount >= 12 -> 2.5
        tapComboCount >= 8 -> 2.0
        tapComboCount >= 4 -> 1.5
        else -> 1.0
    }

    fun setLanguage(code: String) {
        languageCode = if (code == "tr") "tr" else "en"
        soundManager.playButton()
        dirty = true
        publishState()
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAll()
            prestigeTokens = 0
            prestigeCount = 0
            dailyStreak = 0
            lastDailyClaimEpochDay = -1L
            lastMissionResetEpochDay = System.currentTimeMillis() / 86_400_000L
            tapComboCount = 0
            lastTapWallMs = 0L
            lastTappedPulse = null
            popups.clear()
            unlockedThemes = mutableSetOf("sunlit_day")
            activeThemeId = "sunlit_day"
            cachedChartDay = -1L
            seedFreshWorld()
            saveNow()
            _uiState.update {
                it.copy(
                    showSettings = false,
                    showPrestigeDialog = false,
                    showDailyDialog = false,
                    showResearchDialog = false,
                    showStatsDialog = false,
                    offlineSummary = null,
                    selectedBusinessId = null,
                    activeTab = AppTab.CITY,
                    selectedDistrict = DistrictId.DOWNTOWN
                )
            }
            showSnack(if (languageCode == "tr") "Oyun sıfırlandı." else "Progress reset.")
            publishState()
        }
    }

    private fun computeMetricValue(metric: MissionMetric): Double = when (metric) {
        MissionMetric.TOTAL_TAPS -> totalTaps.toDouble()
        MissionMetric.BUSINESSES_OWNED -> businessStates.values.count { it.owned }.toDouble()
        MissionMetric.TOTAL_LEVELS -> businessStates.values.sumOf { it.level }.toDouble()
        MissionMetric.LIFETIME_CASH -> lifetimeCash
        MissionMetric.DISTRICTS_UNLOCKED -> unlockedDistricts.size.toDouble()
        MissionMetric.MANAGERS_HIRED -> managerStates.values.count { it.unlocked }.toDouble()
        MissionMetric.STAFF_HIRED -> totalStaffHired.toDouble()
        MissionMetric.MAX_BUSINESS_LEVEL -> businessStates.values.maxOfOrNull { it.level }?.toDouble() ?: 0.0
        MissionMetric.PRESTIGE_COUNT -> prestigeCount.toDouble()
        MissionMetric.COMPANY_LEVEL -> companyLevel.toDouble()
        MissionMetric.RESEARCH_LEVELS -> researchLevels.values.sum().toDouble()
        MissionMetric.EXPANSIONS_OWNED -> ownedExpansions.size.toDouble()
    }

    private fun buildDailyChartPoints(today: Long): List<DailyRevenuePoint> {
        val todayVal = dailyRevenueMap[today] ?: 0.0
        if (cachedChartDay == today && cachedChartLang == languageCode && cachedChartPoints.isNotEmpty()) {
            if (cachedChartTodayVal == todayVal) return cachedChartPoints
            cachedChartTodayVal = todayVal
            val updated = cachedChartPoints.toMutableList()
            updated[updated.lastIndex] = updated.last().copy(amount = todayVal)
            cachedChartPoints = updated
            return updated
        }
        val locale = if (languageCode == "tr") Locale.forLanguageTag("tr") else Locale.US
        val fmt = SimpleDateFormat("EEE", locale)
        cachedChartDay = today
        cachedChartLang = languageCode
        cachedChartTodayVal = todayVal
        cachedChartPoints = (6 downTo 0).map { offset ->
            val day = today - offset
            val label = if (offset == 0) (if (languageCode == "tr") "Bug" else "Now") else fmt.format(Date(day * 86_400_000L)).take(3)
            DailyRevenuePoint(epochDay = day, label = label, amount = dailyRevenueMap[day] ?: 0.0)
        }
        return cachedChartPoints
    }

    private fun publishState(isLoaded: Boolean = true) {
        val now = System.currentTimeMillis()
        val today = now / 86_400_000L
        val ownedIds = businessStates.values.filter { it.owned }.map { it.id }.toSet()
        val prestigeMult = EconomyEngine.prestigeMultiplier(prestigeTokens)
        val boostMult = if (activeBoostEndMs > now) activeBoostMultiplier else 1.0
        val boostRemaining = if (activeBoostEndMs > now) ((activeBoostEndMs - now) / 1000L) else 0L
        val autoMult = EconomyEngine.automationBonusMultiplier(researchLevels, ownedExpansions)

        val bizRuntimes = GameCatalog.businesses.map { def ->
            val entity = businessStates[def.id] ?: BusinessEntity(def.id, false, 0, 0, null, 0.0)
            val mgrDef = entity.assignedManagerId?.let { GameCatalog.managerById(it) }
            val mgrState = entity.assignedManagerId?.let { managerStates[it] }
            val mgrMult = if (mgrDef != null && mgrState?.unlocked == true) {
                EconomyEngine.managerMultiplier(mgrDef, mgrState.level, researchLevels)
            } else 1.0
            val synergy = EconomyEngine.districtSynergyMultiplier(def.district, ownedIds)
            val staffMult = EconomyEngine.staffMultiplier(entity.staffCount, researchLevels, mgrDef)
            val discount = EconomyEngine.upgradeCostDiscountMultiplier(researchLevels, ownedExpansions, mgrDef)
            val inc = EconomyEngine.computeBusinessIncomePerSec(
                def, entity.owned, entity.level, entity.staffCount, mgrMult, synergy, prestigeMult, boostMult, autoMult, staffMult
            )
            BusinessRuntime(
                def = def,
                owned = entity.owned,
                level = entity.level,
                staffCount = entity.staffCount,
                assignedManagerId = entity.assignedManagerId,
                totalEarned = entity.totalEarned,
                currentIncomePerSec = inc,
                nextLevelCost = if (entity.owned) {
                    EconomyEngine.levelUpgradeCost(def, entity.level, 1, discount)
                } else def.baseCost * discount,
                staffHireCost = EconomyEngine.staffHireCost(def, entity.staffCount),
                stage = EconomyEngine.evolutionStage(entity.level),
                isDistrictUnlocked = def.district in unlockedDistricts
            )
        }

        val mgrRuntimes = GameCatalog.managers.map { def ->
            val entity = managerStates[def.id] ?: ManagerEntity(def.id, false, 1, null)
            ManagerRuntime(
                def = def,
                unlocked = entity.unlocked,
                level = entity.level,
                assignedBusinessId = entity.assignedBusinessId,
                effectiveMultiplier = EconomyEngine.managerMultiplier(def, entity.level, researchLevels),
                upgradeCostCash = EconomyEngine.managerUpgradeCost(def, entity.level)
            )
        }

        val missionRuntimes = GameCatalog.missions.map { def ->
            MissionRuntime(def = def, current = computeMetricValue(def.metric), claimed = def.id in claimedMissions)
        }

        val researchList = ResearchId.entries.map { rid ->
            val lvl = researchLevels[rid] ?: 0
            ResearchRuntime(rid, lvl, EconomyEngine.researchCost(rid, lvl))
        }

        val totalEligiblePrestige = EconomyEngine.totalPrestigeTokensForLifetime(lifetimeCash)
        val pendingPrestige = (totalEligiblePrestige - prestigeTokens).coerceAtLeast(0)

        _uiState.update { current ->
            current.copy(
                isLoaded = isLoaded,
                cash = cash,
                lifetimeCash = lifetimeCash,
                totalSpent = totalSpent,
                incomePerSec = bizRuntimes.sumOf { it.currentIncomePerSec },
                gems = gems,
                xp = xp,
                xpForNextLevel = EconomyEngine.xpForLevel(companyLevel),
                companyLevel = companyLevel,
                prestigeTokens = prestigeTokens,
                pendingPrestigeTokens = pendingPrestige,
                prestigeCount = prestigeCount,
                prestigeMultiplier = prestigeMult,
                activeBoostMultiplier = boostMult,
                activeBoostEndMs = activeBoostEndMs,
                boostRemainingSec = boostRemaining,
                activeThemeId = activeThemeId,
                unlockedThemeIds = unlockedThemes.toSet(),
                unlockedDistricts = unlockedDistricts.toSet(),
                ownedExpansions = ownedExpansions.toSet(),
                researchNodes = researchList,
                dailyRevenueHistory = buildDailyChartPoints(today),
                businesses = bizRuntimes,
                managers = mgrRuntimes,
                missions = missionRuntimes,
                totalTaps = totalTaps,
                dailyStreak = dailyStreak,
                canClaimDailyReward = today != lastDailyClaimEpochDay,
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                hapticsEnabled = hapticsEnabled,
                ecoMode = ecoMode,
                languageCode = languageCode,
                tapComboCount = tapComboCount,
                tapComboMultiplier = currentTapComboMultiplier(),
                lastTappedBusinessPulse = lastTappedPulse,
                popups = popups.toList()
            )
        }
    }
}
