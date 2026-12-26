package app.ojas.planner.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import kotlinx.coroutines.launch

private val PROMPTS = listOf(
    "What small boundary protected your peace this week?",
    "Who made your day 10% lighter recently?",
    "What can you set down without guilt today?",
    "Which hour today felt most like yourself?",
    "What quiet habit is softly compounding right now?",
)

@Composable
fun UnwindScreen(state: OjasUiState, @Suppress("UNUSED_PARAMETER") vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var tapOrigin by remember { mutableStateOf(Offset.Zero) }
    val rippleProgress = remember { Animatable(1f) }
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
                Text("Unwind", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("30-second sanctuary · Zen ripple pond & reflection", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        // Interactive Touch Zen Ripple Pond
        item {
            LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(c.insetWell)
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                tapOrigin = pos
                                if (state.settings.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                scope.launch {
                                    rippleProgress.snapTo(0f)
                                    rippleProgress.animateTo(1f, tween(durationMillis = 1200))
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = if (tapOrigin == Offset.Zero) Offset(size.width / 2f, size.height / 2f) else tapOrigin
                        val p = rippleProgress.value
                        if (p < 1f) {
                            listOf(1f, 0.7f, 0.45f).forEach { mult ->
                                drawCircle(
                                    color = c.accent.copy(alpha = (1f - p) * 0.55f),
                                    radius = (p * size.minDimension * 0.65f) * mult,
                                    center = center,
                                    style = Stroke(width = 3f),
                                )
                            }
                        } else {
                            listOf(42f, 74f, 108f).forEach { r ->
                                drawCircle(
                                    color = c.accent.copy(alpha = 0.16f),
                                    radius = r,
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    style = Stroke(width = 2f),
                                )
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OjasLiquidIcon(icon = OjasIcon.ZEN_RIPPLE_POND, size = 38.dp)
                        Spacer(Modifier.height(4.dp))
                        Text("Zen Ripple Pond", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        Text("Tap anywhere on the water to breathe & ripple", fontSize = 11.sp, color = c.inkMuted)
                    }
                }
            }
        }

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
                        activePrompt = PROMPTS.random()
                    }
                }
            }
        }

        item {
            LiquidGlassCard {
                Text("Quiet prompt", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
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
