package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.engine.EconomyEngine
import com.example.game.engine.NumberFormatter
import com.example.game.model.BusinessRuntime
import com.example.game.model.BuyMode
import com.example.game.model.DistrictId
import com.example.game.model.GameUiState
import com.example.game.ui.city.BuildingPreviewCanvas
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashBright
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SkylinePalette
import com.example.ui.theme.SlateMuted

@Composable
fun BusinessesScreen(
    state: GameUiState,
    palette: SkylinePalette,
    onOpenDetail: (String) -> Unit,
    onQuickBuyOrUpgrade: (String, BuyMode) -> Unit,
    onUnlockDistrict: (DistrictId) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterDistrict by remember { mutableStateOf<DistrictId?>(null) }
    val isTr = state.isTr

    val filtered = remember(state.businesses, filterDistrict) {
        if (filterDistrict == null) state.businesses else state.businesses.filter { it.def.district == filterDistrict }
    }

    val ownedCount = remember(state.businesses) { state.businesses.count { it.owned } }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
            // Empire Summary Strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurfaceElevated,
                border = BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isTr) "İşletmeler" else "Owned", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        Text("$ownedCount / ${state.businesses.size}", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isTr) "Bölgeler" else "Districts", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        Text("${state.unlockedDistricts.size} / ${DistrictId.entries.size}", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isTr) "Arsalar" else "Plots", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        Text("${state.ownedExpansions.size} / 4", style = MaterialTheme.typography.titleMedium, color = CobaltAccent)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (isTr) "Prestij" else "Prestige", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        Text("+${state.prestigeTokens * 15}%", style = MaterialTheme.typography.titleMedium, color = EmeraldCashBright)
                    }
                }
            }

        // District Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val active = filterDistrict == null
                Surface(
                    onClick = { filterDistrict = null },
                    shape = RoundedCornerShape(50),
                    color = if (active) EmeraldCash else NavySurface,
                    border = BorderStroke(1.dp, if (active) EmeraldCashBright else NavyBorder)
                ) {
                    Text(
                        text = if (isTr) "Tümü (${state.businesses.size})" else "All (${state.businesses.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) NavyDeep else OffWhite,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
            items(DistrictId.entries) { district ->
                val active = filterDistrict == district
                val unlocked = district in state.unlockedDistricts
                Surface(
                    onClick = { filterDistrict = district },
                    shape = RoundedCornerShape(50),
                    color = if (active) district.accent else NavySurface,
                    border = BorderStroke(1.dp, if (active) OffWhite.copy(alpha = 0.7f) else NavyBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!unlocked) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = SlateMuted, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (isTr) district.nameTr else district.nameEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) NavyDeep else if (unlocked) OffWhite else SlateMuted
                        )
                    }
                }
            }
        }

        // District Unlock banner if viewing a locked district
        val lockedSelected = filterDistrict?.takeIf { it !in state.unlockedDistricts }
        if (lockedSelected != null) {
            val reqLevel = EconomyEngine.effectiveDistrictUnlockLevel(lockedSelected, state.prestigeCount)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
                border = BorderStroke(1.dp, lockedSelected.accent),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTr) lockedSelected.nameTr else lockedSelected.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite
                        )
                        Text(
                            text = if (isTr) "Gerekli: Şirket Sv $reqLevel" else "Requires Company LV $reqLevel",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }
                    Button(
                        onClick = { onUnlockDistrict(lockedSelected) },
                        enabled = state.companyLevel >= reqLevel && state.cash >= lockedSelected.unlockCash,
                        colors = ButtonDefaults.buttonColors(containerColor = CobaltAccent, contentColor = OffWhite),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(NumberFormatter.formatMoney(lockedSelected.unlockCash), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.def.id }) { biz ->
                BusinessListCard(
                    biz = biz,
                    cash = state.cash,
                    palette = palette,
                    isTr = isTr,
                    onClick = { onOpenDetail(biz.def.id) },
                    onQuickAction = {
                        if (!biz.isDistrictUnlocked) {
                            onUnlockDistrict(biz.def.district)
                        } else {
                            onQuickBuyOrUpgrade(biz.def.id, BuyMode.X1)
                        }
                    }
                )
            }
        }
        }
    }
}

@Composable
private fun BusinessListCard(
    biz: BusinessRuntime,
    cash: Double,
    palette: SkylinePalette,
    isTr: Boolean,
    onClick: () -> Unit,
    onQuickAction: () -> Unit
) {
    val def = biz.def
    val name = if (isTr) def.nameTr else def.nameEn
    val affordable = biz.isDistrictUnlocked && cash >= biz.nextLevelCost
    val distSynergyBonus = biz.owned && biz.def.district in setOf(DistrictId.DOWNTOWN, DistrictId.BUSINESS, DistrictId.SHOPPING)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface.copy(alpha = 0.96f)),
        border = BorderStroke(
            1.dp,
            if (biz.owned) def.district.accent.copy(alpha = 0.45f) else NavyBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("business_card_${def.id}")
    ) {
        Row(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BuildingPreviewCanvas(
                def = def,
                stage = biz.stage,
                palette = palette,
                modifier = Modifier.size(66.dp).clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (biz.assignedManagerId != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.Star, contentDescription = "Manager", tint = GoldBright, modifier = Modifier.size(14.dp))
                    }
                }
                Text(
                    text = if (biz.owned) {
                        "LV ${biz.level} • +${NumberFormatter.formatMoney(biz.currentIncomePerSec)}/s"
                    } else if (!biz.isDistrictUnlocked) {
                        if (isTr) "${def.district.nameTr} kilitli" else "Unlock ${def.district.nameEn}"
                    } else {
                        "${if (isTr) "Başlangıç" else "Base"} +${NumberFormatter.formatMoney(def.baseIncomePerSec)}/s"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (biz.owned) EmeraldCashBright else SlateMuted,
                    maxLines = 1
                )
                if (biz.owned) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (st in 0..4) {
                            Surface(
                                color = if (st <= biz.stage) GoldBright else NavySurfaceElevated,
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.size(7.dp)
                            ) {}
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Lv ${EconomyEngine.nextMilestoneLevel(biz.level)} • ${biz.staffCount} ${if (isTr) "çalışan" else "staff"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }
                } else if (distSynergyBonus) {
                    Text(
                        text = if (isTr) "Bölge bonusu" else "District synergy",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onQuickAction,
                enabled = biz.isDistrictUnlocked && affordable,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (biz.owned) EmeraldCash else CobaltAccent,
                    contentColor = if (biz.owned) NavyDeep else OffWhite,
                    disabledContainerColor = NavySurfaceElevated,
                    disabledContentColor = SlateMuted
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(48.dp).testTag("business_action_${def.id}")
            ) {
                if (!biz.isDistrictUnlocked) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", modifier = Modifier.size(16.dp))
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(12.dp))
                            Text(
                                text = if (biz.owned) (if (isTr) "Yükselt" else "UP") else (if (isTr) "Al" else "BUILD"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = NumberFormatter.formatMoney(biz.nextLevelCost),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}
