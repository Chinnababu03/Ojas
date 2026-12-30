package app.ojas.planner.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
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
    val density = LocalDensity.current
    val imeOpen = WindowInsets.ime.getBottom(density) > 0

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
                AnimatedVisibility(
                    visible = !imeOpen,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                ) {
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
                }
            },
        ) { innerPadding ->
            AnimatedContent(
                targetState = activeRoute,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
                    .imePadding(),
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
    val (syncLabel, syncIcon) = when {
        !signedIn -> "Local" to OjasIcon.CLOUD_SYNC
        syncPhase == CloudSyncPhase.SYNCING -> "Syncing" to OjasIcon.BALANCE_SYNC
        syncPhase == CloudSyncPhase.SYNCED -> "Synced" to OjasIcon.CLOUD_SYNC
        syncPhase == CloudSyncPhase.CONFLICT -> "Conflict" to OjasIcon.EXPIRY_ALERT
        syncPhase == CloudSyncPhase.OFFLINE -> "Offline" to OjasIcon.QUIET_MODE
        syncPhase == CloudSyncPhase.ERROR -> "Retry" to OjasIcon.EXPIRY_ALERT
        else -> "Sync" to OjasIcon.CLOUD_SYNC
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
                    .background(Brush.verticalGradient(listOf(c.chromeGlass, c.cardGlass)))
                    .border(1.dp, c.specularTop, CircleShape)
                    .clickable(onClick = onSyncPillTap)
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                OjasLiquidIcon(
                    icon = syncIcon,
                    size = 20.dp,
                    alpha = if (signedIn) 1f else 0.72f,
                )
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
                OjasLiquidIcon(
                    icon = if (isDark) OjasIcon.PEARL_LIGHT else OjasIcon.TWILIGHT_DARK,
                    size = 24.dp,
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
                OjasLiquidIcon(icon = OjasIcon.SETTINGS, size = 24.dp)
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
        Triple(OjasDestination.TODAY, "Today", OjasIcon.TODAY),
        Triple(OjasDestination.CALENDAR, "Calendar", OjasIcon.CALENDAR),
        Triple(OjasDestination.CARE, "Care", OjasIcon.CARE),
        Triple(OjasDestination.MONEY, "Money", OjasIcon.MONEY),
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
                .shadow(16.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.16f))
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(c.chromeGlass, c.cardGlass)))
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
                icon = OjasIcon.MORE_HUB,
                active = isMoreActive,
                onClick = onOpenMore,
            )
        }
    }
}

@Composable
private fun TabItem(
    label: String,
    icon: OjasIcon,
    active: Boolean,
    onClick: () -> Unit,
) {
    val c = LocalOjasColors.current
    val scale by animateFloatAsState(
        targetValue = if (active) 1.08f else 0.96f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "tabIconScale",
    )

    Column(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (active) c.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        OjasLiquidIcon(
            icon = icon,
            size = 24.dp,
            alpha = if (active) 1f else 0.74f,
            modifier = Modifier.scale(scale),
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
        Triple(OjasDestination.WELLNESS, "Fitness & Health" to "Steps, gym, food & sleep", OjasIcon.LIFE_BALANCE),
        Triple(OjasDestination.NOTEBOOK, "Notebook" to "Letters, moments, wishes & notes", OjasIcon.SEALED_LETTER),
        Triple(OjasDestination.GROCERIES, "Groceries" to "Categories, pantry & expiry", OjasIcon.SHOPPING_BASKET),
        Triple(OjasDestination.GROWTH, "Growth & Trips" to "Goals, rhythm & packing", OjasIcon.CALM_FOREST),
        Triple(OjasDestination.UNWIND, "Zen & Breathe" to "4-7-8 breath, pond & gratitude", OjasIcon.ZEN_RIPPLE_POND),
        Triple(OjasDestination.SETTINGS, "Settings" to "Day/Night theme, sync & alerts", OjasIcon.SETTINGS),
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
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.insetWell)
                                .border(1.dp, c.specularTop.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            OjasLiquidIcon(icon = icon, size = 28.dp)
                        }
                        Spacer(Modifier.height(9.dp))
                        Text(pair.first, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                        Text(pair.second, fontSize = 11.sp, color = c.inkMuted, lineHeight = 14.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
