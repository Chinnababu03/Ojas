package app.ojas.planner.domain.model

import kotlinx.serialization.Serializable

enum class OjasThemeId(val displayName: String, val isDark: Boolean) {
    PEARL("Pearl (Light)", false),
    TWILIGHT("Twilight (Dark)", true),
    MEADOW("Meadow", false),
    MONSOON("Monsoon", false),
    SANDALWOOD("Sandalwood", false),
    LOTUS("Lotus", false),
    MATCHA_NIGHT("Matcha Night", true),
}

enum class SurfaceStyle(val label: String) {
    FROST("Frost Glass"),
    PAPER("Solid Paper"),
}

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
    MORNING("Morning skin"),
    NIGHT("Night skin"),
    HAIR("Hair"),
}

enum class GroceryCategory(val label: String) {
    VEGETABLES("Vegetables & Fruits"),
    DAIRY("Dairy & Fresh"),
    STAPLES("Staples & Pulses"),
    HOUSEHOLD("Household"),
    SNACKS("Snacks"),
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
    val hydrationTarget: Int = 8,
    val bottleSizeMl: Int = 250,
    val monthlyIncomeInr: Double = 0.0,
    val savingsTargetInr: Double = 50000.0,
    val noSpendStreak: Int = 0,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val morningDigestTime: String = "08:00",
    val eveningWindDownTime: String = "20:30",
    val quietHours: QuietHours = QuietHours(),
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
    val date: String, // YYYY-MM-DD or "" for Unscheduled Inbox
    val title: String,
    val tier: PriorityTier,
    val completed: Boolean = false,
    val sourceAuditArea: String? = null,
)

data class HabitItem(
    val id: String,
    val label: String,
    val streak: Int = 0,
    val completedToday: Boolean = false,
    val lastCompletedDate: String = "",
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
    val title: String,
    val recurrence: String = "none",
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
    val category: String,
    val expiryDate: String = "",
    val dosePerDay: Int = 0,
    val dosesTakenToday: Int = 0,
    val doseLogDate: String = "",
    val stockCount: Int? = null,
    val refillThreshold: Int = 5,
)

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
    /** Relative filename inside app-private `filesDir/moments/` — image stored separately on disk! */
    val imageFileName: String? = null,
    val mood: MoodOption = MoodOption.OKAY,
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

data class DailyCheckIn(
    val date: String,
    val hydrationGlasses: Int = 0,
    val mood: MoodOption? = null,
    val moodNote: String = "",
    val energy: Int = 0,
    val sleepHours: Float = 0f,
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
