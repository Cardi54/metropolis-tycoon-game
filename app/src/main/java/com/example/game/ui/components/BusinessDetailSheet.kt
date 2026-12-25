package com.example.game.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.EconomyEngine
import com.example.game.engine.NumberFormatter
import com.example.game.model.BusinessRuntime
import com.example.game.model.BuyMode
import com.example.game.model.GameCatalog
import com.example.game.model.ManagerRuntime
import com.example.game.model.Rarity
import com.example.game.ui.city.BuildingPreviewCanvas
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashBright
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.SkylinePalette
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDetailSheet(
    business: BusinessRuntime,
    cash: Double,
    discountMultiplier: Double = 1.0,
    unlockedManagers: List<ManagerRuntime>,
    palette: SkylinePalette,
    isTr: Boolean,
    onUpgrade: (BuyMode) -> Unit,
    onHireStaff: () -> Unit,
    onAssignManager: (String?) -> Unit,
    onUnlockDistrict: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var buyMode by remember { mutableStateOf(BuyMode.X1) }
    val def = business.def
    val name = if (isTr) def.nameTr else def.nameEn
    val sector = if (isTr) def.sectorTr else def.sectorEn
    val assignedMgr = business.assignedManagerId?.let { mid -> GameCatalog.managerById(mid) }
    val nextMilestone = EconomyEngine.nextMilestoneLevel(business.level)
    val prevMilestone = when {
        business.level < 10 -> 0
        business.level < 25 -> 10
        business.level < 50 -> 25
        business.level < 100 -> 50
        else -> (business.level / 50) * 50
    }
    val milestoneProgress = if (business.owned) {
        ((business.level - prevMilestone).toFloat() / (nextMilestone - prevMilestone).coerceAtLeast(1)).coerceIn(0f, 1f)
    } else 0f

    val buyCount = when (buyMode) {
        BuyMode.X1 -> 1
        BuyMode.X10 -> 10
        BuyMode.MAX -> EconomyEngine.maxAffordableLevels(def, business.level, cash, cap = 50, discountMultiplier = discountMultiplier).coerceAtLeast(1)
    }
    val upgradeCost = if (business.owned) EconomyEngine.levelUpgradeCost(def, business.level, buyCount, discountMultiplier) else business.nextLevelCost

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NavySurface,
        contentColor = OffWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = def.district.accent.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${if (isTr) def.district.nameTr else def.district.nameEn} • $sector",
                                style = MaterialTheme.typography.labelSmall,
                                color = def.district.accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(name, style = MaterialTheme.typography.headlineSmall, color = OffWhite)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateMuted)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live building evolution preview + key stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BuildingPreviewCanvas(
                    def = def,
                    stage = business.stage,
                    palette = palette,
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatLine(
                        label = if (isTr) "Seviye" else "Level",
                        value = if (business.owned) "LV ${business.level} (${if (isTr) "Aşama" else "Stage"} ${business.stage + 1}/5)" else (if (isTr) "Satın Alınmadı" else "Unowned"),
                        valueColor = GoldBright
                    )
                    StatLine(
                        label = if (isTr) "Otomatik Gelir" else "Income / sec",
                        value = if (business.owned) "+${NumberFormatter.formatMoney(business.currentIncomePerSec)}/s" else "+${NumberFormatter.formatMoney(def.baseIncomePerSec)}/s",
                        valueColor = EmeraldCashBright
                    )
                    StatLine(
                        label = if (isTr) "Kapasite / Çalışan" else "Capacity / Staff",
                        value = "${def.baseCapacity * (business.level.coerceAtLeast(1))} • ${business.staffCount} ${if (isTr) "kişi" else "staff"}",
                        valueColor = OffWhite
                    )
                    StatLine(
                        label = if (isTr) "Özel Geliştirme" else "Specialty",
                        value = if (isTr) def.upgradeNameTr else def.upgradeNameEn,
                        valueColor = Color(0xFF93C5FD)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Milestone evolution progress bar
            if (business.owned) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (isTr) "Sonraki Dönüşüm Çarpanı" else "Next Milestone Multiplier",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                    Text(
                        text = "${business.level} / $nextMilestone",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { milestoneProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = GoldBright,
                    trackColor = NavySurfaceElevated
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (!business.isDistrictUnlocked) {
                Button(
                    onClick = onUnlockDistrict,
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltAccent, contentColor = OffWhite),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(
                        text = if (isTr) "${def.district.nameTr} Aç (${NumberFormatter.formatMoney(def.district.unlockCash)})"
                        else "Unlock ${def.district.nameEn} (${NumberFormatter.formatMoney(def.district.unlockCash)})",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (!business.owned) {
                Button(
                    onClick = { onUpgrade(BuyMode.X1) },
                    enabled = cash >= business.nextLevelCost,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("detail_buy_business_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTr) "SATIN AL • ${NumberFormatter.formatMoney(business.nextLevelCost)}"
                        else "BUILD • ${NumberFormatter.formatMoney(business.nextLevelCost)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                // Bulk buy selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BuyMode.entries.forEach { mode ->
                        val active = buyMode == mode
                        Surface(
                            onClick = { buyMode = mode },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) GoldAccent else NavySurfaceElevated,
                            border = BorderStroke(1.dp, if (active) GoldBright else NavyBorder),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(mode.label, color = if (active) NavyDeep else OffWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onUpgrade(buyMode) },
                        enabled = cash >= upgradeCost,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash, contentColor = NavyDeep),
                        modifier = Modifier.weight(1.45f).height(54.dp).testTag("detail_upgrade_btn")
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isTr) "+$buyCount YÜKSELT" else "UPGRADE +$buyCount",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = NumberFormatter.formatMoney(upgradeCost),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onHireStaff,
                        enabled = cash >= business.staffHireCost,
                        border = BorderStroke(1.dp, CobaltAccent),
                        modifier = Modifier.weight(1f).height(54.dp).testTag("detail_hire_staff_btn")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(if (isTr) "ÇALIŞAN" else "STAFF", style = MaterialTheme.typography.labelMedium, color = OffWhite)
                            }
                            Text(NumberFormatter.formatMoney(business.staffHireCost), style = MaterialTheme.typography.labelSmall, color = Color(0xFF93C5FD))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Assigned Manager slot
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Work, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTr) "Atanan Yönetici" else "Assigned Manager",
                        style = MaterialTheme.typography.titleSmall,
                        color = OffWhite
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (unlockedManagers.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavySurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isTr) "Yöneticiler sekmesinden yönetici işe alabilirsin."
                            else "Recruit managers in the Managers tab to boost this business.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Surface(
                                onClick = { onAssignManager(null) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (assignedMgr == null) NavySurfaceElevated else NavyDeep,
                                border = BorderStroke(1.dp, if (assignedMgr == null) GoldBright else NavyBorder)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
                                    Text(if (isTr) "Yok" else "None", style = MaterialTheme.typography.labelMedium, color = SlateMuted)
                                }
                            }
                        }
                        items(unlockedManagers) { m ->
                            val isSelected = business.assignedManagerId == m.def.id
                            val rarityColor = rarityColor(m.def.rarity)
                            Surface(
                                onClick = { onAssignManager(m.def.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) rarityColor.copy(alpha = 0.22f) else NavySurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) rarityColor else NavyBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(26.dp).clip(CircleShape).background(m.def.suitColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(m.def.name.take(1), style = MaterialTheme.typography.labelMedium, color = OffWhite)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(m.def.name.substringBefore(" "), style = MaterialTheme.typography.labelMedium, color = OffWhite)
                                        Text(
                                            "×${String.format(java.util.Locale.US, "%.1f", m.effectiveMultiplier)} • ${if (isTr) m.def.skill.shortTr else m.def.skill.shortEn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = rarityColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
        Text(value, style = MaterialTheme.typography.labelMedium, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

fun rarityColor(rarity: Rarity): Color = when (rarity) {
    Rarity.COMMON -> RarityCommon
    Rarity.RARE -> RarityRare
    Rarity.EPIC -> RarityEpic
    Rarity.LEGENDARY -> RarityLegendary
}
