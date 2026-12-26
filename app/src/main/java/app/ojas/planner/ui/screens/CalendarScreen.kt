package app.ojas.planner.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import app.ojas.planner.ui.theme.OjasSegmentedPill
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private enum class CalendarMode { MONTH, WEEK, YEAR, SHEET }

@Composable
fun CalendarScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    var mode by remember { mutableStateOf(CalendarMode.MONTH) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(state.selectedDateIso) }
    var evTitle by remember { mutableStateOf("") }
    var evTime by remember { mutableStateOf("") }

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
                    Text("Monday-first · 12h Indian locale", fontSize = 11.sp, color = c.inkMuted)
                }
                Row {
                    IconButton(onClick = {
                        currentMonth = if (mode == CalendarMode.YEAR) currentMonth.minusYears(1) else currentMonth.minusMonths(1)
                    }) { Icon(Icons.Rounded.ChevronLeft, "Previous", tint = c.ink) }
                    IconButton(onClick = {
                        currentMonth = if (mode == CalendarMode.YEAR) currentMonth.plusYears(1) else currentMonth.plusMonths(1)
                    }) { Icon(Icons.Rounded.ChevronRight, "Next", tint = c.ink) }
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
                                            val hasEvent = state.events.any { it.date == iso }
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
                                                if (hasEvent) {
                                                    Box(
                                                        Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) c.onAccent else c.accent),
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

                item {
                    LiquidGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.EVENT_PIN, size = 24.dp)
                            Column {
                                Text(
                                    IndianFormat.formatDdMmYyyy(selectedDate),
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 19.sp,
                                    color = c.ink,
                                )
                                Text("${dayEvents.size} events scheduled", fontSize = 11.sp, color = c.inkMuted)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        dayEvents.forEach { ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.insetWell)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(ev.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.ink)
                                    Text(
                                        if (ev.time.isNotBlank()) IndianFormat.formatTime12h(ev.time) else "All day",
                                        fontSize = 11.sp,
                                        color = c.inkMuted,
                                    )
                                }
                                IconButton(onClick = { vm.deleteEvent(ev.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OjasGlassTextField(
                                value = evTitle,
                                onValueChange = { evTitle = it },
                                placeholder = "Add event…",
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassTextField(
                                value = evTime,
                                onValueChange = { evTime = it.take(5) },
                                placeholder = "10:00",
                                modifier = Modifier.width(78.dp),
                            )
                            OjasGlassButton(
                                onClick = {
                                    if (evTitle.isNotBlank()) {
                                        vm.addEvent(selectedDate, evTime, evTitle)
                                        evTitle = ""
                                        evTime = ""
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp),
                            ) { Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp)) }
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
                            val daySch = state.schedule.filter { it.date == iso }
                            val dayPts = state.priorityTasks.filter { it.date == iso }
                            LiquidGlassCard(modifier = Modifier.width(210.dp)) {
                                Text(day.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }, fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                                Text(IndianFormat.formatShortDate(iso), fontSize = 11.sp, color = c.inkMuted)
                                Spacer(Modifier.height(8.dp))
                                if (daySch.isEmpty() && dayPts.isEmpty()) {
                                    Text("Open day", fontSize = 12.sp, color = c.inkMuted)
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
}
