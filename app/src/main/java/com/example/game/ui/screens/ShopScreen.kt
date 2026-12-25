package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.NumberFormatter
import com.example.game.model.GameCatalog
import com.example.game.model.GameUiState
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

/**
 * Creator Program compliant in-game Shop powered exclusively by earnable Gems & Prestige.
 * Zero ad SDKs or simulated real-money purchases.
 */
@Composable
fun ShopScreen(
    state: GameUiState,
    onActivateBoost: (Double, Int, Int) -> Unit,
    onBuyCashVault: (Int, Int) -> Unit,
    onSelectOrBuyTheme: (String) -> Unit,
    onOpenPrestige: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTr = state.isTr

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)
        ) {
        // Prestige Vault Header Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurfaceElevated),
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isTr) "Prestij Kasası" else "Prestige Vault",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isTr) "Kalıcı Bonus: +${state.prestigeTokens * 15}%  •  Hazır: +${state.pendingPrestigeTokens}"
                            else "Permanent Bonus: +${state.prestigeTokens * 15}%  •  Ready: +${state.pendingPrestigeTokens}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhite
                        )
                    }
                    Button(
                        onClick = onOpenPrestige,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDeep),
                        modifier = Modifier.height(48.dp).testTag("shop_open_prestige_btn")
                    ) {
                        Text(if (isTr) "Aç" else "Open", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Income Boosts Section
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isTr) "Şehir Takviyeleri" else "City Boosts", style = MaterialTheme.typography.titleMedium, color = OffWhite)
            }
        }
        item {
            BoostShopCard(
                title = if (isTr) "2× Gelir Takviyesi (10 dk)" else "2× Revenue Boost (10 min)",
                subtitle = if (isTr) "Tüm işletmelerin gelirini 10 dakika ikiye katlar." else "Double every business's income for 10 minutes.",
                costGems = 20,
                currentGems = state.gems,
                accent = GoldBright,
                onBuy = { onActivateBoost(2.0, 10, 20) }
            )
        }
        item {
            BoostShopCard(
                title = if (isTr) "3× Hiper Takviye (25 dk)" else "3× Hyper Boost (25 min)",
                subtitle = if (isTr) "Şehir imparatorluğunda 25 dakika 3× süper kazanç!" else "Triple your entire empire revenue for 25 minutes.",
                costGems = 45,
                currentGems = state.gems,
                accent = EmeraldCashBright,
                onBuy = { onActivateBoost(3.0, 25, 45) }
            )
        }
        item {
            val est2h = (state.incomePerSec.coerceAtLeast(10.0) * 3600.0 * 2.0 * 0.65)
            BoostShopCard(
                title = if (isTr) "Anlık 2 Saatlik Hazine" else "Instant 2h Cash Vault",
                subtitle = "+${NumberFormatter.formatMoney(est2h)} ${if (isTr) "anında kasana eklenir." else "added directly to your treasury."}",
                costGems = 35,
                currentGems = state.gems,
                accent = GemCyan,
                icon = Icons.Filled.Savings,
                onBuy = { onBuyCashVault(2, 35) }
            )
        }

        // Skyline Themes Cosmetic Gallery
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                Icon(Icons.Filled.Palette, contentDescription = null, tint = GemCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isTr) "Gökyüzü Temaları" else "Skyline Themes", style = MaterialTheme.typography.titleMedium, color = OffWhite)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GameCatalog.themes.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { theme ->
                            val prestigeUnlocked = theme.unlockByPrestigeCount > 0 && state.prestigeCount >= theme.unlockByPrestigeCount
                            val unlocked = theme.id in state.unlockedThemeIds || prestigeUnlocked
                            val active = state.activeThemeId == theme.id
                            Card(
                                onClick = { onSelectOrBuyTheme(theme.id) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                border = BorderStroke(
                                    if (active) 2.dp else 1.dp,
                                    if (active) EmeraldCashBright else if (theme.unlockByPrestigeCount > 0) GoldBright.copy(alpha = 0.65f) else NavyBorder
                                ),
                                modifier = Modifier.weight(1f).testTag("theme_card_${theme.id}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.verticalGradient(listOf(theme.previewTop, theme.previewMid)))
                                    ) {
                                        if (active) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = NavyDeep.copy(alpha = 0.85f),
                                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                            ) {
                                                Icon(Icons.Filled.Check, contentDescription = "Active", tint = EmeraldCashBright, modifier = Modifier.padding(4.dp).size(14.dp))
                                            }
                                        } else if (theme.unlockByPrestigeCount > 0 && !unlocked) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = NavyDeep.copy(alpha = 0.88f),
                                                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(11.dp))
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = if (isTr) "Prestij ${theme.unlockByPrestigeCount}" else "Prestige ${theme.unlockByPrestigeCount}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = GoldBright
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(if (isTr) theme.nameTr else theme.nameEn, style = MaterialTheme.typography.titleSmall, color = OffWhite)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (unlocked) {
                                        Text(
                                            text = if (active) (if (isTr) "Aktif" else "Active") else (if (isTr) "Uygula" else "Equip"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldCashBright
                                        )
                                    } else {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = GemCyan, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = if (theme.unlockByPrestigeCount > 0) "${theme.costGems} / P${theme.unlockByPrestigeCount}" else "${theme.costGems}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = GemCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // v1 Ad-Free Release Note (AdMob / Play Billing architecture ready for v2)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurface,
                border = BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldCashBright, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isTr) "v1 Reklamsız Sürüm" else "v1 Ad-Free Release",
                            style = MaterialTheme.typography.labelLarge,
                            color = OffWhite
                        )
                        Text(
                            text = if (isTr) "Tüm takviye ve temalar görevlerden ve günlük ödüllerden kazanılan elmaslarla açılır."
                            else "All boosts & skyline themes unlock with earnable Gems from missions, level-ups & daily gifts.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun BoostShopCard(
    title: String,
    subtitle: String,
    costGems: Int,
    currentGems: Int,
    accent: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Filled.Bolt,
    onBuy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onBuy,
                enabled = currentGems >= costGems,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NavyDeep),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("$costGems", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
