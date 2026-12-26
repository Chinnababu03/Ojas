package app.ojas.planner.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.ojas.planner.domain.model.DayPillarStat
import app.ojas.planner.domain.model.LifeWheelArea
import app.ojas.planner.ui.theme.LocalOjasColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Signature breathing 4-stone Liquid Glass Cairn illustrating Schedule, Care, Trackers & Habits. */
@Composable
fun CairnVisual(
    pillars: List<DayPillarStat>,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "cairnFloat")
    val floatY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cairnY",
    )

    Canvas(modifier = modifier.size(width = 112.dp, height = 116.dp)) {
        val cx = size.width / 2f
        val stones = listOf(
            Triple(0.84f, 22f, Color(0xFF516D40)), // Habits base
            Triple(0.66f, 20f, Color(0xFF228FA3)), // Trackers
            Triple(0.50f, 18f, Color(0xFFD97757)), // Care
            Triple(0.34f, 16f, Color(0xFF007AFF)), // Schedule top
        )
        // Soft ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.08f),
            topLeft = Offset(cx - size.width * 0.36f, size.height - 10f),
            size = Size(size.width * 0.72f, 8f),
        )
        var currentBottom = size.height - 16f + floatY
        stones.forEachIndexed { idx, (widthFrac, hDp, defaultColor) ->
            val pillar = pillars.getOrNull(3 - idx)
            val ratio = pillar?.ratio ?: 0.5f
            val baseColor = pillar?.let { Color(it.colorHex) } ?: defaultColor
            val w = size.width * widthFrac
            val h = hDp.dp.toPx() * 0.88f
            val topY = currentBottom - h
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 0.55f + ratio * 0.45f),
                        baseColor.copy(alpha = 0.72f + ratio * 0.28f),
                    ),
                ),
                topLeft = Offset(cx - w / 2f, topY),
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f),
            )
            // Luminous top specular rim
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(cx - w * 0.38f, topY + 2.5f),
                size = Size(w * 0.76f, 3f),
                cornerRadius = CornerRadius(2f, 2f),
            )
            currentBottom = topY - 4f
        }
    }
}

/** Tactile spring-animated Water Glass visualization. */
@Composable
fun WaterGlassVisual(
    fillRatio: Float,
    modifier: Modifier = Modifier,
) {
    val animatedFill by animateFloatAsState(
        targetValue = fillRatio.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 240f),
        label = "waterFill",
    )
    val c = LocalOjasColors.current

    Canvas(modifier = modifier.size(width = 48.dp, height = 60.dp)) {
        val topInset = 4f
        val bottomInset = 10f
        val glassPath = Path().apply {
            moveTo(topInset, 4f)
            lineTo(size.width - topInset, 4f)
            lineTo(size.width - bottomInset, size.height - 4f)
            lineTo(bottomInset, size.height - 4f)
            close()
        }
        drawPath(glassPath, color = c.insetWell)

        if (animatedFill > 0.01f) {
            val usableH = size.height - 10f
            val waterTop = size.height - 4f - (usableH * animatedFill)
            val t = (waterTop - 4f) / (size.height - 8f)
            val leftX = topInset + (bottomInset - topInset) * t
            val rightX = size.width - leftX
            val waterPath = Path().apply {
                moveTo(leftX, waterTop)
                lineTo(rightX, waterTop)
                lineTo(size.width - bottomInset, size.height - 4f)
                lineTo(bottomInset, size.height - 4f)
                close()
            }
            drawPath(
                path = waterPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF5AC8FA), Color(0xFF007AFF)),
                ),
            )
        }
        drawPath(glassPath, color = c.border, style = Stroke(width = 2.5f))
    }
}

/** Interactive 8-Axis Life Balance Wheel rendered with smooth native Compose Canvas. */
@Composable
fun LifeBalanceWheelCanvas(
    scores: Map<LifeWheelArea, Int>,
    previousScores: Map<LifeWheelArea, Int>? = null,
    size: Dp = 232.dp,
    modifier: Modifier = Modifier,
) {
    val c = LocalOjasColors.current
    val areas = LifeWheelArea.entries

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val maxR = this.size.minDimension * 0.44f

        // Concentric guide circles
        listOf(0.2f, 0.4f, 0.6f, 0.8f, 1.0f).forEach { frac ->
            drawCircle(
                color = c.inkMuted.copy(alpha = 0.22f),
                radius = maxR * frac,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2f),
            )
        }

        // 8 Spokes
        areas.forEachIndexed { idx, _ ->
            val angle = (2.0 * PI * idx / areas.size) - PI / 2.0
            drawLine(
                color = c.inkMuted.copy(alpha = 0.22f),
                start = Offset(cx, cy),
                end = Offset(cx + (maxR * cos(angle)).toFloat(), cy + (maxR * sin(angle)).toFloat()),
                strokeWidth = 1.2f,
            )
        }

        fun buildPath(map: Map<LifeWheelArea, Int>): Path = Path().apply {
            areas.forEachIndexed { idx, area ->
                val v = (map[area] ?: 6).coerceIn(1, 10) / 10f
                val angle = (2.0 * PI * idx / areas.size) - PI / 2.0
                val x = cx + (maxR * v * cos(angle)).toFloat()
                val y = cy + (maxR * v * sin(angle)).toFloat()
                if (idx == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        previousScores?.let { prev ->
            val prevPath = buildPath(prev)
            drawPath(prevPath, color = c.inkMuted.copy(alpha = 0.14f))
            drawPath(prevPath, color = c.inkMuted.copy(alpha = 0.55f), style = Stroke(width = 2f))
        }

        val activePath = buildPath(scores)
        drawPath(activePath, color = c.accent.copy(alpha = 0.24f))
        drawPath(activePath, color = c.accent, style = Stroke(width = 3.5f))

        // Center inner circle
        drawCircle(color = c.cardPaper, radius = maxR * 0.27f, center = Offset(cx, cy))
        drawCircle(
            color = c.border,
            radius = maxR * 0.27f,
            center = Offset(cx, cy),
            style = Stroke(width = 2f),
        )
    }
}
