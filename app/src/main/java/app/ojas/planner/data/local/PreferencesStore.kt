package app.ojas.planner.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.ojas.planner.domain.model.OjasSettings
import app.ojas.planner.domain.model.OjasThemeId
import app.ojas.planner.domain.model.QuietHours
import app.ojas.planner.domain.model.SurfaceStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ojasDataStore by preferencesDataStore(name = "ojas_preferences")

class PreferencesStore(private val context: Context) {
    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val DAILY_INTENTION = stringPreferencesKey("daily_intention")
        val THEME = stringPreferencesKey("theme")
        val SURFACE = stringPreferencesKey("surface")
        val HYDRATION_TARGET = intPreferencesKey("hydration_target")
        val BOTTLE_ML = intPreferencesKey("bottle_ml")
        val MONTHLY_INCOME = doublePreferencesKey("monthly_income_inr")
        val SAVINGS_TARGET = doublePreferencesKey("savings_target_inr")
        val NO_SPEND_STREAK = intPreferencesKey("no_spend_streak")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val MORNING_TIME = stringPreferencesKey("morning_digest_time")
        val EVENING_TIME = stringPreferencesKey("evening_winddown_time")
        val QUIET_ENABLED = booleanPreferencesKey("quiet_enabled")
        val QUIET_START = stringPreferencesKey("quiet_start")
        val QUIET_END = stringPreferencesKey("quiet_end")
    }

    val settingsFlow: Flow<OjasSettings> = context.ojasDataStore.data.map { p ->
        OjasSettings(
            displayName = p[Keys.DISPLAY_NAME] ?: "",
            dailyIntention = p[Keys.DAILY_INTENTION] ?: "Take a breath. Today is yours to shape, gently.",
            theme = runCatching { OjasThemeId.valueOf(p[Keys.THEME] ?: "PEARL") }.getOrDefault(OjasThemeId.PEARL),
            surfaceStyle = runCatching { SurfaceStyle.valueOf(p[Keys.SURFACE] ?: "FROST") }.getOrDefault(SurfaceStyle.FROST),
            hydrationTarget = (p[Keys.HYDRATION_TARGET] ?: 8).coerceIn(4, 16),
            bottleSizeMl = (p[Keys.BOTTLE_ML] ?: 250).coerceIn(100, 2000),
            monthlyIncomeInr = (p[Keys.MONTHLY_INCOME] ?: 0.0).coerceAtLeast(0.0),
            savingsTargetInr = (p[Keys.SAVINGS_TARGET] ?: 50000.0).coerceAtLeast(1.0),
            noSpendStreak = (p[Keys.NO_SPEND_STREAK] ?: 0).coerceAtLeast(0),
            hapticsEnabled = p[Keys.HAPTICS] ?: true,
            notificationsEnabled = p[Keys.NOTIFICATIONS] ?: false,
            morningDigestTime = p[Keys.MORNING_TIME] ?: "08:00",
            eveningWindDownTime = p[Keys.EVENING_TIME] ?: "20:30",
            quietHours = QuietHours(
                enabled = p[Keys.QUIET_ENABLED] ?: true,
                start = p[Keys.QUIET_START] ?: "22:00",
                end = p[Keys.QUIET_END] ?: "07:00",
            ),
        )
    }

    suspend fun updateSettings(transform: (OjasSettings) -> OjasSettings) {
        context.ojasDataStore.edit { p ->
            val current = OjasSettings(
                displayName = p[Keys.DISPLAY_NAME] ?: "",
                dailyIntention = p[Keys.DAILY_INTENTION] ?: "Take a breath. Today is yours to shape, gently.",
                theme = runCatching { OjasThemeId.valueOf(p[Keys.THEME] ?: "PEARL") }.getOrDefault(OjasThemeId.PEARL),
                surfaceStyle = runCatching { SurfaceStyle.valueOf(p[Keys.SURFACE] ?: "FROST") }.getOrDefault(SurfaceStyle.FROST),
                hydrationTarget = (p[Keys.HYDRATION_TARGET] ?: 8).coerceIn(4, 16),
                bottleSizeMl = (p[Keys.BOTTLE_ML] ?: 250).coerceIn(100, 2000),
                monthlyIncomeInr = (p[Keys.MONTHLY_INCOME] ?: 0.0).coerceAtLeast(0.0),
                savingsTargetInr = (p[Keys.SAVINGS_TARGET] ?: 50000.0).coerceAtLeast(1.0),
                noSpendStreak = (p[Keys.NO_SPEND_STREAK] ?: 0).coerceAtLeast(0),
                hapticsEnabled = p[Keys.HAPTICS] ?: true,
                notificationsEnabled = p[Keys.NOTIFICATIONS] ?: false,
                morningDigestTime = p[Keys.MORNING_TIME] ?: "08:00",
                eveningWindDownTime = p[Keys.EVENING_TIME] ?: "20:30",
                quietHours = QuietHours(
                    enabled = p[Keys.QUIET_ENABLED] ?: true,
                    start = p[Keys.QUIET_START] ?: "22:00",
                    end = p[Keys.QUIET_END] ?: "07:00",
                ),
            )
            val next = transform(current)
            p[Keys.DISPLAY_NAME] = next.displayName.take(40)
            p[Keys.DAILY_INTENTION] = next.dailyIntention.take(140)
            p[Keys.THEME] = next.theme.name
            p[Keys.SURFACE] = next.surfaceStyle.name
            p[Keys.HYDRATION_TARGET] = next.hydrationTarget.coerceIn(4, 16)
            p[Keys.BOTTLE_ML] = next.bottleSizeMl.coerceIn(100, 2000)
            p[Keys.MONTHLY_INCOME] = next.monthlyIncomeInr.coerceAtLeast(0.0)
            p[Keys.SAVINGS_TARGET] = next.savingsTargetInr.coerceAtLeast(1.0)
            p[Keys.NO_SPEND_STREAK] = next.noSpendStreak.coerceAtLeast(0)
            p[Keys.HAPTICS] = next.hapticsEnabled
            p[Keys.NOTIFICATIONS] = next.notificationsEnabled
            p[Keys.MORNING_TIME] = next.morningDigestTime
            p[Keys.EVENING_TIME] = next.eveningWindDownTime
            p[Keys.QUIET_ENABLED] = next.quietHours.enabled
            p[Keys.QUIET_START] = next.quietHours.start
            p[Keys.QUIET_END] = next.quietHours.end
        }
    }
}
