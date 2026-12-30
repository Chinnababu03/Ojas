package app.ojas.planner.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.data.remote.CloudSyncPhase
import app.ojas.planner.domain.model.OjasThemeId
import app.ojas.planner.domain.model.QuietHours
import app.ojas.planner.domain.model.SurfaceStyle
import app.ojas.planner.notifications.OjasNotificationManager
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import app.ojas.planner.ui.theme.OjasLiquidSwitch
import app.ojas.planner.ui.theme.paletteFor

@Composable
fun SettingsScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val context = LocalContext.current
    val s = state.settings
    val session = state.session

    var nameDraft by remember(s.displayName) { mutableStateOf(s.displayName) }
    var intentionDraft by remember(s.dailyIntention) { mutableStateOf(s.dailyIntention) }
    var quietStart by remember(s.quietHours.start) { mutableStateOf(s.quietHours.start) }
    var quietEnd by remember(s.quietHours.end) { mutableStateOf(s.quietHours.end) }
    var notifFeedback by remember { mutableStateOf<String?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            vm.setNotificationsEnabled(true)
            notifFeedback = "Calm Android notifications enabled."
        } else {
            vm.setNotificationsEnabled(false)
            notifFeedback = "Permission denied — tap App Settings to enable anytime."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    "Settings",
                    fontFamily = FontFamily.Serif,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink,
                )
                Text(
                    "Day & Night appearance, cloud auto-sync & notifications",
                    fontSize = 12.sp,
                    color = c.inkMuted,
                )
            }
        }

        // Account & Auto Cloud Sync
        item {
            LiquidGlassCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.CLOUD_SYNC, size = 26.dp)
                        Text("Account & Cloud Sync", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                    }
                    val (badgeText, badgeColor) = when {
                        session == null -> "Offline only" to c.inkMuted
                        state.syncStatus.phase == CloudSyncPhase.SYNCED -> "Auto-synced" to c.successFg
                        state.syncStatus.phase == CloudSyncPhase.SYNCING -> "Syncing…" to c.accent
                        state.syncStatus.phase == CloudSyncPhase.CONFLICT -> "Conflict" to c.warnFg
                        state.syncStatus.phase == CloudSyncPhase.OFFLINE -> "Offline" to c.warnFg
                        state.syncStatus.phase == CloudSyncPhase.ERROR -> "Attention" to c.dangerFg
                        else -> "Connected" to c.accent
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(c.insetWell)
                            .border(1.dp, c.border, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(badgeText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = badgeColor)
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (session == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.insetWell)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OjasLiquidIcon(icon = OjasIcon.CLOUD_SYNC, size = 28.dp, alpha = 0.72f)
                        Column(Modifier.weight(1f)) {
                            Text("Local device storage", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                            Text(
                                "Sign in to auto-sync every module to your cloud database and pull live Finora KPIs.",
                                fontSize = 11.5.sp,
                                color = c.inkMuted,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OjasGlassButton(
                        onClick = { vm.openSignInScreen() },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Sign in or create account", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.insetWell)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(c.accentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            val initial = (s.displayName.ifBlank { session.email }).firstOrNull()?.uppercaseChar()?.toString() ?: "O"
                            Text(initial, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.accent)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.displayName.ifBlank { session.displayName.ifBlank { "Ojas Member" } },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = c.ink,
                            )
                            Text(session.email, fontSize = 11.5.sp, color = c.inkMuted)
                        }
                        OjasLiquidIcon(
                            icon = if (state.syncStatus.phase == CloudSyncPhase.SYNCED) OjasIcon.CLOUD_SYNC else OjasIcon.BALANCE_SYNC,
                            size = 24.dp,
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.syncStatus.message ?: "Every edit saves locally and auto-syncs to your cloud database.",
                        fontSize = 11.5.sp,
                        color = c.inkMuted,
                    )

                    if (state.syncStatus.phase == CloudSyncPhase.CONFLICT) {
                        Spacer(Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(c.warnBg)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OjasLiquidIcon(icon = OjasIcon.EXPIRY_ALERT, size = 20.dp)
                                Text("Sync conflict detected", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = c.warnFg)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OjasGlassButton(
                                    onClick = { vm.pullCloudSnapshot() },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 10.dp),
                                ) {
                                    Text("Use cloud", color = c.onAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                OjasGlassButton(
                                    onClick = { vm.pushCloudSnapshot(force = true) },
                                    primary = false,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 10.dp),
                                ) {
                                    Text("Keep phone", color = c.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasGlassButton(
                            onClick = { vm.pushCloudSnapshot() },
                            loading = state.syncStatus.phase == CloudSyncPhase.SYNCING,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 11.dp),
                        ) {
                            Icon(Icons.Rounded.CloudUpload, null, tint = c.onAccent, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Sync now", color = c.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OjasGlassButton(
                            onClick = { vm.pullCloudSnapshot() },
                            primary = false,
                            enabled = state.syncStatus.phase != CloudSyncPhase.SYNCING,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 11.dp),
                        ) {
                            Icon(Icons.Rounded.CloudDownload, null, tint = c.ink, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Pull cloud", color = c.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    OjasGlassButton(
                        onClick = { vm.signOut() },
                        primary = false,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 10.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = c.dangerFg, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Sign out", color = c.dangerFg, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Day & Night Theme Selector (ONLY 2 Themes)
        item {
            LiquidGlassCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(
                            icon = if (s.theme.isDark) OjasIcon.TWILIGHT_DARK else OjasIcon.PEARL_LIGHT,
                            size = 24.dp,
                        )
                        Text("Appearance", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    }
                    SmallPillButton(
                        label = s.surfaceStyle.label,
                        highlighted = false,
                        onClick = {
                            vm.setSurface(if (s.surfaceStyle == SurfaceStyle.FROST) SurfaceStyle.PAPER else SurfaceStyle.FROST)
                        },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple(OjasThemeId.PEARL, "Day", OjasIcon.PEARL_LIGHT),
                        Triple(OjasThemeId.TWILIGHT, "Night", OjasIcon.TWILIGHT_DARK),
                    ).forEach { (themeId, title, icon) ->
                        val pal = paletteFor(themeId)
                        val active = s.theme == themeId
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(pal.cardPaper)
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) pal.accent else c.border,
                                    shape = RoundedCornerShape(20.dp),
                                )
                                .clickable { vm.setTheme(themeId) }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OjasLiquidIcon(icon = icon, size = 30.dp)
                            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = pal.ink)
                            Text(
                                if (themeId == OjasThemeId.PEARL) "Pearl Frost" else "Twilight Frost",
                                fontSize = 11.sp,
                                color = pal.inkMuted,
                            )
                        }
                    }
                }
            }
        }

        // Profile
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OjasLiquidIcon(icon = OjasIcon.PROFILE, size = 24.dp)
                    Text("Profile", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                }
                Spacer(Modifier.height(10.dp))
                OjasGlassTextField(
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it
                        vm.setDisplayName(it)
                    },
                    label = "Display name",
                    placeholder = "Your name",
                )
                Spacer(Modifier.height(10.dp))
                OjasGlassTextField(
                    value = intentionDraft,
                    onValueChange = {
                        intentionDraft = it
                        vm.setDailyIntention(it)
                    },
                    label = "Daily intention",
                    placeholder = "Take a breath. Today is yours to shape, gently.",
                )
            }
        }

        // Native Android Notifications & Quiet Hours
        item {
            LiquidGlassCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(
                            icon = if (s.notificationsEnabled) OjasIcon.NOTIFICATIONS else OjasIcon.QUIET_MODE,
                            size = 26.dp,
                        )
                        Column {
                            Text("Android Notifications", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            Text(
                                "Quiet Hours: ${s.quietHours.start} – ${s.quietHours.end}",
                                fontSize = 11.5.sp,
                                color = c.inkMuted,
                            )
                        }
                    }
                    OjasLiquidSwitch(
                        checked = s.notificationsEnabled,
                        onCheckedChange = { enable ->
                            if (!enable) {
                                vm.setNotificationsEnabled(false)
                            } else if (OjasNotificationManager.hasPermission(context)) {
                                vm.setNotificationsEnabled(true)
                                notifFeedback = "Daily calm alerts scheduled."
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                vm.setNotificationsEnabled(true)
                            }
                        },
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    OjasGlassTextField(
                        value = quietStart,
                        onValueChange = { quietStart = it.take(5) },
                        label = "Quiet from",
                        placeholder = "22:00",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassTextField(
                        value = quietEnd,
                        onValueChange = { quietEnd = it.take(5) },
                        label = "Until",
                        placeholder = "07:00",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassButton(
                        onClick = {
                            vm.setQuietHours(QuietHours(s.quietHours.enabled, quietStart, quietEnd))
                            notifFeedback = "Quiet hours saved ($quietStart – $quietEnd)."
                        },
                        primary = false,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text("Save", color = c.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OjasGlassButton(
                        onClick = {
                            val sent = vm.sendTestNotification()
                            notifFeedback = if (sent) "Test notification sent!" else "Grant notification permission first."
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 11.dp),
                    ) {
                        OjasLiquidIcon(icon = OjasIcon.NOTIFICATIONS, size = 18.dp)
                        Spacer(Modifier.width(5.dp))
                        Text("Test alert", color = c.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OjasGlassButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            context.startActivity(intent)
                        },
                        primary = false,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 11.dp),
                    ) {
                        Text("App Settings", color = c.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                notifFeedback?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(msg, fontSize = 11.5.sp, color = c.accent)
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Tactile haptics", fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = c.ink)
                        Text("Gentle spring vibration on taps", fontSize = 11.sp, color = c.inkMuted)
                    }
                    OjasLiquidSwitch(checked = s.hapticsEnabled, onCheckedChange = vm::setHapticsEnabled)
                }
            }
        }

        // Export Data
        item {
            LiquidGlassCard {
                Text("Export", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Share a spreadsheet-safe CSV copy of your logged entries anytime.",
                    fontSize = 11.5.sp,
                    color = c.inkMuted,
                )
                Spacer(Modifier.height(12.dp))
                OjasGlassButton(
                    onClick = {
                        val csv = vm.buildFinanceCsv()
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "Ojas Export")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(share, "Share Ojas CSV"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OjasLiquidIcon(icon = OjasIcon.SHARE_QR, size = 18.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Share Finance CSV", color = c.onAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
