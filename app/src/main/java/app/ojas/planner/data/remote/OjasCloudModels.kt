package app.ojas.planner.data.remote

import kotlinx.serialization.Serializable

data class OjasAuthSession(
    val userId: String,
    val email: String,
    val displayName: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochSec: Long,
) {
    fun isExpiredSoon(nowEpochSec: Long): Boolean = expiresAtEpochSec <= nowEpochSec + 60L
}

enum class CloudSyncPhase {
    LOCAL_ONLY,
    IDLE,
    SYNCING,
    SYNCED,
    CONFLICT,
    OFFLINE,
    ERROR,
}

data class CloudSyncStatus(
    val phase: CloudSyncPhase = CloudSyncPhase.LOCAL_ONLY,
    val lastSyncedAt: String? = null,
    val message: String? = null,
)

sealed interface AuthOutcome {
    data class Authenticated(val session: OjasAuthSession) : AuthOutcome
    data class EmailConfirmationSent(val email: String) : AuthOutcome
    data class Failure(val message: String) : AuthOutcome
}

sealed interface CloudPushOutcome {
    data class Success(val updatedAt: String) : CloudPushOutcome
    data class Conflict(val serverUpdatedAt: String?) : CloudPushOutcome
    data object NewerSchema : CloudPushOutcome
    data class Error(val message: String) : CloudPushOutcome
}

sealed interface CloudPullOutcome {
    data class Found(val snapshot: OjasCloudSnapshot, val updatedAt: String) : CloudPullOutcome
    data object Empty : CloudPullOutcome
    data object NewerSchema : CloudPullOutcome
    data class Error(val message: String) : CloudPullOutcome
}

@Serializable
data class OjasCloudSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val displayName: String = "",
    val dailyIntention: String = "",
    val theme: String = "PEARL",
    val surfaceStyle: String = "FROST",
    val backdropMode: String = "AUTO_IST",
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
    val schedule: List<CloudScheduleDto> = emptyList(),
    val priorityTasks: List<CloudPriorityTaskDto> = emptyList(),
    val habits: List<CloudHabitDto> = emptyList(),
    val reminders: List<CloudReminderDto> = emptyList(),
    val events: List<CloudEventDto> = emptyList(),
    val careSteps: List<CloudCareStepDto> = emptyList(),
    val careProducts: List<CloudCareProductDto> = emptyList(),
    val groceries: List<CloudGroceryDto> = emptyList(),
    val finance: List<CloudFinanceDto> = emptyList(),
    val bills: List<CloudBillDto> = emptyList(),
    val letters: List<CloudLetterDto> = emptyList(),
    val moments: List<CloudMomentDto> = emptyList(),
    val wishes: List<CloudWishDto> = emptyList(),
    val notes: List<CloudNoteDto> = emptyList(),
    val lifeWheel: List<CloudLifeWheelDto> = emptyList(),
    val trips: List<CloudTripDto> = emptyList(),
    val workouts: List<CloudWorkoutDto> = emptyList(),
    val foodLogs: List<CloudFoodLogDto> = emptyList(),
    val personalGoals: List<CloudGoalDto> = emptyList(),
    val checkIns: List<CloudCheckInDto> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

@Serializable
data class CloudScheduleDto(val id: String, val date: String, val time: String, val title: String, val subtitle: String = "", val completed: Boolean = false)

@Serializable
data class CloudPriorityTaskDto(val id: String, val date: String, val title: String, val tier: String, val completed: Boolean = false, val sourceAuditArea: String? = null)

@Serializable
data class CloudHabitDto(val id: String, val label: String, val streak: Int = 0, val lastCompletedDate: String = "", val stackAfter: String = "", val category: String = "Daily", val completedDatesCsv: String = "")

@Serializable
data class CloudReminderDto(val id: String, val title: String, val dueDate: String = "", val recurrence: String = "none", val completed: Boolean = false)

@Serializable
data class CloudEventDto(val id: String, val date: String, val time: String = "", val title: String, val recurrence: String = "none", val endTime: String = "", val allDay: Boolean = false, val location: String = "", val notes: String = "", val category: String = "Personal", val reminderMinutes: Int = 0)

@Serializable
data class CloudCareStepDto(val id: String, val groupName: String, val title: String, val note: String = "", val completedDate: String = "")

@Serializable
data class CloudCareProductDto(val id: String, val name: String, val category: String, val expiryDate: String = "", val dosePerDay: Int = 1, val dosesTakenToday: Int = 0, val doseLogDate: String = "", val stockCount: Int? = null, val refillThreshold: Int = 5, val brand: String = "", val unit: String = "ml", val totalAmount: Double = 50.0, val remainingAmount: Double = 50.0, val usagePerLog: Double = 1.5, val scheduleSlot: String = "AM", val paoMonths: Int = 0)

@Serializable
data class CloudGroceryDto(val id: String, val label: String, val quantity: String = "", val category: String = "STAPLES", val checked: Boolean = false, val inPantry: Boolean = false, val expiryDate: String = "")

@Serializable
data class CloudFinanceDto(val id: String, val date: String, val label: String, val amountInr: Double, val isSaving: Boolean = false, val category: String = "OTHER")

@Serializable
data class CloudBillDto(val id: String, val title: String, val category: String = "BILLS", val amountInr: Double, val dueDay: Int = 5, val paidYearMonth: String = "")

@Serializable
data class CloudLetterDto(val id: String, val title: String, val content: String, val writtenAt: String, val unlockDate: String, val sealed: Boolean = true, val openedAt: String? = null)

@Serializable
data class CloudMomentDto(val id: String, val date: String, val caption: String, val imageFileName: String? = null, val mood: String = "OKAY", val favorite: Boolean = false)

@Serializable
data class CloudWishDto(val id: String, val title: String, val category: String = "Growth", val status: String = "SOMEDAY", val targetDate: String = "")

@Serializable
data class CloudNoteDto(val id: String, val title: String, val content: String, val tag: String = "", val pinned: Boolean = false, val updatedDate: String = "")

@Serializable
data class CloudLifeWheelDto(val id: String, val date: String, val scoresCsv: String, val reflection: String = "")

@Serializable
data class CloudTripDto(val id: String, val title: String, val destination: String, val startDate: String = "", val endDate: String = "", val active: Boolean = false, val packingCsv: String = "", val itineraryCsv: String = "")

@Serializable
data class CloudWorkoutDto(val id: String, val date: String, val muscleGroup: String = "Full Body", val exercise: String, val sets: Int = 3, val reps: Int = 10, val weightKg: Double = 0.0, val durationMin: Int = 0, val caloriesBurned: Int = 0, val notes: String = "")

@Serializable
data class CloudFoodLogDto(val id: String, val date: String, val mealType: String = "Lunch", val name: String, val calories: Int, val proteinG: Int = 0, val carbsG: Int = 0, val fatG: Int = 0, val serving: String = "")

@Serializable
data class CloudGoalDto(val id: String, val title: String, val category: String = "Personal", val currentValue: Double = 0.0, val targetValue: Double = 100.0, val unit: String = "%", val targetDate: String = "", val completed: Boolean = false)

@Serializable
data class CloudCheckInDto(val date: String, val hydrationGlasses: Int = 0, val mood: String? = null, val moodNote: String = "", val energy: Int = 0, val sleepHours: Float = 0f, val focusMinutes: Int = 0, val goodThing1: String = "", val goodThing2: String = "", val goodThing3: String = "", val isRestDay: Boolean = false, val stepsCount: Int = 0, val sleepQuality: String = "Restful", val zenMinutes: Int = 0)
