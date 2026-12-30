package app.ojas.planner.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.BackdropMode
import app.ojas.planner.domain.model.LifeWheelArea
import app.ojas.planner.ui.theme.LocalOjasColors
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val IST_ZONE: ZoneId = ZoneId.of("Asia/Kolkata")

fun resolveEffectiveBackdrop(mode: BackdropMode, istHour: Int): BackdropMode {
    if (mode != BackdropMode.AUTO_IST) return mode
    return when (istHour) {
        in 5..8 -> BackdropMode.SUNRISE
        in 9..16 -> BackdropMode.CLEAR_SKY
        in 17..19 -> BackdropMode.GOLDEN_DUSK
        else -> BackdropMode.STARLIGHT
    }
}

/**
 * Living IST time-reactive animated Hero Backdrop with selectable scenes
 * (Auto IST, Sunrise, Clear Sky, Golden Dusk, Starlight, Aurora),
 * Bloom-inspired Small Wins & Level badge, and 4 interactive live tracker chips.
 */
@Composable
fun OjasLivingBackdropHero(
    greeting: String,
    dateLabel: String,
    dailyIntention: String,
    backdropMode: BackdropMode,
    smallWinsCount: Int,
    levelNumber: Int,
    stepsText: String,
    waterText: String,
    caloriesText: String,
    habitsText: String,
    onSelectBackdrop: (BackdropMode) -> Unit,
    onStepsTap: () -> Unit,
    onCaloriesTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val istNow = remember { ZonedDateTime.now(IST_ZONE) }
    val istTimeLabel = remember(istNow) {
        istNow.format(DateTimeFormatter.ofPattern("hh:mm a 'IST'", Locale.ENGLISH))
    }
    val effectiveScene = remember(backdropMode, istNow.hour) {
        resolveEffectiveBackdrop(backdropMode, istNow.hour)
    }
    var pickerOpen by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "livingBackdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "drift",
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )

    val isDarkScene = effectiveScene == BackdropMode.STARLIGHT ||
        effectiveScene == BackdropMode.AURORA ||
        effectiveScene == BackdropMode.GOLDEN_DUSK
    val primaryText = if (isDarkScene) Color(0xFFF8FAFF) else Color(0xFF10192B)
    val subText = if (isDarkScene) Color(0xD6E4ECFF) else Color(0xB821304C)
    val chipBg = if (isDarkScene) Color(0x36FFFFFF) else Color(0x88FFFFFF)
    val chipBorder = if (isDarkScene) Color(0x52FFFFFF) else Color(0xC8FFFFFF)

    val skyColors = when (effectiveScene) {
        BackdropMode.SUNRISE -> listOf(Color(0xFFFFD1A6), Color(0xFFFF9E80), Color(0xFF7B8CDE))
        BackdropMode.CLEAR_SKY -> listOf(Color(0xFF9AD4FF), Color(0xFFCDE9FF), Color(0xFFEAF4FF))
        BackdropMode.GOLDEN_DUSK -> listOf(Color(0xFF2E2252), Color(0xFF9E4B6C), Color(0xFFED8B5B))
        BackdropMode.STARLIGHT -> listOf(Color(0xFF0A1026), Color(0xFF162044), Color(0xFF252D5C))
        BackdropMode.AURORA -> listOf(Color(0xFF081B29), Color(0xFF0F3B4D), Color(0xFF2C235B))
        BackdropMode.AUTO_IST -> listOf(Color(0xFF9AD4FF), Color(0xFFEAF4FF))
    }

    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = 0.18f))
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = if (isDarkScene) 0.28f else 0.85f), shape),
    ) {
        // Animated Sky & Celestial Canvas
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(brush = Brush.verticalGradient(skyColors))
            val w = size.width
            val h = size.height
            val phase = drift * 2f * PI.toFloat()

            when (effectiveScene) {
                BackdropMode.SUNRISE -> {
                    val sunX = w * 0.78f
                    val sunY = h * (0.46f - pulse * 0.05f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xCCFFF4C2), Color(0x55FFB02E), Color.Transparent),
                            center = Offset(sunX, sunY),
                            radius = w * (0.34f + pulse * 0.04f),
                        ),
                        radius = w * (0.34f + pulse * 0.04f),
                        center = Offset(sunX, sunY),
                    )
                    drawCircle(Color(0xFFFFF7D6), radius = 26f, center = Offset(sunX, sunY))
                    // Drifting mist ribbon
                    val wave = Path().apply {
                        moveTo(0f, h * 0.82f)
                        for (x in 0..w.toInt() step 24) {
                            val y = h * 0.82f + sin(x * 0.012f + phase) * 10f
                            lineTo(x.toFloat(), y)
                        }
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(wave, Color(0x36FFFFFF))
                }
                BackdropMode.CLEAR_SKY -> {
                    // Sun glow top-right
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xB8FFF9D6), Color(0x33FFD573), Color.Transparent),
                            center = Offset(w * 0.84f, h * 0.18f),
                            radius = w * 0.36f,
                        ),
                        radius = w * 0.36f,
                        center = Offset(w * 0.84f, h * 0.18f),
                    )
                    // Soft drifting translucent clouds
                    val c1x = ((drift * w * 1.3f) % (w * 1.3f)) - w * 0.15f
                    val c2x = (((drift + 0.52f) * w * 1.3f) % (w * 1.3f)) - w * 0.15f
                    drawOval(Color(0x52FFFFFF), Offset(c1x, h * 0.16f), Size(140f, 44f))
                    drawOval(Color(0x3EFFFFFF), Offset(c2x, h * 0.56f), Size(170f, 50f))
                }
                BackdropMode.GOLDEN_DUSK -> {
                    val sunX = w * 0.80f
                    val sunY = h * 0.58f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xCCFFD27D), Color(0x55E47A59), Color.Transparent),
                            center = Offset(sunX, sunY),
                            radius = w * (0.40f + pulse * 0.04f),
                        ),
                        radius = w * (0.40f + pulse * 0.04f),
                        center = Offset(sunX, sunY),
                    )
                    // Floating golden dust / fireflies
                    for (i in 0 until 10) {
                        val fx = ((i * 97f + drift * 80f) % w)
                        val fy = h * (0.18f + (i % 5) * 0.16f) + sin(phase + i) * 8f
                        drawCircle(Color(0xB8FFE599), radius = 2.4f + (i % 2), center = Offset(fx, fy))
                    }
                }
                BackdropMode.STARLIGHT -> {
                    // Twinkling stars
                    val stars = listOf(
                        0.12f to 0.18f, 0.28f to 0.12f, 0.44f to 0.22f, 0.62f to 0.14f,
                        0.88f to 0.18f, 0.74f to 0.34f, 0.20f to 0.42f, 0.53f to 0.36f,
                        0.91f to 0.46f, 0.36f to 0.52f,
                    )
                    stars.forEachIndexed { i, (sx, sy) ->
                        val twinkle = (0.35f + 0.65f * ((sin(phase + i * 1.1f) + 1f) * 0.5f))
                        drawCircle(Color.White.copy(alpha = twinkle), radius = if (i % 3 == 0) 2.8f else 1.8f, center = Offset(w * sx, h * sy))
                    }
                    // Radiant crescent moon halo
                    val mx = w * 0.82f
                    val my = h * 0.26f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x45B4C5FF), Color.Transparent),
                            center = Offset(mx, my),
                            radius = 74f,
                        ),
                        radius = 74f,
                        center = Offset(mx, my),
                    )
                    drawCircle(Color(0xFFF3F6FF), radius = 19f, center = Offset(mx, my))
                    drawCircle(Color(0xFF162044), radius = 16f, center = Offset(mx + 7f, my - 4f))
                }
                BackdropMode.AURORA -> {
                    // Flowing northern lights curtains
                    val a1 = Path().apply {
                        moveTo(0f, h * 0.32f)
                        for (x in 0..w.toInt() step 20) {
                            val y = h * 0.30f + sin(x * 0.011f + phase) * 26f
                            lineTo(x.toFloat(), y)
                        }
                        lineTo(w, h * 0.72f)
                        lineTo(0f, h * 0.64f)
                        close()
                    }
                    drawPath(
                        a1,
                        Brush.horizontalGradient(
                            listOf(Color(0x4D34D399), Color(0x5522D3EE), Color(0x558B5CF6)),
                        ),
                    )
                    val a2 = Path().apply {
                        moveTo(0f, h * 0.14f)
                        for (x in 0..w.toInt() step 20) {
                            val y = h * 0.16f + cos(x * 0.014f - phase) * 18f
                            lineTo(x.toFloat(), y)
                        }
                        lineTo(w, h * 0.44f)
                        lineTo(0f, h * 0.38f)
                        close()
                    }
                    drawPath(a2, Brush.horizontalGradient(listOf(Color(0x3360A5FA), Color(0x4434D399))))
                }
                BackdropMode.AUTO_IST -> Unit
            }
        }

        // Foreground Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top bar: Date + IST Time | Scene Selector pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$dateLabel · $istTimeLabel",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = subText,
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(chipBg)
                        .border(1.dp, chipBorder, CircleShape)
                        .clickable { pickerOpen = !pickerOpen }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = if (backdropMode == BackdropMode.AUTO_IST) "Auto IST · ${effectiveScene.label}" else backdropMode.label,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryText,
                    )
                }
            }

            if (pickerOpen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BackdropMode.entries.forEach { m ->
                        val active = backdropMode == m
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) Color(0xFF0A84FF) else chipBg)
                                .border(1.dp, chipBorder, CircleShape)
                                .clickable {
                                    onSelectBackdrop(m)
                                    pickerOpen = false
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = m.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else primaryText,
                            )
                        }
                    }
                }
            }

            // Greeting + Bloom Small Wins & Level Pill
            Text(
                text = greeting,
                fontFamily = FontFamily.Serif,
                fontSize = 27.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryText,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(chipBg)
                        .border(1.dp, chipBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("Small wins: $smallWinsCount", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(chipBg)
                        .border(1.dp, chipBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("Ojas Lv.$levelNumber", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                }
            }

            // Daily Intention quote
            Text(
                text = "“$dailyIntention”",
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 12.5.sp,
                color = subText,
            )

            // 4 Live Quick Tracker Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroTrackerTile("Steps", stepsText, chipBg, chipBorder, primaryText, subText, Modifier.weight(1f), onStepsTap)
                HeroTrackerTile("Water", waterText, chipBg, chipBorder, primaryText, subText, Modifier.weight(1f), null)
                HeroTrackerTile("Food", caloriesText, chipBg, chipBorder, primaryText, subText, Modifier.weight(1f), onCaloriesTap)
                HeroTrackerTile("Habits", habitsText, chipBg, chipBorder, primaryText, subText, Modifier.weight(1f), null)
            }
        }
    }
}

@Composable
private fun HeroTrackerTile(
    label: String,
    value: String,
    bg: Color,
    border: Color,
    ink: Color,
    muted: Color,
    modifier: Modifier,
    onClick: (() -> Unit)?,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
        Text(label, fontSize = 10.sp, color = muted, maxLines = 1)
    }
}

/**
 * Upgraded Realistic Liquid Glass Water Carafe with dual phase-shifted animated
 * sinusoidal waves, spring level physics, rising micro-bubbles, and glass reflections.
 */
@Composable
fun WaterGlassVisual(
    fillRatio: Float,
    modifier: Modifier = Modifier,
) {
    val c = LocalOjasColors.current
    val animatedFill by animateFloatAsState(
        targetValue = fillRatio.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessLow),
        label = "waterLevelSpring",
    )
    val inf = rememberInfiniteTransition(label = "waterWaves")
    val waveShift by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "waveShift",
    )
    val bubbleDrift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "bubbleDrift",
    )

    Canvas(modifier = modifier.size(width = 86.dp, height = 108.dp)) {
        val w = size.width
        val h = size.height
        val pad = 5f

        // Tapered iOS glass carafe silhouette
        val glassPath = Path().apply {
            moveTo(pad + 4f, pad)
            lineTo(w - pad - 4f, pad)
            lineTo(w - pad - 10f, h - pad - 14f)
            quadraticTo(w - pad - 11f, h - pad, w - pad - 24f, h - pad)
            lineTo(pad + 24f, h - pad)
            quadraticTo(pad + 11f, h - pad, pad + 10f, h - pad - 14f)
            close()
        }

        // Frosted empty glass interior
        drawPath(
            path = glassPath,
            brush = Brush.verticalGradient(
                listOf(
                    c.insetWell.copy(alpha = 0.55f),
                    c.insetWell.copy(alpha = 0.85f),
                ),
            ),
        )

        // Clipped dual-wave water fill + rising bubbles
        if (animatedFill > 0.01f) {
            clipPath(glassPath) {
                val baseY = (h - pad - 4f) - (h - 2f * pad - 12f) * animatedFill
                val amp = if (animatedFill >= 0.98f) 2.2f else 5.5f

                // Back wave (deeper cyan-blue)
                val backWave = Path().apply {
                    moveTo(0f, baseY)
                    for (x in 0..w.toInt() step 4) {
                        val y = baseY - 2f + sin(x * 0.09f - waveShift * 1.1f) * (amp * 0.85f)
                        lineTo(x.toFloat(), y)
                    }
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    backWave,
                    Brush.verticalGradient(listOf(Color(0xAA0EA5E9), Color(0xCC0369A1))),
                )

                // Front wave (bright aqua-glass)
                val frontWave = Path().apply {
                    moveTo(0f, baseY)
                    for (x in 0..w.toInt() step 4) {
                        val y = baseY + sin(x * 0.11f + waveShift) * amp
                        lineTo(x.toFloat(), y)
                    }
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    frontWave,
                    Brush.verticalGradient(listOf(Color(0xCC38BDF8), Color(0xEE0284C7))),
                )

                // Specular crest highlight along the front wave
                val crest = Path().apply {
                    for (x in 0..w.toInt() step 4) {
                        val y = baseY + sin(x * 0.11f + waveShift) * amp
                        if (x == 0) moveTo(x.toFloat(), y) else lineTo(x.toFloat(), y)
                    }
                }
                drawPath(crest, Color.White.copy(alpha = 0.65f), style = Stroke(width = 2.0f, cap = StrokeCap.Round))

                // Rising micro-bubbles inside water
                val liquidHeight = (h - pad - baseY).coerceAtLeast(10f)
                listOf(0.28f to 0.0f, 0.52f to 0.35f, 0.70f to 0.68f, 0.40f to 0.82f).forEachIndexed { i, (bxFrac, offset) ->
                    val progress = (bubbleDrift + offset) % 1f
                    val by = (h - pad - 6f) - progress * (liquidHeight - 6f)
                    val bx = w * bxFrac + sin(waveShift + i) * 3f
                    if (by > baseY + 4f) {
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - progress) * 0.58f),
                            radius = if (i % 2 == 0) 2.6f else 1.8f,
                            center = Offset(bx, by),
                        )
                    }
                }
            }
        }

        // Glass rim border & glossy vertical highlight streak
        drawPath(
            path = glassPath,
            brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), c.border)),
            style = Stroke(width = 2.2f),
        )
        drawLine(
            color = Color.White.copy(alpha = 0.58f),
            start = Offset(pad + 13f, pad + 14f),
            end = Offset(pad + 16f, h - pad - 20f),
            strokeWidth = 3.0f,
            cap = StrokeCap.Round,
        )
        // Subtle ml ticks on right edge
        listOf(0.28f, 0.52f, 0.76f).forEach { frac ->
            val ty = pad + (h - 2 * pad) * frac
            drawLine(
                color = c.inkMuted.copy(alpha = 0.35f),
                start = Offset(w - pad - 18f, ty),
                end = Offset(w - pad - 11f, ty),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Interactive 8-Axis Life Balance Wheel (retained for optional history visualizations).
 */
@Composable
fun LifeBalanceWheelCanvas(
    scores: Map<LifeWheelArea, Int>,
    previousScores: Map<LifeWheelArea, Int>? = null,
    modifier: Modifier = Modifier,
) {
    val c = LocalOjasColors.current
    val areas = LifeWheelArea.entries
    val count = areas.size

    Canvas(modifier = modifier.size(210.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.42f

        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
            val ring = Path()
            for (i in 0 until count) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val x = cx + (maxR * frac * cos(angle)).toFloat()
                val y = cy + (maxR * frac * sin(angle)).toFloat()
                if (i == 0) ring.moveTo(x, y) else ring.lineTo(x, y)
            }
            ring.close()
            drawPath(ring, color = c.border, style = Stroke(width = 1.2f))
        }

        for (i in 0 until count) {
            val angle = (-PI / 2.0) + (2.0 * PI * i / count)
            drawLine(
                color = c.border.copy(alpha = 0.7f),
                start = Offset(cx, cy),
                end = Offset(cx + (maxR * cos(angle)).toFloat(), cy + (maxR * sin(angle)).toFloat()),
                strokeWidth = 1f,
            )
        }

        if (previousScores != null) {
            val prevPath = Path()
            areas.forEachIndexed { i, area ->
                val v = (previousScores[area] ?: 5).coerceIn(1, 10) / 10f
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val x = cx + (maxR * v * cos(angle)).toFloat()
                val y = cy + (maxR * v * sin(angle)).toFloat()
                if (i == 0) prevPath.moveTo(x, y) else prevPath.lineTo(x, y)
            }
            prevPath.close()
            drawPath(prevPath, color = c.inkMuted.copy(alpha = 0.45f), style = Stroke(width = 2.2f))
        }

        val currentPath = Path()
        val points = mutableListOf<Offset>()
        areas.forEachIndexed { i, area ->
            val v = (scores[area] ?: 6).coerceIn(1, 10) / 10f
            val angle = (-PI / 2.0) + (2.0 * PI * i / count)
            val pt = Offset(cx + (maxR * v * cos(angle)).toFloat(), cy + (maxR * v * sin(angle)).toFloat())
            points.add(pt)
            if (i == 0) currentPath.moveTo(pt.x, pt.y) else currentPath.lineTo(pt.x, pt.y)
        }
        currentPath.close()
        drawPath(currentPath, color = c.accent.copy(alpha = 0.24f))
        drawPath(currentPath, color = c.accent, style = Stroke(width = 3f))
        points.forEach { pt ->
            drawCircle(color = c.accent, radius = 5f, center = pt)
            drawCircle(color = Color.White, radius = 2.2f, center = pt)
        }
    }
}
