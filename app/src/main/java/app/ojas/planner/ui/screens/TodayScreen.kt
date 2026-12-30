package app.ojas.planner.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.MoodOption
import app.ojas.planner.domain.model.PriorityTier
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.ui.components.OjasDestination
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.components.OjasLivingBackdropHero
import app.ojas.planner.ui.components.WaterGlassVisual
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

private val HABIT_CATEGORIES = listOf("Morning", "Health", "Mind", "Evening")
private val HABIT_PRESETS = listOf(
    "Meditate 10m" to "Mind",
    "Read 20 pages" to "Mind",
    "Walk 8,000 steps" to "Health",
    "No added sugar" to "Health",
)

@Composable
fun TodayScreen(
    state: OjasUiState,
    vm: OjasViewModel,
    onNavigate: (OjasDestination) -> Unit,
) {
    val c = LocalOjasColors.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val selectedDate = state.selectedDateIso
    val checkIn = state.activeCheckIn

    // Focus timer state
    var focusPresetMin by remember { mutableIntStateOf(25) }
    var focusSecondsLeft by remember { mutableIntStateOf(25 * 60) }
    var focusRunning by remember { mutableStateOf(false) }

    LaunchedEffect(focusRunning) {
        while (focusRunning && focusSecondsLeft > 0) {
            delay(1000)
            focusSecondsLeft -= 1
            if (focusSecondsLeft == 0) {
                focusRunning = false
                vm.addFocusMinutes(selectedDate, focusPresetMin)
            }
        }
    }

    var newScheduleTitle by remember { mutableStateOf("") }
    var newScheduleTime by remember { mutableStateOf("09:00") }
    var newPriorityTitle by remember { mutableStateOf("") }
    var newHabitTitle by remember { mutableStateOf("") }
    var newHabitCategory by remember { mutableStateOf("Morning") }
    var newReminderTitle by remember { mutableStateOf("") }
    var moodNoteDraft by remember(selectedDate, checkIn.moodNote) { mutableStateOf(checkIn.moodNote) }
    var moodSavedBadge by remember { mutableStateOf(false) }
    var g1 by remember(selectedDate, checkIn.goodThing1) { mutableStateOf(checkIn.goodThing1) }
    var g2 by remember(selectedDate, checkIn.goodThing2) { mutableStateOf(checkIn.goodThing2) }
    var g3 by remember(selectedDate, checkIn.goodThing3) { mutableStateOf(checkIn.goodThing3) }
    var nightSavedBadge by remember { mutableStateOf(false) }

    // IST Greeting
    val greeting = remember(state.settings.displayName) {
        val hour = ZonedDateTime.now(ZoneId.of("Asia/Kolkata")).hour
        val base = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        val name = state.settings.displayName.trim()
        if (name.isNotEmpty()) "$base, $name" else base
    }

    val anchorDate = IndianFormat.parseIso(selectedDate) ?: LocalDate.now()
    val weekDates = remember(anchorDate) { IndianFormat.mondayWeekDates(anchorDate) }
    val daySchedule = state.schedule.filter { it.date == selectedDate }
    val top3 = state.priorityTasks.filter { it.date == selectedDate && it.tier == PriorityTier.TOP3 }
    val also = state.priorityTasks.filter { it.date == selectedDate && it.tier == PriorityTier.ALSO }
    val fromBefore = state.priorityTasks.filter { it.date.isNotBlank() && it.date < selectedDate && !it.completed }
    val todayCalories = state.foodLogs.filter { it.date == selectedDate }.sumOf { it.calories }
    val todayWorkouts = state.workouts.count { it.date == selectedDate }
    val habitsDoneToday = state.habits.count { selectedDate in it.completedDates }

    // Bloom-inspired Small Wins & Level calculation
    val smallWinsToday = daySchedule.count { it.completed } +
        (top3 + also).count { it.completed } +
        habitsDoneToday +
        todayWorkouts +
        (if (checkIn.hydrationGlasses >= state.settings.hydrationTarget) 1 else 0) +
        (if (checkIn.stepsCount >= state.settings.dailyStepGoal) 1 else 0)
    val totalXp = state.habits.sumOf { it.completedDates.size * 15 } +
        state.workouts.size * 40 +
        state.priorityTasks.count { it.completed } * 20 +
        state.checkIns.values.count { it.hydrationGlasses >= 6 } * 10
    val ojasLevel = 1 + (totalXp / 150)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Living IST Animated Atmosphere Backdrop Hero
        item {
            OjasLivingBackdropHero(
                greeting = greeting,
                dateLabel = IndianFormat.formatDdMmYyyy(selectedDate),
                dailyIntention = state.settings.dailyIntention,
                backdropMode = state.settings.backdropMode,
                smallWinsCount = smallWinsToday,
                levelNumber = ojasLevel,
                stepsText = if (checkIn.stepsCount >= 1000) "${"%.1f".format(checkIn.stepsCount / 1000f)}k" else "${checkIn.stepsCount}",
                waterText = "${checkIn.hydrationGlasses}/${state.settings.hydrationTarget}",
                caloriesText = "${todayCalories} kcal",
                habitsText = "$habitsDoneToday/${state.habits.size}",
                onSelectBackdrop = vm::setBackdropMode,
                onStepsTap = { onNavigate(OjasDestination.WELLNESS) },
                onCaloriesTap = { onNavigate(OjasDestination.WELLNESS) },
            )
        }

        // Monday-First 7-Day Week Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val shortLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                weekDates.forEachIndexed { idx, d ->
                    val iso = d.toString()
                    val selected = iso == selectedDate
                    val hasLogs = state.checkIns[iso]?.let { it.hydrationGlasses > 0 || it.stepsCount > 0 || it.mood != null } == true ||
                        state.habits.any { iso in it.completedDates }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) c.accent else c.cardGlass)
                            .border(1.dp, if (selected) c.accent else c.border, RoundedCornerShape(18.dp))
                            .clickable { vm.selectDate(iso) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = shortLabels[idx],
                            fontSize = 10.sp,
                            color = if (selected) c.onAccent.copy(alpha = 0.85f) else c.inkMuted,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = d.dayOfMonth.toString(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) c.onAccent else c.ink,
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        !hasLogs -> Color.Transparent
                                        selected -> c.onAccent
                                        else -> c.accent
                                    },
                                ),
                        )
                    }
                }
            }
        }

        // Upgraded Realistic Wave Hydration Carafe Card
        item {
            val totalMl = checkIn.hydrationGlasses * state.settings.bottleSizeMl
            val targetMl = state.settings.hydrationTarget * state.settings.bottleSizeMl
            val pct = if (targetMl > 0) ((totalMl.toFloat() / targetMl) * 100f).toInt().coerceAtMost(200) else 0
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    WaterGlassVisual(
                        fillRatio = checkIn.hydrationGlasses.toFloat() / state.settings.hydrationTarget.coerceAtLeast(1),
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.HYDRATION, size = 22.dp)
                            Text("Hydration", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                            Spacer(Modifier.weight(1f))
                            Text("$pct%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.accent)
                        }
                        Text(
                            text = "${"%.2f".format(totalMl / 1000f)} L / ${"%.1f".format(targetMl / 1000f)} L",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.ink,
                        )
                        Text(
                            text = "${checkIn.hydrationGlasses} of ${state.settings.hydrationTarget} glasses (${state.settings.bottleSizeMl} ml)",
                            fontSize = 11.5.sp,
                            color = c.inkMuted,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SmallPillButton("+250ml", highlighted = true) {
                                if (state.settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                vm.setHydration(selectedDate, minOf(24, checkIn.hydrationGlasses + 1))
                            }
                            SmallPillButton("+500ml", highlighted = false) {
                                if (state.settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                vm.setHydration(selectedDate, minOf(24, checkIn.hydrationGlasses + 2))
                            }
                            SmallPillButton("−", highlighted = false) {
                                vm.setHydration(selectedDate, maxOf(0, checkIn.hydrationGlasses - 1))
                            }
                        }
                    }
                }
            }
        }

        // Priority Tiers (Top 3 · Also Today · From Before)
        item {
            LiquidGlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.MUST_DO, size = 24.dp)
                        Text("Priority tiers", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                    }
                    Text("${top3.size}/3 Top", fontSize = 11.sp, color = c.inkMuted)
                }
                Spacer(Modifier.height(8.dp))
                if (top3.isEmpty() && also.isEmpty()) {
                    Text("Pick up to 3 focused priorities for today.", fontSize = 12.sp, color = c.inkMuted)
                }
                (top3 + also).forEachIndexed { idx, task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.insetWell)
                            .clickable {
                                if (state.settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                vm.togglePriorityTask(task)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CheckCircle(checked = task.completed, badge = if (task.tier == PriorityTier.TOP3) "${idx + 1}" else null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = task.title,
                            fontSize = 13.sp,
                            color = if (task.completed) c.inkMuted else c.ink,
                            textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { vm.deletePriorityTask(task.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (fromBefore.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Carried over (${fromBefore.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.warnFg)
                    fromBefore.take(3).forEach { old ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(old.title, fontSize = 12.sp, color = c.ink, modifier = Modifier.weight(1f))
                            SmallPillButton("Move today", highlighted = false) { vm.movePriorityTask(old, selectedDate) }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OjasGlassTextField(
                        value = newPriorityTitle,
                        onValueChange = { newPriorityTitle = it },
                        placeholder = "Add priority task…",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassButton(
                        onClick = {
                            if (newPriorityTitle.isNotBlank()) {
                                val tier = if (top3.size < 3) PriorityTier.TOP3 else PriorityTier.ALSO
                                vm.addPriorityTask(selectedDate, newPriorityTitle, tier)
                                newPriorityTitle = ""
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Day Schedule with Native TimePicker
        item {
            LiquidGlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.MORNING_PLAN, size = 24.dp)
                        Text("Day schedule", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                    }
                    Text("${daySchedule.count { it.completed }}/${daySchedule.size}", fontSize = 12.sp, color = c.inkMuted)
                }
                Spacer(Modifier.height(8.dp))
                if (daySchedule.isEmpty()) {
                    Text("Open schedule — tap time & add a block below.", fontSize = 12.sp, color = c.inkMuted)
                }
                daySchedule.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.toggleSchedule(item) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CheckCircle(checked = item.completed)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = IndianFormat.formatTime12h(item.time),
                            fontSize = 11.sp,
                            color = c.inkMuted,
                            modifier = Modifier.width(66.dp),
                        )
                        Text(
                            text = item.title,
                            fontSize = 13.sp,
                            color = if (item.completed) c.inkMuted else c.ink,
                            textDecoration = if (item.completed) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { vm.deleteSchedule(item.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SmallPillButton(IndianFormat.formatTime12h(newScheduleTime), highlighted = false) {
                        val parts = newScheduleTime.split(":")
                        val h = parts.getOrNull(0)?.toIntOrNull() ?: 9
                        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        TimePickerDialog(context, { _, hh, mm ->
                            newScheduleTime = "%02d:%02d".format(hh, mm)
                        }, h, m, false).show()
                    }
                    OjasGlassTextField(
                        value = newScheduleTitle,
                        onValueChange = { newScheduleTitle = it },
                        placeholder = "Add time block…",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassButton(
                        onClick = {
                            if (newScheduleTitle.isNotBlank()) {
                                vm.addSchedule(selectedDate, newScheduleTime, newScheduleTitle)
                                newScheduleTitle = ""
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Bloom-Enhanced Habits Card (Mon–Sun Dots + Weekly % + Bloom Growth Stage + Presets)
        item {
            val weekIsoList = weekDates.map { it.toString() }
            val possibleWeekChecks = state.habits.size * 7
            val actualWeekChecks = state.habits.sumOf { h -> weekIsoList.count { it in h.completedDates } }
            val weekPct = if (possibleWeekChecks > 0) ((actualWeekChecks * 100f) / possibleWeekChecks).toInt() else 0

            LiquidGlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.RECURRING, size = 24.dp)
                        Column {
                            Text("Habits & Rituals", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                            Text("Tap any weekday dot · Zero double-count", fontSize = 11.sp, color = c.inkMuted)
                        }
                    }
                    if (state.habits.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.accentSoft)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text("$weekPct% wk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.accent)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (state.habits.isEmpty()) {
                    Text("Quick-add a starter habit or create your own:", fontSize = 12.sp, color = c.inkMuted)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        HABIT_PRESETS.forEach { (title, cat) ->
                            SmallPillButton("+ $title", highlighted = false) {
                                vm.addHabit(title, cat)
                            }
                        }
                    }
                } else {
                    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
                    state.habits.forEach { h ->
                        val bloomStage = when {
                            h.streak >= 14 -> "In Bloom" to c.successFg
                            h.streak >= 7 -> "Budding" to c.accent
                            h.streak >= 3 -> "Sprout" to Color(0xFF228FA3)
                            else -> "Seed" to c.inkMuted
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(c.insetWell)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(h.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(h.category, fontSize = 10.5.sp, color = c.inkMuted)
                                        Text("·", fontSize = 10.5.sp, color = c.inkMuted)
                                        Text(bloomStage.first, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = bloomStage.second)
                                        if (h.streak > 0) {
                                            Text("· ${h.streak}d streak", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = c.accent)
                                        }
                                    }
                                }
                                IconButton(onClick = { vm.deleteHabit(h.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                weekIsoList.forEachIndexed { i, dayIso ->
                                    val checked = dayIso in h.completedDates
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                if (state.settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                vm.toggleHabit(h, dayIso)
                                            }
                                            .padding(2.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(if (checked) c.accent else c.cardPaper)
                                                .border(1.dp, if (checked) c.accent else c.border, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (checked) {
                                                Icon(Icons.Rounded.Check, null, tint = c.onAccent, modifier = Modifier.size(14.dp))
                                            } else {
                                                Text(dayLetters[i], fontSize = 10.sp, color = c.inkMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HABIT_CATEGORIES.forEach { cat ->
                        SmallPillButton(cat, highlighted = newHabitCategory == cat) { newHabitCategory = cat }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OjasGlassTextField(
                        value = newHabitTitle,
                        onValueChange = { newHabitTitle = it },
                        placeholder = "Add daily habit…",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassButton(
                        onClick = {
                            if (newHabitTitle.isNotBlank()) {
                                vm.addHabit(newHabitTitle, newHabitCategory)
                                newHabitTitle = ""
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) { Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp)) }
                }
            }
        }

        // Focus Timer Card
        item {
            val totalSec = (focusPresetMin * 60).coerceAtLeast(1)
            val progress = 1f - (focusSecondsLeft.toFloat() / totalSec)
            LiquidGlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.FOCUS_TIMER, size = 30.dp)
                        Column {
                            Text("Focus timer", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                            Text("${checkIn.focusMinutes} min logged today", fontSize = 12.sp, color = c.inkMuted)
                        }
                    }
                    val mm = "%02d".format(focusSecondsLeft / 60)
                    val ss = "%02d".format(focusSecondsLeft % 60)
                    Text("$mm:$ss", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = c.accent)
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(c.insetWell)) {
                    Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(6.dp).clip(CircleShape).background(c.accent))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(15, 25, 45).forEach { m ->
                        SmallPillButton("${m}m", highlighted = focusPresetMin == m) {
                            focusRunning = false
                            focusPresetMin = m
                            focusSecondsLeft = m * 60
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    OjasGlassButton(
                        onClick = { focusRunning = !focusRunning },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Icon(if (focusRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (focusRunning) "Pause" else "Start", color = c.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = {
                        focusRunning = false
                        focusSecondsLeft = focusPresetMin * 60
                    }) {
                        Icon(Icons.Rounded.Refresh, "Reset", tint = c.inkMuted)
                    }
                }
            }
        }

        // Upgraded Mood & Energy Card (Live Insight + Note + 7-Day Sparkline!)
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OjasLiquidIcon(icon = OjasIcon.MOOD_CHECK, size = 24.dp)
                    Column {
                        Text("Mood & Energy", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                        Text("Log how you feel & track your 7-day trend", fontSize = 11.sp, color = c.inkMuted)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MoodOption.entries.forEach { m ->
                        val active = checkIn.mood == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) c.accent else c.insetWell)
                                .clickable { vm.setMood(selectedDate, m) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = m.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (active) c.onAccent else c.ink,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Energy", fontSize = 12.sp, color = c.inkMuted)
                    (1..5).forEach { lvl ->
                        val active = checkIn.energy == lvl
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) c.accent else c.insetWell)
                                .clickable { vm.setEnergy(selectedDate, lvl) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("$lvl", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (active) c.onAccent else c.ink)
                        }
                    }
                }

                // Live Vibe Summary Banner
                if (checkIn.mood != null || checkIn.energy > 0) {
                    Spacer(Modifier.height(10.dp))
                    val vibeText = when {
                        checkIn.mood in listOf(MoodOption.GREAT, MoodOption.GOOD) && checkIn.energy >= 4 ->
                            "Peak flow (${checkIn.mood?.label}, Energy ${checkIn.energy}/5) — great window for deep work or a gym session."
                        checkIn.mood in listOf(MoodOption.ROUGH, MoodOption.LOW) || checkIn.energy in 1..2 ->
                            "Gentle day (${checkIn.mood?.label ?: "Low"}, Energy ${checkIn.energy}/5) — hydrate, take a walk, or try Zen breathing."
                        else ->
                            "Steady rhythm (${checkIn.mood?.label ?: "Calm"}, Energy ${if (checkIn.energy > 0) "${checkIn.energy}/5" else "not set"}) — saved to your weekly check-in."
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.accentSoft)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Text(vibeText, fontSize = 11.5.sp, color = c.ink, lineHeight = 16.sp)
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OjasGlassTextField(
                        value = moodNoteDraft,
                        onValueChange = { moodNoteDraft = it; moodSavedBadge = false },
                        placeholder = "One line on what shaped your mood…",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassButton(
                        onClick = {
                            vm.setMoodNote(selectedDate, moodNoteDraft)
                            moodSavedBadge = true
                        },
                        primary = false,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(if (moodSavedBadge) "Saved ✓" else "Save", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                    }
                }

                // 7-Day Mood & Energy Sparkline
                Spacer(Modifier.height(12.dp))
                Text("This week’s energy", fontSize = 11.sp, color = c.inkMuted)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    val dayShort = listOf("M", "T", "W", "T", "F", "S", "S")
                    weekDates.forEachIndexed { i, d ->
                        val ci = state.checkIns[d.toString()]
                        val lvl = ci?.energy ?: 0
                        val barH = if (lvl > 0) (lvl * 7).dp else 6.dp
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(barH)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (lvl > 0) c.accent.copy(alpha = 0.35f + lvl * 0.13f) else c.insetWell),
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(dayShort[i], fontSize = 9.5.sp, color = c.inkMuted)
                        }
                    }
                }
            }
        }

        // Reminders & Three Good Things
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OjasLiquidIcon(icon = OjasIcon.NOTIFICATIONS, size = 22.dp)
                    Text("Reminders", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                }
                Spacer(Modifier.height(6.dp))
                state.reminders.forEach { r ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { vm.toggleReminder(r) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CheckCircle(checked = r.completed)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            r.title,
                            fontSize = 13.sp,
                            color = if (r.completed) c.inkMuted else c.ink,
                            textDecoration = if (r.completed) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { vm.deleteReminder(r.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OjasGlassTextField(
                        value = newReminderTitle,
                        onValueChange = { newReminderTitle = it },
                        placeholder = "Add reminder…",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassButton(
                        onClick = {
                            if (newReminderTitle.isNotBlank()) {
                                vm.addReminder(newReminderTitle, selectedDate)
                                newReminderTitle = ""
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) { Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp)) }
                }
            }
        }

        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OjasLiquidIcon(icon = OjasIcon.GRATITUDE_JAR, size = 26.dp)
                    Column {
                        Text("Three good things", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                        Text("Evening wind-down reflection", fontSize = 11.sp, color = c.inkMuted)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OjasGlassTextField(value = g1, onValueChange = { g1 = it; nightSavedBadge = false }, placeholder = "1. A warm moment…")
                Spacer(Modifier.height(6.dp))
                OjasGlassTextField(value = g2, onValueChange = { g2 = it; nightSavedBadge = false }, placeholder = "2. Something handled calmly…")
                Spacer(Modifier.height(6.dp))
                OjasGlassTextField(value = g3, onValueChange = { g3 = it; nightSavedBadge = false }, placeholder = "3. One quiet comfort…")
                Spacer(Modifier.height(10.dp))
                OjasGlassButton(
                    onClick = {
                        vm.saveThreeGoodThings(selectedDate, g1, g2, g3)
                        nightSavedBadge = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (nightSavedBadge) "Saved to Journal ✓" else "Save night check-in",
                        color = c.onAccent,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun CheckCircle(checked: Boolean, badge: String? = null) {
    val c = LocalOjasColors.current
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (checked) c.accent else Color.Transparent)
            .border(1.5.dp, if (checked) c.accent else c.inkMuted.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(Icons.Rounded.Check, null, tint = c.onAccent, modifier = Modifier.size(14.dp))
        } else if (badge != null) {
            Text(badge, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
        }
    }
}

@Composable
fun SmallPillButton(label: String, highlighted: Boolean, onClick: () -> Unit) {
    val c = LocalOjasColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (highlighted) {
                    Brush.verticalGradient(listOf(c.accent.copy(alpha = 0.94f), c.accent))
                } else {
                    Brush.verticalGradient(listOf(c.chromeGlass, c.cardGlass))
                },
            )
            .border(1.dp, if (highlighted) Color.White.copy(alpha = 0.30f) else c.specularTop, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = if (highlighted) c.onAccent else c.ink,
        )
    }
}
