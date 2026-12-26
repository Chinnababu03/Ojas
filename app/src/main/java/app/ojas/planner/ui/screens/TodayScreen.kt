package app.ojas.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.MoodOption
import app.ojas.planner.domain.model.PriorityTier
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.ui.components.CairnVisual
import app.ojas.planner.ui.components.OjasDestination
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.components.WaterGlassVisual
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun TodayScreen(
    state: OjasUiState,
    vm: OjasViewModel,
    onNavigate: (OjasDestination) -> Unit,
) {
    val c = LocalOjasColors.current
    val haptics = LocalHapticFeedback.current
    val selectedDate = state.selectedDateIso
    val checkIn = state.activeCheckIn
    val pillars = remember(state.schedule, state.careSteps, state.priorityTasks, state.habits, selectedDate) {
        state.dayPillars(selectedDate)
    }
    val pct = state.dayPercent(selectedDate)

    // Focus timer local state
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
    var newReminderTitle by remember { mutableStateOf("") }
    var g1 by remember(selectedDate, checkIn.goodThing1) { mutableStateOf(checkIn.goodThing1) }
    var g2 by remember(selectedDate, checkIn.goodThing2) { mutableStateOf(checkIn.goodThing2) }
    var g3 by remember(selectedDate, checkIn.goodThing3) { mutableStateOf(checkIn.goodThing3) }

    val greeting = remember(state.settings.displayName) {
        val hour = LocalTime.now().hour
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Greeting Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = IndianFormat.formatDdMmYyyy(selectedDate),
                    fontSize = 12.sp,
                    color = c.inkMuted,
                )
                Text(
                    text = greeting,
                    fontFamily = FontFamily.Serif,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    SmallPillButton(
                        label = if (checkIn.isRestDay) "Rest day active" else "Freeze streaks",
                        highlighted = checkIn.isRestDay,
                        onClick = { vm.toggleRestDay(selectedDate) },
                    )
                    SmallPillButton(
                        label = "Care shelf",
                        highlighted = false,
                        onClick = { onNavigate(OjasDestination.CARE) },
                    )
                }
            }
        }

        // Flagship Hero Cairn Card
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CairnVisual(pillars = pillars)
                    Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                        Text(
                            text = "$pct%",
                            fontFamily = FontFamily.Serif,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.ink,
                        )
                        val doneTotal = pillars.sumOf { it.done } to pillars.sumOf { it.total }
                        Text(
                            text = "${doneTotal.first} of ${doneTotal.second} done",
                            fontSize = 12.sp,
                            color = c.inkMuted,
                        )
                        Spacer(Modifier.height(8.dp))
                        pillars.forEach { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(Color(p.colorHex)))
                                Spacer(Modifier.width(6.dp))
                                Text(p.label, fontSize = 12.sp, color = c.ink, modifier = Modifier.weight(1f))
                                Text("${p.done}/${p.total}", fontSize = 11.sp, color = c.inkMuted)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.insetWell)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "“${state.settings.dailyIntention}”",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.sp,
                        color = c.inkMuted,
                    )
                }
            }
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
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = d.dayOfMonth.toString(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) c.onAccent else c.ink,
                        )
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
                    Text("Pick up to 3 quiet priorities for today.", fontSize = 12.sp, color = c.inkMuted)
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
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                fontSize = 13.sp,
                                color = if (task.completed) c.inkMuted else c.ink,
                                textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                            )
                            task.sourceAuditArea?.let { area ->
                                Text("From Life Audit · $area", fontSize = 10.sp, color = c.accent)
                            }
                        }
                        IconButton(onClick = { vm.deletePriorityTask(task.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (fromBefore.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text("From before (${fromBefore.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.warnFg)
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

        // Day Schedule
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
                    Text("Open schedule — add a calm time block below.", fontSize = 12.sp, color = c.inkMuted)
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
                            modifier = Modifier.width(64.dp),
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
                    OjasGlassTextField(
                        value = newScheduleTime,
                        onValueChange = { newScheduleTime = it.take(5) },
                        placeholder = "09:00",
                        modifier = Modifier.width(80.dp),
                    )
                    OjasGlassTextField(
                        value = newScheduleTitle,
                        onValueChange = { newScheduleTitle = it },
                        placeholder = "Add block…",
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

        // Focus Timer Card
        item {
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

        // Hydration Water Glass Card
        item {
            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        WaterGlassVisual(
                            fillRatio = checkIn.hydrationGlasses.toFloat() / state.settings.hydrationTarget.coerceAtLeast(1),
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OjasLiquidIcon(icon = OjasIcon.HYDRATION, size = 20.dp)
                                Text("Hydration", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            }
                            Text(
                                "${checkIn.hydrationGlasses} / ${state.settings.hydrationTarget} glasses",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = c.ink,
                            )
                            Text(
                                "${checkIn.hydrationGlasses * state.settings.bottleSizeMl} ml · ${state.settings.bottleSizeMl} ml glass",
                                fontSize = 11.sp,
                                color = c.inkMuted,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(c.insetWell)
                                .clickable { vm.setHydration(selectedDate, maxOf(0, checkIn.hydrationGlasses - 1)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Remove, "Minus", tint = c.ink, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(c.accent)
                                .clickable {
                                    if (state.settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.setHydration(selectedDate, minOf(20, checkIn.hydrationGlasses + 1))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Add, "Pour glass", tint = c.onAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Mood & Energy Card
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OjasLiquidIcon(icon = OjasIcon.MOOD_CHECK, size = 24.dp)
                    Text("Mood & energy", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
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
            }
        }

        // Habits & Reminders
        item {
            LiquidGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OjasLiquidIcon(icon = OjasIcon.RECURRING, size = 24.dp)
                    Text("Habits", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                }
                Spacer(Modifier.height(8.dp))
                state.habits.forEach { h ->
                    val done = h.lastCompletedDate == selectedDate
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.toggleHabit(h, selectedDate) }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CheckCircle(checked = done)
                        Spacer(Modifier.width(10.dp))
                        Text(h.label, fontSize = 13.sp, color = c.ink, modifier = Modifier.weight(1f))
                        if (h.streak > 0) {
                            Text("${h.streak}d", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.successFg)
                        }
                        IconButton(onClick = { vm.deleteHabit(h.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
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
                                vm.addHabit(newHabitTitle)
                                newHabitTitle = ""
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) { Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp)) }
                }

                Spacer(Modifier.height(14.dp))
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

        // Three Good Things Evening Check-In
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
                OjasGlassTextField(value = g1, onValueChange = { g1 = it }, placeholder = "1. A warm moment…")
                Spacer(Modifier.height(6.dp))
                OjasGlassTextField(value = g2, onValueChange = { g2 = it }, placeholder = "2. Something handled calmly…")
                Spacer(Modifier.height(6.dp))
                OjasGlassTextField(value = g3, onValueChange = { g3 = it }, placeholder = "3. One quiet comfort…")
                Spacer(Modifier.height(10.dp))
                OjasGlassButton(
                    onClick = { vm.saveThreeGoodThings(selectedDate, g1, g2, g3) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save night check-in", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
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
