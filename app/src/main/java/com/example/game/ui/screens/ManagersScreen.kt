package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.engine.NumberFormatter
import com.example.game.model.GameCatalog
import com.example.game.model.GameUiState
import com.example.game.model.ManagerDef
import com.example.game.model.ManagerRuntime
import com.example.game.model.Rarity
import com.example.game.ui.components.rarityColor
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashBright
import com.example.ui.theme.GemCyan
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SlateMuted
import java.util.Locale

@Composable
fun ManagersScreen(
    state: GameUiState,
    onRecruitCash: (String) -> Unit,
    onRecruitGems: (String) -> Unit,
    onUpgradeManager: (String) -> Unit,
    onAssignToSpecialty: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterRarity by remember { mutableStateOf<Rarity?>(null) }
    val isTr = state.isTr

    val filtered = remember(state.managers, filterRarity) {
        if (filterRarity == null) state.managers else state.managers.filter { it.def.rarity == filterRarity }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
        // Rarity filter pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val active = filterRarity == null
                Surface(
                    onClick = { filterRarity = null },
                    shape = RoundedCornerShape(50),
                    color = if (active) EmeraldCash else NavySurface,
                    border = BorderStroke(1.dp, if (active) EmeraldCashBright else NavyBorder)
                ) {
                    Text(
                        text = if (isTr) "Tümü" else "All",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) NavyDeep else OffWhite,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
            items(Rarity.entries) { rarity ->
                val active = filterRarity == rarity
                val rc = rarityColor(rarity)
                Surface(
                    onClick = { filterRarity = rarity },
                    shape = RoundedCornerShape(50),
                    color = if (active) rc else NavySurface,
                    border = BorderStroke(1.dp, if (active) OffWhite.copy(alpha = 0.7f) else rc.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isTr) rarity.labelTr else rarity.labelEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) NavyDeep else rc,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.def.id }) { mgr ->
                val specialtyBiz = GameCatalog.businessById(mgr.def.specialtyBusinessId)
                val isSpecialtyOwned = state.businesses.any { it.def.id == mgr.def.specialtyBusinessId && it.owned }
                ManagerCard(
                    mgr = mgr,
                    specialtyName = specialtyBiz?.let { if (isTr) it.nameTr else it.nameEn } ?: "",
                    isSpecialtyOwned = isSpecialtyOwned,
                    cash = state.cash,
                    gems = state.gems,
                    isTr = isTr,
                    onRecruitCash = { onRecruitCash(mgr.def.id) },
                    onRecruitGems = { onRecruitGems(mgr.def.id) },
                    onUpgrade = { onUpgradeManager(mgr.def.id) },
                    onAssign = { onAssignToSpecialty(mgr.def.id, mgr.def.specialtyBusinessId) }
                )
            }
        }
        }
    }
}

@Composable
private fun ManagerCard(
    mgr: ManagerRuntime,
    specialtyName: String,
    isSpecialtyOwned: Boolean,
    cash: Double,
    gems: Int,
    isTr: Boolean,
    onRecruitCash: () -> Unit,
    onRecruitGems: () -> Unit,
    onUpgrade: () -> Unit,
    onAssign: () -> Unit
) {
    val def = mgr.def
    val rc = rarityColor(def.rarity)
    val isAssigned = mgr.assignedBusinessId != null

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface.copy(alpha = 0.96f)),
        border = BorderStroke(1.dp, if (mgr.unlocked) rc.copy(alpha = 0.7f) else NavyBorder),
        modifier = Modifier.fillMaxWidth().testTag("manager_card_${def.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ManagerAvatar(def = def, unlocked = mgr.unlocked, modifier = Modifier.size(58.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = def.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = rc.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = (if (isTr) def.rarity.labelTr else def.rarity.labelEn).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = rc,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${if (isTr) def.roleTr else def.roleEn} • $specialtyName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = GoldBright, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "×${String.format(Locale.US, "%.2f", mgr.effectiveMultiplier)}  •  LV ${mgr.level}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldCashBright
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = rc.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (isTr) "${def.skill.labelTr}: ${def.skill.shortTr}" else "${def.skill.labelEn}: ${def.skill.shortEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = rc,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (!mgr.unlocked) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRecruitCash,
                        enabled = cash >= def.recruitCostCash,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash, contentColor = NavyDeep),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(
                            text = "${if (isTr) "İşe Al" else "Hire"} ${NumberFormatter.formatMoney(def.recruitCostCash)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (def.recruitCostGems > 0) {
                        OutlinedButton(
                            onClick = onRecruitGems,
                            enabled = gems >= def.recruitCostGems,
                            border = BorderStroke(1.dp, GemCyan),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = GemCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${def.recruitCostGems}", color = OffWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onUpgrade,
                        enabled = cash >= mgr.upgradeCostCash,
                        colors = ButtonDefaults.buttonColors(containerColor = rc, contentColor = NavyDeep),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${if (isTr) "Geliştir" else "Promote"} ${NumberFormatter.formatMoney(mgr.upgradeCostCash)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!isAssigned && isSpecialtyOwned) {
                        OutlinedButton(
                            onClick = onAssign,
                            border = BorderStroke(1.dp, EmeraldCash),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (isTr) "Ata" else "Assign", color = EmeraldCashBright, fontWeight = FontWeight.Bold)
                        }
                    } else if (isAssigned) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldCash.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = if (isTr) "Görevde" else "Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldCashBright,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Distinct procedural character portrait badge for each manager.
 */
@Composable
fun ManagerAvatar(def: ManagerDef, unlocked: Boolean, modifier: Modifier = Modifier) {
    val rc = rarityColor(def.rarity)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bg = if (unlocked) rc.copy(alpha = 0.25f) else NavySurfaceElevated
        drawRoundRect(bg, cornerRadius = CornerRadius(w * 0.28f, w * 0.28f))
        drawRoundRect(if (unlocked) rc else NavyBorder, cornerRadius = CornerRadius(w * 0.28f, w * 0.28f), style = Stroke(3.5f))

        // Shoulders / Suit jacket
        drawRoundRect(
            color = def.suitColor,
            topLeft = Offset(w * 0.18f, h * 0.60f),
            size = Size(w * 0.64f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
        )
        // Accent tie / lapel
        drawLine(def.accentColor, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.90f), strokeWidth = w * 0.08f)

        // Head
        drawCircle(def.skinTone, radius = w * 0.21f, center = Offset(w * 0.50f, h * 0.42f))
        // Hair cap
        drawArc(
            color = def.hairColor,
            startAngle = 185f,
            sweepAngle = 170f,
            useCenter = true,
            topLeft = Offset(w * 0.27f, h * 0.19f),
            size = Size(w * 0.46f, h * 0.34f)
        )
        // Eyes
        drawCircle(Color(0xFF1E293B), radius = w * 0.028f, center = Offset(w * 0.43f, h * 0.43f))
        drawCircle(Color(0xFF1E293B), radius = w * 0.028f, center = Offset(w * 0.57f, h * 0.43f))

        // Subtle crown for Legendary tier
        if (def.rarity == Rarity.LEGENDARY) {
            drawCircle(GoldBright, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.16f))
        }
    }
}
