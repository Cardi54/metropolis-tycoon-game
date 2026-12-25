package com.example.game.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.NumberFormatter
import com.example.game.model.DistrictId
import com.example.game.model.GameUiState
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
fun StatsAnalyticsSheet(
    state: GameUiState,
    onDismiss: () -> Unit
) {
    val isTr = state.isTr
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ownedBusinesses = state.businesses.filter { it.owned }
    val topEarner = ownedBusinesses.maxByOrNull { it.currentIncomePerSec }
    val totalLevels = ownedBusinesses.sumOf { it.level }
    val totalResearchLevels = state.researchNodes.sumOf { it.level }
    val maxResearchLevels = state.researchNodes.sumOf { it.id.maxLevel }.coerceAtLeast(1)
    val empireScorePct = (
        (ownedBusinesses.size / 20f) * 0.35f +
            (state.unlockedDistricts.size / DistrictId.entries.size.toFloat()) * 0.25f +
            (state.ownedExpansions.size / 4f) * 0.20f +
            (totalResearchLevels / maxResearchLevels.toFloat()) * 0.20f
        ).coerceIn(0f, 1f)
    val empireRank = when {
        state.prestigeCount >= 2 || empireScorePct >= 0.85f -> if (isTr) "Küresel İmparator" else "Global Sovereign"
        state.prestigeCount >= 1 || empireScorePct >= 0.60f -> if (isTr) "Metropolis Lideri" else "Metropolis Tycoon"
        empireScorePct >= 0.35f -> if (isTr) "Şehir Yöneticisi" else "City Executive"
        empireScorePct >= 0.16f -> if (isTr) "Bölge Kurucusu" else "District Founder"
        else -> if (isTr) "Yeni Girişimci" else "Corner Founder"
    }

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
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.BarChart, contentDescription = null, tint = EmeraldCashBright, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTr) "İmparatorluk İstatistikleri" else "Empire Analytics",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OffWhite
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateMuted)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Empire Tier & Overall Progression Tracker
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
                border = BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(if (isTr) "İmparatorluk Seviyesi" else "Empire Rank", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            Text(empireRank, style = MaterialTheme.typography.titleMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "${(empireScorePct * 100).toInt()}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldCashBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { empireScorePct },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = EmeraldCashBright,
                        trackColor = NavyDeep
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2x2 Key Metrics Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile(
                    label = if (isTr) "Toplam Kazanç" else "Lifetime Earned",
                    value = NumberFormatter.formatMoney(state.lifetimeCash),
                    color = EmeraldCashBright,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = if (isTr) "Toplam Harcama" else "Total Spent",
                    value = NumberFormatter.formatMoney(state.totalSpent),
                    color = GoldBright,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile(
                    label = if (isTr) "İşletme / Seviye" else "Businesses / Lvs",
                    value = "${ownedBusinesses.size}/20  •  $totalLevels",
                    color = GemCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = if (isTr) "Şirket SV / Prestij" else "Company LV / Prest.",
                    value = "LV ${state.companyLevel}  •  ★${state.prestigeCount}",
                    color = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
            }

            // Highest Earning Business Highlight
            if (topEarner != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(if (isTr) "En Çok Kazandıran İşletme" else "Top Earning Business", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                Text(if (isTr) topEarner.def.nameTr else topEarner.def.nameEn, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                            }
                        }
                        Text(
                            text = "+${NumberFormatter.formatMoney(topEarner.currentIncomePerSec)}/s",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldCashBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 7-Day Daily Revenue Bar Chart (native Compose Canvas)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isTr) "Günlük Gelir Gelişimi (Son 7 Gün)" else "Daily Revenue Growth (Last 7 Days)",
                style = MaterialTheme.typography.titleSmall,
                color = OffWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurfaceElevated,
                border = BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val points = state.dailyRevenueHistory
                    val maxVal = (points.maxOfOrNull { it.amount } ?: 1.0).coerceAtLeast(1.0)
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                        val barCount = points.size.coerceAtLeast(1)
                        val gap = 14f
                        val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(12f)
                        // Subtle baseline & mid guide
                        drawLine(Color(0x28FFFFFF), Offset(0f, size.height), Offset(size.width, size.height), 2f)
                        drawLine(Color(0x16FFFFFF), Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 1.5f)
                        points.forEachIndexed { idx, p ->
                            val frac = (p.amount / maxVal).toFloat().coerceIn(0.05f, 1f)
                            val bh = size.height * frac * 0.92f
                            val x = idx * (barW + gap)
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(EmeraldCashBright, EmeraldCash)),
                                topLeft = Offset(x, size.height - bh),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        points.forEach { p ->
                            Text(p.label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        }
                    }
                }
            }

            // District Revenue Share Breakdown
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isTr) "Bölge Bazlı Gelir Dağılımı" else "District Revenue Breakdown",
                style = MaterialTheme.typography.titleSmall,
                color = OffWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            val totalIncome = state.incomePerSec.coerceAtLeast(0.01)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DistrictId.entries.forEach { district ->
                    val dIncome = state.businesses.filter { it.def.district == district && it.owned }.sumOf { it.currentIncomePerSec }
                    if (dIncome > 0.0 || district in state.unlockedDistricts) {
                        val share = (dIncome / totalIncome).toFloat().coerceIn(0f, 1f)
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isTr) district.nameTr else district.nameEn, style = MaterialTheme.typography.labelMedium, color = OffWhite)
                                Text("+${NumberFormatter.formatMoney(dIncome)}/s (${(share * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = district.accent)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { share },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                                color = district.accent,
                                trackColor = NavySurfaceElevated
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NavySurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isTr) "Araştırma: $totalResearchLevels SV • Özel Arsalar: ${state.ownedExpansions.size}/4"
                        else "Research: $totalResearchLevels Lvs • Expansions: ${state.ownedExpansions.size}/4",
                        style = MaterialTheme.typography.labelMedium,
                        color = CobaltAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
