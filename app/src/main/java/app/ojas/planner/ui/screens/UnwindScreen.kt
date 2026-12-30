package app.ojas.planner.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import kotlinx.coroutines.delay

private enum class BreathPattern(val label: String, val inhale: Int, val hold1: Int, val exhale: Int, val hold2: Int) {
    CALM_478("4-7-8 Calm", 4, 7, 8, 0),
    BOX_4444("4-4-4-4 Box", 4, 4, 4, 4),
    FOCUS_55("5-5 Focus", 5, 0, 5, 0),
}

private data class WaterRipple(val origin: Offset, val createdAtMs: Long)

private val PROMPTS = listOf(
    "What small boundary protected your peace this week?",
    "Who made your day 10% lighter recently?",
    "What can you set down without guilt today?",
    "Which hour today felt most like yourself?",
    "What quiet habit is softly compounding right now?",
)

@Composable
fun UnwindScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val haptics = LocalHapticFeedback.current

    // Interactive Guided Breathing State
    var pattern by remember { mutableStateOf(BreathPattern.CALM_478) }
    var running by remember { mutableStateOf(false) }
    var phaseLabel by remember { mutableStateOf("Ready to breathe") }
    var secondsLeft by remember { mutableIntStateOf(pattern.inhale) }
    var targetScale by remember { mutableStateOf(0.45f) }
    var completedCycles by remember { mutableIntStateOf(0) }

    val orbScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "breathOrbScale",
    )

    LaunchedEffect(running, pattern) {
        if (!running) {
            phaseLabel = "Ready to breathe"
            secondsLeft = pattern.inhale
            targetScale = 0.45f
            return@LaunchedEffect
        }
        val phases = buildList {
            add(Triple("Inhale slowly", pattern.inhale, 1.0f))
            if (pattern.hold1 > 0) add(Triple("Hold gently", pattern.hold1, 1.0f))
            add(Triple("Exhale softly", pattern.exhale, 0.38f))
            if (pattern.hold2 > 0) add(Triple("Rest empty", pattern.hold2, 0.38f))
        }
        var totalSeconds = 0
        while (running) {
            for ((label, dur, scale) in phases) {
                if (!running) break
                phaseLabel = label
                targetScale = scale
                if (state.settings.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                for (sec in dur downTo 1) {
                    if (!running) break
                    secondsLeft = sec
                    delay(1000)
                    totalSeconds += 1
                    if (totalSeconds % 60 == 0) {
                        vm.addZenMinutes(state.todayIso, 1)
                    }
                }
            }
            if (running) completedCycles += 1
        }
    }

    // Multi-Ripple Interactive Zen Water Pond
    val ripples = remember { mutableStateListOf<WaterRipple>() }
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(ripples.size) {
        while (ripples.isNotEmpty()) {
            nowMs = System.currentTimeMillis()
            ripples.removeAll { nowMs - it.createdAtMs > 1600L }
            delay(16L)
        }
    }

    var activePrompt by remember { mutableStateOf(PROMPTS.first()) }
    var jarPick by remember { mutableStateOf<String?>(null) }

    val savedGratitudes = remember(state.checkIns) {
        state.checkIns.values.flatMap { listOf(it.goodThing1, it.goodThing2, it.goodThing3) }.filter { it.isNotBlank() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Zen & Breathe", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("Guided breathing, ripple pond & gratitude · ${state.activeCheckIn.zenMinutes}m today", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        // 1. REAL GUIDED BREATHING LOTUS STUDIO
        item {
            LiquidGlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.BREATH_ORB, size = 24.dp)
                        Text("Guided Breathing", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                    }
                    if (completedCycles > 0) {
                        Text("$completedCycles cycles", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = c.successFg)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BreathPattern.entries.forEach { p ->
                        SmallPillButton(p.label, highlighted = pattern == p) {
                            pattern = p
                            if (!running) secondsLeft = p.inhale
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))

                // Blooming Liquid Glass Breath Orb
                Box(
                    modifier = Modifier.fillMaxWidth().height(190.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(180.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val maxR = size.minDimension * 0.48f
                        val curR = maxR * orbScale

                        // Outer calm halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(c.accent.copy(alpha = 0.28f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = maxR,
                            ),
                            radius = maxR,
                            center = Offset(cx, cy),
                        )
                        // Expanding glass orb
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xBB7CEBF8), c.accent.copy(alpha = 0.72f)),
                                center = Offset(cx, cy),
                                radius = curR.coerceAtLeast(18f),
                            ),
                            radius = curR.coerceAtLeast(18f),
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.75f),
                            radius = curR.coerceAtLeast(18f),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5f),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (running) "${secondsLeft}s" else pattern.label.substringBefore(" "),
                            fontFamily = FontFamily.Serif,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.ink,
                        )
                        Text(phaseLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                    }
                }

                Spacer(Modifier.height(8.dp))
                OjasGlassButton(
                    onClick = { running = !running },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (running) "Stop Session" else "Start Guided Breathing",
                        color = c.onAccent,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // 2. INTERACTIVE MULTI-RIPPLE ZEN WATER POND
        item {
            LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x33229BB0),
                                    c.insetWell,
                                ),
                            ),
                        )
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                if (state.settings.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                nowMs = System.currentTimeMillis()
                                ripples.add(WaterRipple(pos, nowMs))
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        ripples.forEach { r ->
                            val age = ((nowMs - r.createdAtMs).coerceAtLeast(0L) / 1600f).coerceIn(0f, 1f)
                            val alpha = (1f - age)
                            listOf(1.0f, 0.72f, 0.45f).forEachIndexed { idx, mult ->
                                drawCircle(
                                    color = if (idx == 0) Color(0xFF38BDF8).copy(alpha = alpha * 0.78f) else c.accent.copy(alpha = alpha * 0.55f),
                                    radius = (age * size.minDimension * 0.85f) * mult,
                                    center = r.origin,
                                    style = Stroke(width = (3.5f - idx * 0.8f).coerceAtLeast(1f)),
                                )
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OjasLiquidIcon(icon = OjasIcon.ZEN_RIPPLE_POND, size = 36.dp)
                        Spacer(Modifier.height(4.dp))
                        Text("Zen Ripple Pond", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        Text("Tap anywhere on the water to create glowing ripples", fontSize = 11.sp, color = c.inkMuted)
                    }
                }
            }
        }

        // 3. GRATITUDE JAR & PROMPT DICE
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.GRATITUDE_JAR, size = 24.dp)
                        Text("Gratitude Jar", fontFamily = FontFamily.Serif, fontSize = 17.sp, color = c.ink)
                    }
                    Text("${savedGratitudes.size} saved notes", fontSize = 11.sp, color = c.inkMuted)
                    Spacer(Modifier.height(8.dp))
                    SmallPillButton("Shake jar", highlighted = true) {
                        jarPick = savedGratitudes.randomOrNull() ?: "Log Three Good Things on Today to fill your jar."
                    }
                }
                LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.PROMPT_DICE, size = 24.dp)
                        Text("Prompt Dice", fontFamily = FontFamily.Serif, fontSize = 17.sp, color = c.ink)
                    }
                    Text("Gentle daily prompt", fontSize = 11.sp, color = c.inkMuted)
                    Spacer(Modifier.height(8.dp))
                    SmallPillButton("Spin prompt", highlighted = false) {
                        jarPick = null
                        activePrompt = PROMPTS.random()
                    }
                }
            }
        }

        item {
            LiquidGlassCard {
                Text(if (jarPick != null) "From your gratitude jar" else "Quiet prompt", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "“${jarPick ?: activePrompt}”",
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp,
                    color = c.ink,
                )
            }
        }
    }
}
