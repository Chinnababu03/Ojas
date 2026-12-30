package app.ojas.planner.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.ojas.planner.domain.model.BackdropMode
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
        val BACKDROP_MODE = stringPreferencesKey("backdrop_mode")
        val HYDRATION_TARGET = intPreferencesKey("hydration_target")
        val BOTTLE_ML = intPreferencesKey("bottle_ml")
        val DAILY_STEP_GOAL = intPreferencesKey("daily_step_goal")
        val DAILY_CALORIE_GOAL = intPreferencesKey("daily_calorie_goal")
        val DAILY_PROTEIN_GOAL = intPreferencesKey("daily_protein_goal")
        val MONTHLY_INCOME = doublePreferencesKey("monthly_income_inr")
        val SAVINGS_TARGET = doublePreferencesKey("savings_target_inr")
        val MANUAL_ASSETS = doublePreferencesKey("manual_assets_inr")
        val MANUAL_LIABILITIES = doublePreferencesKey("manual_liabilities_inr")
        val MANUAL_CREDIT_SPEND = doublePreferencesKey("manual_credit_spend_inr")
        val NO_SPEND_STREAK = intPreferencesKey("no_spend_streak")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val MORNING_TIME = stringPreferencesKey("morning_digest_time")
        val EVENING_TIME = stringPreferencesKey("evening_winddown_time")
        val QUIET_ENABLED = booleanPreferencesKey("quiet_enabled")
        val QUIET_START = stringPreferencesKey("quiet_start")
        val QUIET_END = stringPreferencesKey("quiet_end")
        val CACHED_FINORA_JSON = stringPreferencesKey("cached_finora_json")
    }

    private fun readSettings(p: Preferences): OjasSettings = OjasSettings(
        displayName = p[Keys.DISPLAY_NAME] ?: "",
        dailyIntention = p[Keys.DAILY_INTENTION] ?: "Take a breath. Today is yours to shape, gently.",
        theme = OjasThemeId.fromStored(p[Keys.THEME]),
        surfaceStyle = runCatching { SurfaceStyle.valueOf(p[Keys.SURFACE] ?: "FROST") }.getOrDefault(SurfaceStyle.FROST),
        backdropMode = BackdropMode.fromStored(p[Keys.BACKDROP_MODE]),
        hydrationTarget = (p[Keys.HYDRATION_TARGET] ?: 8).coerceIn(4, 16),
        bottleSizeMl = (p[Keys.BOTTLE_ML] ?: 250).coerceIn(100, 2000),
        dailyStepGoal = (p[Keys.DAILY_STEP_GOAL] ?: 8000).coerceIn(1000, 50000),
        dailyCalorieGoal = (p[Keys.DAILY_CALORIE_GOAL] ?: 2000).coerceIn(800, 8000),
        dailyProteinGoalG = (p[Keys.DAILY_PROTEIN_GOAL] ?: 100).coerceIn(20, 400),
        monthlyIncomeInr = (p[Keys.MONTHLY_INCOME] ?: 0.0).coerceAtLeast(0.0),
        savingsTargetInr = (p[Keys.SAVINGS_TARGET] ?: 50000.0).coerceAtLeast(1.0),
        manualAssetsInr = (p[Keys.MANUAL_ASSETS] ?: 0.0).coerceAtLeast(0.0),
        manualLiabilitiesInr = (p[Keys.MANUAL_LIABILITIES] ?: 0.0).coerceAtLeast(0.0),
        manualCreditSpendInr = (p[Keys.MANUAL_CREDIT_SPEND] ?: 0.0).coerceAtLeast(0.0),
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
        cachedFinoraJson = p[Keys.CACHED_FINORA_JSON] ?: "",
    )

    val settingsFlow: Flow<OjasSettings> = context.ojasDataStore.data.map(::readSettings)

    suspend fun updateSettings(transform: (OjasSettings) -> OjasSettings) {
        context.ojasDataStore.edit { p ->
            val next = transform(readSettings(p))
            p[Keys.DISPLAY_NAME] = next.displayName.take(40)
            p[Keys.DAILY_INTENTION] = next.dailyIntention.take(140)
            p[Keys.THEME] = next.theme.name
            p[Keys.SURFACE] = next.surfaceStyle.name
            p[Keys.BACKDROP_MODE] = next.backdropMode.name
            p[Keys.HYDRATION_TARGET] = next.hydrationTarget.coerceIn(4, 16)
            p[Keys.BOTTLE_ML] = next.bottleSizeMl.coerceIn(100, 2000)
            p[Keys.DAILY_STEP_GOAL] = next.dailyStepGoal.coerceIn(1000, 50000)
            p[Keys.DAILY_CALORIE_GOAL] = next.dailyCalorieGoal.coerceIn(800, 8000)
            p[Keys.DAILY_PROTEIN_GOAL] = next.dailyProteinGoalG.coerceIn(20, 400)
            p[Keys.MONTHLY_INCOME] = next.monthlyIncomeInr.coerceAtLeast(0.0)
            p[Keys.SAVINGS_TARGET] = next.savingsTargetInr.coerceAtLeast(1.0)
            p[Keys.MANUAL_ASSETS] = next.manualAssetsInr.coerceAtLeast(0.0)
            p[Keys.MANUAL_LIABILITIES] = next.manualLiabilitiesInr.coerceAtLeast(0.0)
            p[Keys.MANUAL_CREDIT_SPEND] = next.manualCreditSpendInr.coerceAtLeast(0.0)
            p[Keys.NO_SPEND_STREAK] = next.noSpendStreak.coerceAtLeast(0)
            p[Keys.HAPTICS] = next.hapticsEnabled
            p[Keys.NOTIFICATIONS] = next.notificationsEnabled
            p[Keys.MORNING_TIME] = next.morningDigestTime
            p[Keys.EVENING_TIME] = next.eveningWindDownTime
            p[Keys.QUIET_ENABLED] = next.quietHours.enabled
            p[Keys.QUIET_START] = next.quietHours.start
            p[Keys.QUIET_END] = next.quietHours.end
            p[Keys.CACHED_FINORA_JSON] = next.cachedFinoraJson
        }
    }
}
