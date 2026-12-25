package com.example.game.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DomainAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.NumberFormatter
import com.example.game.model.ExpansionPlotId
import com.example.game.model.GameUiState
import com.example.game.model.ResearchId
import com.example.ui.theme.CobaltAccent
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResearchExpansionSheet(
    state: GameUiState,
    onUpgradeResearch: (ResearchId) -> Unit,
    onBuyExpansion: (ExpansionPlotId) -> Unit,
    onDismiss: () -> Unit
) {
    val isTr = state.isTr
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var subTab by remember { mutableIntStateOf(0) } // 0 = Tech Tree, 1 = Land Plots

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NavySurface,
        contentColor = OffWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (subTab == 0) Icons.Filled.Science else Icons.Filled.DomainAdd,
                        contentDescription = null,
                        tint = GemCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTr) "Araştırma & Genişleme" else "Research & Expansion",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OffWhite
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateMuted)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mode switcher
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    0 to (if (isTr) "Teknoloji Ağacı" else "Tech Tree"),
                    1 to (if (isTr) "Özel Arsalar" else "Land Plots")
                ).forEach { (idx, title) ->
                    val active = subTab == idx
                    Surface(
                        onClick = { subTab = idx },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) EmeraldCash else NavySurfaceElevated,
                        border = BorderStroke(1.dp, if (active) EmeraldCashBright else NavyBorder),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) NavyDeep else OffWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (subTab == 0) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp, max = 460.dp)
                ) {
                    items(state.researchNodes, key = { it.id.name }) { node ->
                        val rid = node.id
                        val affordable = !node.isMaxed && state.cash >= node.nextCostCash
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
                            border = BorderStroke(1.dp, rid.accent.copy(alpha = if (node.level > 0) 0.7f else 0.35f)),
                            modifier = Modifier.fillMaxWidth().testTag("research_card_${rid.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isTr) rid.nameTr else rid.nameEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OffWhite
                                        )
                                        Text(
                                            text = if (isTr) rid.effectTr else rid.effectEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = rid.accent
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (node.isMaxed) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = EmeraldCash.copy(alpha = 0.2f)) {
                                            Text("MAX", style = MaterialTheme.typography.labelMedium, color = EmeraldCashBright, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                                        }
                                    } else {
                                        Button(
                                            onClick = { onUpgradeResearch(rid) },
                                            enabled = affordable,
                                            colors = ButtonDefaults.buttonColors(containerColor = rid.accent, contentColor = NavyDeep),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(NumberFormatter.formatMoney(node.nextCostCash), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(if (isTr) "Seviye ${node.level} / ${rid.maxLevel}" else "Level ${node.level} / ${rid.maxLevel}", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                    Text(if (isTr) "Prestijde korunur" else "Kept on Prestige", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { node.level.toFloat() / rid.maxLevel },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                    color = rid.accent,
                                    trackColor = NavyDeep
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp, max = 460.dp)
                ) {
                    items(ExpansionPlotId.entries, key = { it.name }) { plot ->
                        val owned = plot in state.ownedExpansions
                        val levelOk = state.companyLevel >= plot.unlockLevel
                        val affordable = levelOk && state.cash >= plot.costCash
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
                            border = BorderStroke(1.dp, if (owned) EmeraldCashBright else plot.accent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().testTag("expansion_card_${plot.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTr) plot.nameTr else plot.nameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OffWhite
                                    )
                                    Text(
                                        text = if (isTr) plot.bonusTr else plot.bonusEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = plot.accent
                                    )
                                    if (!owned && !levelOk) {
                                        Text(
                                            text = if (isTr) "Şirket SV ${plot.unlockLevel} gerekli" else "Requires Company LV ${plot.unlockLevel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (owned) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Owned", tint = EmeraldCashBright, modifier = Modifier.size(30.dp))
                                } else {
                                    Button(
                                        onClick = { onBuyExpansion(plot) },
                                        enabled = affordable,
                                        colors = ButtonDefaults.buttonColors(containerColor = CobaltAccent, contentColor = OffWhite),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        if (!levelOk) {
                                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(NumberFormatter.formatMoney(plot.costCash), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
