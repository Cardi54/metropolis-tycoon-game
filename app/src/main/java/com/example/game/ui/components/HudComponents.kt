package com.example.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.game.engine.NumberFormatter
import com.example.game.model.AppTab
import com.example.game.model.GameCatalog
import com.example.game.model.GameUiState
import com.example.game.model.OfflineSummary
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.CoralDanger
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
fun SplashScreenOverlay(
    isTr: Boolean,
    onPlay: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "play_pulse")
    val btnScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "scale"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_metropolis_hero_1798224572728)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(NavyDeep)) {
        AsyncImage(
            model = R.drawable.img_metropolis_hero_1798224572728,
            contentDescription = "Metropolis Tycoon cityscape",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Dramatic top & bottom vignette for legible typography
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NavyDeep.copy(alpha = 0.72f),
                        0.28f to Color.Transparent,
                        0.60f to Color.Transparent,
                        1.0f to NavyDeep.copy(alpha = 0.96f)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NavySurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "CITY EMPIRE",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        letterSpacing = 3.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "METROPOLIS\nTYCOON",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp, lineHeight = 42.sp),
                    color = OffWhite,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isTr) "Şehir kur. İmparatorluk yarat. Lider ol." else "Build a city. Create an empire. Become the tycoon.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OffWhite.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onPlay,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash, contentColor = NavyDeep),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .scale(btnScale)
                        .testTag("splash_play_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTr) "OYNA" else "PLAY",
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.5.sp),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun TopHudBar(
    state: GameUiState,
    onSettingsClick: () -> Unit,
    onDailyClick: () -> Unit,
    onPrestigeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Cash & Income/sec Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.55f)),
                modifier = Modifier.weight(1.3f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(EmeraldCash.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$", color = EmeraldCashBright, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = NumberFormatter.formatMoney(state.cash, includeSymbol = false),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = EmeraldCashBright,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "+${NumberFormatter.formatMoney(state.incomePerSec)}/s",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldCashBright,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Gems Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, GemCyan.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Diamond, contentDescription = "Gems", tint = GemCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = state.gems.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = OffWhite
                    )
                }
            }

            // Settings Button (48.dp guaranteed touch target)
            Surface(
                shape = CircleShape,
                color = NavySurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, NavyBorder)
            ) {
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = OffWhite, modifier = Modifier.size(22.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Second slim row: Company Level XP bar + Active Boost + Quick badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavySurface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Apartment, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (state.prestigeCount > 0) {
                            "${if (state.isTr) "SV" else "LV"} ${state.companyLevel} • ★${state.prestigeCount}"
                        } else {
                            if (state.isTr) "SV ${state.companyLevel}" else "LV ${state.companyLevel}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    LinearProgressIndicator(
                        progress = { (state.xp / state.xpForNextLevel).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = GoldBright,
                        trackColor = NavySurfaceElevated
                    )
                }
            }

            AnimatedVisibility(visible = state.boostRemainingSec > 0L) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, GoldBright)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${state.activeBoostMultiplier.toInt()}× ${NumberFormatter.formatDuration(state.boostRemainingSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright
                        )
                    }
                }
            }

            if (state.canClaimDailyReward) {
                Surface(
                    onClick = onDailyClick,
                    shape = RoundedCornerShape(12.dp),
                    color = CobaltAccent.copy(alpha = 0.26f),
                    border = BorderStroke(1.dp, CobaltAccent),
                    modifier = Modifier.testTag("daily_gift_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "Daily reward", tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(if (state.isTr) "ÖDÜL" else "GIFT", style = MaterialTheme.typography.labelSmall, color = OffWhite)
                    }
                }
            }

            if (state.pendingPrestigeTokens > 0) {
                Surface(
                    onClick = onPrestigeClick,
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, GoldBright),
                    modifier = Modifier.testTag("prestige_ready_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Prestige", tint = GoldBright, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("+${state.pendingPrestigeTokens}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                    }
                }
            }
        }
    }
}

@Composable
fun MetropolisBottomNav(
    activeTab: AppTab,
    isTr: Boolean,
    claimableMissionsCount: Int,
    onSelect: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = NavySurface.copy(alpha = 0.98f),
        contentColor = OffWhite,
        windowInsets = WindowInsets.navigationBars,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple(AppTab.CITY, if (isTr) "Şehir" else "City", Pair(Icons.Filled.LocationCity, Icons.Outlined.LocationCity)),
            Triple(AppTab.BUSINESSES, if (isTr) "İşletmeler" else "Businesses", Pair(Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter)),
            Triple(AppTab.MANAGERS, if (isTr) "Yöneticiler" else "Managers", Pair(Icons.Filled.Groups, Icons.Outlined.Groups)),
            Triple(AppTab.MISSIONS, if (isTr) "Görevler" else "Missions", Pair(Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents)),
            Triple(AppTab.SHOP, if (isTr) "Mağaza" else "Shop", Pair(Icons.Filled.Storefront, Icons.Outlined.Storefront))
        )
        items.forEach { (tab, label, icons) ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    Box {
                        Icon(
                            imageVector = if (selected) icons.first else icons.second,
                            contentDescription = label
                        )
                        if (tab == AppTab.MISSIONS && claimableMissionsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(CoralDanger)
                            )
                        }
                    }
                },
                label = {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NavyDeep,
                    selectedTextColor = EmeraldCashBright,
                    indicatorColor = EmeraldCash,
                    unselectedIconColor = SlateMuted,
                    unselectedTextColor = SlateMuted
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
fun OfflineEarningsDialog(
    summary: OfflineSummary,
    gems: Int,
    isTr: Boolean,
    onClaimStandard: () -> Unit,
    onClaimDouble: () -> Unit
) {
    Dialog(onDismissRequest = onClaimStandard) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NavySurface),
            border = BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isTr) "Tekrar Hoş Geldin!" else "Welcome Back!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OffWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isTr) "Yokken (${NumberFormatter.formatDuration(summary.elapsedSeconds)}) şehrin gelir üretti:"
                    else "While you were away (${NumberFormatter.formatDuration(summary.elapsedSeconds)}), your city earned:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                    textAlign = TextAlign.Center
                )
                if (summary.clockAdjusted) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isTr) "Saat farkı güvenlik sınırına uyarlandı." else "Time capped safely at 8h max offline window.",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "+${NumberFormatter.formatMoney(summary.earnedCash)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = EmeraldCashBright
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onClaimDouble,
                    enabled = gems >= 15,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("offline_double_btn")
                ) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isTr) "2× TOPLA (15 Elmas)" else "CLAIM 2× (15 Gems)", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onClaimStandard,
                    border = BorderStroke(1.dp, EmeraldCash),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("offline_claim_btn")
                ) {
                    Text(if (isTr) "Standart Topla" else "Claim Standard", color = EmeraldCashBright, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DailyRewardsDialog(
    currentStreak: Int,
    canClaim: Boolean,
    isTr: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NavySurface),
            border = BorderStroke(1.dp, CobaltAccent.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isTr) "Günlük Giriş Ödülleri" else "Daily Login Rewards",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OffWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isTr) "Seri: $currentStreak / 7 Gün" else "Streak: $currentStreak / 7 Days",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GemCyan
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameCatalog.dailyRewards.take(4).forEach { r ->
                        val claimed = r.day <= currentStreak
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (claimed) EmeraldCash.copy(alpha = 0.25f) else NavySurfaceElevated,
                            border = BorderStroke(1.dp, if (claimed) EmeraldCash else NavyBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("D${r.day}", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = GemCyan, modifier = Modifier.size(16.dp))
                                Text("+${r.gems}", style = MaterialTheme.typography.labelMedium, color = OffWhite)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameCatalog.dailyRewards.drop(4).forEach { r ->
                        val claimed = r.day <= currentStreak
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (claimed) EmeraldCash.copy(alpha = 0.25f) else NavySurfaceElevated,
                            border = BorderStroke(1.dp, if (claimed) EmeraldCash else NavyBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("D${r.day}", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                Text("+${r.gems}", style = MaterialTheme.typography.labelMedium, color = OffWhite)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onClaim,
                    enabled = canClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (canClaim) (if (isTr) "Bugünün Ödülünü Al" else "Claim Today's Reward") else (if (isTr) "Bugün Alındı" else "Claimed Today"), fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) {
                    Text(if (isTr) "Kapat" else "Close", color = SlateMuted)
                }
            }
        }
    }
}

@Composable
fun PrestigeCharterDialog(
    state: GameUiState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val isTr = state.isTr
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NavySurface),
            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isTr) "Yeni Şehir Tüzüğü (Prestij)" else "New Metropolis Charter",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OffWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isTr) "Şehri sıfırdan kurarak kalıcı +${state.pendingPrestigeTokens * 15}% gelir bonusu kazan!\n• Prestij 1+: İmparatorluk Altını teması ücretsiz açılır.\n• Prestij 2+: +%25 XP, yüksek başlangıç nakdi ve daha erken bölge açılışı.\nElmaslar, temalar, başarımlar, yöneticiler, Ar-Ge ve arsalar korunur."
                    else "Start a fresh city charter to earn +${state.pendingPrestigeTokens * 15}% permanent income!\n• Prestige 1+: Unlocks Imperial Gold skyline theme free.\n• Prestige 2+: +25% XP, boosted start cash & earlier districts.\nGems, themes, achievements, managers, R&D & land plots are kept.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavySurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(if (isTr) "Mevcut Bonus" else "Current Bonus", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            Text("+${state.prestigeTokens * 15}%", style = MaterialTheme.typography.titleLarge, color = OffWhite)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (isTr) "Yeni Bonus" else "After Prestige", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                            Text("+${(state.prestigeTokens + state.pendingPrestigeTokens) * 15}%", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onConfirm,
                    enabled = state.pendingPrestigeTokens > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("prestige_confirm_btn")
                ) {
                    Text(
                        text = if (state.pendingPrestigeTokens > 0) {
                            if (isTr) "PRESTİJ (+${state.pendingPrestigeTokens} Plan)" else "CHARTER (+${state.pendingPrestigeTokens} Blueprints)"
                        } else {
                            if (isTr) "$150K Toplam Gelir Gerekli" else "Need $150K Lifetime Cash"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(if (isTr) "İptal" else "Cancel", color = SlateMuted)
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    state: GameUiState,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleEcoMode: () -> Unit,
    onChangeLanguage: (String) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    val isTr = state.isTr
    var confirmReset by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NavySurface),
            border = BorderStroke(1.dp, NavyBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (isTr) "Ayarlar" else "Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OffWhite
                )
                Spacer(modifier = Modifier.height(12.dp))

                SettingSwitchRow(
                    icon = if (state.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    label = if (isTr) "Ses Efektleri" else "Sound Effects",
                    checked = state.soundEnabled,
                    onToggle = onToggleSound
                )
                SettingSwitchRow(
                    icon = Icons.Filled.AutoAwesome,
                    label = if (isTr) "Ortam Müziği" else "Ambient Music",
                    checked = state.musicEnabled,
                    onToggle = onToggleMusic
                )
                SettingSwitchRow(
                    icon = Icons.Filled.Bolt,
                    label = if (isTr) "Titreşim" else "Haptics",
                    checked = state.hapticsEnabled,
                    onToggle = onToggleHaptics
                )
                SettingSwitchRow(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    label = if (isTr) "Eko Performans Modu" else "Eco Performance Mode",
                    checked = state.ecoMode,
                    onToggle = onToggleEcoMode
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(if (isTr) "Dil / Language" else "Language", style = MaterialTheme.typography.labelMedium, color = SlateMuted)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("en" to "English", "tr" to "Türkçe").forEach { (code, name) ->
                        val active = state.languageCode == code
                        Surface(
                            onClick = { onChangeLanguage(code) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmeraldCash else NavySurfaceElevated,
                            border = BorderStroke(1.dp, if (active) EmeraldCashBright else NavyBorder),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(name, color = if (active) NavyDeep else OffWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavySurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isTr) "Kayıt Durumu: Yerel Kayıt Aktif" else "Save Status: Local Save Active",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldCashBright
                        )
                        Text(
                            text = if (isTr) "Çevrimdışı Room veritabanı kullanılıyor. Bulut yedekleme mimarisi hazır."
                            else "Stored safely offline with Room. Cloud Save port ready for Play Games.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                if (!confirmReset) {
                    TextButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text(if (isTr) "İlerlemeyi Sıfırla" else "Reset Progress", color = CoralDanger)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isTr) "Emin misin?" else "Are you sure?", style = MaterialTheme.typography.labelMedium, color = CoralDanger)
                        Button(
                            onClick = onResetProgress,
                            colors = ButtonDefaults.buttonColors(containerColor = CoralDanger, contentColor = OffWhite)
                        ) {
                            Text(if (isTr) "Sıfırla" else "Reset")
                        }
                        TextButton(onClick = { confirmReset = false }) {
                            Text(if (isTr) "Vazgeç" else "No", color = SlateMuted)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash, contentColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (isTr) "Tamam" else "Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = EmeraldCashBright, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = OffWhite)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(checkedThumbColor = NavyDeep, checkedTrackColor = EmeraldCash)
        )
    }
}
