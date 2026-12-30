package app.ojas.planner.ui.screens

import android.app.DatePickerDialog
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.CalendarEventItem
import app.ojas.planner.domain.model.PriorityTier
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import app.ojas.planner.ui.theme.OjasLiquidSwitch
import app.ojas.planner.ui.theme.OjasSegmentedPill
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private enum class CalendarMode { MONTH, WEEK, YEAR, SHEET }

private val EVENT_CATEGORIES = listOf(
    "Meeting" to 0xFF0A84FFL,
    "Personal" to 0xFF229BB0L,
    "Health" to 0xFF2CA84DL,
    "Work" to 0xFF8374D1L,
    "Birthday" to 0xFFE47A59L,
)

private val RECURRENCE_OPTIONS = listOf("none" to "Once", "daily" to "Daily", "weekly" to "Weekly", "monthly" to "Monthly", "yearly" to "Yearly")
private val REMINDER_OPTIONS = listOf(0 to "None", 10 to "10m", 30 to "30m", 60 to "1 hr")

private fun categoryColor(cat: String): Color =
    Color(EVENT_CATEGORIES.firstOrNull { it.first.equals(cat, ignoreCase = true) }?.second ?: 0xFF0A84FFL)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    var mode by remember { mutableStateOf(CalendarMode.MONTH) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(state.selectedDateIso) }
    var editorEvent by remember { mutableStateOf<CalendarEventItem?>(null) }

    val selectedLocal = IndianFormat.parseIso(selectedDate) ?: LocalDate.now()
    val dayEvents = state.events.filter { it.date == selectedDate }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(
                        text = if (mode == CalendarMode.YEAR) "${currentMonth.year}" else IndianFormat.formatMonthYear(currentMonth.atDay(1)),
                        fontFamily = FontFamily.Serif,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink,
                    )
                    Text("Monday-first · Meetings & Events", fontSize = 11.5.sp, color = c.inkMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = {
                        currentMonth = if (mode == CalendarMode.YEAR) currentMonth.minusYears(1) else currentMonth.minusMonths(1)
                    }) { Icon(Icons.Rounded.ChevronLeft, "Previous", tint = c.ink) }
                    IconButton(onClick = {
                        currentMonth = if (mode == CalendarMode.YEAR) currentMonth.plusYears(1) else currentMonth.plusMonths(1)
                    }) { Icon(Icons.Rounded.ChevronRight, "Next", tint = c.ink) }
                    OjasGlassButton(
                        onClick = {
                            editorEvent = CalendarEventItem(
                                id = "",
                                date = selectedDate,
                                time = "10:00",
                                endTime = "11:00",
                                title = "",
                                category = "Meeting",
                                reminderMinutes = 10,
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Icon(Icons.Rounded.Add, "New event", tint = c.onAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Event", color = c.onAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(
                    CalendarMode.MONTH to "Month",
                    CalendarMode.WEEK to "Week",
                    CalendarMode.YEAR to "Year",
                    CalendarMode.SHEET to "Sheet",
                ),
                selected = mode,
                onSelect = { mode = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        when (mode) {
            CalendarMode.MONTH -> {
                item {
                    LiquidGlassCard {
                        val headers = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                        Row(Modifier.fillMaxWidth()) {
                            headers.forEach { h ->
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(h, fontSize = 11.sp, color = c.inkMuted)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val firstDay = currentMonth.atDay(1)
                        val offset = firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value
                        val daysInMonth = currentMonth.lengthOfMonth()
                        val cells = List(offset) { null } + (1..daysInMonth).toList()
                        cells.chunked(7).forEach { week ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                for (i in 0 until 7) {
                                    val day = week.getOrNull(i)
                                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        if (day != null) {
                                            val iso = currentMonth.atDay(day).toString()
                                            val isSelected = iso == selectedDate
                                            val dayEvs = state.events.filter { it.date == iso }
                                            Column(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) c.accent else Color.Transparent)
                                                    .clickable {
                                                        selectedDate = iso
                                                        vm.selectDate(iso)
                                                    },
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                            ) {
                                                Text(
                                                    "$day",
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) c.onAccent else c.ink,
                                                )
                                                if (dayEvs.isNotEmpty()) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        dayEvs.take(3).forEach { ev ->
                                                            Box(
                                                                Modifier
                                                                    .size(4.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (isSelected) c.onAccent else categoryColor(ev.category)),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OjasLiquidIcon(icon = OjasIcon.EVENT_PIN, size = 24.dp)
                                Column {
                                    Text(
                                        IndianFormat.formatDdMmYyyy(selectedDate),
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 19.sp,
                                        color = c.ink,
                                    )
                                    Text("${dayEvents.size} scheduled · Tap an event to edit", fontSize = 11.sp, color = c.inkMuted)
                                }
                            }
                            SmallPillButton("+ New", highlighted = true) {
                                editorEvent = CalendarEventItem(
                                    id = "",
                                    date = selectedDate,
                                    time = "10:00",
                                    endTime = "11:00",
                                    title = "",
                                    category = "Meeting",
                                    reminderMinutes = 10,
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        if (dayEvents.isEmpty()) {
                            Text("No meetings or events on this day yet.", fontSize = 12.sp, color = c.inkMuted)
                        }

                        dayEvents.forEach { ev ->
                            val accent = categoryColor(ev.category)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(c.insetWell)
                                    .clickable { editorEvent = ev }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier
                                        .width(4.dp)
                                        .height(42.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(ev.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                                    }
                                    val timeStr = when {
                                        ev.allDay -> "All day"
                                        ev.time.isNotBlank() && ev.endTime.isNotBlank() ->
                                            "${IndianFormat.formatTime12h(ev.time)} – ${IndianFormat.formatTime12h(ev.endTime)}"
                                        ev.time.isNotBlank() -> IndianFormat.formatTime12h(ev.time)
                                        else -> "Flexible time"
                                    }
                                    val meta = buildList {
                                        add(ev.category)
                                        add(timeStr)
                                        if (ev.recurrence != "none") add(ev.recurrence.replaceFirstChar { it.uppercase() })
                                        if (ev.reminderMinutes > 0) add("Alert ${ev.reminderMinutes}m")
                                    }.joinToString(" · ")
                                    Text(meta, fontSize = 11.sp, color = c.inkMuted)
                                    if (ev.location.isNotBlank()) {
                                        Text("Location: ${ev.location}", fontSize = 11.sp, color = accent)
                                    }
                                    if (ev.notes.isNotBlank()) {
                                        Text(ev.notes, fontSize = 11.sp, color = c.inkMuted, maxLines = 2)
                                    }
                                }
                                IconButton(onClick = { editorEvent = ev }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.Edit, "Edit", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { vm.deleteEvent(ev.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            CalendarMode.WEEK -> {
                item {
                    val week = IndianFormat.mondayWeekDates(selectedLocal)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(week) { day ->
                            val iso = day.toString()
                            val dayEv = state.events.filter { it.date == iso }
                            val daySch = state.schedule.filter { it.date == iso }
                            val dayPts = state.priorityTasks.filter { it.date == iso }
                            LiquidGlassCard(modifier = Modifier.width(225.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(day.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }, fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                                        Text(IndianFormat.formatShortDate(iso), fontSize = 11.sp, color = c.inkMuted)
                                    }
                                    SmallPillButton("+", highlighted = false) {
                                        selectedDate = iso
                                        editorEvent = CalendarEventItem("", iso, "10:00", "11:00", false, "", "", "", "Meeting", "none", 10)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                if (dayEv.isEmpty() && daySch.isEmpty() && dayPts.isEmpty()) {
                                    Text("Open day", fontSize = 12.sp, color = c.inkMuted)
                                }
                                dayEv.forEach { ev ->
                                    Text(
                                        "${if (ev.allDay) "All day" else IndianFormat.formatTime12h(ev.time)} · ${ev.title}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = categoryColor(ev.category),
                                        modifier = Modifier.clickable { editorEvent = ev }.padding(vertical = 2.dp),
                                    )
                                }
                                dayPts.forEach { t -> Text("• ${t.title}", fontSize = 12.sp, color = c.ink) }
                                daySch.forEach { s -> Text("${IndianFormat.formatTime12h(s.time)} · ${s.title}", fontSize = 11.sp, color = c.inkMuted) }
                            }
                        }
                    }
                }
            }

            CalendarMode.YEAR -> {
                item {
                    val year = currentMonth.year
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        (1..12).chunked(3).forEach { rowMonths ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowMonths.forEach { m ->
                                    val ym = YearMonth.of(year, m)
                                    val prefix = ym.toString()
                                    val count = state.events.count { it.date.startsWith(prefix) }
                                    LiquidGlassCard(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                currentMonth = ym
                                                mode = CalendarMode.MONTH
                                            },
                                        cornerRadius = 18.dp,
                                        contentPadding = PaddingValues(12.dp),
                                    ) {
                                        Text(ym.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }, fontFamily = FontFamily.Serif, fontSize = 16.sp, color = c.ink)
                                        Text("$count events", fontSize = 11.sp, color = if (count > 0) c.accent else c.inkMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            CalendarMode.SHEET -> {
                item {
                    val top3 = state.priorityTasks.filter { it.date == selectedDate && it.tier == PriorityTier.TOP3 }
                    val sch = state.schedule.filter { it.date == selectedDate }
                    LiquidGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.MORNING_PLAN, size = 26.dp)
                            Column {
                                Text("Ojas · Morning Plan Sheet", fontSize = 11.sp, color = c.accent, fontWeight = FontWeight.SemiBold)
                                Text(IndianFormat.formatDdMmYyyy(selectedDate), fontFamily = FontFamily.Serif, fontSize = 24.sp, color = c.ink)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("“${state.settings.dailyIntention}”", fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 13.sp, color = c.inkMuted)
                        Spacer(Modifier.height(12.dp))
                        Text("Events & Meetings", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                        if (dayEvents.isEmpty()) Text("No meetings scheduled.", fontSize = 12.sp, color = c.inkMuted)
                        dayEvents.forEach { ev -> Text("${if (ev.allDay) "All day" else IndianFormat.formatTime12h(ev.time)} — ${ev.title}", fontSize = 13.sp, color = c.ink) }
                        Spacer(Modifier.height(12.dp))
                        Text("Top 3 Priorities", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                        if (top3.isEmpty()) Text("No Top 3 set yet.", fontSize = 12.sp, color = c.inkMuted)
                        top3.forEachIndexed { idx, t -> Text("${idx + 1}. ${t.title}", fontSize = 13.sp, color = c.ink) }
                        Spacer(Modifier.height(12.dp))
                        Text("Schedule", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                        if (sch.isEmpty()) Text("Open flow.", fontSize = 12.sp, color = c.inkMuted)
                        sch.forEach { s -> Text("${IndianFormat.formatTime12h(s.time)} — ${s.title}", fontSize = 13.sp, color = c.ink) }
                    }
                }
            }
        }
    }

    // Advanced Frosted Event & Meeting Creator / Editor Bottom Sheet
    editorEvent?.let { draft ->
        ModalBottomSheet(
            onDismissRequest = { editorEvent = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = c.chromeGlass,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            EventEditorSheet(
                initial = draft,
                onDismiss = { editorEvent = null },
                onSave = { updated ->
                    vm.upsertEvent(updated)
                    selectedDate = updated.date
                    editorEvent = null
                },
                onDelete = if (draft.id.isNotBlank()) {
                    {
                        vm.deleteEvent(draft.id)
                        editorEvent = null
                    }
                } else null,
            )
        }
    }
}

@Composable
private fun EventEditorSheet(
    initial: CalendarEventItem,
    onDismiss: () -> Unit,
    onSave: (CalendarEventItem) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val c = LocalOjasColors.current
    val context = LocalContext.current

    var title by remember(initial) { mutableStateOf(initial.title) }
    var dateIso by remember(initial) { mutableStateOf(initial.date) }
    var allDay by remember(initial) { mutableStateOf(initial.allDay) }
    var startTime by remember(initial) { mutableStateOf(initial.time.ifBlank { "10:00" }) }
    var endTime by remember(initial) { mutableStateOf(initial.endTime.ifBlank { "11:00" }) }
    var category by remember(initial) { mutableStateOf(initial.category) }
    var location by remember(initial) { mutableStateOf(initial.location) }
    var recurrence by remember(initial) { mutableStateOf(initial.recurrence) }
    var reminderMin by remember(initial) { mutableIntStateOf(initial.reminderMinutes) }
    var notes by remember(initial) { mutableStateOf(initial.notes) }

    fun pickTime(current: String, onPicked: (String) -> Unit) {
        val parts = current.split(":")
        val hh = parts.getOrNull(0)?.toIntOrNull() ?: 10
        val mm = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(context, { _, h, m -> onPicked("%02d:%02d".format(h, m)) }, hh, mm, false).show()
    }

    fun pickDate() {
        val d = IndianFormat.parseIso(dateIso) ?: LocalDate.now()
        DatePickerDialog(context, { _, y, m, day ->
            dateIso = LocalDate.of(y, m + 1, day).toString()
        }, d.year, d.monthValue - 1, d.dayOfMonth).show()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (initial.id.isBlank()) "New Event or Meeting" else "Edit Event",
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                color = c.ink,
            )
            if (onDelete != null) {
                SmallPillButton("Delete", highlighted = false, onClick = onDelete)
            }
        }

        OjasGlassTextField(
            value = title,
            onValueChange = { title = it },
            label = "Title",
            placeholder = "e.g. Sprint Review / Doctor Visit / Dinner",
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Category", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = c.inkMuted)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                EVENT_CATEGORIES.forEach { (cat, _) ->
                    SmallPillButton(cat, highlighted = category == cat) { category = cat }
                }
            }
        }

        // Date & All-Day toggle
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Date", fontSize = 11.5.sp, color = c.inkMuted)
                SmallPillButton(IndianFormat.formatDdMmYyyy(dateIso), highlighted = false, onClick = ::pickDate)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("All day", fontSize = 13.sp, color = c.ink)
                OjasLiquidSwitch(checked = allDay, onCheckedChange = { allDay = it })
            }
        }

        // Native Start & End Time Pickers
        if (!allDay) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Start time", fontSize = 11.5.sp, color = c.inkMuted)
                    OjasGlassButton(
                        onClick = { pickTime(startTime) { startTime = it } },
                        primary = false,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 11.dp),
                    ) {
                        Text(IndianFormat.formatTime12h(startTime), color = c.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("End time", fontSize = 11.5.sp, color = c.inkMuted)
                    OjasGlassButton(
                        onClick = { pickTime(endTime) { endTime = it } },
                        primary = false,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 11.dp),
                    ) {
                        Text(IndianFormat.formatTime12h(endTime), color = c.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        OjasGlassTextField(
            value = location,
            onValueChange = { location = it },
            label = "Location or meeting link",
            placeholder = "Google Meet / Zoom / Office",
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Repeat", fontSize = 11.5.sp, color = c.inkMuted)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RECURRENCE_OPTIONS.forEach { (key, label) ->
                    SmallPillButton(label, highlighted = recurrence == key) { recurrence = key }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Reminder alert", fontSize = 11.5.sp, color = c.inkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                REMINDER_OPTIONS.forEach { (mins, label) ->
                    SmallPillButton(label, highlighted = reminderMin == mins) { reminderMin = mins }
                }
            }
        }

        OjasGlassTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "Agenda / Notes",
            placeholder = "Key talking points, preparation, or invitees…",
            singleLine = false,
            minLines = 2,
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OjasGlassButton(
                onClick = onDismiss,
                primary = false,
                modifier = Modifier.weight(1f),
            ) { Text("Cancel", color = c.ink, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
            OjasGlassButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            CalendarEventItem(
                                id = initial.id,
                                date = dateIso,
                                time = if (allDay) "" else startTime,
                                endTime = if (allDay) "" else endTime,
                                allDay = allDay,
                                title = title.trim(),
                                location = location.trim(),
                                notes = notes.trim(),
                                category = category,
                                recurrence = recurrence,
                                reminderMinutes = reminderMin,
                            ),
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.weight(1.4f),
            ) { Text("Save Event", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.height(10.dp))
    }
}
