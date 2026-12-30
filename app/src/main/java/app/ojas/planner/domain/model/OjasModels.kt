package app.ojas.planner.domain.model

import kotlinx.serialization.Serializable

enum class OjasThemeId(val displayName: String, val isDark: Boolean) {
    PEARL("Day · Pearl", false),
    TWILIGHT("Night · Twilight", true);

    companion object {
        fun fromStored(raw: String?): OjasThemeId = when (raw?.uppercase()) {
            "TWILIGHT", "MATCHA_NIGHT", "NIGHT", "DARK" -> TWILIGHT
            else -> PEARL
        }
    }
}

enum class SurfaceStyle(val label: String) {
    FROST("Frost Glass"),
    PAPER("Solid Paper"),
}

enum class BackdropMode(val label: String) {
    AUTO_IST("Auto IST"),
    SUNRISE("Sunrise"),
    CLEAR_SKY("Clear Sky"),
    GOLDEN_DUSK("Golden Dusk"),
    STARLIGHT("Starlight"),
    AURORA("Aurora");

    companion object {
        fun fromStored(raw: String?): BackdropMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: AUTO_IST
    }
}

enum class MoneyRangeFilter(val label: String, val rpcKey: String) {
    CURRENT_MONTH("This Month", "current_month"),
    LAST_MONTH("Last Month", "last_month"),
    SIX_MONTHS("6M", "6m"),
    TWELVE_MONTHS("12M", "12m"),
    ALL("All", "all"),
}

@Serializable
data class FinoraKpiReport(
    val linked: Boolean = false,
    val range: String = "current_month",
    val netWorthInr: Double = 0.0,
    val assetsInr: Double = 0.0,
    val liabilitiesInr: Double = 0.0,
    val incomeInr: Double = 0.0,
    val totalExpenseInr: Double = 0.0,
    val savingsInr: Double = 0.0,
    val savingsRatePct: Double = 0.0,
    val creditSpendsInr: Double = 0.0,
    val creditLimitInr: Double = 0.0,
    val creditUtilizationPct: Double = 0.0,
    val syncedAtIso: String = "",
)

enum class MoodOption(val label: String) {
    ROUGH("Heavy"),
    LOW("Low"),
    OKAY("Okay"),
    GOOD("Good"),
    GREAT("Bright"),
}

enum class LifeWheelArea(val label: String) {
    GROWTH("Growth"),
    HEALTH("Health"),
    MIND("Mind"),
    WORK("Work"),
    MONEY("Money"),
    PEOPLE("People"),
    HOME("Home"),
    ADVENTURE("Adventure"),
}

enum class PriorityTier { TOP3, ALSO }

enum class WishStatus(val label: String) {
    SOMEDAY("Someday"),
    PLANNED("Planned"),
    FULFILLED("Fulfilled"),
}

enum class CareGroup(val label: String) {
    MORNING("Morning Routine"),
    NIGHT("Night Routine"),
    HAIR("Hair & Scalp"),
}

enum class GroceryCategory(val label: String) {
    VEGETABLES("Fresh Produce"),
    DAIRY("Dairy & Cold"),
    STAPLES("Staples & Pantry"),
    SNACKS("Snacks & Drinks"),
    HOUSEHOLD("Household & Care"),
}

enum class MoneyCategory(val label: String, val colorHex: Long) {
    GROCERIES("Groceries", 0xFF5C9164),
    RENT("Rent", 0xFF3B82B6),
    TRAVEL("Commute & Travel", 0xFFD98A4E),
    BILLS("Bills & EMI", 0xFF8565B8),
    DINING("Dining & Fun", 0xFFD9A441),
    CLOTHES("Shopping & Care", 0xFFCF6F94),
    OTHER("Other", 0xFF7B808C),
}

data class QuietHours(
    val enabled: Boolean = true,
    val start: String = "22:00",
    val end: String = "07:00",
)

data class OjasSettings(
    val displayName: String = "",
    val dailyIntention: String = "Take a breath. Today is yours to shape, gently.",
    val theme: OjasThemeId = OjasThemeId.PEARL,
    val surfaceStyle: SurfaceStyle = SurfaceStyle.FROST,
    val backdropMode: BackdropMode = BackdropMode.AUTO_IST,
    val hydrationTarget: Int = 8,
    val bottleSizeMl: Int = 250,
    val dailyStepGoal: Int = 8000,
    val dailyCalorieGoal: Int = 2000,
    val dailyProteinGoalG: Int = 100,
    val monthlyIncomeInr: Double = 0.0,
    val savingsTargetInr: Double = 50000.0,
    val manualAssetsInr: Double = 0.0,
    val manualLiabilitiesInr: Double = 0.0,
    val manualCreditSpendInr: Double = 0.0,
    val noSpendStreak: Int = 0,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val morningDigestTime: String = "08:00",
    val eveningWindDownTime: String = "20:30",
    val quietHours: QuietHours = QuietHours(),
    val cachedFinoraJson: String = "",
)

data class ScheduleItem(
    val id: String,
    val date: String,
    val time: String,
    val title: String,
    val subtitle: String = "",
    val completed: Boolean = false,
)

data class PriorityTask(
    val id: String,
    val date: String,
    val title: String,
    val tier: PriorityTier,
    val completed: Boolean = false,
    val sourceAuditArea: String? = null,
)

data class HabitItem(
    val id: String,
    val label: String,
    val category: String = "Daily",
    val streak: Int = 0,
    val completedToday: Boolean = false,
    val lastCompletedDate: String = "",
    val completedDates: Set<String> = emptySet(),
    val stackAfter: String = "",
)

data class ReminderItem(
    val id: String,
    val title: String,
    val dueDate: String = "",
    val recurrence: String = "none",
    val completed: Boolean = false,
)

data class CalendarEventItem(
    val id: String,
    val date: String,
    val time: String = "",
    val endTime: String = "",
    val allDay: Boolean = false,
    val title: String,
    val location: String = "",
    val notes: String = "",
    val category: String = "Personal",
    val recurrence: String = "none",
    val reminderMinutes: Int = 0,
)

data class CareStep(
    val id: String,
    val group: CareGroup,
    val title: String,
    val note: String = "",
    val completedDate: String = "",
)

data class CareProduct(
    val id: String,
    val name: String,
    val brand: String = "",
    val category: String,
    val unit: String = "ml",
    val totalAmount: Double = 50.0,
    val remainingAmount: Double = 50.0,
    val usagePerLog: Double = 1.5,
    val scheduleSlot: String = "AM",
    val expiryDate: String = "",
    val paoMonths: Int = 0,
    val dosePerDay: Int = 1,
    val dosesTakenToday: Int = 0,
    val doseLogDate: String = "",
) {
    val remainingFraction: Float
        get() = if (totalAmount <= 0.0) 0f else (remainingAmount / totalAmount).toFloat().coerceIn(0f, 1f)

    val isLowStock: Boolean
        get() = totalAmount > 0.0 && remainingFraction <= 0.15f

    companion object {
        val UNITS = listOf("ml", "L", "g", "tablets", "caps", "drops", "pcs")
        val SCHEDULES = listOf("AM", "PM", "AM & PM", "Weekly", "As needed")

        fun defaultUsageFor(unit: String): Double = when (unit.lowercase()) {
            "ml" -> 1.5
            "l" -> 0.05
            "g" -> 2.0
            "drops" -> 3.0
            else -> 1.0
        }

        fun defaultTotalFor(unit: String): Double = when (unit.lowercase()) {
            "ml" -> 50.0
            "l" -> 1.0
            "g" -> 50.0
            "tablets", "caps" -> 30.0
            "drops" -> 120.0
            else -> 10.0
        }

        fun formatAmount(value: Double, unit: String): String {
            val formatted = if (value % 1.0 == 0.0) value.toLong().toString() else "%.1f".format(value)
            return "$formatted $unit"
        }
    }
}

data class GroceryItem(
    val id: String,
    val label: String,
    val quantity: String = "",
    val category: GroceryCategory = GroceryCategory.STAPLES,
    val checked: Boolean = false,
    val inPantry: Boolean = false,
    val expiryDate: String = "",
)

data class FinanceEntry(
    val id: String,
    val date: String,
    val label: String,
    val amountInr: Double,
    val isSaving: Boolean = false,
    val category: MoneyCategory = MoneyCategory.OTHER,
)

data class RecurringBill(
    val id: String,
    val title: String,
    val category: MoneyCategory = MoneyCategory.BILLS,
    val amountInr: Double,
    val dueDay: Int = 5,
    val paidYearMonth: String = "",
)

data class FutureLetter(
    val id: String,
    val title: String,
    val content: String,
    val writtenAt: String,
    val unlockDate: String,
    val sealed: Boolean = true,
    val openedAt: String? = null,
)

data class PhotoMoment(
    val id: String,
    val date: String,
    val caption: String,
    val imageFileName: String? = null,
    val mood: MoodOption = MoodOption.OKAY,
    val favorite: Boolean = false,
)

data class WishItem(
    val id: String,
    val title: String,
    val category: String = "Growth",
    val status: WishStatus = WishStatus.SOMEDAY,
    val targetDate: String = "",
)

data class QuickNote(
    val id: String,
    val title: String,
    val content: String,
    val tag: String = "",
    val pinned: Boolean = false,
    val updatedDate: String = "",
)

data class LifeWheelSnapshot(
    val id: String,
    val date: String,
    val scores: Map<LifeWheelArea, Int>,
    val reflection: String = "",
)

data class TripRecord(
    val id: String,
    val title: String,
    val destination: String,
    val startDate: String = "",
    val endDate: String = "",
    val active: Boolean = false,
    val packingCsv: String = "",
    val itineraryCsv: String = "",
)

data class WorkoutEntry(
    val id: String,
    val date: String,
    val muscleGroup: String = "Full Body",
    val exercise: String,
    val sets: Int = 3,
    val reps: Int = 10,
    val weightKg: Double = 0.0,
    val durationMin: Int = 0,
    val caloriesBurned: Int = 0,
    val notes: String = "",
)

data class FoodLogEntry(
    val id: String,
    val date: String,
    val mealType: String = "Lunch",
    val name: String,
    val calories: Int,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val serving: String = "",
)

data class PersonalGoal(
    val id: String,
    val title: String,
    val category: String = "Personal",
    val currentValue: Double = 0.0,
    val targetValue: Double = 100.0,
    val unit: String = "%",
    val targetDate: String = "",
    val completed: Boolean = false,
) {
    val progressFraction: Float
        get() = if (targetValue <= 0.0) 0f else (currentValue / targetValue).toFloat().coerceIn(0f, 1f)
}

data class DailyCheckIn(
    val date: String,
    val hydrationGlasses: Int = 0,
    val mood: MoodOption? = null,
    val moodNote: String = "",
    val energy: Int = 0,
    val sleepHours: Float = 0f,
    val sleepQuality: String = "Restful",
    val stepsCount: Int = 0,
    val zenMinutes: Int = 0,
    val focusMinutes: Int = 0,
    val goodThing1: String = "",
    val goodThing2: String = "",
    val goodThing3: String = "",
    val isRestDay: Boolean = false,
)

data class DayPillarStat(
    val label: String,
    val done: Int,
    val total: Int,
    val colorHex: Long,
) {
    val ratio: Float get() = if (total <= 0) 0f else (done.toFloat() / total).coerceIn(0f, 1f)
}
