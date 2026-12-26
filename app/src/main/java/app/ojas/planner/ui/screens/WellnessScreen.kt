package app.ojas.planner.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.LifeWheelArea
import app.ojas.planner.domain.model.PriorityTier
import app.ojas.planner.ui.components.LifeBalanceWheelCanvas
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import app.ojas.planner.ui.theme.OjasSegmentedPill
import kotlin.math.roundToInt

private enum class WellnessTab { WHEEL, SLEEP }

@Composable
fun WellnessScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    var tab by remember { mutableStateOf(WellnessTab.WHEEL) }
    val latest = state.lifeWheel.lastOrNull()
    val previous = if (state.lifeWheel.size >= 2) state.lifeWheel[state.lifeWheel.size - 2] else null
    var comparePrev by remember { mutableStateOf(false) }

    val scores = remember(latest) {
        mutableStateMapOf<LifeWheelArea, Int>().apply {
            LifeWheelArea.entries.forEach { area ->
                put(area, latest?.scores?.get(area) ?: 7)
            }
        }
    }
    var auditStepDraft by remember { mutableStateOf("") }
    var sleepDraft by remember(state.activeCheckIn.sleepHours) {
        mutableFloatStateOf(if (state.activeCheckIn.sleepHours > 0f) state.activeCheckIn.sleepHours else 7.5f)
    }

    val avg = scores.values.average()
    val lowestThree = LifeWheelArea.entries.sortedBy { scores[it] ?: 7 }.take(3)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Wellness", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("Life balance wheel, guided audit & sleep rhythm", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(WellnessTab.WHEEL to "Life Wheel", WellnessTab.SLEEP to "Sleep & Audit"),
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (tab == WellnessTab.WHEEL) {
            item {
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.LIFE_BALANCE, size = 24.dp)
                            Text("Overall Balance", fontSize = 13.sp, color = c.inkMuted)
                        }
                        if (previous != null) {
                            SmallPillButton("Compare prev", highlighted = comparePrev) { comparePrev = !comparePrev }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LifeBalanceWheelCanvas(
                            scores = scores.toMap(),
                            previousScores = if (comparePrev) previous?.scores else null,
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${"%.1f".format(avg)}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.accent)
                            Text("/ 10", fontSize = 11.sp, color = c.inkMuted)
                        }
                    }
                }
            }

            item {
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Rate each area", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        Text("Drag 1–10", fontSize = 11.sp, color = c.inkMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    LifeWheelArea.entries.forEach { area ->
                        val v = scores[area] ?: 7
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(area.label, fontSize = 12.sp, color = c.ink, modifier = Modifier.width(76.dp))
                            Slider(
                                value = v.toFloat(),
                                onValueChange = { scores[area] = it.roundToInt().coerceIn(1, 10) },
                                valueRange = 1f..10f,
                                steps = 8,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent),
                            )
                            Text("$v", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.accent, modifier = Modifier.width(22.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OjasGlassButton(
                        onClick = { vm.saveLifeWheel(scores.toMap()) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Save balance snapshot", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        } else {
            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.BREATH_ORB, size = 26.dp)
                        Text("Guided Life Audit · Three to work on", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                    }
                    Text("Your 3 quietest areas right now — convert any into a Today Top 3 priority.", fontSize = 12.sp, color = c.inkMuted)
                    Spacer(Modifier.height(10.dp))
                    lowestThree.forEach { area ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${area.label} (${scores[area]}/10)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.ink)
                            SmallPillButton("+ Add to Top 3", highlighted = true) {
                                val title = auditStepDraft.trim().ifBlank { "Gentle focus step for ${area.label}" }
                                vm.addPriorityTask(state.todayIso, title, PriorityTier.TOP3, area.label)
                                auditStepDraft = ""
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OjasGlassTextField(
                        value = auditStepDraft,
                        onValueChange = { auditStepDraft = it },
                        placeholder = "Optional custom action before tapping + Add…",
                    )
                }
            }

            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.SLEEP_MOON, size = 26.dp)
                        Text("Sleep rhythm", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                    }
                    Text("Last night: ${"%.1f".format(sleepDraft)} hrs", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                    Slider(
                        value = sleepDraft,
                        onValueChange = { sleepDraft = (it * 2).roundToInt() / 2f },
                        valueRange = 3f..12f,
                        colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent),
                    )
                    OjasGlassButton(
                        onClick = { vm.logSleep(state.selectedDateIso, sleepDraft) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Log sleep", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}
