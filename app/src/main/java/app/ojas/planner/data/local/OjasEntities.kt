package app.ojas.planner.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_items")
data class ScheduleEntity(
    @PrimaryKey val id: String,
    val date: String,
    val time: String,
    val title: String,
    val subtitle: String,
    val completed: Boolean,
)

@Entity(tableName = "priority_tasks")
data class PriorityTaskEntity(
    @PrimaryKey val id: String,
    val date: String,
    val title: String,
    val tier: String,
    val completed: Boolean,
    val sourceAuditArea: String?,
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val label: String,
    val streak: Int,
    val lastCompletedDate: String,
    val stackAfter: String,
    val category: String = "Daily",
    val completedDatesCsv: String = "",
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dueDate: String,
    val recurrence: String,
    val completed: Boolean,
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val date: String,
    val time: String,
    val title: String,
    val recurrence: String,
    val endTime: String = "",
    val allDay: Boolean = false,
    val location: String = "",
    val notes: String = "",
    val category: String = "Personal",
    val reminderMinutes: Int = 0,
)

@Entity(tableName = "care_steps")
data class CareStepEntity(
    @PrimaryKey val id: String,
    val groupName: String,
    val title: String,
    val note: String,
    val completedDate: String,
)

@Entity(tableName = "care_products")
data class CareProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val expiryDate: String,
    val dosePerDay: Int,
    val dosesTakenToday: Int,
    val doseLogDate: String,
    val stockCount: Int?,
    val refillThreshold: Int,
    val brand: String = "",
    val unit: String = "ml",
    val totalAmount: Double = 50.0,
    val remainingAmount: Double = 50.0,
    val usagePerLog: Double = 1.5,
    val scheduleSlot: String = "AM",
    val paoMonths: Int = 0,
)

@Entity(tableName = "groceries")
data class GroceryEntity(
    @PrimaryKey val id: String,
    val label: String,
    val quantity: String,
    val category: String,
    val checked: Boolean,
    val inPantry: Boolean,
    val expiryDate: String,
)

@Entity(tableName = "finance_entries")
data class FinanceEntity(
    @PrimaryKey val id: String,
    val date: String,
    val label: String,
    val amountInr: Double,
    val isSaving: Boolean,
    val category: String,
)

@Entity(tableName = "recurring_bills")
data class RecurringBillEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val amountInr: Double,
    val dueDay: Int,
    val paidYearMonth: String,
)

@Entity(tableName = "future_letters")
data class FutureLetterEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val writtenAt: String,
    val unlockDate: String,
    val sealed: Boolean,
    val openedAt: String?,
)

@Entity(tableName = "photo_moments")
data class PhotoMomentEntity(
    @PrimaryKey val id: String,
    val date: String,
    val caption: String,
    val imageFileName: String?,
    val mood: String,
    val favorite: Boolean = false,
)

@Entity(tableName = "wishes")
data class WishEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val status: String,
    val targetDate: String,
)

@Entity(tableName = "quick_notes")
data class QuickNoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val tag: String,
    val pinned: Boolean,
    val updatedDate: String,
)

@Entity(tableName = "life_wheel_snapshots")
data class LifeWheelEntity(
    @PrimaryKey val id: String,
    val date: String,
    val scoresCsv: String,
    val reflection: String,
)

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey val id: String,
    val title: String,
    val destination: String,
    val startDate: String,
    val endDate: String,
    val active: Boolean,
    val packingCsv: String,
    val itineraryCsv: String,
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey val id: String,
    val date: String,
    val muscleGroup: String,
    val exercise: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Double,
    val durationMin: Int,
    val caloriesBurned: Int,
    val notes: String,
)

@Entity(tableName = "food_logs")
data class FoodLogEntity(
    @PrimaryKey val id: String,
    val date: String,
    val mealType: String,
    val name: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val serving: String,
)

@Entity(tableName = "personal_goals")
data class PersonalGoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val currentValue: Double,
    val targetValue: Double,
    val unit: String,
    val targetDate: String,
    val completed: Boolean,
)

@Entity(tableName = "daily_checkins")
data class DailyCheckInEntity(
    @PrimaryKey val date: String,
    val hydrationGlasses: Int,
    val mood: String?,
    val moodNote: String,
    val energy: Int,
    val sleepHours: Float,
    val focusMinutes: Int,
    val goodThing1: String,
    val goodThing2: String,
    val goodThing3: String,
    val isRestDay: Boolean,
    val stepsCount: Int = 0,
    val sleepQuality: String = "Restful",
    val zenMinutes: Int = 0,
)
