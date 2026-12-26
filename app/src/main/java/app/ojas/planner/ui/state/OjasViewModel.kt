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
import app.ojas.planner.data.local.FutureLetterEntity
import app.ojas.planner.data.local.GroceryEntity
import app.ojas.planner.data.local.HabitEntity
import app.ojas.planner.data.local.LifeWheelEntity
import app.ojas.planner.data.local.PhotoMomentEntity
import app.ojas.planner.data.local.PriorityTaskEntity
import app.ojas.planner.data.local.QuickNoteEntity
import app.ojas.planner.data.local.RecurringBillEntity
import app.ojas.planner.data.local.ReminderEntity
import app.ojas.planner.data.local.ScheduleEntity
import app.ojas.planner.data.local.TripEntity
import app.ojas.planner.data.local.WishEntity
import app.ojas.planner.data.remote.AuthOutcome
import app.ojas.planner.data.remote.CloudBillDto
import app.ojas.planner.data.remote.CloudCareProductDto
import app.ojas.planner.data.remote.CloudCareStepDto
import app.ojas.planner.data.remote.CloudCheckInDto
import app.ojas.planner.data.remote.CloudEventDto
import app.ojas.planner.data.remote.CloudFinanceDto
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
import app.ojas.planner.data.remote.OjasAuthSession
import app.ojas.planner.data.remote.OjasCloudSnapshot
import app.ojas.planner.domain.model.CalendarEventItem
import app.ojas.planner.domain.model.CareGroup
import app.ojas.planner.domain.model.CareProduct
import app.ojas.planner.domain.model.CareStep
import app.ojas.planner.domain.model.DailyCheckIn
import app.ojas.planner.domain.model.DayPillarStat
import app.ojas.planner.domain.model.FinanceEntry
import app.ojas.planner.domain.model.FutureLetter
import app.ojas.planner.domain.model.GroceryCategory
import app.ojas.planner.domain.model.GroceryItem
import app.ojas.planner.domain.model.HabitItem
import app.ojas.planner.domain.model.LifeWheelArea
import app.ojas.planner.domain.model.LifeWheelSnapshot
import app.ojas.planner.domain.model.MoneyCategory
import app.ojas.planner.domain.model.MoodOption
import app.ojas.planner.domain.model.OjasSettings
import app.ojas.planner.domain.model.OjasThemeId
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
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.notifications.OjasNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
    val checkIns: Map<String, DailyCheckIn> = emptyMap(),
) {
    val showAuthGate: Boolean get() = session == null && !guestMode

    val activeCheckIn: DailyCheckIn
        get() = checkIns[selectedDateIso] ?: DailyCheckIn(date = selectedDateIso)

    fun dayPillars(dateIso: String = selectedDateIso): List<DayPillarStat> {
        val daySch = schedule.filter { it.date == dateIso }
        val careDone = careSteps.count { it.completedDate == dateIso }
        val dayTasks = priorityTasks.filter { it.date == dateIso }
        val habitDone = habits.count { it.lastCompletedDate == dateIso }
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

    private val selectedDate = MutableStateFlow(IndianFormat.todayIso())
    private val authUi = MutableStateFlow(AuthUiMeta())
    private val syncStatusFlow = MutableStateFlow(CloudSyncStatus())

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

    private val authSyncFlow = combine(
        authStore.sessionFlow,
        authStore.guestModeFlow,
        authUi,
        syncStatusFlow,
    ) { sess, guest, aui, sync -> AuthSyncBundle(sess, guest, aui, sync) }

    private val extraFlow = combine(
        dao.observeTrips(),
        dao.observeCheckIns(),
        prefs.settingsFlow,
        selectedDate,
        authSyncFlow,
    ) { trips, checkIns, settings, selDate, authSync ->
        ExtraBundle(trips, checkIns, settings, selDate, authSync)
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
                HabitItem(it.id, it.label, it.streak, it.lastCompletedDate == today, it.lastCompletedDate, it.stackAfter)
            },
            reminders = core.rem.map { ReminderItem(it.id, it.title, it.dueDate, it.recurrence, it.completed) },
            events = core.ev.map { CalendarEventItem(it.id, it.date, it.time, it.title, it.recurrence) },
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
                CareProduct(
                    it.id,
                    it.name,
                    it.category,
                    it.expiryDate,
                    it.dosePerDay,
                    if (it.doseLogDate == today) it.dosesTakenToday else 0,
                    it.doseLogDate,
                    it.stockCount,
                    it.refillThreshold,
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
            trips = extra.trips.map {
                TripRecord(it.id, it.title, it.destination, it.startDate, it.endDate, it.active, it.packingCsv, it.itineraryCsv)
            },
            checkIns = extra.checkIns.associate { c ->
                c.date to DailyCheckIn(
                    c.date,
                    c.hydrationGlasses,
                    c.mood?.let { m -> runCatching { MoodOption.valueOf(m) }.getOrNull() },
                    c.moodNote,
                    c.energy,
                    c.sleepHours,
                    c.focusMinutes,
                    c.goodThing1,
                    c.goodThing2,
                    c.goodThing3,
                    c.isRestDay,
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OjasUiState())

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(10)}"

    // =========================================================================
    // Custom Authentication (Built from scratch — isolated `ojas` Supabase Auth)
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
            }
            is AuthOutcome.EmailConfirmationSent -> {
                authUi.value = AuthUiMeta(pendingEmail = res.email)
            }
            is AuthOutcome.Failure -> {
                authUi.value = AuthUiMeta(error = res.message)
            }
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
            }
            is AuthOutcome.EmailConfirmationSent -> {
                authUi.value = AuthUiMeta(pendingEmail = res.email)
            }
            is AuthOutcome.Failure -> {
                authUi.value = AuthUiMeta(error = res.message)
            }
        }
    }

    fun signOut() = viewModelScope.launch {
        val current = authStore.sessionFlow.value
        if (current != null) {
            cloud.signOut(current.accessToken)
        }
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
    // Hybrid Online + Offline Cloud Sync (`ojas.user_snapshots` + `ojas-moments`)
    // =========================================================================

    fun pushCloudSnapshot(force: Boolean = false) = viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        syncStatusFlow.value = CloudSyncStatus(phase = CloudSyncPhase.SYNCING, message = "Syncing to Ojas cloud…")
        val snap = buildCloudSnapshot(uiState.value)

        // Upload any local separate photo files to private `ojas-moments` bucket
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
                    message = "Synced to your private Ojas cloud",
                )
            }
            is CloudPushOutcome.Conflict -> {
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.CONFLICT,
                    lastSyncedAt = out.serverUpdatedAt,
                    message = "Another device updated Ojas. Choose Pull Cloud or Overwrite.",
                )
            }
            CloudPushOutcome.NewerSchema -> {
                syncStatusFlow.value = CloudSyncStatus(
                    phase = CloudSyncPhase.ERROR,
                    message = "A newer Ojas version saved your cloud data. Update the app first.",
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
                // Download any missing separate moment photo files into local private storage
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
            CloudPullOutcome.Empty -> {
                // First time signed in — push local offline data up cleanly
                pushCloudSnapshot(force = true)
            }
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
        hydrationTarget = s.settings.hydrationTarget,
        bottleSizeMl = s.settings.bottleSizeMl,
        monthlyIncomeInr = s.settings.monthlyIncomeInr,
        savingsTargetInr = s.settings.savingsTargetInr,
        noSpendStreak = s.settings.noSpendStreak,
        schedule = s.schedule.map { CloudScheduleDto(it.id, it.date, it.time, it.title, it.subtitle, it.completed) },
        priorityTasks = s.priorityTasks.map { CloudPriorityTaskDto(it.id, it.date, it.title, it.tier.name, it.completed, it.sourceAuditArea) },
        habits = s.habits.map { CloudHabitDto(it.id, it.label, it.streak, it.lastCompletedDate, it.stackAfter) },
        reminders = s.reminders.map { CloudReminderDto(it.id, it.title, it.dueDate, it.recurrence, it.completed) },
        events = s.events.map { CloudEventDto(it.id, it.date, it.time, it.title, it.recurrence) },
        careSteps = s.careSteps.map { CloudCareStepDto(it.id, it.group.name, it.title, it.note, it.completedDate) },
        careProducts = s.careProducts.map { CloudCareProductDto(it.id, it.name, it.category, it.expiryDate, it.dosePerDay, it.dosesTakenToday, it.doseLogDate, it.stockCount, it.refillThreshold) },
        groceries = s.groceries.map { CloudGroceryDto(it.id, it.label, it.quantity, it.category.name, it.checked, it.inPantry, it.expiryDate) },
        finance = s.finance.map { CloudFinanceDto(it.id, it.date, it.label, it.amountInr, it.isSaving, it.category.name) },
        bills = s.bills.map { CloudBillDto(it.id, it.title, it.category.name, it.amountInr, it.dueDay, it.paidYearMonth) },
        letters = s.letters.map { CloudLetterDto(it.id, it.title, it.content, it.writtenAt, it.unlockDate, it.sealed, it.openedAt) },
        moments = s.moments.map { CloudMomentDto(it.id, it.date, it.caption, it.imageFileName, it.mood.name) },
        wishes = s.wishes.map { CloudWishDto(it.id, it.title, it.category, it.status.name, it.targetDate) },
        notes = s.notes.map { CloudNoteDto(it.id, it.title, it.content, it.tag, it.pinned, it.updatedDate) },
        lifeWheel = s.lifeWheel.map { lw ->
            val csv = LifeWheelArea.entries.joinToString(",") { "${it.name}=${lw.scores[it] ?: 6}" }
            CloudLifeWheelDto(lw.id, lw.date, csv, lw.reflection)
        },
        trips = s.trips.map { CloudTripDto(it.id, it.title, it.destination, it.startDate, it.endDate, it.active, it.packingCsv, it.itineraryCsv) },
        checkIns = s.checkIns.values.map {
            CloudCheckInDto(it.date, it.hydrationGlasses, it.mood?.name, it.moodNote, it.energy, it.sleepHours, it.focusMinutes, it.goodThing1, it.goodThing2, it.goodThing3, it.isRestDay)
        },
    )

    private suspend fun applyCloudSnapshotToLocal(snap: OjasCloudSnapshot) {
        prefs.updateSettings { cur ->
            cur.copy(
                displayName = snap.displayName.ifBlank { cur.displayName },
                dailyIntention = snap.dailyIntention.ifBlank { cur.dailyIntention },
                theme = runCatching { OjasThemeId.valueOf(snap.theme) }.getOrDefault(cur.theme),
                surfaceStyle = runCatching { SurfaceStyle.valueOf(snap.surfaceStyle) }.getOrDefault(cur.surfaceStyle),
                hydrationTarget = snap.hydrationTarget.coerceIn(4, 16),
                bottleSizeMl = snap.bottleSizeMl.coerceIn(100, 2000),
                monthlyIncomeInr = snap.monthlyIncomeInr.coerceAtLeast(0.0),
                savingsTargetInr = snap.savingsTargetInr.coerceAtLeast(1.0),
                noSpendStreak = snap.noSpendStreak.coerceAtLeast(0),
            )
        }
        db.withTransaction {
            snap.schedule.forEach { dao.upsertSchedule(ScheduleEntity(it.id, it.date, it.time, it.title, it.subtitle, it.completed)) }
            snap.priorityTasks.forEach { dao.upsertPriorityTask(PriorityTaskEntity(it.id, it.date, it.title, it.tier, it.completed, it.sourceAuditArea)) }
            snap.habits.forEach { dao.upsertHabit(HabitEntity(it.id, it.label, it.streak, it.lastCompletedDate, it.stackAfter)) }
            snap.reminders.forEach { dao.upsertReminder(ReminderEntity(it.id, it.title, it.dueDate, it.recurrence, it.completed)) }
            snap.events.forEach { dao.upsertEvent(CalendarEventEntity(it.id, it.date, it.time, it.title, it.recurrence)) }
            snap.careSteps.forEach { dao.upsertCareStep(CareStepEntity(it.id, it.groupName, it.title, it.note, it.completedDate)) }
            snap.careProducts.forEach { dao.upsertCareProduct(CareProductEntity(it.id, it.name, it.category, it.expiryDate, it.dosePerDay, it.dosesTakenToday, it.doseLogDate, it.stockCount, it.refillThreshold)) }
            snap.groceries.forEach { dao.upsertGrocery(GroceryEntity(it.id, it.label, it.quantity, it.category, it.checked, it.inPantry, it.expiryDate)) }
            snap.finance.forEach { dao.upsertFinance(FinanceEntity(it.id, it.date, it.label, it.amountInr, it.isSaving, it.category)) }
            snap.bills.forEach { dao.upsertBill(RecurringBillEntity(it.id, it.title, it.category, it.amountInr, it.dueDay, it.paidYearMonth)) }
            snap.letters.forEach { dao.upsertLetter(FutureLetterEntity(it.id, it.title, it.content, it.writtenAt, it.unlockDate, it.sealed, it.openedAt)) }
            snap.moments.forEach { dao.upsertMoment(PhotoMomentEntity(it.id, it.date, it.caption, it.imageFileName, it.mood)) }
            snap.wishes.forEach { dao.upsertWish(WishEntity(it.id, it.title, it.category, it.status, it.targetDate)) }
            snap.notes.forEach { dao.upsertNote(QuickNoteEntity(it.id, it.title, it.content, it.tag, it.pinned, it.updatedDate)) }
            snap.lifeWheel.forEach { dao.upsertLifeWheel(LifeWheelEntity(it.id, it.date, it.scoresCsv, it.reflection)) }
            snap.trips.forEach { dao.upsertTrip(TripEntity(it.id, it.title, it.destination, it.startDate, it.endDate, it.active, it.packingCsv, it.itineraryCsv)) }
            snap.checkIns.forEach { dao.upsertCheckIn(DailyCheckInEntity(it.date, it.hydrationGlasses, it.mood, it.moodNote, it.energy, it.sleepHours, it.focusMinutes, it.goodThing1, it.goodThing2, it.goodThing3, it.isRestDay)) }
        }
    }

    // =========================================================================
    // Domain Actions (instant local Room persistence — 100% offline capable!)
    // =========================================================================

    fun selectDate(iso: String) { selectedDate.value = iso }

    fun addSchedule(date: String, time: String, title: String, subtitle: String = "") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertSchedule(ScheduleEntity(newId("sch"), date, time.ifBlank { "09:00" }, title.trim().take(120), subtitle.trim().take(160), false))
    }

    fun toggleSchedule(item: ScheduleItem) = viewModelScope.launch {
        dao.upsertSchedule(ScheduleEntity(item.id, item.date, item.time, item.title, item.subtitle, !item.completed))
    }

    fun deleteSchedule(id: String) = viewModelScope.launch { dao.deleteSchedule(id) }

    fun addPriorityTask(date: String, title: String, tier: PriorityTier, auditArea: String? = null) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertPriorityTask(PriorityTaskEntity(newId("pt"), date, title.trim().take(120), tier.name, false, auditArea))
    }

    fun togglePriorityTask(task: PriorityTask) = viewModelScope.launch {
        dao.upsertPriorityTask(PriorityTaskEntity(task.id, task.date, task.title, task.tier.name, !task.completed, task.sourceAuditArea))
    }

    fun movePriorityTask(task: PriorityTask, nextDate: String) = viewModelScope.launch {
        dao.upsertPriorityTask(PriorityTaskEntity(task.id, nextDate, task.title, task.tier.name, task.completed, task.sourceAuditArea))
    }

    fun deletePriorityTask(id: String) = viewModelScope.launch { dao.deletePriorityTask(id) }

    fun addHabit(label: String, stackAfter: String = "") = viewModelScope.launch {
        if (label.isBlank()) return@launch
        dao.upsertHabit(HabitEntity(newId("hab"), label.trim().take(60), 0, "", stackAfter.trim().take(80)))
    }

    fun toggleHabit(habit: HabitItem, dateIso: String) = viewModelScope.launch {
        val done = habit.lastCompletedDate == dateIso
        val nextStreak = if (done) maxOf(0, habit.streak - 1) else habit.streak + 1
        dao.upsertHabit(HabitEntity(habit.id, habit.label, nextStreak, if (done) "" else dateIso, habit.stackAfter))
    }

    fun deleteHabit(id: String) = viewModelScope.launch { dao.deleteHabit(id) }

    fun addReminder(title: String, dueDate: String = "", recurrence: String = "none") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertReminder(ReminderEntity(newId("rem"), title.trim().take(120), dueDate, recurrence, false))
    }

    fun toggleReminder(item: ReminderItem) = viewModelScope.launch {
        dao.upsertReminder(ReminderEntity(item.id, item.title, item.dueDate, item.recurrence, !item.completed))
    }

    fun deleteReminder(id: String) = viewModelScope.launch { dao.deleteReminder(id) }

    fun addEvent(date: String, time: String, title: String, recurrence: String = "none") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertEvent(CalendarEventEntity(newId("ev"), date, time, title.trim().take(120), recurrence))
    }

    fun deleteEvent(id: String) = viewModelScope.launch { dao.deleteEvent(id) }

    private suspend fun updateCheckIn(dateIso: String, transform: (DailyCheckIn) -> DailyCheckIn) {
        val cur = uiState.value.checkIns[dateIso] ?: DailyCheckIn(date = dateIso)
        val next = transform(cur)
        dao.upsertCheckIn(
            DailyCheckInEntity(
                date = dateIso,
                hydrationGlasses = next.hydrationGlasses.coerceIn(0, 20),
                mood = next.mood?.name,
                moodNote = next.moodNote.take(180),
                energy = next.energy.coerceIn(0, 5),
                sleepHours = next.sleepHours.coerceIn(0f, 16f),
                focusMinutes = next.focusMinutes.coerceAtLeast(0),
                goodThing1 = next.goodThing1.take(160),
                goodThing2 = next.goodThing2.take(160),
                goodThing3 = next.goodThing3.take(160),
                isRestDay = next.isRestDay,
            ),
        )
    }

    fun setHydration(dateIso: String, glasses: Int) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(hydrationGlasses = glasses) } }
    fun setMood(dateIso: String, mood: MoodOption) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(mood = mood) } }
    fun setEnergy(dateIso: String, level: Int) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(energy = level) } }
    fun logSleep(dateIso: String, hours: Float) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(sleepHours = hours) } }
    fun addFocusMinutes(dateIso: String, minutes: Int) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(focusMinutes = it.focusMinutes + minutes) } }
    fun saveThreeGoodThings(dateIso: String, g1: String, g2: String, g3: String) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(goodThing1 = g1, goodThing2 = g2, goodThing3 = g3) } }
    fun toggleRestDay(dateIso: String) = viewModelScope.launch { updateCheckIn(dateIso) { it.copy(isRestDay = !it.isRestDay) } }

    fun addCareStep(group: CareGroup, title: String, note: String = "") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertCareStep(CareStepEntity(newId("cs"), group.name, title.trim().take(80), note.trim().take(160), ""))
    }

    fun toggleCareStep(step: CareStep, dateIso: String) = viewModelScope.launch {
        val nextDate = if (step.completedDate == dateIso) "" else dateIso
        dao.upsertCareStep(CareStepEntity(step.id, step.group.name, step.title, step.note, nextDate))
    }

    fun deleteCareStep(id: String) = viewModelScope.launch { dao.deleteCareStep(id) }

    fun addCareProduct(name: String, category: String, expiryDate: String, dosePerDay: Int, stockCount: Int?) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        dao.upsertCareProduct(CareProductEntity(newId("cp"), name.trim().take(80), category, expiryDate, dosePerDay, 0, "", stockCount, 5))
    }

    fun logDose(product: CareProduct) = viewModelScope.launch {
        val today = IndianFormat.todayIso()
        dao.upsertCareProduct(
            CareProductEntity(
                product.id, product.name, product.category, product.expiryDate,
                product.dosePerDay, product.dosesTakenToday + 1, today,
                product.stockCount?.let { maxOf(0, it - 1) }, product.refillThreshold,
            ),
        )
    }

    fun refillProduct(product: CareProduct, addQty: Int = 30) = viewModelScope.launch {
        dao.upsertCareProduct(
            CareProductEntity(
                product.id, product.name, product.category, product.expiryDate,
                product.dosePerDay, product.dosesTakenToday, product.doseLogDate,
                (product.stockCount ?: 0) + addQty, product.refillThreshold,
            ),
        )
    }

    fun deleteCareProduct(id: String) = viewModelScope.launch { dao.deleteCareProduct(id) }

    fun addGrocery(label: String, quantity: String, category: GroceryCategory, inPantry: Boolean, expiryDate: String) =
        viewModelScope.launch {
            if (label.isBlank()) return@launch
            val suggestion = IndianFormat.suggestGroceryDefaults(label)
            val resolvedCat = suggestion?.second ?: category
            val resolvedExp = expiryDate.ifBlank {
                suggestion?.first?.let { days -> LocalDate.now().plusDays(days.toLong()).toString() } ?: ""
            }
            dao.upsertGrocery(GroceryEntity(newId("gr"), label.trim().take(80), quantity.trim().take(24), resolvedCat.name, false, inPantry, resolvedExp))
        }

    fun toggleGrocery(item: GroceryItem) = viewModelScope.launch {
        dao.upsertGrocery(GroceryEntity(item.id, item.label, item.quantity, item.category.name, !item.checked, item.inPantry, item.expiryDate))
    }

    fun moveGroceryToPantry(item: GroceryItem) = viewModelScope.launch {
        dao.upsertGrocery(GroceryEntity(item.id, item.label, item.quantity, item.category.name, false, true, item.expiryDate))
    }

    fun deleteGrocery(id: String) = viewModelScope.launch { dao.deleteGrocery(id) }

    fun addFinance(label: String, amountInr: Double, isSaving: Boolean, category: MoneyCategory) = viewModelScope.launch {
        if (amountInr <= 0) return@launch
        dao.upsertFinance(
            FinanceEntity(newId("fin"), IndianFormat.todayIso(), label.trim().ifBlank { category.label }.take(100), amountInr, isSaving, category.name),
        )
    }

    fun deleteFinance(id: String) = viewModelScope.launch { dao.deleteFinance(id) }

    fun addBill(title: String, amountInr: Double, dueDay: Int, category: MoneyCategory) = viewModelScope.launch {
        if (title.isBlank() || amountInr <= 0) return@launch
        dao.upsertBill(RecurringBillEntity(newId("bill"), title.trim().take(80), category.name, amountInr, dueDay.coerceIn(1, 31), ""))
    }

    fun toggleBillPaid(bill: RecurringBill, yearMonth: String) = viewModelScope.launch {
        val nextYm = if (bill.paidYearMonth == yearMonth) "" else yearMonth
        dao.upsertBill(RecurringBillEntity(bill.id, bill.title, bill.category.name, bill.amountInr, bill.dueDay, nextYm))
    }

    fun deleteBill(id: String) = viewModelScope.launch { dao.deleteBill(id) }

    fun sealLetter(title: String, content: String, unlockDate: String) = viewModelScope.launch {
        if (title.isBlank() || content.isBlank()) return@launch
        dao.upsertLetter(FutureLetterEntity(newId("ltr"), title.trim().take(120), content.trim().take(8000), IndianFormat.todayIso(), unlockDate, true, null))
    }

    fun breakLetterSeal(letter: FutureLetter) = viewModelScope.launch {
        val today = IndianFormat.todayIso()
        if (!letter.sealed || letter.unlockDate > today) return@launch
        dao.upsertLetter(FutureLetterEntity(letter.id, letter.title, letter.content, letter.writtenAt, letter.unlockDate, false, today))
    }

    fun deleteLetter(id: String) = viewModelScope.launch { dao.deleteLetter(id) }

    fun addPhotoMoment(caption: String, pickedUri: Uri?, dateIso: String = IndianFormat.todayIso()) = viewModelScope.launch {
        if (caption.isBlank() && pickedUri == null) return@launch
        val savedFile = pickedUri?.let { images.savePickedImage(it) }
        dao.upsertMoment(
            PhotoMomentEntity(newId("mom"), dateIso, caption.trim().ifBlank { "Quiet moment" }.take(240), savedFile, (uiState.value.activeCheckIn.mood ?: MoodOption.OKAY).name),
        )
    }

    fun resolveMomentFile(fileName: String?): File? = images.resolveFile(fileName)

    fun deleteMoment(moment: PhotoMoment) = viewModelScope.launch {
        images.deleteFile(moment.imageFileName)
        dao.deleteMoment(moment.id)
    }

    fun addWish(title: String, category: String = "Growth", targetDate: String = "") = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertWish(WishEntity(newId("wsh"), title.trim().take(120), category, WishStatus.SOMEDAY.name, targetDate))
    }

    fun updateWishStatus(wish: WishItem, status: WishStatus) = viewModelScope.launch {
        dao.upsertWish(WishEntity(wish.id, wish.title, wish.category, status.name, wish.targetDate))
    }

    fun deleteWish(id: String) = viewModelScope.launch { dao.deleteWish(id) }

    fun addNote(title: String, content: String, tag: String = "") = viewModelScope.launch {
        if (title.isBlank() && content.isBlank()) return@launch
        dao.upsertNote(QuickNoteEntity(newId("nt"), title.trim().ifBlank { "Untitled" }.take(120), content.trim().take(6000), tag.trim().take(32), false, IndianFormat.todayIso()))
    }

    fun toggleNotePin(note: QuickNote) = viewModelScope.launch {
        dao.upsertNote(QuickNoteEntity(note.id, note.title, note.content, note.tag, !note.pinned, note.updatedDate))
    }

    fun deleteNote(id: String) = viewModelScope.launch { dao.deleteNote(id) }

    fun saveLifeWheel(scores: Map<LifeWheelArea, Int>, reflection: String = "") = viewModelScope.launch {
        val csv = LifeWheelArea.entries.joinToString(",") { "${it.name}=${(scores[it] ?: 6).coerceIn(1, 10)}" }
        dao.upsertLifeWheel(LifeWheelEntity(newId("lw"), IndianFormat.todayIso(), csv, reflection.trim().take(400)))
    }

    fun addTrip(title: String, destination: String, startDate: String, endDate: String) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        dao.upsertTrip(TripEntity(newId("tr"), title.trim().take(80), destination.trim().ifBlank { title.trim() }.take(80), startDate, endDate, false, "", ""))
    }

    fun toggleTripActive(trip: TripRecord) = viewModelScope.launch {
        dao.upsertTrip(TripEntity(trip.id, trip.title, trip.destination, trip.startDate, trip.endDate, !trip.active, trip.packingCsv, trip.itineraryCsv))
    }

    fun addTripPackingItem(trip: TripRecord, item: String) = viewModelScope.launch {
        val clean = item.trim().replace("|", " ").take(60)
        if (clean.isBlank()) return@launch
        val next = listOf(trip.packingCsv, "0:$clean").filter { it.isNotBlank() }.joinToString("|")
        dao.upsertTrip(TripEntity(trip.id, trip.title, trip.destination, trip.startDate, trip.endDate, trip.active, next, trip.itineraryCsv))
    }

    fun deleteTrip(id: String) = viewModelScope.launch { dao.deleteTrip(id) }

    // Settings
    fun setTheme(theme: OjasThemeId) = viewModelScope.launch { prefs.updateSettings { it.copy(theme = theme) } }
    fun setSurface(surface: SurfaceStyle) = viewModelScope.launch { prefs.updateSettings { it.copy(surfaceStyle = surface) } }
    fun setDisplayName(name: String) = viewModelScope.launch { prefs.updateSettings { it.copy(displayName = name) } }
    fun setDailyIntention(text: String) = viewModelScope.launch { prefs.updateSettings { it.copy(dailyIntention = text) } }
    fun setMonthlyIncome(amount: Double) = viewModelScope.launch { prefs.updateSettings { it.copy(monthlyIncomeInr = amount) } }
    fun setSavingsTarget(amount: Double) = viewModelScope.launch { prefs.updateSettings { it.copy(savingsTargetInr = amount) } }
    fun incrementNoSpend() = viewModelScope.launch { prefs.updateSettings { it.copy(noSpendStreak = it.noSpendStreak + 1) } }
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

private data class AuthSyncBundle(
    val session: OjasAuthSession?,
    val guest: Boolean,
    val authUi: AuthUiMeta,
    val sync: CloudSyncStatus,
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

private data class ExtraBundle(
    val trips: List<TripEntity>,
    val checkIns: List<DailyCheckInEntity>,
    val settings: OjasSettings,
    val selectedDate: String,
    val authSync: AuthSyncBundle,
)
