package app.ojas.planner.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.R
import app.ojas.planner.data.remote.CloudSyncPhase
import app.ojas.planner.domain.model.OjasThemeId
import app.ojas.planner.ui.screens.CalendarScreen
import app.ojas.planner.ui.screens.CareScreen
import app.ojas.planner.ui.screens.GroceriesScreen
import app.ojas.planner.ui.screens.GrowthScreen
import app.ojas.planner.ui.screens.MoneyScreen
import app.ojas.planner.ui.screens.NotebookScreen
import app.ojas.planner.ui.screens.SettingsScreen
import app.ojas.planner.ui.screens.TodayScreen
import app.ojas.planner.ui.screens.UnwindScreen
import app.ojas.planner.ui.screens.WellnessScreen
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasAmbientCanvas

enum class OjasDestination {
    TODAY, CALENDAR, CARE, MONEY,
    WELLNESS, NOTEBOOK, GROCERIES, GROWTH, UNWIND, SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OjasRootShell(
    state: OjasUiState,
    vm: OjasViewModel,
) {
    val c = LocalOjasColors.current
    val haptics = LocalHapticFeedback.current
    var activeRoute by rememberSaveable { mutableStateOf(OjasDestination.TODAY) }
    var moreOpen by rememberSaveable { mutableStateOf(false) }

    fun navigate(dest: OjasDestination) {
        if (state.settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        activeRoute = dest
    }

    OjasAmbientCanvas {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                OjasTopBar(
                    isDark = c.isDark,
                    signedIn = state.session != null,
                    syncPhase = state.syncStatus.phase,
                    onLogoTap = { navigate(OjasDestination.TODAY) },
                    onSyncPillTap = {
                        when {
                            state.session == null -> vm.openSignInScreen()
                            state.syncStatus.phase == CloudSyncPhase.CONFLICT -> navigate(OjasDestination.SETTINGS)
                            else -> vm.pushCloudSnapshot()
                        }
                    },
                    onToggleDark = {
                        vm.setTheme(if (c.isDark) OjasThemeId.PEARL else OjasThemeId.TWILIGHT)
                    },
                    onOpenSettings = { navigate(OjasDestination.SETTINGS) },
                )
            },
            bottomBar = {
                OjasFloatingTabBar(
                    activeRoute = activeRoute,
                    onSelect = ::navigate,
                    onOpenMore = {
                        if (state.settings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        moreOpen = true
                    },
                )
            },
        ) { innerPadding ->
            AnimatedContent(
                targetState = activeRoute,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
                label = "routeTransition",
            ) { route ->
                when (route) {
                    OjasDestination.TODAY -> TodayScreen(state, vm, onNavigate = ::navigate)
                    OjasDestination.CALENDAR -> CalendarScreen(state, vm)
                    OjasDestination.CARE -> CareScreen(state, vm)
                    OjasDestination.MONEY -> MoneyScreen(state, vm)
                    OjasDestination.WELLNESS -> WellnessScreen(state, vm)
                    OjasDestination.NOTEBOOK -> NotebookScreen(state, vm)
                    OjasDestination.GROCERIES -> GroceriesScreen(state, vm)
                    OjasDestination.GROWTH -> GrowthScreen(state, vm)
                    OjasDestination.UNWIND -> UnwindScreen(state, vm)
                    OjasDestination.SETTINGS -> SettingsScreen(state, vm)
                }
            }
        }

        if (moreOpen) {
            ModalBottomSheet(
                onDismissRequest = { moreOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = c.chromeGlass,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            ) {
                MoreHubGrid(
                    onPick = { dest ->
                        moreOpen = false
                        navigate(dest)
                    },
                )
            }
        }
    }
}

@Composable
private fun OjasTopBar(
    isDark: Boolean,
    signedIn: Boolean,
    syncPhase: CloudSyncPhase,
    onLogoTap: () -> Unit,
    onSyncPillTap: () -> Unit,
    onToggleDark: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val c = LocalOjasColors.current
    val (syncLabel, syncIcon, syncTint) = when {
        !signedIn -> Triple("Local", Icons.Rounded.CloudOff, c.inkMuted)
        syncPhase == CloudSyncPhase.SYNCING -> Triple("Syncing", Icons.Rounded.CloudSync, c.accent)
        syncPhase == CloudSyncPhase.SYNCED -> Triple("Synced", Icons.Rounded.CloudDone, c.successFg)
        syncPhase == CloudSyncPhase.CONFLICT -> Triple("Conflict", Icons.Rounded.WarningAmber, c.warnFg)
        syncPhase == CloudSyncPhase.OFFLINE -> Triple("Offline", Icons.Rounded.CloudOff, c.warnFg)
        syncPhase == CloudSyncPhase.ERROR -> Triple("Retry", Icons.Rounded.WarningAmber, c.dangerFg)
        else -> Triple("Sync", Icons.Rounded.CloudSync, c.accent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onLogoTap)
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ojas_icon),
                contentDescription = "Ojas logo",
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, c.specularTop, RoundedCornerShape(10.dp)),
            )
            Text(
                text = "Ojas",
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.ink,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(c.chromeGlass, c.cardGlass)),
                    )
                    .border(1.dp, c.specularTop, CircleShape)
                    .clickable(onClick = onSyncPillTap)
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(syncIcon, contentDescription = syncLabel, tint = syncTint, modifier = Modifier.size(15.dp))
                Text(syncLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(c.chromeGlass, c.cardGlass)))
                    .border(1.dp, c.specularTop, CircleShape)
                    .clickable(onClick = onToggleDark),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = c.ink,
                    modifier = Modifier.size(18.dp),
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(c.chromeGlass, c.cardGlass)))
                    .border(1.dp, c.specularTop, CircleShape)
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = c.ink,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun OjasFloatingTabBar(
    activeRoute: OjasDestination,
    onSelect: (OjasDestination) -> Unit,
    onOpenMore: () -> Unit,
) {
    val c = LocalOjasColors.current
    val tabs = listOf(
        Triple(OjasDestination.TODAY, "Today", Icons.Rounded.Home),
        Triple(OjasDestination.CALENDAR, "Calendar", Icons.Rounded.CalendarMonth),
        Triple(OjasDestination.CARE, "Care", Icons.Rounded.WaterDrop),
        Triple(OjasDestination.MONEY, "Money", Icons.Rounded.AccountBalanceWallet),
    )
    val isMoreActive = activeRoute !in tabs.map { it.first }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(14.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.14f))
                .clip(CircleShape)
                .background(c.chromeGlass)
                .border(1.dp, c.specularTop, CircleShape)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { (dest, label, icon) ->
                TabItem(
                    label = label,
                    icon = icon,
                    active = activeRoute == dest,
                    onClick = { onSelect(dest) },
                )
            }
            TabItem(
                label = "More",
                icon = Icons.Rounded.GridView,
                active = isMoreActive,
                onClick = onOpenMore,
            )
        }
    }
}

@Composable
private fun TabItem(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
) {
    val c = LocalOjasColors.current
    Column(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (active) c.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) c.accent else c.inkMuted,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            color = if (active) c.accent else c.inkMuted,
        )
    }
}

@Composable
private fun MoreHubGrid(onPick: (OjasDestination) -> Unit) {
    val c = LocalOjasColors.current
    val items = listOf(
        Triple(OjasDestination.WELLNESS, "Wellness" to "8-axis wheel, sleep & audit", Icons.Rounded.Favorite),
        Triple(OjasDestination.NOTEBOOK, "Notebook" to "Letters, moments, wishes & notes", Icons.Rounded.AutoStories),
        Triple(OjasDestination.GROCERIES, "Groceries" to "Shopping, pantry & expiry", Icons.Rounded.ShoppingBasket),
        Triple(OjasDestination.GROWTH, "Growth & Trips" to "Rhythm heatmap & journeys", Icons.AutoMirrored.Rounded.TrendingUp),
        Triple(OjasDestination.UNWIND, "Unwind" to "Zen pond, jar & mood weather", Icons.Rounded.Spa),
        Triple(OjasDestination.SETTINGS, "Settings" to "7 themes, sync & Android alerts", Icons.Rounded.Settings),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "All Ojas spaces",
            fontFamily = FontFamily.Serif,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = c.ink,
        )
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { (dest, pair, icon) ->
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onPick(dest) },
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.accentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, contentDescription = pair.first, tint = c.accent, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(pair.first, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                        Text(pair.second, fontSize = 11.sp, color = c.inkMuted, lineHeight = 14.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
