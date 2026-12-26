package app.ojas.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun GrowthScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    var tab by remember { mutableStateOf(GrowthTab.HUB) }
    var tripTitle by remember { mutableStateOf("") }
    var tripDest by remember { mutableStateOf("") }
    var packDraft by remember { mutableStateOf("") }

    val bestStreak = state.habits.maxOfOrNull { it.streak } ?: 0
    val totalFocusMin = state.checkIns.values.sumOf { it.focusMinutes }
    val activeDays = state.checkIns.values.count { it.hydrationGlasses > 0 || it.focusMinutes > 0 || it.mood != null }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Growth & Trips", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("16-week rhythm, personal bests & journeys", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(GrowthTab.HUB to "Growth Hub", GrowthTab.TRIPS to "Trips & Packing"),
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (tab == GrowthTab.HUB) {
            item {
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.YEARS_AGO, size = 24.dp)
                            Text("16-Week Rhythm", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        }
                        Text("$activeDays calm days", fontSize = 12.sp, color = c.successFg)
                    }
                    Spacer(Modifier.height(10.dp))
                    val today = LocalDate.now()
                    val cells = (0 until 56).map { offset ->
                        val iso = today.minusDays((55 - offset).toLong()).toString()
                        val ci = state.checkIns[iso]
                        val score = listOfNotNull(
                            ci?.hydrationGlasses?.takeIf { it > 0 },
                            ci?.mood,
                            ci?.focusMinutes?.takeIf { it > 0 },
                        ).size
                        score
                    }
                    cells.chunked(14).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { s ->
                                val col = when {
                                    s >= 3 -> c.accent
                                    s == 2 -> c.successFg.copy(alpha = 0.8f)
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

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.WISHES_GOALS, size = 20.dp)
                            Text("Best Streak", fontSize = 11.sp, color = c.inkMuted)
                        }
                        Text("${bestStreak}d", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.accent)
                        Text("Quiet momentum", fontSize = 11.sp, color = c.inkMuted)
                    }
                    LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.CALM_FOREST, size = 20.dp)
                            Text("Calm Focus", fontSize = 11.sp, color = c.inkMuted)
                        }
                        Text("${totalFocusMin}m", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.successFg)
                        Text("Deep work logged", fontSize = 11.sp, color = c.inkMuted)
                    }
                }
            }
        } else {
            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.TRIPS_PACKING, size = 26.dp)
                        Text("Plan a trip", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    }
                    Spacer(Modifier.height(8.dp))
                    OjasGlassTextField(value = tripTitle, onValueChange = { tripTitle = it }, placeholder = "Trip name (e.g. Coorg Escape)")
                    Spacer(Modifier.height(6.dp))
                    OjasGlassTextField(value = tripDest, onValueChange = { tripDest = it }, placeholder = "Destination")
                    Spacer(Modifier.height(10.dp))
                    OjasGlassButton(
                        onClick = {
                            if (tripTitle.isNotBlank()) {
                                vm.addTrip(tripTitle, tripDest, IndianFormat.todayIso(), "")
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
                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(trip.destination, fontSize = 11.sp, color = c.accent, fontWeight = FontWeight.SemiBold)
                                Text(trip.title, fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            }
                            SmallPillButton(if (trip.active) "Freeze on" else "Freeze streaks", highlighted = trip.active) {
                                vm.toggleTripActive(trip)
                            }
                            IconButton(onClick = { vm.deleteTrip(trip.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                        val items = trip.packingCsv.split("|").filter { it.isNotBlank() }
                        items.forEach { raw ->
                            Text("• ${raw.substringAfter(":")}", fontSize = 12.sp, color = c.ink)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OjasGlassTextField(
                                value = packDraft,
                                onValueChange = { packDraft = it },
                                placeholder = "Add packing item…",
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassButton(
                                onClick = {
                                    if (packDraft.isNotBlank()) {
                                        vm.addTripPackingItem(trip, packDraft)
                                        packDraft = ""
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
