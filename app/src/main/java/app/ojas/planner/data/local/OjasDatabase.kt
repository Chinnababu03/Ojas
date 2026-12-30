package app.ojas.planner.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface OjasDao {
    // Schedule
    @Query("SELECT * FROM schedule_items ORDER BY date ASC, time ASC")
    fun observeSchedule(): Flow<List<ScheduleEntity>>
    @Upsert suspend fun upsertSchedule(item: ScheduleEntity)
    @Query("DELETE FROM schedule_items WHERE id = :id") suspend fun deleteSchedule(id: String)

    // Priority Tasks
    @Query("SELECT * FROM priority_tasks ORDER BY date ASC")
    fun observePriorityTasks(): Flow<List<PriorityTaskEntity>>
    @Upsert suspend fun upsertPriorityTask(item: PriorityTaskEntity)
    @Query("DELETE FROM priority_tasks WHERE id = :id") suspend fun deletePriorityTask(id: String)

    // Habits
    @Query("SELECT * FROM habits")
    fun observeHabits(): Flow<List<HabitEntity>>
    @Upsert suspend fun upsertHabit(item: HabitEntity)
    @Query("DELETE FROM habits WHERE id = :id") suspend fun deleteHabit(id: String)

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY completed ASC, dueDate ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>
    @Upsert suspend fun upsertReminder(item: ReminderEntity)
    @Query("DELETE FROM reminders WHERE id = :id") suspend fun deleteReminder(id: String)

    // Calendar Events
    @Query("SELECT * FROM calendar_events ORDER BY date ASC, time ASC")
    fun observeEvents(): Flow<List<CalendarEventEntity>>
    @Upsert suspend fun upsertEvent(item: CalendarEventEntity)
    @Query("DELETE FROM calendar_events WHERE id = :id") suspend fun deleteEvent(id: String)

    // Care Steps & Products
    @Query("SELECT * FROM care_steps")
    fun observeCareSteps(): Flow<List<CareStepEntity>>
    @Upsert suspend fun upsertCareStep(item: CareStepEntity)
    @Query("DELETE FROM care_steps WHERE id = :id") suspend fun deleteCareStep(id: String)

    @Query("SELECT * FROM care_products")
    fun observeCareProducts(): Flow<List<CareProductEntity>>
    @Upsert suspend fun upsertCareProduct(item: CareProductEntity)
    @Query("DELETE FROM care_products WHERE id = :id") suspend fun deleteCareProduct(id: String)

    // Groceries & Pantry
    @Query("SELECT * FROM groceries ORDER BY checked ASC, expiryDate ASC")
    fun observeGroceries(): Flow<List<GroceryEntity>>
    @Upsert suspend fun upsertGrocery(item: GroceryEntity)
    @Query("DELETE FROM groceries WHERE id = :id") suspend fun deleteGrocery(id: String)

    // Finance & Bills
    @Query("SELECT * FROM finance_entries ORDER BY date DESC")
    fun observeFinance(): Flow<List<FinanceEntity>>
    @Upsert suspend fun upsertFinance(item: FinanceEntity)
    @Query("DELETE FROM finance_entries WHERE id = :id") suspend fun deleteFinance(id: String)

    @Query("SELECT * FROM recurring_bills ORDER BY dueDay ASC")
    fun observeBills(): Flow<List<RecurringBillEntity>>
    @Upsert suspend fun upsertBill(item: RecurringBillEntity)
    @Query("DELETE FROM recurring_bills WHERE id = :id") suspend fun deleteBill(id: String)

    // Future Letters, Photo Moments, Wishes, Notes
    @Query("SELECT * FROM future_letters ORDER BY unlockDate ASC")
    fun observeLetters(): Flow<List<FutureLetterEntity>>
    @Upsert suspend fun upsertLetter(item: FutureLetterEntity)
    @Query("DELETE FROM future_letters WHERE id = :id") suspend fun deleteLetter(id: String)

    @Query("SELECT * FROM photo_moments ORDER BY date DESC")
    fun observeMoments(): Flow<List<PhotoMomentEntity>>
    @Upsert suspend fun upsertMoment(item: PhotoMomentEntity)
    @Query("DELETE FROM photo_moments WHERE id = :id") suspend fun deleteMoment(id: String)

    @Query("SELECT * FROM wishes")
    fun observeWishes(): Flow<List<WishEntity>>
    @Upsert suspend fun upsertWish(item: WishEntity)
    @Query("DELETE FROM wishes WHERE id = :id") suspend fun deleteWish(id: String)

    @Query("SELECT * FROM quick_notes ORDER BY pinned DESC, updatedDate DESC")
    fun observeNotes(): Flow<List<QuickNoteEntity>>
    @Upsert suspend fun upsertNote(item: QuickNoteEntity)
    @Query("DELETE FROM quick_notes WHERE id = :id") suspend fun deleteNote(id: String)

    // Life Wheel & Trips
    @Query("SELECT * FROM life_wheel_snapshots ORDER BY date ASC")
    fun observeLifeWheel(): Flow<List<LifeWheelEntity>>
    @Upsert suspend fun upsertLifeWheel(item: LifeWheelEntity)

    @Query("SELECT * FROM trips")
    fun observeTrips(): Flow<List<TripEntity>>
    @Upsert suspend fun upsertTrip(item: TripEntity)
    @Query("DELETE FROM trips WHERE id = :id") suspend fun deleteTrip(id: String)

    // Fitness: Workouts & Food Logs
    @Query("SELECT * FROM workouts ORDER BY date DESC, id DESC")
    fun observeWorkouts(): Flow<List<WorkoutEntity>>
    @Upsert suspend fun upsertWorkout(item: WorkoutEntity)
    @Query("DELETE FROM workouts WHERE id = :id") suspend fun deleteWorkout(id: String)

    @Query("SELECT * FROM food_logs ORDER BY date DESC, id DESC")
    fun observeFoodLogs(): Flow<List<FoodLogEntity>>
    @Upsert suspend fun upsertFoodLog(item: FoodLogEntity)
    @Query("DELETE FROM food_logs WHERE id = :id") suspend fun deleteFoodLog(id: String)

    // Growth Hub: Personal Goals
    @Query("SELECT * FROM personal_goals ORDER BY completed ASC, targetDate ASC")
    fun observeGoals(): Flow<List<PersonalGoalEntity>>
    @Upsert suspend fun upsertGoal(item: PersonalGoalEntity)
    @Query("DELETE FROM personal_goals WHERE id = :id") suspend fun deleteGoal(id: String)

    // Daily Check-Ins
    @Query("SELECT * FROM daily_checkins ORDER BY date DESC")
    fun observeCheckIns(): Flow<List<DailyCheckInEntity>>
    @Upsert suspend fun upsertCheckIn(item: DailyCheckInEntity)
}

@Database(
    entities = [
        ScheduleEntity::class,
        PriorityTaskEntity::class,
        HabitEntity::class,
        ReminderEntity::class,
        CalendarEventEntity::class,
        CareStepEntity::class,
        CareProductEntity::class,
        GroceryEntity::class,
        FinanceEntity::class,
        RecurringBillEntity::class,
        FutureLetterEntity::class,
        PhotoMomentEntity::class,
        WishEntity::class,
        QuickNoteEntity::class,
        LifeWheelEntity::class,
        TripEntity::class,
        WorkoutEntity::class,
        FoodLogEntity::class,
        PersonalGoalEntity::class,
        DailyCheckInEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class OjasDatabase : RoomDatabase() {
    abstract fun dao(): OjasDao

    companion object {
        /** Lossless v1 -> v2 schema upgrade preserving all local user data on-device. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN category TEXT NOT NULL DEFAULT 'Daily'")
                db.execSQL("ALTER TABLE habits ADD COLUMN completedDatesCsv TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE calendar_events ADD COLUMN endTime TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE calendar_events ADD COLUMN allDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE calendar_events ADD COLUMN location TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE calendar_events ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE calendar_events ADD COLUMN category TEXT NOT NULL DEFAULT 'Personal'")
                db.execSQL("ALTER TABLE calendar_events ADD COLUMN reminderMinutes INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE care_products ADD COLUMN brand TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE care_products ADD COLUMN unit TEXT NOT NULL DEFAULT 'ml'")
                db.execSQL("ALTER TABLE care_products ADD COLUMN totalAmount REAL NOT NULL DEFAULT 50.0")
                db.execSQL("ALTER TABLE care_products ADD COLUMN remainingAmount REAL NOT NULL DEFAULT 50.0")
                db.execSQL("ALTER TABLE care_products ADD COLUMN usagePerLog REAL NOT NULL DEFAULT 1.5")
                db.execSQL("ALTER TABLE care_products ADD COLUMN scheduleSlot TEXT NOT NULL DEFAULT 'AM'")
                db.execSQL("ALTER TABLE care_products ADD COLUMN paoMonths INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE daily_checkins ADD COLUMN stepsCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_checkins ADD COLUMN sleepQuality TEXT NOT NULL DEFAULT 'Restful'")
                db.execSQL("ALTER TABLE daily_checkins ADD COLUMN zenMinutes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE photo_moments ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS workouts (
                        id TEXT NOT NULL PRIMARY KEY,
                        date TEXT NOT NULL,
                        muscleGroup TEXT NOT NULL,
                        exercise TEXT NOT NULL,
                        sets INTEGER NOT NULL,
                        reps INTEGER NOT NULL,
                        weightKg REAL NOT NULL,
                        durationMin INTEGER NOT NULL,
                        caloriesBurned INTEGER NOT NULL,
                        notes TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS food_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        date TEXT NOT NULL,
                        mealType TEXT NOT NULL,
                        name TEXT NOT NULL,
                        calories INTEGER NOT NULL,
                        proteinG INTEGER NOT NULL,
                        carbsG INTEGER NOT NULL,
                        fatG INTEGER NOT NULL,
                        serving TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS personal_goals (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        currentValue REAL NOT NULL,
                        targetValue REAL NOT NULL,
                        unit TEXT NOT NULL,
                        targetDate TEXT NOT NULL,
                        completed INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
