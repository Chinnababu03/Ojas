package app.ojas.planner.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import app.ojas.planner.OjasApp
import app.ojas.planner.data.local.CalendarEventEntity
import app.ojas.planner.data.local.CareProductEntity
import app.ojas.planner.data.local.CareStepEntity
import app.ojas.planner.data.local.DailyCheckInEntity
import app.ojas.planner.data.local.FinanceEntity
import app.ojas.planner.data.local.FoodLogEntity
import app.ojas.planner.data.local.FutureLetterEntity
import app.ojas.planner.data.local.GroceryEntity
import app.ojas.planner.data.local.HabitEntity
import app.ojas.planner.data.local.LifeWheelEntity
import app.ojas.planner.data.local.PersonalGoalEntity
import app.ojas.planner.data.local.PhotoMomentEntity
import app.ojas.planner.data.local.PriorityTaskEntity
import app.ojas.planner.data.local.QuickNoteEntity
import app.ojas.planner.data.local.RecurringBillEntity
import app.ojas.planner.data.local.ReminderEntity
import app.ojas.planner.data.local.ScheduleEntity
import app.ojas.planner.data.local.TripEntity
import app.ojas.planner.data.local.WishEntity
import app.ojas.planner.data.local.WorkoutEntity
import app.ojas.planner.data.remote.AuthOutcome
import app.ojas.planner.data.remote.CloudBillDto
import app.ojas.planner.data.remote.CloudCareProductDto
import app.ojas.planner.data.remote.CloudCareStepDto
import app.ojas.planner.data.remote.CloudCheckInDto
import app.ojas.planner.data.remote.CloudEventDto
import app.ojas.planner.data.remote.CloudFinanceDto
import app.ojas.planner.data.remote.CloudFoodLogDto
import app.ojas.planner.data.remote.CloudGoalDto
import app.ojas.planner.data.remote.CloudGroceryDto
import app.ojas.planner.data.remote.CloudHabitDto
import app.ojas.planner.data.remote.CloudLetterDto
import app.ojas.planner.data.remote.CloudLifeWheelDto
import app.ojas.planner.data.remote.CloudMomentDto
import app.ojas.planner.data.remote.CloudNoteDto
import app.ojas.planner.data.remote.CloudPriorityTaskDto
import app.ojas.planner.data.remote.CloudPullOutcome
import app.ojas.planner.data.remote.CloudPushOutcome
import app.ojas.planner.data.remote.CloudReminderDto
import app.ojas.planner.data.remote.CloudScheduleDto
import app.ojas.planner.data.remote.CloudSyncPhase
import app.ojas.planner.data.remote.CloudSyncStatus
import app.ojas.planner.data.remote.CloudTripDto
import app.ojas.planner.data.remote.CloudWishDto
import app.ojas.planner.data.remote.CloudWorkoutDto
import app.ojas.planner.data.remote.OjasAuthSession
import app.ojas.planner.data.remote.OjasCloudSnapshot
import app.ojas.planner.domain.model.BackdropMode
import app.ojas.planner.domain.model.CalendarEventItem
import app.ojas.planner.domain.model.CareGroup
import app.ojas.planner.domain.model.CareProduct
import app.ojas.planner.domain.model.CareStep
import app.ojas.planner.domain.model.DailyCheckIn
import app.ojas.planner.domain.model.DayPillarStat
import app.ojas.planner.domain.model.FinanceEntry
import app.ojas.planner.domain.model.FinoraKpiReport
import app.ojas.planner.domain.model.FoodLogEntry
import app.ojas.planner.domain.model.FutureLetter
import app.ojas.planner.domain.model.GroceryCategory
import app.ojas.planner.domain.model.GroceryItem
import app.ojas.planner.domain.model.HabitItem
import app.ojas.planner.domain.model.LifeWheelArea
import app.ojas.planner.domain.model.LifeWheelSnapshot
import app.ojas.planner.domain.model.MoneyCategory
import app.ojas.planner.domain.model.MoneyRangeFilter
import app.ojas.planner.domain.model.MoodOption
import app.ojas.planner.domain.model.OjasSettings
import app.ojas.planner.domain.model.OjasThemeId
import app.ojas.planner.domain.model.PersonalGoal
import app.ojas.planner.domain.model.PhotoMoment
import app.ojas.planner.domain.model.PriorityTask
import app.ojas.planner.domain.model.PriorityTier
import app.ojas.planner.domain.model.QuickNote
import app.ojas.planner.domain.model.QuietHours
import app.ojas.planner.domain.model.RecurringBill
import app.ojas.planner.domain.model.ReminderItem
import app.ojas.planner.domain.model.ScheduleItem
import app.ojas.planner.domain.model.SurfaceStyle
import app.ojas.planner.domain.model.TripRecord
import app.ojas.planner.domain.model.WishItem
import app.ojas.planner.domain.model.WishStatus
import app.ojas.planner.domain.model.WorkoutEntry
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.notifications.OjasNotificationManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class OjasUiState(
    val todayIso: String = IndianFormat.todayIso(),
    val selectedDateIso: String = IndianFormat.todayIso(),
    val settings: OjasSettings = OjasSettings(),
    val session: OjasAuthSession? = null,
    val guestMode: Boolean = false,
    val authBusy: Boolean = false,
    val authError: String? = null,
    val authPendingVerificationEmail: String? = null,
    val syncStatus: CloudSyncStatus = CloudSyncStatus(),
    val moneyRange: MoneyRangeFilter = MoneyRangeFilter.CURRENT_MONTH,
    val finoraKpis: FinoraKpiReport? = null,
    val finoraLoading: Boolean = false,
    val finoraMessage: String? = null,
    val schedule: List<ScheduleItem> = emptyList(),
    val priorityTasks: List<PriorityTask> = emptyList(),
    val habits: List<HabitItem> = emptyList(),
    val reminders: List<ReminderItem> = emptyList(),
    val events: List<CalendarEventItem> = emptyList(),
    val careSteps: List<CareStep> = emptyList(),
    val careProducts: List<CareProduct> = emptyList(),
    val groceries: List<GroceryItem> = emptyList(),
    val finance: List<FinanceEntry> = emptyList(),
    val bills: List<RecurringBill> = emptyList(),
    val letters: List<FutureLetter> = emptyList(),
    val moments: List<PhotoMoment> = emptyList(),
    val wishes: List<WishItem> = emptyList(),
    val notes: List<QuickNote> = emptyList(),
    val lifeWheel: List<LifeWheelSnapshot> = emptyList(),
    val trips: List<TripRecord> = emptyList(),
    val workouts: List<WorkoutEntry> = emptyList(),
    val foodLogs: List<FoodLogEntry> = emptyList(),
    val personalGoals: List<PersonalGoal> = emptyList(),
    val checkIns: Map<String, DailyCheckIn> = emptyMap(),
) {
    val showAuthGate: Boolean get() = session == null && !guestMode

    val activeCheckIn: DailyCheckIn
        get() = checkIns[selectedDateIso] ?: DailyCheckIn(date = selectedDateIso)

    fun dayPillars(dateIso: String = selectedDateIso): List<DayPillarStat> {
        val daySch = schedule.filter { it.date == dateIso }
        val careDone = careSteps.count { it.completedDate == dateIso }
        val dayTasks = priorityTasks.filter { it.date == dateIso }
        val habitDone = habits.count { dateIso in it.completedDates || it.lastCompletedDate == dateIso }
        return listOf(
            DayPillarStat("Schedule", daySch.count { it.completed }, daySch.size, 0xFF007AFF),
            DayPillarStat("Care", careDone, careSteps.size, 0xFFD97757),
            DayPillarStat("Priorities", dayTasks.count { it.completed }, dayTasks.size, 0xFF228FA3),
            DayPillarStat("Habits", habitDone, habits.size, 0xFF516D40),
        )
    }

    fun dayPercent(dateIso: String = selectedDateIso): Int {
        val stats = dayPillars(dateIso)
        val total = stats.sumOf { it.total }
        if (total == 0) return 0
        val done = stats.sumOf { it.done }
        return ((done.toFloat() / total) * 100f).toInt().coerceIn(0, 100)
    }
}

class OjasViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as OjasApp
    private val db = app.database
    private val dao = db.dao()
    private val prefs = app.preferences
    private val images = app.imageStore
    private val authStore = app.authStore
    private val cloud = app.cloudClient
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val selectedDate = MutableStateFlow(IndianFormat.todayIso())
    private val authUi = MutableStateFlow(AuthUiMeta())
    private val syncStatusFlow = MutableStateFlow(CloudSyncStatus())
    private val finoraUi = MutableStateFlow(FinoraUiMeta())
    private var autoSyncJob: Job? = null

    private val coreFlow = combine(
        dao.observeSchedule(),
        dao.observePriorityTasks(),
        dao.observeHabits(),
        dao.observeReminders(),
        dao.observeEvents(),
    ) { sch, pt, hab, rem, ev -> CoreBundle(sch, pt, hab, rem, ev) }

    private val lifeFlow = combine(
        dao.observeCareSteps(),
        dao.observeCareProducts(),
        dao.observeGroceries(),
        dao.observeFinance(),
        dao.observeBills(),
    ) { steps, prods, groc, fin, bills -> LifeBundle(steps, prods, groc, fin, bills) }

    private val journalFlow = combine(
        dao.observeLetters(),
        dao.observeMoments(),
        dao.observeWishes(),
        dao.observeNotes(),
        dao.observeLifeWheel(),
    ) { letters, moments, wishes, notes, wheel -> JournalBundle(letters, moments, wishes, notes, wheel) }

    private val fitnessFlow = combine(
        dao.observeWorkouts(),
        dao.observeFoodLogs(),
        dao.observeGoals(),
        dao.observeTrips(),
        dao.observeCheckIns(),
    ) { workouts, food, goals, trips, checkIns -> FitnessBundle(workouts, food, goals, trips, checkIns) }

    private val authSyncFlow = combine(
        authStore.sessionFlow,
        authStore.guestModeFlow,
        authUi,
        syncStatusFlow,
        finoraUi,
    ) { sess, guest, aui, sync, fin -> AuthSyncBundle(sess, guest, aui, sync, fin) }

    private val extraFlow = combine(
        fitnessFlow,
        prefs.settingsFlow,
        selectedDate,
        authSyncFlow,
    ) { fit, settings, selDate, authSync ->
        ExtraBundle(fit, settings, selDate, authSync)
    }

    val uiState: StateFlow<OjasUiState> = combine(
        coreFlow,
        lifeFlow,
        journalFlow,
        extraFlow,
    ) { core, life, journal, extra ->
        val today = IndianFormat.todayIso()
        val auth = extra.authSync
        val effectiveSync = if (auth.session == null) {
            CloudSyncStatus(phase = CloudSyncPhase.LOCAL_ONLY, message = "Saved privately on this phone")
        } else {
            auth.sync
        }
        val cachedFinora = auth.finora.liveReport ?: extra.settings.cachedFinoraJson
            .takeIf { it.isNotBlank() }
            ?.let { raw -> runCatching { json.decodeFromString<FinoraKpiReport>(raw) }.getOrNull() }

        OjasUiState(
            todayIso = today,
            selectedDateIso = extra.selectedDate,
            settings = extra.settings,
            session = auth.session,
            guestMode = auth.guest,
            authBusy = auth.authUi.busy,
            authError = auth.authUi.error,
            authPendingVerificationEmail = auth.authUi.pendingEmail,
            syncStatus = effectiveSync,
            moneyRange = auth.finora.range,
            finoraKpis = cachedFinora,
            finoraLoading = auth.finora.loading,
            finoraMessage = auth.finora.message,
            schedule = core.sch.map { ScheduleItem(it.id, it.date, it.time, it.title, it.subtitle, it.completed) },
            priorityTasks = core.pt.map {
                PriorityTask(
                    it.id,
                    it.date,
                    it.title,
                    runCatching { PriorityTier.valueOf(it.tier) }.getOrDefault(PriorityTier.TOP3),
                    it.completed,
                    it.sourceAuditArea,
                )
            },
            habits = core.hab.map {
                val dates = it.completedDatesCsv.split(",").filter { d -> d.isNotBlank() }.toSet() +
                    if (it.lastCompletedDate.isNotBlank()) setOf(it.lastCompletedDate) else emptySet()
                HabitItem(
                    id = it.id,
                    label = it.label,
                    category = it.category.ifBlank { "Daily" },
                    streak = it.streak,
                    completedToday = today in dates,
                    lastCompletedDate = it.lastCompletedDate,
                    completedDates = dates,
                    stackAfter = it.stackAfter,
                )
            },
            reminders = core.rem.map { ReminderItem(it.id, it.title, it.dueDate, it.recurrence, it.completed) },
            events = core.ev.map {
                CalendarEventItem(
                    id = it.id,
                    date = it.date,
                    time = it.time,
                    endTime = it.endTime,
                    allDay = it.allDay,
                    title = it.title,
                    location = it.location,
                    notes = it.notes,
                    category = it.category.ifBlank { "Personal" },
                    recurrence = it.recurrence,
                    reminderMinutes = it.reminderMinutes,
                )
            },
            careSteps = life.steps.map {
                CareStep(
                    it.id,
                    runCatching { CareGroup.valueOf(it.groupName) }.getOrDefault(CareGroup.MORNING),
                    it.title,
                    it.note,
                    it.completedDate,
                )
            },
            careProducts = life.prods.map {
                val resolvedTotal = if (it.totalAmount > 0.0) it.totalAmount else (it.stockCount?.toDouble() ?: 50.0)
                val resolvedRem = if (it.totalAmount > 0.0) it.remainingAmount else (it.stockCount?.toDouble() ?: resolvedTotal)
                CareProduct(
                    id = it.id,
                    name = it.name,
                    brand = it.brand,
                    category = it.category,
                    unit = it.unit.ifBlank { "ml" },
                    totalAmount = resolvedTotal,
                    remainingAmount = resolvedRem.coerceIn(0.0, maxOf(resolvedTotal, resolvedRem)),
                    usagePerLog = if (it.usagePerLog > 0.0) it.usagePerLog else CareProduct.defaultUsageFor(it.unit),
                    scheduleSlot = it.scheduleSlot.ifBlank { "AM" },
                    expiryDate = it.expiryDate,
                    paoMonths = it.paoMonths,
                    dosePerDay = it.dosePerDay,
                    dosesTakenToday = if (it.doseLogDate == today) it.dosesTakenToday else 0,
                    doseLogDate = it.doseLogDate,
                )
            },
            groceries = life.groc.map {
                GroceryItem(
                    it.id,
                    it.label,
                    it.quantity,
                    runCatching { GroceryCategory.valueOf(it.category) }.getOrDefault(GroceryCategory.STAPLES),
                    it.checked,
                    it.inPantry,
                    it.expiryDate,
                )
            },
            finance = life.fin.map {
                FinanceEntry(
                    it.id,
                    it.date,
                    it.label,
                    it.amountInr,
                    it.isSaving,
                    runCatching { MoneyCategory.valueOf(it.category) }.getOrDefault(MoneyCategory.OTHER),
                )
            },
            bills = life.bills.map {
                RecurringBill(
                    it.id,
                    it.title,
                    runCatching { MoneyCategory.valueOf(it.category) }.getOrDefault(MoneyCategory.BILLS),
                    it.amountInr,
                    it.dueDay,
                    it.paidYearMonth,
                )
            },
            letters = journal.letters.map {
                FutureLetter(it.id, it.title, it.content, it.writtenAt, it.unlockDate, it.sealed, it.openedAt)
            },
            moments = journal.moments.map {
                PhotoMoment(
                    it.id,
                    it.date,
                    it.caption,
                    it.imageFileName,
                    runCatching { MoodOption.valueOf(it.mood) }.getOrDefault(MoodOption.OKAY),
                    it.favorite,
                )
            },
            wishes = journal.wishes.map {
                WishItem(
                    it.id,
                    it.title,
                    it.category,
                    runCatching { WishStatus.valueOf(it.status) }.getOrDefault(WishStatus.SOMEDAY),
                    it.targetDate,
                )
            },
            notes = journal.notes.map { QuickNote(it.id, it.title, it.content, it.tag, it.pinned, it.updatedDate) },
            lifeWheel = journal.wheel.map { ent ->
                val map = ent.scoresCsv.split(",").mapNotNull { pair ->
                    val kv = pair.split("=")
                    if (kv.size == 2) runCatching { LifeWheelArea.valueOf(kv[0]) to kv[1].toInt().coerceIn(1, 10) }.getOrNull() else null
                }.toMap()
                LifeWheelSnapshot(ent.id, ent.date, map, ent.reflection)
            },
            trips = extra.fitness.trips.map {
                TripRecord(it.id, it.title, it.destination, it.startDate, it.endDate, it.active, it.packingCsv, it.itineraryCsv)
            },
            workouts = extra.fitness.workouts.map {
                WorkoutEntry(it.id, it.date, it.muscleGroup, it.exercise, it.sets, it.reps, it.weightKg, it.durationMin, it.caloriesBurned, it.notes)
            },
            foodLogs = extra.fitness.food.map {
                FoodLogEntry(it.id, it.date, it.mealType, it.name, it.calories, it.proteinG, it.carbsG, it.fatG, it.serving)
            },
            personalGoals = extra.fitness.goals.map {
                PersonalGoal(it.id, it.title, it.category, it.currentValue, it.targetValue, it.unit, it.targetDate, it.completed)
            },
            checkIns = extra.fitness.checkIns.associate { c ->
                c.date to DailyCheckIn(
                    date = c.date,
                    hydrationGlasses = c.hydrationGlasses,
                    mood = c.mood?.let { m -> runCatching { MoodOption.valueOf(m) }.getOrNull() },
                    moodNote = c.moodNote,
                    energy = c.energy,
                    sleepHours = c.sleepHours,
                    sleepQuality = c.sleepQuality.ifBlank { "Restful" },
                    stepsCount = c.stepsCount,
                    zenMinutes = c.zenMinutes,
                    focusMinutes = c.focusMinutes,
                    goodThing1 = c.goodThing1,
                    goodThing2 = c.goodThing2,
                    goodThing3 = c.goodThing3,
                    isRestDay = c.isRestDay,
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OjasUiState())

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(10)}"

    /** Debounced automatic background cloud sync whenever signed in (2.5s after last edit). */
    private fun scheduleAutoSync() {
        if (authStore.sessionFlow.value == null) return
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch {
            delay(2500)
            pushCloudSnapshot(force = false)
        }
    }

    // =========================================================================
    // Custom Authentication (Isolated `ojas` Supabase Auth)
    // =========================================================================

    fun clearAuthMessages() {
        authUi.value = AuthUiMeta()
    }

    fun continueLocally() {
        authStore.setGuestMode(true)
        authUi.value = AuthUiMeta()
    }

    fun openSignInScreen() {
        authStore.setGuestMode(false)
        authUi.value = AuthUiMeta()
    }

    fun signIn(email: String, password: String) = viewModelScope.launch {
        authUi.value = AuthUiMeta(busy = true)
        when (val res = cloud.signIn(email, password)) {
            is AuthOutcome.Authenticated -> {
                authStore.saveSession(res.session)
                if (res.session.displayName.isNotBlank()) {
                    prefs.updateSettings { s ->
                        if (s.displayName.isBlank()) s.copy(displayName = res.session.displayName) else s
                    }
                }
                authUi.value = AuthUiMeta()
                pullCloudSnapshot()
                syncFinoraKpis(finoraUi.value.range)
            }
            is AuthOutcome.EmailConfirmationSent -> authUi.value = AuthUiMeta(pendingEmail = res.email)
            is AuthOutcome.Failure -> authUi.value = AuthUiMeta(error = res.message)
        }
    }

    fun register(displayName: String, email: String, password: String) = viewModelScope.launch {
        authUi.value = AuthUiMeta(busy = true)
        when (val res = cloud.signUp(displayName, email, password)) {
            is AuthOutcome.Authenticated -> {
                authStore.saveSession(res.session)
                if (displayName.isNotBlank()) {
                    prefs.updateSettings { it.copy(displayName = displayName.trim().take(40)) }
                }
                authUi.value = AuthUiMeta()
                pushCloudSnapshot(force = true)
                syncFinoraKpis(finoraUi.value.range)
            }
            is AuthOutcome.EmailConfirmationSent -> authUi.value = AuthUiMeta(pendingEmail = res.email)
            is AuthOutcome.Failure -> authUi.value = AuthUiMeta(error = res.message)
        }
    }

    fun signOut() = viewModelScope.launch {
        autoSyncJob?.cancel()
        val current = authStore.sessionFlow.value
        if (current != null) cloud.signOut(current.accessToken)
        authStore.clearSession()
        syncStatusFlow.value = CloudSyncStatus(phase = CloudSyncPhase.LOCAL_ONLY)
    }

    private suspend fun ensureFreshSession(): OjasAuthSession? {
        val cur = authStore.sessionFlow.value ?: return null
        val now = Instant.now().epochSecond
        if (!cur.isExpiredSoon(now)) return cur
        val refreshed = cloud.refreshSession(cur) ?: return cur
        authStore.saveSession(refreshed)
        return refreshed
    }

    // =========================================================================
    // Finora Live KPI Sync (`ojas.get_finora_kpis(p_range)`) + Offline Cache
    // =========================================================================

    fun selectMoneyRange(range: MoneyRangeFilter) {
        finoraUi.value = finoraUi.value.copy(range = range)
        if (authStore.sessionFlow.value != null) {
            syncFinoraKpis(range)
        }
    }

    fun syncFinoraKpis(range: MoneyRangeFilter = finoraUi.value.range) = viewModelScope.launch {
        val session = ensureFreshSession()
        if (session == null) {
            finoraUi.value = finoraUi.value.copy(
                range = range,
                loading = false,
                message = "Sign in with your Supabase / Finora account in Settings to sync live Finora KPIs.",
            )
            return@launch
        }
        finoraUi.value = finoraUi.value.copy(range = range, loading = true, message = "Syncing Finora (${range.label})…")
        cloud.fetchFinoraKpis(session, range).fold(
            onSuccess = { report ->
                if (report.linked) {
                    val encoded = json.encodeToString(report)
                    prefs.updateSettings { it.copy(cachedFinoraJson = encoded) }
                    finoraUi.value = finoraUi.value.copy(
                        range = range,
                        liveReport = report,
                        loading = false,
                        message = "Synced live from Finora · ${range.label}",
                    )
                } else {
                    finoraUi.value = finoraUi.value.copy(
                        range = range,
                        liveReport = report,
                        loading = false,
                        message = "No Finora records found for this account yet — showing local numbers.",
                    )
                }
            },
            onFailure = { err ->
                finoraUi.value = finoraUi.value.copy(
                    range = range,
                    loading = false,
                    message = err.message ?: "Offline — showing cached KPIs.",
                )
            },
        )
    }

    fun updateManualMoneyKpis(
        incomeInr: Double,
        assetsInr: Double,
        liabilitiesInr: Double,
        creditSpendInr: Double,
    ) = viewModelScope.launch {
        prefs.updateSettings {
            it.copy(
                monthlyIncomeInr = incomeInr.coerceAtLeast(0.0),
                manualAssetsInr = assetsInr.coerceAtLeast(0.0),
                manualLiabilitiesInr = liabilitiesInr.coerceAtLeast(0.0),
                manualCreditSpendInr = creditSpendInr.coerceAtLeast(0.0),
            )
        }
        scheduleAutoSync()
    }

    // =========================================================================
    // Hybrid Online + Offline Cloud Sync (`ojas.user_snapshots` + `ojas-moments`)
    // =========================================================================

    fun pushCloudSnapshot(force: Boolean = false) = viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        syncStatusFlow.value = CloudSyncStatus(phase = CloudSyncPhase.SYNCING, message = "Syncing to Ojas cloud…")
        val snap = buildCloudSnapshot(uiState.value)

        snap.moments.forEach { m ->
            val fname = m.imageFileName
            val file = images.resolveFile(fname)
            if (fname != null && file != null) {
                cloud.uploadMomentPhoto(session, fname, file)
            }
        }

        when (val out = cloud.pushSnapshot(session, snap, authStore.lastServerUpdatedAtFlow.value, force)) {
            is CloudPushOutcome.Success -> {
                authStore.saveLastServerUpdatedAt(out.updatedAt)
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.SYNCED,
                    lastSyncedAt = out.updatedAt,
                    message = "All tabs synced to Ojas cloud",
                )
            }
            is CloudPushOutcome.Conflict -> {
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.CONFLICT,
                    lastSyncedAt = out.serverUpdatedAt,
                    message = "Another device updated Ojas. Choose Use Cloud or Keep Phone.",
                )
            }
            CloudPushOutcome.NewerSchema -> {
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.ERROR,
                    message = "A newer Ojas version saved your cloud data.",
                )
            }
            is CloudPushOutcome.Error -> {
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.OFFLINE,
                    message = out.message,
                )
            }
        }
    }

    fun pullCloudSnapshot() = viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        syncStatusFlow.value = CloudSyncStatus(phase = CloudSyncPhase.SYNCING, message = "Restoring from Ojas cloud…")

        when (val out = cloud.pullSnapshot(session)) {
            is CloudPullOutcome.Found -> {
                applyCloudSnapshotToLocal(out.snapshot)
                out.snapshot.moments.forEach { m ->
                    val fname = m.imageFileName
                    if (fname != null && images.resolveFile(fname) == null) {
                        val dest = images.targetFileFor(fname)
                        if (dest != null) cloud.downloadMomentPhoto(session, fname, dest)
                    }
                }
                authStore.saveLastServerUpdatedAt(out.updatedAt)
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.SYNCED,
                    lastSyncedAt = out.updatedAt,
                    message = "Restored from Ojas cloud",
                )
            }
            CloudPullOutcome.Empty -> pushCloudSnapshot(force = true)
            CloudPullOutcome.NewerSchema -> {
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.ERROR,
                    message = "Cloud snapshot uses a newer schema version.",
                )
            }
            is CloudPullOutcome.Error -> {
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.OFFLINE,
                    message = out.message,
                )
            }
        }
    }

    private fun buildCloudSnapshot(s: OjasUiState): OjasCloudSnapshot = OjasCloudSnapshot(
        displayName = s.settings.displayName,
        dailyIntention = s.settings.dailyIntention,
        theme = s.settings.theme.name,
        surfaceStyle = s.settings.surfaceStyle.name,
        backdropMode = s.settings.backdropMode.name,
        hydrationTarget = s.settings.hydrationTarget,
        bottleSizeMl = s.settings.bottleSizeMl,
        dailyStepGoal = s.settings.dailyStepGoal,
        dailyCalorieGoal = s.settings.dailyCalorieGoal,
        dailyProteinGoalG = s.settings.dailyProteinGoalG,
        monthlyIncomeInr = s.settings.monthlyIncomeInr,
        savingsTargetInr = s.settings.savingsTargetInr,
        manualAssetsInr = s.settings.manualAssetsInr,
        manualLiabilitiesInr = s.settings.manualLiabilitiesInr,
        manualCreditSpendInr = s.settings.manualCreditSpendInr,
        noSpendStreak = s.settings.noSpendStreak,
        schedule = s.schedule.map { CloudScheduleDto(it.id, it.date, it.time, it.title, it.subtitle, it.completed) },
        priorityTasks = s.priorityTasks.map { CloudPriorityTaskDto(it.id, it.date, it.title, it.tier.name, it.completed, it.sourceAuditArea) },
        habits = s.habits.map {
            CloudHabitDto(it.id, it.label, it.streak, it.lastCompletedDate, it.stackAfter, it.category, it.completedDates.sorted().takeLast(30).joinToString(","))
        },
        reminders = s.reminders.map { CloudReminderDto(it.id, it.title, it.dueDate, it.recurrence, it.completed) },
        events = s.events.map {
            CloudEventDto(it.id, it.date, it.time, it.title, it.recurrence, it.endTime, it.allDay, it.location, it.notes, it.category, it.reminderMinutes)
        },
        careSteps = s.careSteps.map { CloudCareStepDto(it.id, it.group.name, it.title, it.note, it.completedDate) },
        careProducts = s.careProducts.map {
            CloudCareProductDto(
                id = it.id, name = it.name, category = it.category, expiryDate = it.expiryDate,
                dosePerDay = it.dosePerDay, dosesTakenToday = it.dosesTakenToday, doseLogDate = it.doseLogDate,
                stockCount = it.remainingAmount.toInt(), refillThreshold = 5,
                brand = it.brand, unit = it.unit, totalAmount = it.totalAmount,
                remainingAmount = it.remainingAmount, usagePerLog = it.usagePerLog,
                scheduleSlot = it.scheduleSlot, paoMonths = it.paoMonths,
            )
        },
        groceries = s.groceries.map { CloudGroceryDto(it.id, it.label, it.quantity, it.category.name, it.checked, it.inPantry, it.expiryDate) },
        finance = s.finance.map { CloudFinanceDto(it.id, it.date, it.label, it.amountInr, it.isSaving, it.category.name) },
        bills = s.bills.map { CloudBillDto(it.id, it.title, it.category.name, it.amountInr, it.dueDay, it.paidYearMonth) },
        letters = s.letters.map { CloudLetterDto(it.id, it.title, it.content, it.writtenAt, it.unlockDate, it.sealed, it.openedAt) },
        moments = s.moments.map { CloudMomentDto(it.id, it.date, it.caption, it.imageFileName, it.mood.name, it.favorite) },
        wishes = s.wishes.map { CloudWishDto(it.id, it.title, it.category, it.status.name, it.targetDate) },
        notes = s.notes.map { CloudNoteDto(it.id, it.title, it.content, it.tag, it.pinned, it.updatedDate) },
        lifeWheel = s.lifeWheel.map { lw ->
            val csv = LifeWheelArea.entries.joinToString(",") { "${it.name}=${lw.scores[it] ?: 6}" }
            CloudLifeWheelDto(lw.id, lw.date, csv, lw.reflection)
        },
        trips = s.trips.map { CloudTripDto(it.id, it.title, it.destination, it.startDate, it.endDate, it.active, it.packingCsv, it.itineraryCsv) },
        workouts = s.workouts.map { CloudWorkoutDto(it.id, it.date, it.muscleGroup, it.exercise, it.sets, it.reps, it.weightKg, it.durationMin, it.caloriesBurned, it.notes) },
        foodLogs = s.foodLogs.map { CloudFoodLogDto(it.id, it.date, it.mealType, it.name, it.calories, it.proteinG, it.carbsG, it.fatG, it.serving) },
        personalGoals = s.personalGoals.map { CloudGoalDto(it.id, it.title, it.category, it.currentValue, it.targetValue, it.unit, it.targetDate, it.completed) },
        checkIns = s.checkIns.values.map {
            CloudCheckInDto(it.date, it.hydrationGlasses, it.mood?.name, it.moodNote, it.energy, it.sleepHours, it.focusMinutes, it.goodThing1, it.goodThing2, it.goodThing3, it.isRestDay, it.stepsCount, it.sleepQuality, it.zenMinutes)
        },
    )

    private suspend fun applyCloudSnapshotToLocal(snap: OjasCloudSnapshot) {
        prefs.updateSettings { cur ->
            cur.copy(
                displayName = snap.displayName.ifBlank { cur.displayName },
                dailyIntention = snap.dailyIntention.ifBlank { cur.dailyIntention },
                theme = OjasThemeId.fromStored(snap.theme),
                surfaceStyle = runCatching { SurfaceStyle.valueOf(snap.surfaceStyle) }.getOrDefault(cur.surfaceStyle),
                backdropMode = BackdropMode.fromStored(snap.backdropMode),
                hydrationTarget = snap.hydrationTarget.coerceIn(4, 16),
                bottleSizeMl = snap.bottleSizeMl.coerceIn(100, 2000),
                dailyStepGoal = snap.dailyStepGoal.coerceIn(1000, 50000),
                dailyCalorieGoal = snap.dailyCalorieGoal.coerceIn(800, 8000),
                dailyProteinGoalG = snap.dailyProteinGoalG.coerceIn(20, 400),
                monthlyIncomeInr = snap.monthlyIncomeInr.coerceAtLeast(0.0),
                savingsTargetInr = snap.savingsTargetInr.coerceAtLeast(1.0),
                manualAssetsInr = snap.manualAssetsInr.coerceAtLeast(0.0),
                manualLiabilitiesInr = snap.manualLiabilitiesInr.coerceAtLeast(0.0),
                manualCreditSpendInr = snap.manualCreditSpendInr.coerceAtLeast(0.0),
                noSpendStreak = snap.noSpendStreak.coerceAtLeast(0),
            )
        }
        db.withTransaction {
            snap.schedule.forEach { dao.upsertSchedule(ScheduleEntity(it.id, it.date, it.time, it.title, it.subtitle, it.completed)) }
            snap.priorityTasks.forEach { dao.upsertPriorityTask(PriorityTaskEntity(it.id, it.date, it.title, it.tier, it.completed, it.sourceAuditArea)) }
            snap.habits.forEach { dao.upsertHabit(HabitEntity(it.id, it.label, it.streak, it.lastCompletedDate, it.stackAfter, it.category, it.completedDatesCsv)) }
            snap.reminders.forEach { dao.upsertReminder(ReminderEntity(it.id, it.title, it.dueDate, it.recurrence, it.completed)) }
            snap.events.forEach { dao.upsertEvent(CalendarEventEntity(it.id, it.date, it.time, it.title, it.recurrence, it.endTime, it.allDay, it.location, it.notes, it.category, it.reminderMinutes)) }
            snap.careSteps.forEach { dao.upsertCareStep(CareStepEntity(it.id, it.groupName, it.title, it.note, it.completedDate)) }
            snap.careProducts.forEach {
                dao.upsertCareProduct(
                    CareProductEntity(
                        it.id, it.name, it.category, it.expiryDate, it.dosePerDay, it.dosesTakenToday,
                        it.doseLogDate, it.stockCount, it.refillThreshold, it.brand, it.unit,
                        it.totalAmount, it.remainingAmount, it.usagePerLog, it.scheduleSlot, it.paoMonths,
                    ),
                )
            }
            snap.groceries.forEach { dao.upsertGrocery(GroceryEntity(it.id, it.label, it.quantity, it.category, it.checked, it.inPantry, it.expiryDate)) }
            snap.finance.forEach { dao.upsertFinance(FinanceEntity(it.id, it.date, it.label, it.amountInr, it.isSaving, it.category)) }
            snap.bills.forEach { dao.upsertBill(RecurringBillEntity(it.id, it.title, it.category, it.amountInr, it.dueDay, it.paidYearMonth)) }
            snap.letters.forEach { dao.upsertLetter(FutureLetterEntity(it.id, it.title, it.content, it.writtenAt, it.unlockDate, it.sealed, it.openedAt)) }
            snap.moments.forEach { dao.upsertMoment(PhotoMomentEntity(it.id, it.date, it.caption, it.imageFileName, it.mood, it.favorite)) }
            snap.wishes.forEach { dao.upsertWish(WishEntity(it.id, it.title, it.category, it.status, it.targetDate)) }
            snap.notes.forEach { dao.upsertNote(QuickNoteEntity(it.id, it.title, it.content, it.tag, it.pinned, it.updatedDate)) }
            snap.lifeWheel.forEach { dao.upsertLifeWheel(LifeWheelEntity(it.id, it.date, it.scoresCsv, it.reflection)) }
            snap.trips.forEach { dao.upsertTrip(TripEntity(it.id, it.title, it.destination, it.startDate, it.endDate, it.active, it.packingCsv, it.itineraryCsv)) }
            snap.workouts.forEach { dao.upsertWorkout(WorkoutEntity(it.id, it.date, it.muscleGroup, it.exercise, it.sets, it.reps, it.weightKg, it.durationMin, it.caloriesBurned, it.notes)) }
            snap.foodLogs.forEach { dao.upsertFoodLog(FoodLogEntity(it.id, it.date, it.mealType, it.name, it.calories, it.proteinG, it.carbsG, it.fatG, it.serving)) }
            snap.personalGoals.forEach { dao.upsertGoal(PersonalGoalEntity(it.id, it.title, it.category, it.currentValue, it.targetValue, it.unit, it.targetDate, it.completed)) }
            snap.checkIns.forEach {
                dao.upsertCheckIn(
                    DailyCheckInEntity(
                        it.date, it.hydrationGlasses, it.mood, it.moodNote, it.energy, it.sleepHours,
                        it.focusMinutes, it.goodThing1, it.goodThing2, it.goodThing3, it.isRestDay,
                        it.stepsCount, it.sleepQuality, it.zenMinutes,
                    ),
                )
            }
        }
    }

    // =========================================================================
    // Domain Actions (Instant Room SQLite + Auto-Sync to Supabase Cloud!)
    // =========================================================================

    fun selectDate(iso: String) { selectedDate.value = iso }

    fun addSchedule(date: String, time: String, title: String, subtitle: String = "") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertSchedule(ScheduleEntity(newId("sch"), date, time.ifBlank { "09:00" }, title.trim().take(120), subtitle.trim().take(160), false))
        scheduleAutoSync()
    }

    fun toggleSchedule(item: ScheduleItem) = viewModelScope.launch {
        dao.upsertSchedule(ScheduleEntity(item.id, item.date, item.time, item.title, item.subtitle, !item.completed))
        scheduleAutoSync()
    }

    fun deleteSchedule(id: String) = viewModelScope.launch { dao.deleteSchedule(id); scheduleAutoSync() }

    fun addPriorityTask(date: String, title: String, tier: PriorityTier, auditArea: String? = null) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertPriorityTask(PriorityTaskEntity(newId("pt"), date, title.trim().take(120), tier.name, false, auditArea))
        scheduleAutoSync()
    }

    fun togglePriorityTask(task: PriorityTask) = viewModelScope.launch {
        dao.upsertPriorityTask(PriorityTaskEntity(task.id, task.date, task.title, task.tier.name, !task.completed, task.sourceAuditArea))
        scheduleAutoSync()
    }

    fun movePriorityTask(task: PriorityTask, nextDate: String) = viewModelScope.launch {
        dao.upsertPriorityTask(PriorityTaskEntity(task.id, nextDate, task.title, task.tier.name, task.completed, task.sourceAuditArea))
        scheduleAutoSync()
    }

    fun deletePriorityTask(id: String) = viewModelScope.launch { dao.deletePriorityTask(id); scheduleAutoSync() }

    fun addHabit(label: String, category: String = "Daily", stackAfter: String = "") = viewModelScope.launch {
        if (label.isBlank()) return@launch
        dao.upsertHabit(HabitEntity(newId("hab"), label.trim().take(60), 0, "", stackAfter.trim().take(80), category.trim().ifBlank { "Daily" }, ""))
        scheduleAutoSync()
    }

    fun toggleHabit(habit: HabitItem, dateIso: String) = viewModelScope.launch {
        val nextDates = habit.completedDates.toMutableSet()
        val wasDone = dateIso in nextDates
        if (wasDone) nextDates.remove(dateIso) else nextDates.add(dateIso)
        val sorted = nextDates.sorted().takeLast(30)
        val lastDate = sorted.lastOrNull() ?: ""
        // Compute current consecutive streak ending at today or selected date
        var streak = 0
        var cursor = IndianFormat.parseIso(lastDate)
        while (cursor != null && cursor.toString() in nextDates) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        dao.upsertHabit(HabitEntity(habit.id, habit.label, streak, lastDate, habit.stackAfter, habit.category, sorted.joinToString(",")))
        scheduleAutoSync()
    }

    fun deleteHabit(id: String) = viewModelScope.launch { dao.deleteHabit(id); scheduleAutoSync() }

    fun addReminder(title: String, dueDate: String = "", recurrence: String = "none") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertReminder(ReminderEntity(newId("rem"), title.trim().take(120), dueDate, recurrence, false))
        scheduleAutoSync()
    }

    fun toggleReminder(item: ReminderItem) = viewModelScope.launch {
        dao.upsertReminder(ReminderEntity(item.id, item.title, item.dueDate, item.recurrence, !item.completed))
        scheduleAutoSync()
    }

    fun deleteReminder(id: String) = viewModelScope.launch { dao.deleteReminder(id); scheduleAutoSync() }

    fun upsertEvent(event: CalendarEventItem) = viewModelScope.launch {
        if (event.title.isBlank()) return@launch
        val id = event.id.ifBlank { newId("ev") }
        dao.upsertEvent(
            CalendarEventEntity(
                id = id,
                date = event.date,
                time = if (event.allDay) "" else event.time,
                title = event.title.trim().take(120),
                recurrence = event.recurrence,
                endTime = if (event.allDay) "" else event.endTime,
                allDay = event.allDay,
                location = event.location.trim().take(140),
                notes = event.notes.trim().take(500),
                category = event.category.ifBlank { "Personal" },
                reminderMinutes = event.reminderMinutes.coerceAtLeast(0),
            ),
        )
        scheduleAutoSync()
    }

    fun deleteEvent(id: String) = viewModelScope.launch { dao.deleteEvent(id); scheduleAutoSync() }

    private suspend fun updateCheckIn(dateIso: String, transform: (DailyCheckIn) -> DailyCheckIn) {
        val cur = uiState.value.checkIns[dateIso] ?: DailyCheckIn(date = dateIso)
        val next = transform(cur)
        dao.upsertCheckIn(
            DailyCheckInEntity(
                date = dateIso,
                hydrationGlasses = next.hydrationGlasses.coerceIn(0, 24),
                mood = next.mood?.name,
                moodNote = next.moodNote.take(180),
                energy = next.energy.coerceIn(0, 5),
                sleepHours = next.sleepHours.coerceIn(0f, 16f),
                focusMinutes = next.focusMinutes.coerceAtLeast(0),
                goodThing1 = next.goodThing1.take(160),
                goodThing2 = next.goodThing2.take(160),
                goodThing3 = next.goodThing3.take(160),
                isRestDay = next.isRestDay,
                stepsCount = next.stepsCount.coerceIn(0, 200000),
                sleepQuality = next.sleepQuality.take(24),
                zenMinutes = next.zenMinutes.coerceAtLeast(0),
            ),
        )
        scheduleAutoSync()
    }

    fun setHydration(dateIso: String, glasses: Int) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(hydrationGlasses = glasses) } }
    fun setMood(dateIso: String, mood: MoodOption) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(mood = mood) } }
    fun setMoodNote(dateIso: String, note: String) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(moodNote = note) } }
    fun setEnergy(dateIso: String, level: Int) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(energy = level) } }
    fun logSleep(dateIso: String, hours: Float, quality: String = "Restful") = viewModelScope.launch {
        updateCheckIn(dateIso) { it.copy(sleepHours = hours, sleepQuality = quality) }
    }
    fun setSteps(dateIso: String, steps: Int) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(stepsCount = steps.coerceAtLeast(0)) } }
    fun addSteps(dateIso: String, delta: Int) = viewModelScope.launch {
        updateCheckIn(dateIso) { it.copy(stepsCount = (it.stepsCount + delta).coerceAtLeast(0)) }
    }
    fun addZenMinutes(dateIso: String, minutes: Int) = viewModelScope.launch {
        updateCheckIn(dateIso) { it.copy(zenMinutes = it.zenMinutes + minutes) }
    }
    fun addFocusMinutes(dateIso: String, minutes: Int) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(focusMinutes = it.focusMinutes + minutes) } }
    fun saveThreeGoodThings(dateIso: String, g1: String, g2: String, g3: String) = viewModelScope.launch {
        updateCheckIn(dateIso) { it.copy(goodThing1 = g1, goodThing2 = g2, goodThing3 = g3) }
    }
    fun toggleRestDay(dateIso: String) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(isRestDay = !it.isRestDay) } }

    // Care
    fun addCareStep(group: CareGroup, title: String, note: String = "") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertCareStep(CareStepEntity(newId("cs"), group.name, title.trim().take(80), note.trim().take(160), ""))
        scheduleAutoSync()
    }

    fun toggleCareStep(step: CareStep, dateIso: String) = viewModelScope.launch {
        val nextDate = if (step.completedDate == dateIso) "" else dateIso
        dao.upsertCareStep(CareStepEntity(step.id, step.group.name, step.title, step.note, nextDate))
        scheduleAutoSync()
    }

    fun deleteCareStep(id: String) = viewModelScope.launch { dao.deleteCareStep(id); scheduleAutoSync() }

    fun addCareProduct(
        name: String,
        brand: String,
        category: String,
        unit: String,
        totalAmount: Double,
        usagePerLog: Double,
        scheduleSlot: String,
        expiryDate: String,
        paoMonths: Int,
        dosePerDay: Int,
    ) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        val safeTotal = if (totalAmount > 0.0) totalAmount else CareProduct.defaultTotalFor(unit)
        val safeUsage = if (usagePerLog > 0.0) usagePerLog else CareProduct.defaultUsageFor(unit)
        dao.upsertCareProduct(
            CareProductEntity(
                id = newId("cp"),
                name = name.trim().take(80),
                category = category,
                expiryDate = expiryDate,
                dosePerDay = dosePerDay.coerceAtLeast(1),
                dosesTakenToday = 0,
                doseLogDate = "",
                stockCount = safeTotal.toInt(),
                refillThreshold = 5,
                brand = brand.trim().take(60),
                unit = unit.ifBlank { "ml" },
                totalAmount = safeTotal,
                remainingAmount = safeTotal,
                usagePerLog = safeUsage,
                scheduleSlot = scheduleSlot.ifBlank { "AM" },
                paoMonths = paoMonths.coerceIn(0, 60),
            ),
        )
        scheduleAutoSync()
    }

    fun logProductUse(product: CareProduct) = viewModelScope.launch {
        val today = IndianFormat.todayIso()
        val nextRemaining = (product.remainingAmount - product.usagePerLog).coerceAtLeast(0.0)
        dao.upsertCareProduct(
            CareProductEntity(
                id = product.id,
                name = product.name,
                category = product.category,
                expiryDate = product.expiryDate,
                dosePerDay = product.dosePerDay,
                dosesTakenToday = product.dosesTakenToday + 1,
                doseLogDate = today,
                stockCount = nextRemaining.toInt(),
                refillThreshold = 5,
                brand = product.brand,
                unit = product.unit,
                totalAmount = product.totalAmount,
                remainingAmount = nextRemaining,
                usagePerLog = product.usagePerLog,
                scheduleSlot = product.scheduleSlot,
                paoMonths = product.paoMonths,
            ),
        )
        scheduleAutoSync()
    }

    fun refillProduct(product: CareProduct) = viewModelScope.launch {
        dao.upsertCareProduct(
            CareProductEntity(
                id = product.id,
                name = product.name,
                category = product.category,
                expiryDate = product.expiryDate,
                dosePerDay = product.dosePerDay,
                dosesTakenToday = product.dosesTakenToday,
                doseLogDate = product.doseLogDate,
                stockCount = product.totalAmount.toInt(),
                refillThreshold = 5,
                brand = product.brand,
                unit = product.unit,
                totalAmount = product.totalAmount,
                remainingAmount = product.totalAmount,
                usagePerLog = product.usagePerLog,
                scheduleSlot = product.scheduleSlot,
                paoMonths = product.paoMonths,
            ),
        )
        scheduleAutoSync()
    }

    fun deleteCareProduct(id: String) = viewModelScope.launch { dao.deleteCareProduct(id); scheduleAutoSync() }

    // Groceries (explicit category + custom expiry date supported!)
    fun addGrocery(
        label: String,
        quantity: String,
        category: GroceryCategory,
        inPantry: Boolean,
        expiryDate: String,
        useAutoCategory: Boolean = false,
    ) = viewModelScope.launch {
        if (label.isBlank()) return@launch
        val suggestion = IndianFormat.suggestGroceryDefaults(label)
        val resolvedCat = if (useAutoCategory && suggestion != null) suggestion.second else category
        val resolvedExp = expiryDate.ifBlank {
            suggestion?.first?.let { days -> LocalDate.now().plusDays(days.toLong()).toString() } ?: ""
        }
        dao.upsertGrocery(GroceryEntity(newId("gr"), label.trim().take(80), quantity.trim().take(24), resolvedCat.name, false, inPantry, resolvedExp))
        scheduleAutoSync()
    }

    fun updateGroceryExpiry(item: GroceryItem, expiryIso: String) = viewModelScope.launch {
        dao.upsertGrocery(GroceryEntity(item.id, item.label, item.quantity, item.category.name, item.checked, item.inPantry, expiryIso))
        scheduleAutoSync()
    }

    fun toggleGrocery(item: GroceryItem) = viewModelScope.launch {
        dao.upsertGrocery(GroceryEntity(item.id, item.label, item.quantity, item.category.name, !item.checked, item.inPantry, item.expiryDate))
        scheduleAutoSync()
    }

    fun moveGroceryToPantry(item: GroceryItem) = viewModelScope.launch {
        dao.upsertGrocery(GroceryEntity(item.id, item.label, item.quantity, item.category.name, false, true, item.expiryDate))
        scheduleAutoSync()
    }

    fun deleteGrocery(id: String) = viewModelScope.launch { dao.deleteGrocery(id); scheduleAutoSync() }

    // Finance
    fun addFinance(label: String, amountInr: Double, isSaving: Boolean, category: MoneyCategory) = viewModelScope.launch {
        if (amountInr <= 0) return@launch
        dao.upsertFinance(
            FinanceEntity(newId("fin"), IndianFormat.todayIso(), label.trim().ifBlank { category.label }.take(100), amountInr, isSaving, category.name),
        )
        scheduleAutoSync()
    }

    fun deleteFinance(id: String) = viewModelScope.launch { dao.deleteFinance(id); scheduleAutoSync() }

    // Fitness: Workouts & Food
    fun addWorkout(
        dateIso: String,
        muscleGroup: String,
        exercise: String,
        sets: Int,
        reps: Int,
        weightKg: Double,
        durationMin: Int,
        caloriesBurned: Int = 0,
        notes: String = "",
    ) = viewModelScope.launch {
        if (exercise.isBlank()) return@launch
        dao.upsertWorkout(
            WorkoutEntity(
                id = newId("wk"),
                date = dateIso,
                muscleGroup = muscleGroup.ifBlank { "Full Body" },
                exercise = exercise.trim().take(80),
                sets = sets.coerceIn(0, 50),
                reps = reps.coerceIn(0, 500),
                weightKg = weightKg.coerceIn(0.0, 1000.0),
                durationMin = durationMin.coerceIn(0, 600),
                caloriesBurned = caloriesBurned.coerceIn(0, 5000),
                notes = notes.trim().take(160),
            ),
        )
        scheduleAutoSync()
    }

    fun deleteWorkout(id: String) = viewModelScope.launch { dao.deleteWorkout(id); scheduleAutoSync() }

    fun addFoodLog(
        dateIso: String,
        mealType: String,
        name: String,
        calories: Int,
        proteinG: Int = 0,
        carbsG: Int = 0,
        fatG: Int = 0,
        serving: String = "",
    ) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        dao.upsertFoodLog(
            FoodLogEntity(
                id = newId("fd"),
                date = dateIso,
                mealType = mealType.ifBlank { "Lunch" },
                name = name.trim().take(80),
                calories = calories.coerceIn(0, 8000),
                proteinG = proteinG.coerceIn(0, 400),
                carbsG = carbsG.coerceIn(0, 1000),
                fatG = fatG.coerceIn(0, 400),
                serving = serving.trim().take(40),
            ),
        )
        scheduleAutoSync()
    }

    fun deleteFoodLog(id: String) = viewModelScope.launch { dao.deleteFoodLog(id); scheduleAutoSync() }

    // Growth Hub: Personal Goals
    fun addGoal(title: String, category: String, targetValue: Double, unit: String, targetDate: String) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertGoal(
            PersonalGoalEntity(
                id = newId("gl"),
                title = title.trim().take(100),
                category = category.ifBlank { "Personal" },
                currentValue = 0.0,
                targetValue = targetValue.coerceAtLeast(1.0),
                unit = unit.ifBlank { "%" }.take(16),
                targetDate = targetDate,
                completed = false,
            ),
        )
        scheduleAutoSync()
    }

    fun stepGoalProgress(goal: PersonalGoal, delta: Double) = viewModelScope.launch {
        val next = (goal.currentValue + delta).coerceIn(0.0, goal.targetValue)
        dao.upsertGoal(
            PersonalGoalEntity(
                id = goal.id,
                title = goal.title,
                category = goal.category,
                currentValue = next,
                targetValue = goal.targetValue,
                unit = goal.unit,
                targetDate = goal.targetDate,
                completed = next >= goal.targetValue,
            ),
        )
        scheduleAutoSync()
    }

    fun deleteGoal(id: String) = viewModelScope.launch { dao.deleteGoal(id); scheduleAutoSync() }

    // Notebook: Letters, Moments, Wishes, Notes
    fun sealLetter(title: String, content: String, unlockDate: String) = viewModelScope.launch {
        if (title.isBlank() || content.isBlank()) return@launch
        dao.upsertLetter(FutureLetterEntity(newId("ltr"), title.trim().take(120), content.trim().take(8000), IndianFormat.todayIso(), unlockDate, true, null))
        scheduleAutoSync()
    }

    fun breakLetterSeal(letter: FutureLetter) = viewModelScope.launch {
        val today = IndianFormat.todayIso()
        if (!letter.sealed || letter.unlockDate > today) return@launch
        dao.upsertLetter(FutureLetterEntity(letter.id, letter.title, letter.content, letter.writtenAt, letter.unlockDate, false, today))
        scheduleAutoSync()
    }

    fun deleteLetter(id: String) = viewModelScope.launch { dao.deleteLetter(id); scheduleAutoSync() }

    fun addPhotoMoment(caption: String, pickedUri: Uri?, dateIso: String = IndianFormat.todayIso()) = viewModelScope.launch {
        if (caption.isBlank() && pickedUri == null) return@launch
        val savedFile = pickedUri?.let { images.savePickedImage(it) }
        dao.upsertMoment(
            PhotoMomentEntity(newId("mom"), dateIso, caption.trim().ifBlank { "Quiet moment" }.take(240), savedFile, (uiState.value.activeCheckIn.mood ?: MoodOption.OKAY).name),
        )
        scheduleAutoSync()
    }

    fun resolveMomentFile(fileName: String?): File? = images.resolveFile(fileName)

    fun toggleMomentFavorite(moment: PhotoMoment) = viewModelScope.launch {
        dao.upsertMoment(PhotoMomentEntity(moment.id, moment.date, moment.caption, moment.imageFileName, moment.mood.name, !moment.favorite))
        scheduleAutoSync()
    }

    fun deleteMoment(moment: PhotoMoment) = viewModelScope.launch {
        images.deleteFile(moment.imageFileName)
        dao.deleteMoment(moment.id)
        scheduleAutoSync()
    }

    fun addWish(title: String, category: String = "Growth", targetDate: String = "") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertWish(WishEntity(newId("wsh"), title.trim().take(120), category, WishStatus.SOMEDAY.name, targetDate))
        scheduleAutoSync()
    }

    fun updateWishStatus(wish: WishItem, status: WishStatus) = viewModelScope.launch {
        dao.upsertWish(WishEntity(wish.id, wish.title, wish.category, status.name, wish.targetDate))
        scheduleAutoSync()
    }

    fun deleteWish(id: String) = viewModelScope.launch { dao.deleteWish(id); scheduleAutoSync() }

    fun addNote(title: String, content: String, tag: String = "") = viewModelScope.launch {
        if (title.isBlank() && content.isBlank()) return@launch
        dao.upsertNote(QuickNoteEntity(newId("nt"), title.trim().ifBlank { "Untitled" }.take(120), content.trim().take(6000), tag.trim().take(32), false, IndianFormat.todayIso()))
        scheduleAutoSync()
    }

    fun toggleNotePin(note: QuickNote) = viewModelScope.launch {
        dao.upsertNote(QuickNoteEntity(note.id, note.title, note.content, note.tag, !note.pinned, note.updatedDate))
        scheduleAutoSync()
    }

    fun deleteNote(id: String) = viewModelScope.launch { dao.deleteNote(id); scheduleAutoSync() }

    // Trips (interactive packing toggle!)
    fun addTrip(title: String, destination: String, startDate: String, endDate: String) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertTrip(TripEntity(newId("tr"), title.trim().take(80), destination.trim().ifBlank { title.trim() }.take(80), startDate, endDate, false, "", ""))
        scheduleAutoSync()
    }

    fun toggleTripActive(trip: TripRecord) = viewModelScope.launch {
        dao.upsertTrip(TripEntity(trip.id, trip.title, trip.destination, trip.startDate, trip.endDate, !trip.active, trip.packingCsv, trip.itineraryCsv))
        scheduleAutoSync()
    }

    fun addTripPackingItem(trip: TripRecord, item: String) = viewModelScope.launch {
        val clean = item.trim().replace("|", " ").replace(":", " ").take(60)
        if (clean.isBlank()) return@launch
        val next = listOf(trip.packingCsv, "0:$clean").filter { it.isNotBlank() }.joinToString("|")
        dao.upsertTrip(TripEntity(trip.id, trip.title, trip.destination, trip.startDate, trip.endDate, trip.active, next, trip.itineraryCsv))
        scheduleAutoSync()
    }

    fun toggleTripPackingItem(trip: TripRecord, index: Int) = viewModelScope.launch {
        val list = trip.packingCsv.split("|").filter { it.isNotBlank() }.toMutableList()
        if (index !in list.indices) return@launch
        val parts = list[index].split(":", limit = 2)
        val packed = parts.firstOrNull() == "1"
        val label = parts.getOrNull(1) ?: list[index]
        list[index] = "${if (packed) "0" else "1"}:$label"
        dao.upsertTrip(TripEntity(trip.id, trip.title, trip.destination, trip.startDate, trip.endDate, trip.active, list.joinToString("|"), trip.itineraryCsv))
        scheduleAutoSync()
    }

    fun deleteTrip(id: String) = viewModelScope.launch { dao.deleteTrip(id); scheduleAutoSync() }

    // Settings
    fun setTheme(theme: OjasThemeId) = viewModelScope.launch { prefs.updateSettings { it.copy(theme = theme) }; scheduleAutoSync() }
    fun setSurface(surface: SurfaceStyle) = viewModelScope.launch { prefs.updateSettings { it.copy(surfaceStyle = surface) }; scheduleAutoSync() }
    fun setBackdropMode(mode: BackdropMode) = viewModelScope.launch { prefs.updateSettings { it.copy(backdropMode = mode) }; scheduleAutoSync() }
    fun setDisplayName(name: String) = viewModelScope.launch { prefs.updateSettings { it.copy(displayName = name) }; scheduleAutoSync() }
    fun setDailyIntention(text: String) = viewModelScope.launch { prefs.updateSettings { it.copy(dailyIntention = text) }; scheduleAutoSync() }
    fun setFitnessGoals(stepGoal: Int, calGoal: Int, proteinGoalG: Int) = viewModelScope.launch {
        prefs.updateSettings {
            it.copy(
                dailyStepGoal = stepGoal.coerceIn(1000, 50000),
                dailyCalorieGoal = calGoal.coerceIn(800, 8000),
                dailyProteinGoalG = proteinGoalG.coerceIn(20, 400),
            )
        }
        scheduleAutoSync()
    }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { prefs.updateSettings { it.copy(hapticsEnabled = enabled) } }
    fun setQuietHours(quiet: QuietHours) = viewModelScope.launch { prefs.updateSettings { it.copy(quietHours = quiet) } }

    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.updateSettings { it.copy(notificationsEnabled = enabled) }
        OjasNotificationManager.syncPeriodicSchedule(app, enabled)
    }

    fun sendTestNotification(): Boolean = OjasNotificationManager.showNotification(
        context = app,
        id = 9001,
        channelId = OjasNotificationManager.CHANNEL_DIGEST,
        title = "Ojas · Calm Notification Active",
        body = "Your daily rhythm, hydration & care alerts are ready on this phone.",
    )

    fun buildFinanceCsv(): String {
        val header = "Date,Type,Title,Amount_INR,Category"
        val rows = uiState.value.finance.map { f ->
            listOf(
                f.date,
                if (f.isSaving) "saving" else "expense",
                IndianFormat.neutralizeCsvCell(f.label),
                f.amountInr.toString(),
                IndianFormat.neutralizeCsvCell(f.category.label),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }
}

private data class AuthUiMeta(
    val busy: Boolean = false,
    val error: String? = null,
    val pendingEmail: String? = null,
)

private data class FinoraUiMeta(
    val range: MoneyRangeFilter = MoneyRangeFilter.CURRENT_MONTH,
    val liveReport: FinoraKpiReport? = null,
    val loading: Boolean = false,
    val message: String? = null,
)

private data class AuthSyncBundle(
    val session: OjasAuthSession?,
    val guest: Boolean,
    val authUi: AuthUiMeta,
    val sync: CloudSyncStatus,
    val finora: FinoraUiMeta,
)

private data class CoreBundle(
    val sch: List<ScheduleEntity>,
    val pt: List<PriorityTaskEntity>,
    val hab: List<HabitEntity>,
    val rem: List<ReminderEntity>,
    val ev: List<CalendarEventEntity>,
)

private data class LifeBundle(
    val steps: List<CareStepEntity>,
    val prods: List<CareProductEntity>,
    val groc: List<GroceryEntity>,
    val fin: List<FinanceEntity>,
    val bills: List<RecurringBillEntity>,
)

private data class JournalBundle(
    val letters: List<FutureLetterEntity>,
    val moments: List<PhotoMomentEntity>,
    val wishes: List<WishEntity>,
    val notes: List<QuickNoteEntity>,
    val wheel: List<LifeWheelEntity>,
)

private data class FitnessBundle(
    val workouts: List<WorkoutEntity>,
    val food: List<FoodLogEntity>,
    val goals: List<PersonalGoalEntity>,
    val trips: List<TripEntity>,
    val checkIns: List<DailyCheckInEntity>,
)

private data class ExtraBundle(
    val fitness: FitnessBundle,
    val settings: OjasSettings,
    val selectedDate: String,
    val authSync: AuthSyncBundle,
)
