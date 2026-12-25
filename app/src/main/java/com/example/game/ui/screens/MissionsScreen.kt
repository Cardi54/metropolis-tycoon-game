package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.NumberFormatter
import com.example.game.model.GameUiState
import com.example.game.model.MissionRuntime
import com.example.game.model.MissionType
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashBright
import com.example.ui.theme.GemCyan
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SlateMuted

@Composable
fun MissionsScreen(
    state: GameUiState,
    onClaimMission: (String) -> Unit,
    onOpenDailyRewards: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTr = state.isTr
    val daily = remember(state.missions) { state.missions.filter { it.def.type == MissionType.DAILY } }
    val weekly = remember(state.missions) { state.missions.filter { it.def.type == MissionType.WEEKLY } }
    val corporate = remember(state.missions) { state.missions.filter { it.def.type == MissionType.CORPORATE } }
    val events = remember(state.missions) { state.missions.filter { it.def.type == MissionType.EVENT } }
    val achievements = remember(state.missions) { state.missions.filter { it.def.type == MissionType.ACHIEVEMENT } }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)
        ) {
        // Daily Login Calendar Banner
        item {
            Card(
                onClick = onOpenDailyRewards,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
                border = BorderStroke(1.dp, if (state.canClaimDailyReward) CobaltAccent else NavyBorder),
                modifier = Modifier.fillMaxWidth().testTag("daily_streak_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isTr) "Günlük Giriş Ödülleri" else "Daily Login Rewards",
                                style = MaterialTheme.typography.titleMedium,
                                color = OffWhite
                            )
                            Text(
                                text = if (isTr) "Seri: ${state.dailyStreak}/7 Gün" else "Streak: ${state.dailyStreak}/7 Days",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GemCyan
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (state.canClaimDailyReward) EmeraldCash else NavySurface
                    ) {
                        Text(
                            text = if (state.canClaimDailyReward) (if (isTr) "AL" else "CLAIM") else (if (isTr) "TAMAM" else "DONE"),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.canClaimDailyReward) NavyDeep else SlateMuted,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Special Event
        item {
            SectionHeader(
                icon = Icons.Filled.LocalFireDepartment,
                color = GoldBright,
                title = if (isTr) "Özel Etkinlik" else "Limited-Time Event"
            )
        }
        items(events, key = { it.def.id }) { m ->
            MissionCard(m, isTr, highlight = GoldAccent) { onClaimMission(m.def.id) }
        }

        // Daily
        item {
            SectionHeader(
                icon = Icons.Filled.EmojiEvents,
                color = EmeraldCashBright,
                title = if (isTr) "Günlük Görevler" else "Daily Missions"
            )
        }
        items(daily, key = { it.def.id }) { m ->
            MissionCard(m, isTr, highlight = EmeraldCash) { onClaimMission(m.def.id) }
        }

        // Weekly
        item {
            SectionHeader(
                icon = Icons.Filled.EmojiEvents,
                color = CobaltAccent,
                title = if (isTr) "Haftalık Hedefler" else "Weekly Challenges"
            )
        }
        items(weekly, key = { it.def.id }) { m ->
            MissionCard(m, isTr, highlight = CobaltAccent) { onClaimMission(m.def.id) }
        }

        // Long-Term Corporate Goals
        item {
            SectionHeader(
                icon = Icons.Filled.LocalFireDepartment,
                color = Color(0xFF38BDF8),
                title = if (isTr) "Uzun Vadeli Şirket Hedefleri" else "Corporate Goals"
            )
        }
        items(corporate, key = { it.def.id }) { m ->
            MissionCard(m, isTr, highlight = Color(0xFF38BDF8)) { onClaimMission(m.def.id) }
        }

        // Achievements
        item {
            SectionHeader(
                icon = Icons.Filled.Diamond,
                color = GemCyan,
                title = if (isTr) "Başarımlar" else "Achievements"
            )
        }
        items(achievements, key = { it.def.id }) { m ->
            MissionCard(m, isTr, highlight = GemCyan) { onClaimMission(m.def.id) }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = OffWhite)
    }
}

@Composable
private fun MissionCard(
    m: MissionRuntime,
    isTr: Boolean,
    highlight: Color,
    onClaim: () -> Unit
) {
    val def = m.def
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, if (m.isCompleted && !m.claimed) highlight else NavyBorder),
        modifier = Modifier.fillMaxWidth().testTag("mission_card_${def.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (isTr) def.titleTr else def.titleEn, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                    Text(if (isTr) def.descTr else def.descEn, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                }
                Spacer(modifier = Modifier.width(10.dp))
                when {
                    m.claimed -> Icon(Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = EmeraldCashBright, modifier = Modifier.size(28.dp))
                    m.isCompleted -> Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(containerColor = highlight, contentColor = NavyDeep),
                        modifier = Modifier.height(48.dp).testTag("claim_mission_${def.id}")
                    ) {
                        Text(if (isTr) "TOPLA" else "CLAIM", fontWeight = FontWeight.ExtraBold)
                    }
                    else -> Text(
                        text = "${NumberFormatter.formatCompactCount(m.current)}/${NumberFormatter.formatCompactCount(def.target)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = highlight
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { m.progressFraction },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                color = if (m.claimed) EmeraldCash else highlight,
                trackColor = NavySurfaceElevated
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = GemCyan, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("+${def.rewardGems}", style = MaterialTheme.typography.labelSmall, color = GemCyan)
                }
                if (def.rewardCash > 0.0) {
                    Text("+${NumberFormatter.formatMoney(def.rewardCash)}", style = MaterialTheme.typography.labelSmall, color = EmeraldCashBright)
                }
                Text("+${def.rewardXp} XP", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            }
        }
    }
}
