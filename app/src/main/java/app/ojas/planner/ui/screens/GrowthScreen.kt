package app.ojas.planner.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import java.time.LocalDate

private enum class GrowthTab { HUB, TRIPS }

private val GOAL_CATEGORIES = listOf("Health", "Career", "Finance", "Learning", "Personal")

@Composable
fun GrowthScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val context = LocalContext.current
    var tab by remember { mutableStateOf(GrowthTab.HUB) }

    // Goal inputs
    var goalTitle by remember { mutableStateOf("") }
    var goalCat by remember { mutableStateOf("Health") }
    var goalTarget by remember { mutableStateOf("100") }
    var goalUnit by remember { mutableStateOf("%") }
    var goalDate by remember { mutableStateOf("") }

    // Trip inputs
    var tripTitle by remember { mutableStateOf("") }
    var tripDest by remember { mutableStateOf("") }
    var tripStart by remember { mutableStateOf(LocalDate.now().plusDays(14).toString()) }
    var packDrafts by remember { mutableStateOf(mapOf<String, String>()) }

    val bestStreak = state.habits.maxOfOrNull { it.streak } ?: 0
    val totalWorkouts = state.workouts.size
    val avgSteps = state.checkIns.values.filter { it.stepsCount > 0 }.map { it.stepsCount }.average().let { if (it.isNaN()) 0 else it.toInt() }
    val reachedGoals = state.personalGoals.count { it.completed }
    val avgGoalPct = if (state.personalGoals.isEmpty()) 0 else (state.personalGoals.map { it.progressFraction }.average() * 100).toInt()

    fun pickDate(current: String, onPicked: (String) -> Unit) {
        val d = IndianFormat.parseIso(current) ?: LocalDate.now().plusDays(30)
        DatePickerDialog(context, { _, y, m, day ->
            onPicked(LocalDate.of(y, m + 1, day).toString())
        }, d.year, d.monthValue - 1, d.dayOfMonth).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Growth & Trips", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("Measurable goals, multi-pillar consistency & trip packing", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(GrowthTab.HUB to "Goals & Rhythm", GrowthTab.TRIPS to "Trips (${state.trips.size})"),
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (tab == GrowthTab.HUB) {
            // Bloom Annual Goals Ring + Multi-Pillar Summary
            item {
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(Modifier.size(86.dp)) {
                                drawArc(c.insetWell, -90f, 360f, false, style = Stroke(10.dp.toPx(), cap = StrokeCap.Round))
                                drawArc(c.accent, -90f, 360f * (avgGoalPct / 100f), false, style = Stroke(10.dp.toPx(), cap = StrokeCap.Round))
                            }
                            Text("$avgGoalPct%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.ink)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Personal Growth Ring", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            Text("$reachedGoals reached · ${state.personalGoals.size - reachedGoals} in progress", fontSize = 12.sp, color = c.inkMuted)
                            Text("Avg $avgSteps steps/day · $totalWorkouts workouts · ${bestStreak}d best streak", fontSize = 11.sp, color = c.accent)
                        }
                    }
                }
            }

            // Add Measurable Goal Card (Bloom §7.4)
            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.WISHES_GOALS, size = 24.dp)
                        Text("Create a Goal", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        GOAL_CATEGORIES.forEach { cat ->
                            SmallPillButton(cat, highlighted = goalCat == cat) { goalCat = cat }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OjasGlassTextField(
                        value = goalTitle,
                        onValueChange = { goalTitle = it },
                        placeholder = "e.g. Read 12 Books / Lose 5 kg / Run 100 km",
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OjasGlassTextField(
                            value = goalTarget,
                            onValueChange = { goalTarget = it.filter { ch -> ch.isDigit() || ch == '.' }.take(7) },
                            placeholder = "Target (12)",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        OjasGlassTextField(
                            value = goalUnit,
                            onValueChange = { goalUnit = it.take(12) },
                            placeholder = "Unit (books/kg/%)",
                            modifier = Modifier.weight(1f),
                        )
                        SmallPillButton(if (goalDate.isNotBlank()) IndianFormat.formatShortDate(goalDate) else "Due date", highlighted = goalDate.isNotBlank()) {
                            pickDate(goalDate) { goalDate = it }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OjasGlassButton(
                        onClick = {
                            if (goalTitle.isNotBlank()) {
                                vm.addGoal(goalTitle, goalCat, goalTarget.toDoubleOrNull() ?: 100.0, goalUnit, goalDate)
                                goalTitle = ""
                                goalDate = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Add Goal", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                }
            }

            // Active Goal Cards with +/- progress controls
            state.personalGoals.forEach { goal ->
                item {
                    val stepDelta = if (goal.targetValue >= 50.0) 5.0 else 1.0
                    val pct = (goal.progressFraction * 100f).toInt()
                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${goal.category}${if (goal.targetDate.isNotBlank()) " · By ${IndianFormat.formatDdMmYyyy(goal.targetDate)}" else ""}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.accent,
                                )
                                Text(goal.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                            }
                            IconButton(onClick = { vm.deleteGoal(goal.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val curStr = if (goal.currentValue % 1.0 == 0.0) goal.currentValue.toLong().toString() else "%.1f".format(goal.currentValue)
                            val tgtStr = if (goal.targetValue % 1.0 == 0.0) goal.targetValue.toLong().toString() else "%.1f".format(goal.targetValue)
                            Text("$curStr / $tgtStr ${goal.unit}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.ink)
                            Text(if (goal.completed) "Reached ✓" else "$pct%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (goal.completed) c.successFg else c.accent)
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(c.insetWell)) {
                            Box(Modifier.fillMaxWidth(goal.progressFraction).height(7.dp).clip(CircleShape).background(if (goal.completed) c.successFg else c.accent))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SmallPillButton("−${stepDelta.toInt()}", highlighted = false) { vm.stepGoalProgress(goal, -stepDelta) }
                            SmallPillButton("+${stepDelta.toInt()} ${goal.unit}", highlighted = true) { vm.stepGoalProgress(goal, stepDelta) }
                        }
                    }
                }
            }

            // Real Multi-Signal 8-Week Consistency Heatmap
            item {
                val today = LocalDate.now()
                val cells = (0 until 56).map { offset ->
                    val iso = today.minusDays((55 - offset).toLong()).toString()
                    val ci = state.checkIns[iso]
                    var score = 0
                    if ((ci?.stepsCount ?: 0) >= 2000) score++
                    if ((ci?.hydrationGlasses ?: 0) >= 4) score++
                    if (state.workouts.any { it.date == iso }) score++
                    if (state.habits.any { iso in it.completedDates }) score++
                    if (state.foodLogs.any { it.date == iso }) score++
                    score
                }
                val activeCount = cells.count { it > 0 }
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.YEARS_AGO, size = 24.dp)
                            Text("Consistency Heatmap", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        }
                        Text("$activeCount/56 days", fontSize = 12.sp, color = c.successFg)
                    }
                    Spacer(Modifier.height(10.dp))
                    cells.chunked(14).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { s ->
                                val col = when {
                                    s >= 4 -> c.accent
                                    s >= 2 -> c.successFg.copy(alpha = 0.8f)
                                    s == 1 -> c.successFg.copy(alpha = 0.4f)
                                    else -> c.insetWell
                                }
                                Box(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(4.dp)).background(col))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        } else {
            // Trips & Interactive Packing Checklist (Bloom §7.12)
            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.TRIPS_PACKING, size = 26.dp)
                        Text("Plan a trip", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    }
                    Spacer(Modifier.height(8.dp))
                    OjasGlassTextField(value = tripTitle, onValueChange = { tripTitle = it }, placeholder = "Trip name (e.g. Coorg Escape)")
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OjasGlassTextField(value = tripDest, onValueChange = { tripDest = it }, placeholder = "Destination", modifier = Modifier.weight(1f))
                        SmallPillButton(IndianFormat.formatShortDate(tripStart), highlighted = false) {
                            pickDate(tripStart) { tripStart = it }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OjasGlassButton(
                        onClick = {
                            if (tripTitle.isNotBlank()) {
                                vm.addTrip(tripTitle, tripDest, tripStart, "")
                                tripTitle = ""
                                tripDest = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Save trip", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                }
            }

            state.trips.forEach { trip ->
                item {
                    val items = trip.packingCsv.split("|").filter { it.isNotBlank() }
                    val packedCount = items.count { it.startsWith("1:") }
                    val pct = if (items.isEmpty()) 0 else ((packedCount * 100f) / items.size).toInt()
                    val daysToGo = if (trip.startDate.isNotBlank()) IndianFormat.daysUntil(state.todayIso, trip.startDate) else null
                    val draft = packDrafts[trip.id] ?: ""

                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(trip.destination, fontSize = 11.sp, color = c.accent, fontWeight = FontWeight.SemiBold)
                                    if (daysToGo != null && daysToGo >= 0) {
                                        Text("· ${daysToGo}d countdown", fontSize = 11.sp, color = c.successFg, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Text(trip.title, fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                            }
                            SmallPillButton(if (trip.active) "Freeze on" else "Freeze streaks", highlighted = trip.active) {
                                vm.toggleTripActive(trip)
                            }
                            IconButton(onClick = { vm.deleteTrip(trip.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(18.dp))
                            }
                        }

                        if (items.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Packing checklist", fontSize = 11.5.sp, color = c.inkMuted)
                                Text("$packedCount/${items.size} packed ($pct%)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                            }
                            Spacer(Modifier.height(4.dp))
                            Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(c.insetWell)) {
                                Box(Modifier.fillMaxWidth(pct / 100f).height(6.dp).clip(CircleShape).background(c.accent))
                            }
                            Spacer(Modifier.height(6.dp))
                            items.forEachIndexed { idx, raw ->
                                val packed = raw.startsWith("1:")
                                val label = raw.substringAfter(":")
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { vm.toggleTripPackingItem(trip, idx) }
                                        .padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CheckCircle(checked = packed)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        label,
                                        fontSize = 13.sp,
                                        color = if (packed) c.inkMuted else c.ink,
                                        textDecoration = if (packed) TextDecoration.LineThrough else null,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OjasGlassTextField(
                                value = draft,
                                onValueChange = { packDrafts = packDrafts + (trip.id to it) },
                                placeholder = "Add packing item…",
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassButton(
                                onClick = {
                                    if (draft.isNotBlank()) {
                                        vm.addTripPackingItem(trip, draft)
                                        packDrafts = packDrafts + (trip.id to "")
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            ) { Text("+", color = c.onAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }
}
