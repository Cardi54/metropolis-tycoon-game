package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.engine.NumberFormatter
import com.example.game.model.AppTab
import com.example.game.model.DistrictId
import com.example.game.model.GameUiState
import com.example.game.ui.city.IsometricCityCanvas
import com.example.game.ui.components.BusinessDetailSheet
import com.example.game.ui.components.DailyRewardsDialog
import com.example.game.ui.components.MetropolisBottomNav
import com.example.game.ui.components.OfflineEarningsDialog
import com.example.game.ui.components.PrestigeCharterDialog
import com.example.game.ui.components.ResearchExpansionSheet
import com.example.game.ui.components.SettingsDialog
import com.example.game.ui.components.SplashScreenOverlay
import com.example.game.ui.components.StatsAnalyticsSheet
import com.example.game.ui.components.TopHudBar
import com.example.game.ui.screens.BusinessesScreen
import com.example.game.ui.screens.ManagersScreen
import com.example.game.ui.screens.MissionsScreen
import com.example.game.ui.screens.ShopScreen
import com.example.game.viewmodel.GameViewModel
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.paletteForTheme

@Composable
fun MetropolisApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val palette = paletteForTheme(state.activeThemeId)

    val claimableCount = remember(state.missions) {
        state.missions.count { it.isCompleted && !it.claimed }
    }

    LaunchedEffect(state.snackMessage) {
        state.snackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnack()
        }
    }

    // Back button returns from secondary tabs to City view
    BackHandler(enabled = !state.showSplash && state.activeTab != AppTab.CITY) {
        viewModel.selectTab(AppTab.CITY)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!state.showSplash) {
            Scaffold(
                containerColor = NavyDeep,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = NavySurface,
                            contentColor = OffWhite,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                bottomBar = {
                    MetropolisBottomNav(
                        activeTab = state.activeTab,
                        isTr = state.isTr,
                        claimableMissionsCount = claimableCount,
                        onSelect = viewModel::selectTab
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    TopHudBar(
                        state = state,
                        onSettingsClick = { viewModel.setSettingsVisible(true) },
                        onDailyClick = { viewModel.setDailyDialogVisible(true) },
                        onPrestigeClick = { viewModel.setPrestigeDialogVisible(true) }
                    )

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Crossfade(targetState = state.activeTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.CITY -> CityTabContent(
                                    state = state,
                                    palette = palette,
                                    onBusinessTap = { id ->
                                        if (state.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        viewModel.tapBusinessOnMap(id)
                                    },
                                    onLockedDistrictTap = { district ->
                                        viewModel.unlockDistrict(district)
                                    },
                                    onSelectDistrict = { district ->
                                        if (district in state.unlockedDistricts) {
                                            viewModel.selectDistrict(district, focusCamera = true)
                                        } else {
                                            viewModel.unlockDistrict(district)
                                        }
                                    },
                                    onQuickUpgrade = { id ->
                                        if (state.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.buyOrUpgradeBusiness(id, com.example.game.model.BuyMode.X1)
                                    },
                                    onOpenBusiness = viewModel::openBusinessDetail,
                                    onResetCamera = viewModel::resetCamera,
                                    onOpenResearch = { viewModel.setResearchDialogVisible(true) },
                                    onOpenStats = { viewModel.setStatsDialogVisible(true) }
                                )

                                AppTab.BUSINESSES -> BusinessesScreen(
                                    state = state,
                                    palette = palette,
                                    onOpenDetail = viewModel::openBusinessDetail,
                                    onQuickBuyOrUpgrade = { id, mode ->
                                        if (state.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.buyOrUpgradeBusiness(id, mode)
                                    },
                                    onUnlockDistrict = viewModel::unlockDistrict
                                )

                                AppTab.MANAGERS -> ManagersScreen(
                                    state = state,
                                    onRecruitCash = viewModel::recruitManagerWithCash,
                                    onRecruitGems = viewModel::recruitManagerWithGems,
                                    onUpgradeManager = viewModel::upgradeManager,
                                    onAssignToSpecialty = { mgrId, bizId ->
                                        viewModel.assignManager(mgrId, bizId)
                                    }
                                )

                                AppTab.MISSIONS -> MissionsScreen(
                                    state = state,
                                    onClaimMission = viewModel::claimMission,
                                    onOpenDailyRewards = { viewModel.setDailyDialogVisible(true) }
                                )

                                AppTab.SHOP -> ShopScreen(
                                    state = state,
                                    onActivateBoost = viewModel::activateBoost,
                                    onBuyCashVault = viewModel::buyInstantCashVault,
                                    onSelectOrBuyTheme = viewModel::buyOrSelectTheme,
                                    onOpenPrestige = { viewModel.setPrestigeDialogVisible(true) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Launch Splash Screen Overlay
        AnimatedVisibility(
            visible = state.showSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SplashScreenOverlay(
                isTr = state.isTr,
                onPlay = viewModel::dismissSplash
            )
        }

        // Business Detail Bottom Sheet
        val selectedBiz = state.selectedBusinessId?.let { id -> state.businesses.firstOrNull { it.def.id == id } }
        if (selectedBiz != null && !state.showSplash) {
            val researchLevelsMap = remember(state.researchNodes) {
                state.researchNodes.associate { it.id to it.level }
            }
            val assignedManagerDef = selectedBiz.assignedManagerId?.let { mid ->
                state.managers.firstOrNull { it.def.id == mid }?.def
            }
            val discountMult = remember(researchLevelsMap, state.ownedExpansions, assignedManagerDef) {
                com.example.game.engine.EconomyEngine.upgradeCostDiscountMultiplier(
                    researchLevels = researchLevelsMap,
                    ownedExpansions = state.ownedExpansions,
                    assignedManager = assignedManagerDef
                )
            }
            BusinessDetailSheet(
                business = selectedBiz,
                cash = state.cash,
                discountMultiplier = discountMult,
                unlockedManagers = state.managers.filter { it.unlocked },
                palette = palette,
                isTr = state.isTr,
                onUpgrade = { mode ->
                    if (state.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.buyOrUpgradeBusiness(selectedBiz.def.id, mode)
                },
                onHireStaff = { viewModel.hireStaff(selectedBiz.def.id) },
                onAssignManager = { mid ->
                    if (mid != null) {
                        viewModel.assignManager(mid, selectedBiz.def.id)
                    } else {
                        selectedBiz.assignedManagerId?.let { viewModel.assignManager(it, null) }
                    }
                },
                onUnlockDistrict = { viewModel.unlockDistrict(selectedBiz.def.district) },
                onDismiss = viewModel::closeBusinessDetail
            )
        }

        // Offline Welcome Back Dialog
        val offline = state.offlineSummary
        if (offline != null && !state.showSplash) {
            OfflineEarningsDialog(
                summary = offline,
                gems = state.gems,
                isTr = state.isTr,
                onClaimStandard = { viewModel.claimOfflineEarnings(doubleWithGems = false) },
                onClaimDouble = { viewModel.claimOfflineEarnings(doubleWithGems = true) }
            )
        }

        // Daily Login Rewards Dialog
        if (state.showDailyDialog) {
            DailyRewardsDialog(
                currentStreak = state.dailyStreak,
                canClaim = state.canClaimDailyReward,
                isTr = state.isTr,
                onClaim = viewModel::claimDailyReward,
                onDismiss = { viewModel.setDailyDialogVisible(false) }
            )
        }

        // Prestige Charter Dialog
        if (state.showPrestigeDialog) {
            PrestigeCharterDialog(
                state = state,
                onConfirm = viewModel::executePrestigeCharter,
                onDismiss = { viewModel.setPrestigeDialogVisible(false) }
            )
        }

        // Research & City Expansion Sheet
        if (state.showResearchDialog) {
            ResearchExpansionSheet(
                state = state,
                onUpgradeResearch = viewModel::upgradeResearch,
                onBuyExpansion = viewModel::buyExpansionPlot,
                onDismiss = { viewModel.setResearchDialogVisible(false) }
            )
        }

        // Empire Statistics & Charts Sheet
        if (state.showStatsDialog) {
            StatsAnalyticsSheet(
                state = state,
                onDismiss = { viewModel.setStatsDialogVisible(false) }
            )
        }

        // Settings Dialog
        if (state.showSettings) {
            SettingsDialog(
                state = state,
                onToggleSound = viewModel::toggleSound,
                onToggleMusic = viewModel::toggleMusic,
                onToggleHaptics = viewModel::toggleHaptics,
                onToggleEcoMode = viewModel::toggleEcoMode,
                onChangeLanguage = viewModel::setLanguage,
                onResetProgress = viewModel::resetAllProgress,
                onDismiss = { viewModel.setSettingsVisible(false) }
            )
        }
    }
}

@Composable
private fun CityTabContent(
    state: GameUiState,
    palette: com.example.ui.theme.SkylinePalette,
    onBusinessTap: (String) -> Unit,
    onLockedDistrictTap: (DistrictId) -> Unit,
    onSelectDistrict: (DistrictId) -> Unit,
    onQuickUpgrade: (String) -> Unit,
    onOpenBusiness: (String) -> Unit,
    onResetCamera: () -> Unit,
    onOpenResearch: () -> Unit,
    onOpenStats: () -> Unit
) {
    val isTr = state.isTr
    val cheapestAction = remember(state.businesses, state.cash) {
        state.businesses
            .filter { it.isDistrictUnlocked }
            .minByOrNull { it.nextLevelCost }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        IsometricCityCanvas(
            businesses = state.businesses,
            unlockedDistricts = state.unlockedDistricts,
            ownedExpansions = state.ownedExpansions,
            popups = state.popups,
            palette = palette,
            isTr = isTr,
            ecoMode = state.ecoMode,
            lastTappedPulse = state.lastTappedBusinessPulse,
            focusDistrictRequest = state.focusCameraRequest,
            resetCameraToken = state.resetCameraToken,
            onBusinessTap = onBusinessTap,
            onLockedDistrictTap = onLockedDistrictTap,
            modifier = Modifier.fillMaxSize()
        )

        // Right-edge quick action cluster: R&D / Expansions & Statistics
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Surface(
                onClick = onOpenResearch,
                shape = RoundedCornerShape(14.dp),
                color = NavySurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, com.example.ui.theme.GemCyan.copy(alpha = 0.65f)),
                modifier = Modifier.testTag("open_research_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Science,
                        contentDescription = if (isTr) "Ar-Ge ve Arsalar" else "Research & Plots",
                        tint = com.example.ui.theme.GemCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTr) "Ar-Ge" else "R&D",
                        style = MaterialTheme.typography.labelMedium,
                        color = OffWhite
                    )
                }
            }
            Surface(
                onClick = onOpenStats,
                shape = RoundedCornerShape(14.dp),
                color = NavySurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, com.example.ui.theme.GoldBright.copy(alpha = 0.60f)),
                modifier = Modifier.testTag("open_stats_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.BarChart,
                        contentDescription = if (isTr) "İstatistikler" else "Statistics",
                        tint = com.example.ui.theme.GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTr) "Analiz" else "Stats",
                        style = MaterialTheme.typography.labelMedium,
                        color = OffWhite
                    )
                }
            }
        }

        // Live Tap Combo Fever badge
        AnimatedVisibility(
            visible = state.tapComboMultiplier >= 1.5,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = com.example.ui.theme.GoldAccent,
                border = BorderStroke(1.5.dp, com.example.ui.theme.GoldSoft)
            ) {
                Text(
                    text = "COMBO ×${String.format(java.util.Locale.US, "%.1f", state.tapComboMultiplier)} (${state.tapComboCount})",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyDeep,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Bottom floating stack: Quick Action pill + District quick-jump strip
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (cheapestAction != null && state.cash >= cheapestAction.nextLevelCost) {
                Surface(
                    onClick = { onQuickUpgrade(cheapestAction.def.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = NavySurface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, EmeraldCashBright),
                    modifier = Modifier.align(Alignment.Start).testTag("city_quick_upgrade_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldCash,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+", color = NavyDeep, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${if (cheapestAction.owned) (if (isTr) "Yükselt" else "Upgrade") else (if (isTr) "Kur" else "Build")} ${if (isTr) cheapestAction.def.nameTr else cheapestAction.def.nameEn} • ${NumberFormatter.formatMoney(cheapestAction.nextLevelCost)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = OffWhite
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(DistrictId.entries) { district ->
                        val unlocked = district in state.unlockedDistricts
                        val selected = state.selectedDistrict == district
                        Surface(
                            onClick = { onSelectDistrict(district) },
                            shape = RoundedCornerShape(50),
                            color = if (selected && unlocked) EmeraldCash else NavySurface.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, if (selected) EmeraldCashBright else if (unlocked) district.accent.copy(alpha = 0.6f) else NavyBorder),
                            modifier = Modifier.testTag("district_chip_${district.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!unlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = SlateMuted, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = if (unlocked) {
                                        if (isTr) district.nameTr else district.nameEn
                                    } else {
                                        "${if (isTr) district.nameTr else district.nameEn} (${NumberFormatter.formatMoney(district.unlockCash)})"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected && unlocked) NavyDeep else OffWhite
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = NavySurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    IconButton(onClick = onResetCamera, modifier = Modifier.testTag("reset_camera_btn")) {
                        Icon(Icons.Filled.CenterFocusStrong, contentDescription = "Reset Camera", tint = OffWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Onboarding hint for new players (hidden while combo badge is active)
        if (state.totalTaps < 6 && state.tapComboMultiplier < 1.5) {
            Surface(
                shape = RoundedCornerShape(50),
                color = NavySurface.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = if (isTr) "Bonus için binalara dokun • Büyütmek için sürükle" else "Tap buildings for bonus cash • Pinch to zoom",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldCashBright,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}
