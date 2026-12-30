package app.ojas.planner.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.ojas.planner.ui.theme.LocalOjasColors

/**
 * Complete 64-Icon Multi-Layer iOS 26 Liquid Glass Icon Pack for Ojas.
 * Every icon renders natively on a crisp 48x48 vector canvas with adaptive
 * Pearl Light / Twilight Dark frosted glass planes, 3D lensing gradients,
 * specular highlights, and depth shadows.
 */
enum class OjasIcon(val label: String) {
    TODAY("Today"),
    CALENDAR("Calendar"),
    CARE("Care"),
    MONEY("Money"),
    MORE_HUB("More Hub"),
    QUICK_ADD("Quick Add"),
    SEARCH("Search"),
    PROFILE("Profile"),
    FOCUS_TIMER("Focus Timer"),
    HYDRATION("Hydration"),
    SLEEP_MOON("Sleep Moon"),
    MOOD_CHECK("Mood Check"),
    BREATH_ORB("Breath Orb"),
    MUST_DO("Must Do"),
    SHOULD_DO("Should Do"),
    NICE_TO_DO("Nice to Do"),
    MONTH_GRID("Month Grid"),
    WEEK_BOARD("Week Board"),
    YEAR_OVERVIEW("Year Overview"),
    MORNING_PLAN("Morning Plan"),
    INBOX_TRAY("Inbox Tray"),
    EVENT_PIN("Event Pin"),
    RECURRING("Recurring"),
    TRIPS_PACKING("Trips Packing"),
    MORNING_SKIN("Morning Skin"),
    NIGHT_SERUM("Night Serum"),
    HAIR_SCALP("Hair Scalp"),
    MEDICINE_PILL("Medicine Pill"),
    DOSE_LOGGED("Dose Logged"),
    REFILL_30("Refill 30"),
    LIFE_BALANCE("Life Balance"),
    CALM_FOREST("Calm Forest"),
    SHOPPING_BASKET("Shopping Basket"),
    MOVE_TO_PANTRY("Move to Pantry"),
    FRESH_PRODUCE("Fresh Produce"),
    DAIRY_COLD("Dairy Cold"),
    EXPIRY_ALERT("Expiry Alert"),
    EXPIRED("Expired"),
    PASTE_RECEIPT("Paste Receipt"),
    BARCODE_SCAN("Barcode Scan"),
    WALLET("Wallet"),
    BALANCE_SYNC("Balance Sync"),
    CASHFLOW_PACE("Cashflow Pace"),
    SAVINGS_TARGET("Savings Target"),
    EMERGENCY_FUND("Emergency Fund"),
    CATEGORY_SPEND("Category Spend"),
    QUICK_EXPENSE("Quick Expense"),
    WEEKLY_BARS("Weekly Bars"),
    SEALED_LETTER("Sealed Letter"),
    UNLOCK_LETTER("Unlock Letter"),
    PHOTO_MOMENTS("Photo Moments"),
    YEARS_AGO("Years Ago"),
    WISHES_GOALS("Wishes Goals"),
    ZEN_RIPPLE_POND("Zen Ripple Pond"),
    GRATITUDE_JAR("Gratitude Jar"),
    PROMPT_DICE("Prompt Dice"),
    PEARL_LIGHT("Pearl Light"),
    TWILIGHT_DARK("Twilight Dark"),
    SEVEN_THEMES("Seven Themes"),
    NOTIFICATIONS("Notifications"),
    QUIET_MODE("Quiet Mode"),
    SHARE_QR("Share QR"),
    CLOUD_SYNC("Cloud Sync"),
    SETTINGS("Settings"),
}

@Composable
fun OjasLiquidIcon(
    icon: OjasIcon,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    alpha: Float = 1f,
) {
    val isDark = LocalOjasColors.current.isDark

    Canvas(modifier = modifier.size(size)) {
        val scale = minOf(this.size.width, this.size.height) / 48f
        val offsetX = (this.size.width - 48f * scale) / 2f
        val offsetY = (this.size.height - 48f * scale) / 2f
        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            OjasIconRegistry.drawIconLayers(this, icon = icon, isDark = isDark, alpha = alpha)
        }
    }
}

private enum class LgPaint {
    GLASS, GLASS_SOFT, GLASS_RIM, SHINE,
    SUN, BLUE, CARE, TEAL, GREEN, LAVENDER, ROSE, SLATE,
    GLASS_INK, GLASS_INK_SOFT, WHITE, WARM_INK,
}

private data class LgRotate(val degrees: Float, val pivotX: Float, val pivotY: Float)

private data class LgStyle(
    val fill: LgPaint? = null,
    val fillOpacity: Float = 1f,
    val stroke: LgPaint? = null,
    val strokeOpacity: Float = 1f,
    val strokeWidth: Float = 0f,
    val hasDepth: Boolean = false,
    val roundCap: Boolean = false,
    val roundJoin: Boolean = false,
)

private sealed interface LgLayer {
    data class PathShape(val pathData: String, val style: LgStyle, val rotate: LgRotate? = null) : LgLayer {
        val cachedPath: Path by lazy { PathParser().parsePathString(pathData).toPath() }
    }
    data class CircleShape(val cx: Float, val cy: Float, val r: Float, val style: LgStyle) : LgLayer
    data class RectShape(val x: Float, val y: Float, val w: Float, val h: Float, val rx: Float, val style: LgStyle) : LgLayer
    data class EllipseShape(val cx: Float, val cy: Float, val rx: Float, val ry: Float, val style: LgStyle, val rotate: LgRotate? = null) : LgLayer
    data class Group(val rotate: LgRotate?, val children: List<LgLayer>) : LgLayer
}

private fun paintBrush(paint: LgPaint, bounds: Rect, isDark: Boolean): Brush {
    val l = bounds.left
    val t = bounds.top
    val w = maxOf(bounds.width, 1f)
    val h = maxOf(bounds.height, 1f)

    fun linear(x1: Float, y1: Float, x2: Float, y2: Float, vararg stops: Pair<Float, Color>): Brush =
        Brush.linearGradient(
            colorStops = stops,
            start = Offset(l + w * x1, t + h * y1),
            end = Offset(l + w * x2, t + h * y2),
        )

    fun solid(color: Color): Brush = Brush.linearGradient(listOf(color, color))

    return when (paint) {
        LgPaint.GLASS -> if (isDark) {
            linear(0.15f, 0.05f, 0.85f, 0.95f,
                0f to Color(0x66FFFFFF), 0.52f to Color(0x2EFFFFFF), 1f to Color(0x1A94AFE6))
        } else {
            linear(0.15f, 0.05f, 0.85f, 0.95f,
                0f to Color(0xEBFFFFFF), 0.52f to Color(0x94FFFFFF), 1f to Color(0x6BE2EAF8))
        }
        LgPaint.GLASS_SOFT -> if (isDark) {
            linear(0.10f, 0f, 0.90f, 1f, 0f to Color(0x2EFFFFFF), 1f to Color(0x1A94AFE6))
        } else {
            linear(0.10f, 0f, 0.90f, 1f, 0f to Color(0x94FFFFFF), 1f to Color(0x6BE2EAF8))
        }
        LgPaint.GLASS_RIM -> if (isDark) {
            linear(0f, 0f, 1f, 1f,
                0f to Color(0xB8FFFFFF), 0.55f to Color(0x24FFFFFF), 1f to Color(0x52FFFFFF))
        } else {
            linear(0f, 0f, 1f, 1f,
                0f to Color(0xFAFFFFFF), 0.55f to Color(0x738CA2C6), 1f to Color(0x70FFFFFF))
        }
        LgPaint.SHINE -> linear(0f, 0f, 1f, 1f,
            0f to Color(0xD9FFFFFF), 0.60f to Color(0x26FFFFFF), 1f to Color(0x00FFFFFF))
        LgPaint.SUN -> linear(0.20f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFFFFE885), 0.48f to Color(0xFFFFB02E), 1f to Color(0xFFE06300))
        LgPaint.BLUE -> linear(0.15f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFF70BCFF), 0.50f to Color(0xFF0A84FF), 1f to Color(0xFF0049AD))
        LgPaint.CARE -> linear(0.15f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFFFFC1AC), 0.50f to Color(0xFFE47A59), 1f to Color(0xFFA83E20))
        LgPaint.TEAL -> linear(0.15f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFF7CEBF8), 0.50f to Color(0xFF229BB0), 1f to Color(0xFF0B5868))
        LgPaint.GREEN -> linear(0.15f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFF8DF29F), 0.50f to Color(0xFF2CA84D), 1f to Color(0xFF146331))
        LgPaint.LAVENDER -> linear(0.15f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFFD2C7FF), 0.50f to Color(0xFF8374D1), 1f to Color(0xFF4A3B99))
        LgPaint.ROSE -> linear(0.15f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFFFFA3A3), 0.50f to Color(0xFFE63935), 1f to Color(0xFF9B1515))
        LgPaint.SLATE -> linear(0.15f, 0.10f, 0.85f, 0.95f,
            0f to Color(0xFFD2DCE8), 0.50f to Color(0xFF718096), 1f to Color(0xFF334155))
        LgPaint.GLASS_INK -> solid(if (isDark) Color(0xFFF5F7FB) else Color(0xFF1B2436))
        LgPaint.GLASS_INK_SOFT -> solid(if (isDark) Color(0x38F5F7FB) else Color(0x401B2436))
        LgPaint.WHITE -> solid(Color.White)
        LgPaint.WARM_INK -> solid(Color(0xFF4A2B00))
    }
}

private fun DrawScope.drawLgLayer(layer: LgLayer, isDark: Boolean, masterAlpha: Float) {
    val shadowColor = Color(0xFF0A0D16).copy(alpha = (if (isDark) 0.34f else 0.13f) * masterAlpha)

    fun makeStroke(st: LgStyle) = Stroke(
        width = st.strokeWidth,
        cap = if (st.roundCap) StrokeCap.Round else StrokeCap.Butt,
        join = if (st.roundJoin) StrokeJoin.Round else StrokeJoin.Miter,
    )

    when (layer) {
        is LgLayer.Group -> {
            val r = layer.rotate
            if (r != null) {
                rotate(degrees = r.degrees, pivot = Offset(r.pivotX, r.pivotY)) {
                    layer.children.forEach { drawLgLayer(it, isDark, masterAlpha) }
                }
            } else {
                layer.children.forEach { drawLgLayer(it, isDark, masterAlpha) }
            }
        }
        is LgLayer.PathShape -> {
            val path = layer.cachedPath
            val bounds = path.getBounds()
            val st = layer.style
            fun render() {
                if (st.hasDepth && st.fill != null) {
                    translate(left = 0f, top = 1.6f) {
                        drawPath(path = path, color = shadowColor, style = Fill)
                    }
                }
                st.fill?.let { p ->
                    drawPath(
                        path = path,
                        brush = paintBrush(p, bounds, isDark),
                        alpha = st.fillOpacity * masterAlpha,
                        style = Fill,
                    )
                }
                if (st.stroke != null && st.strokeWidth > 0f) {
                    drawPath(
                        path = path,
                        brush = paintBrush(st.stroke, bounds, isDark),
                        alpha = st.strokeOpacity * masterAlpha,
                        style = makeStroke(st),
                    )
                }
            }
            val r = layer.rotate
            if (r != null) rotate(r.degrees, Offset(r.pivotX, r.pivotY)) { render() } else render()
        }
        is LgLayer.CircleShape -> {
            val bounds = Rect(layer.cx - layer.r, layer.cy - layer.r, layer.cx + layer.r, layer.cy + layer.r)
            val st = layer.style
            if (st.hasDepth && st.fill != null) {
                drawCircle(color = shadowColor, radius = layer.r, center = Offset(layer.cx, layer.cy + 1.6f))
            }
            st.fill?.let { p ->
                drawCircle(
                    brush = paintBrush(p, bounds, isDark),
                    radius = layer.r,
                    center = Offset(layer.cx, layer.cy),
                    alpha = st.fillOpacity * masterAlpha,
                )
            }
            if (st.stroke != null && st.strokeWidth > 0f) {
                drawCircle(
                    brush = paintBrush(st.stroke, bounds, isDark),
                    radius = layer.r,
                    center = Offset(layer.cx, layer.cy),
                    alpha = st.strokeOpacity * masterAlpha,
                    style = makeStroke(st),
                )
            }
        }
        is LgLayer.RectShape -> {
            val bounds = Rect(layer.x, layer.y, layer.x + layer.w, layer.y + layer.h)
            val cr = CornerRadius(layer.rx, layer.rx)
            val st = layer.style
            if (st.hasDepth && st.fill != null) {
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(layer.x, layer.y + 1.6f),
                    size = Size(layer.w, layer.h),
                    cornerRadius = cr,
                )
            }
            st.fill?.let { p ->
                drawRoundRect(
                    brush = paintBrush(p, bounds, isDark),
                    topLeft = Offset(layer.x, layer.y),
                    size = Size(layer.w, layer.h),
                    cornerRadius = cr,
                    alpha = st.fillOpacity * masterAlpha,
                )
            }
            if (st.stroke != null && st.strokeWidth > 0f) {
                drawRoundRect(
                    brush = paintBrush(st.stroke, bounds, isDark),
                    topLeft = Offset(layer.x, layer.y),
                    size = Size(layer.w, layer.h),
                    cornerRadius = cr,
                    alpha = st.strokeOpacity * masterAlpha,
                    style = makeStroke(st),
                )
            }
        }
        is LgLayer.EllipseShape -> {
            val bounds = Rect(layer.cx - layer.rx, layer.cy - layer.ry, layer.cx + layer.rx, layer.cy + layer.ry)
            val st = layer.style
            fun render() {
                if (st.hasDepth && st.fill != null) {
                    drawOval(
                        color = shadowColor,
                        topLeft = Offset(bounds.left, bounds.top + 1.6f),
                        size = Size(bounds.width, bounds.height),
                    )
                }
                st.fill?.let { p ->
                    drawOval(
                        brush = paintBrush(p, bounds, isDark),
                        topLeft = Offset(bounds.left, bounds.top),
                        size = Size(bounds.width, bounds.height),
                        alpha = st.fillOpacity * masterAlpha,
                    )
                }
                if (st.stroke != null && st.strokeWidth > 0f) {
                    drawOval(
                        brush = paintBrush(st.stroke, bounds, isDark),
                        topLeft = Offset(bounds.left, bounds.top),
                        size = Size(bounds.width, bounds.height),
                        alpha = st.strokeOpacity * masterAlpha,
                        style = makeStroke(st),
                    )
                }
            }
            val r = layer.rotate
            if (r != null) rotate(r.degrees, Offset(r.pivotX, r.pivotY)) { render() } else render()
        }
    }
}

internal object OjasIconRegistry {
    private val map: Map<OjasIcon, List<LgLayer>> by lazy {
        mapOf(
        OjasIcon.TODAY to listOf(
            LgLayer.PathShape("M24 5.5V9M11.6 10.6L14.1 13.1M36.4 10.6L33.9 13.1M6.5 23H10M38 23H41.5", LgStyle(null, 1.0f, LgPaint.SUN, 1.0f, 2.4f, false, true, false), null),
            LgLayer.CircleShape(24.0f, 23.0f, 10.5f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.EllipseShape(20.5f, 18.5f, 4.5f, 2.5f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-25.0f, 20.5f, 18.5f)),
            LgLayer.PathShape("M6.5 31.5C6.5 26.8 10.3 23 15 23C17.4 23 19.6 24 21.1 25.6C22.4 24.6 24.1 24 26 24C29.9 24 33.1 26.8 33.8 30.5C34.4 30.2 35.2 30 36 30C39.3 30 42 32.7 42 36C42 39.3 39.3 41.5 36 41.5H14C9.8 41.5 6.5 37.2 6.5 31.5Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M12 37.5H36", LgStyle(null, 1.0f, LgPaint.SUN, 0.65f, 1.8f, false, true, false), null)
        ),
        OjasIcon.CALENDAR to listOf(
            LgLayer.RectShape(7.0f, 10.0f, 34.0f, 31.0f, 8.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M7 18C7 13.58 10.58 10 15 10H33C37.42 10 41 13.58 41 18V20.5H7V18Z", LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M9 14.5C9 12.6 10.6 11.2 12.5 11.2H35.5C37.4 11.2 39 12.6 39 14.5V15.5H9V14.5Z", LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.RectShape(15.0f, 6.0f, 3.6f, 8.0f, 1.8f, LgStyle(LgPaint.SLATE, 1.0f, LgPaint.WHITE, 0.65f, 0.8f, false, false, false)),
            LgLayer.RectShape(29.4f, 6.0f, 3.6f, 8.0f, 1.8f, LgStyle(LgPaint.SLATE, 1.0f, LgPaint.WHITE, 0.65f, 0.8f, false, false, false)),
            LgLayer.RectShape(13.0f, 25.0f, 6.0f, 5.0f, 1.6f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(21.0f, 25.0f, 6.0f, 5.0f, 1.6f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(29.0f, 25.0f, 6.0f, 5.0f, 1.6f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(13.0f, 32.0f, 6.0f, 5.0f, 1.6f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(21.0f, 32.0f, 6.0f, 5.0f, 1.6f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.CARE to listOf(
            LgLayer.PathShape("M24 39.5C24 39.5 8 29.8 8 18.5C8 12.7 12.5 8.5 17.8 8.5C20.9 8.5 23.6 10.1 24 12.2C24.4 10.1 27.1 8.5 30.2 8.5C35.5 8.5 40 12.7 40 18.5C40 29.8 24 39.5 24 39.5Z", LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.EllipseShape(17.0f, 15.5f, 4.5f, 2.6f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-30.0f, 17.0f, 15.5f)),
            LgLayer.PathShape("M24 20C27.5 23.2 29.5 27.2 29.5 30.8C29.5 34.1 27.0 36.8 24 36.8C21.0 36.8 18.5 34.1 18.5 30.8C18.5 27.2 20.5 23.2 24 20Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.CircleShape(24.0f, 31.0f, 2.1f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.MONEY to listOf(
            LgLayer.RectShape(6.0f, 13.0f, 32.0f, 24.0f, 7.0f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M10 15.5H34", LgStyle(null, 1.0f, LgPaint.SHINE, 1.0f, 2.0f, false, true, false), null),
            LgLayer.RectShape(10.0f, 17.0f, 32.0f, 22.0f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(34.5f, 28.0f, 4.5f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M16 23.5H24.5M16 27.5H24.5M19.2 23.5C21.6 23.5 23 25.1 23 27.2C23 29.3 21.4 30.6 18.5 30.6L23.5 35", LgStyle(null, 1.0f, LgPaint.GLASS_INK, 1.0f, 2.1f, false, true, true), null)
        ),
        OjasIcon.MORE_HUB to listOf(
            LgLayer.RectShape(7.0f, 7.0f, 15.0f, 15.0f, 5.0f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(26.0f, 7.0f, 15.0f, 15.0f, 5.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(7.0f, 26.0f, 15.0f, 15.0f, 5.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(26.0f, 26.0f, 15.0f, 15.0f, 7.5f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.EllipseShape(12.0f, 11.5f, 3.2f, 1.6f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(33.5f, 33.5f, 2.6f, LgStyle(LgPaint.WHITE, 0.88f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.QUICK_ADD to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 17.0f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.EllipseShape(18.0f, 14.5f, 7.0f, 3.5f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-24.0f, 18.0f, 14.5f)),
            LgLayer.CircleShape(24.0f, 24.0f, 13.5f, LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false)),
            LgLayer.PathShape("M24 16.5V31.5M16.5 24H31.5", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 3.2f, true, true, false), null)
        ),
        OjasIcon.SEARCH to listOf(
            LgLayer.PathShape("M29.5 29.5L39.5 39.5", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 5.2f, false, true, false), null),
            LgLayer.PathShape("M30 30L39 39", LgStyle(null, 1.0f, LgPaint.SHINE, 1.0f, 1.6f, false, true, false), null),
            LgLayer.CircleShape(21.0f, 21.0f, 13.0f, LgStyle(LgPaint.BLUE, 0.22f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(21.0f, 21.0f, 12.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M14.5 16.5C16 14 18.8 12.8 21.8 13.2", LgStyle(null, 1.0f, LgPaint.WHITE, 0.85f, 2.0f, false, true, false), null)
        ),
        OjasIcon.PROFILE to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 17.5f, LgStyle(LgPaint.LAVENDER, 0.28f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M10.5 37.5C12.8 31.4 18 28 24 28C30 28 35.2 31.4 37.5 37.5", LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(24.0f, 17.5f, 7.5f, LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 17.5f, LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, true, false, false)),
            LgLayer.EllipseShape(21.5f, 15.0f, 2.6f, 1.4f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-20.0f, 21.5f, 15.0f))
        ),
        OjasIcon.FOCUS_TIMER to listOf(
            LgLayer.RectShape(20.0f, 5.0f, 8.0f, 3.5f, 1.75f, LgStyle(LgPaint.SLATE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M35.5 11.5L38 9", LgStyle(null, 1.0f, LgPaint.SLATE, 1.0f, 2.6f, false, true, false), null),
            LgLayer.CircleShape(24.0f, 26.0f, 15.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(24.0f, 26.0f, 11.5f, LgStyle(null, 1.0f, LgPaint.GLASS_INK_SOFT, 1.0f, 3.0f, false, false, false)),
            LgLayer.PathShape("M24 14.5A11.5 11.5 0 1 1 13.5 30.8", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 3.2f, false, true, false), null),
            LgLayer.PathShape("M24 26L29.5 20.5", LgStyle(null, 1.0f, LgPaint.CARE, 1.0f, 2.6f, false, true, false), null),
            LgLayer.CircleShape(24.0f, 26.0f, 2.6f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.HYDRATION to listOf(
            LgLayer.PathShape("M24 6C24 6 10.5 21 10.5 30.2C10.5 37.8 16.5 43 24 43C31.5 43 37.5 37.8 37.5 30.2C37.5 21 24 6 24 6Z", LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 11.5C24 11.5 13.5 23.2 13.5 30.2C13.5 36.2 18.2 40.5 24 40.5C29.8 40.5 34.5 36.2 34.5 30.2C34.5 23.2 24 11.5 24 11.5Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null),
            LgLayer.PathShape("M17.5 27.5C17.2 31.2 18.8 34.8 21.8 36.5", LgStyle(null, 1.0f, LgPaint.WHITE, 0.85f, 2.2f, false, true, false), null),
            LgLayer.CircleShape(27.0f, 25.0f, 2.0f, LgStyle(LgPaint.WHITE, 0.6f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.SLEEP_MOON to listOf(
            LgLayer.PathShape("M31.5 9.5C22.5 10.2 16 17.8 16.5 26.8C17 35.5 24.4 42 33.2 41.5C35.8 41.3 38.2 40.5 40.2 39.2C37.5 40.5 34.4 41.1 31.2 40.8C22 40 15.2 31.8 16 22.6C16.7 15.2 22.1 9.5 29 8.2C29.9 8.5 30.7 9 31.5 9.5Z", LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M29.5 8.5C20.4 9.6 13.5 17.4 13.5 26.8C13.5 37 21.8 42.5 31.5 41.5C35.2 41.1 38.5 39.4 40.8 36.8C35.2 38.2 29.2 35.6 26.2 30.4C22.8 24.4 24.2 16.8 29.5 12.2C30.2 11.6 30.2 9.4 29.5 8.5Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M34 12L35.4 15.6L39 17L35.4 18.4L34 22L32.6 18.4L29 17L32.6 15.6L34 12Z", LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(38.5f, 25.5f, 1.5f, LgStyle(LgPaint.SUN, 0.85f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.MOOD_CHECK to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 17.0f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.EllipseShape(18.0f, 14.5f, 7.0f, 3.2f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-22.0f, 18.0f, 14.5f)),
            LgLayer.CircleShape(24.0f, 24.0f, 14.5f, LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false)),
            LgLayer.CircleShape(18.5f, 21.0f, 2.2f, LgStyle(LgPaint.WARM_INK, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(29.5f, 21.0f, 2.2f, LgStyle(LgPaint.WARM_INK, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M17.5 28C19.2 31.2 28.8 31.2 30.5 28", LgStyle(null, 1.0f, LgPaint.WARM_INK, 1.0f, 2.4f, false, true, false), null)
        ),
        OjasIcon.BREATH_ORB to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 18.0f, LgStyle(LgPaint.TEAL, 0.22f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 13.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 8.5f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.EllipseShape(21.5f, 20.5f, 3.4f, 1.8f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-25.0f, 21.5f, 20.5f)),
            LgLayer.PathShape("M24 6V9M24 39V42M6 24H9M39 24H42", LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 2.0f, false, true, false), null)
        ),
        OjasIcon.MUST_DO to listOf(
            LgLayer.PathShape("M24 6L38 14V26C38 34.2 31.8 39.8 24 42.5C16.2 39.8 10 34.2 10 26V14L24 6Z", LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 8.5L35.5 15.2V25.8C35.5 32.5 30.3 37.3 24 39.7C17.7 37.3 12.5 32.5 12.5 25.8V15.2L24 8.5Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null),
            LgLayer.PathShape("M24 15.5V25.5", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 3.2f, false, true, false), null),
            LgLayer.CircleShape(24.0f, 31.5f, 2.1f, LgStyle(LgPaint.WHITE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.SHOULD_DO to listOf(
            LgLayer.RectShape(8.0f, 8.0f, 32.0f, 32.0f, 10.0f, LgStyle(LgPaint.BLUE, 0.25f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(10.0f, 10.0f, 28.0f, 28.0f, 8.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 8.0f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M20.5 24L23 26.5L28 21.5", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 2.3f, false, true, true), null)
        ),
        OjasIcon.NICE_TO_DO to listOf(
            LgLayer.PathShape("M24 7L28.2 18.8L40 23L28.2 27.2L24 39L19.8 27.2L8 23L19.8 18.8L24 7Z", LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 11L27 19.5L35.5 23L27 26.5L24 35L21 26.5L12.5 23L21 19.5L24 11Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null),
            LgLayer.CircleShape(36.0f, 11.0f, 2.4f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.MONTH_GRID to listOf(
            LgLayer.RectShape(7.0f, 8.0f, 34.0f, 32.0f, 8.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(12.0f, 13.0f, 6.5f, 6.5f, 2.0f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(20.75f, 13.0f, 6.5f, 6.5f, 2.0f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(29.5f, 13.0f, 6.5f, 6.5f, 2.0f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(12.0f, 21.75f, 6.5f, 6.5f, 2.0f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(20.75f, 21.75f, 6.5f, 6.5f, 2.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(29.5f, 21.75f, 6.5f, 6.5f, 2.0f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(12.0f, 30.5f, 6.5f, 4.5f, 1.8f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(20.75f, 30.5f, 6.5f, 4.5f, 1.8f, LgStyle(LgPaint.GLASS_INK_SOFT, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(29.5f, 30.5f, 6.5f, 4.5f, 1.8f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.WEEK_BOARD to listOf(
            LgLayer.RectShape(6.5f, 10.0f, 10.0f, 28.0f, 4.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(19.0f, 10.0f, 10.0f, 28.0f, 4.5f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(31.5f, 10.0f, 10.0f, 28.0f, 4.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(9.0f, 15.0f, 5.0f, 7.0f, 2.0f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(21.5f, 14.5f, 5.0f, 12.0f, 2.0f, LgStyle(LgPaint.WHITE, 0.88f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(34.0f, 22.0f, 5.0f, 9.0f, 2.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.YEAR_OVERVIEW to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 16.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M24 10A14 14 0 0 1 38 24", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 4.0f, false, true, false), null),
            LgLayer.PathShape("M38 24A14 14 0 0 1 24 38", LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 4.0f, false, true, false), null),
            LgLayer.PathShape("M24 38A14 14 0 0 1 10 24", LgStyle(null, 1.0f, LgPaint.SUN, 1.0f, 4.0f, false, true, false), null),
            LgLayer.PathShape("M10 24A14 14 0 0 1 24 10", LgStyle(null, 1.0f, LgPaint.CARE, 1.0f, 4.0f, false, true, false), null),
            LgLayer.CircleShape(24.0f, 24.0f, 4.5f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.MORNING_PLAN to listOf(
            LgLayer.CircleShape(17.0f, 18.0f, 8.0f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(12.0f, 13.0f, 26.0f, 26.0f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M18 22H32M18 28H29", LgStyle(null, 1.0f, LgPaint.GLASS_INK, 1.0f, 2.2f, false, true, false), null),
            LgLayer.CircleShape(18.0f, 34.0f, 1.8f, LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M22.5 34H30", LgStyle(null, 1.0f, LgPaint.GLASS_INK_SOFT, 1.0f, 2.2f, false, true, false), null)
        ),
        OjasIcon.INBOX_TRAY to listOf(
            LgLayer.PathShape("M11 12C11 9.8 12.8 8 15 8H33C35.2 8 37 9.8 37 12V24H11V12Z", LgStyle(LgPaint.BLUE, 0.32f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M7 23H16.5L19.5 28H28.5L31.5 23H41V34C41 37.3 38.3 40 35 40H13C9.7 40 7 37.3 7 34V23Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M24 11V22M24 22L19.5 17.5M24 22L28.5 17.5", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 2.6f, false, true, true), null)
        ),
        OjasIcon.EVENT_PIN to listOf(
            LgLayer.EllipseShape(24.0f, 40.5f, 9.0f, 2.6f, LgStyle(LgPaint.CARE, 0.28f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 7C16.8 7 11 12.8 11 20C11 29.8 24 40 24 40C24 40 37 29.8 37 20C37 12.8 31.2 7 24 7Z", LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(24.0f, 19.5f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(24.0f, 19.5f, 3.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.RECURRING to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 16.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M32.5 18.5C30.4 15.2 26.8 13.5 22.8 13.8C17.2 14.3 13 19.2 13.5 24.8", LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 3.2f, false, true, false), null),
            LgLayer.PathShape("M33.5 13.5V19.5H27.5", LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 3.0f, false, true, true), null),
            LgLayer.PathShape("M15.5 29.5C17.6 32.8 21.2 34.5 25.2 34.2C30.8 33.7 35 28.8 34.5 23.2", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 3.2f, false, true, false), null),
            LgLayer.PathShape("M14.5 34.5V28.5H20.5", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 3.0f, false, true, true), null)
        ),
        OjasIcon.TRIPS_PACKING to listOf(
            LgLayer.PathShape("M18 14V10.5C18 8.8 19.3 7.5 21 7.5H27C28.7 7.5 30 8.8 30 10.5V14", LgStyle(null, 1.0f, LgPaint.SLATE, 1.0f, 2.8f, false, true, false), null),
            LgLayer.RectShape(9.0f, 14.0f, 30.0f, 25.0f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(16.0f, 14.0f, 3.5f, 25.0f, 0.0f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(28.5f, 14.0f, 3.5f, 25.0f, 0.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(15.0f, 40.5f, 2.0f, LgStyle(LgPaint.SLATE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(33.0f, 40.5f, 2.0f, LgStyle(LgPaint.SLATE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.MORNING_SKIN to listOf(
            LgLayer.RectShape(18.0f, 6.0f, 12.0f, 5.0f, 2.0f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(21.0f, 11.0f, 6.0f, 4.0f, 0.0f, LgStyle(LgPaint.SLATE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(13.0f, 15.0f, 22.0f, 26.0f, 8.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(16.5f, 21.0f, 15.0f, 14.0f, 4.5f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.EllipseShape(20.0f, 24.0f, 2.5f, 1.2f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), null)
        ),
        OjasIcon.NIGHT_SERUM to listOf(
            LgLayer.PathShape("M21 6H27L26 13H22L21 6Z", LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.RectShape(18.0f, 12.5f, 12.0f, 4.5f, 2.0f, LgStyle(LgPaint.SLATE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M14 21C14 18.2 16.2 16 19 16H29C31.8 16 34 18.2 34 21V35C34 38.9 30.9 42 27 42H21C17.1 42 14 38.9 14 35V21Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M16.5 27.5H31.5V35C31.5 37.5 29.5 39.5 27 39.5H21C18.5 39.5 16.5 37.5 16.5 35V27.5Z", LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(24.0f, 33.5f, 2.2f, LgStyle(LgPaint.WHITE, 0.8f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.HAIR_SCALP to listOf(
            // Sculpted Hair Comb spine + glossy teeth + golden silk-wave drop
            LgLayer.RectShape(8.0f, 11.0f, 32.0f, 9.5f, 4.75f, LgStyle(LgPaint.CARE, 1.0f, LgPaint.GLASS_RIM, 0.85f, 1.0f, true, false, false)),
            LgLayer.EllipseShape(18.0f, 14.0f, 7.0f, 1.8f, LgStyle(LgPaint.SHINE, 0.9f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M12 20.5V34M17 20.5V35.5M22 20.5V36M27 20.5V35.5M32 20.5V34M36 20.5V31.5", LgStyle(null, 1.0f, LgPaint.CARE, 1.0f, 2.7f, false, true, false), null),
            LgLayer.PathShape("M35 28C35 28 30 33.4 30 36.6C30 39.4 32.2 41.5 35 41.5C37.8 41.5 40 39.4 40 36.6C40 33.4 35 28 35 28Z", LgStyle(LgPaint.SUN, 1.0f, LgPaint.GLASS_RIM, 0.9f, 0.9f, true, false, false), null)
        ),
        OjasIcon.MEDICINE_PILL to listOf(
            LgLayer.Group(rotate = LgRotate(-42.0f, 24.0f, 24.0f), children = listOf(
                LgLayer.RectShape(15.0f, 7.0f, 18.0f, 34.0f, 9.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
                LgLayer.PathShape("M15 24H33V32C33 37 29 41 24 41C19 41 15 37 15 32V24Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
                LgLayer.RectShape(18.5f, 11.0f, 3.0f, 10.0f, 1.5f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false))
            ))
        ),
        OjasIcon.DOSE_LOGGED to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 17.0f, LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.EllipseShape(18.0f, 14.5f, 7.0f, 3.2f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-22.0f, 18.0f, 14.5f)),
            LgLayer.CircleShape(24.0f, 24.0f, 13.5f, LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false)),
            LgLayer.PathShape("M16.5 24.5L21.5 29.5L32 19", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 3.4f, true, true, true), null)
        ),
        OjasIcon.REFILL_30 to listOf(
            LgLayer.RectShape(8.0f, 11.0f, 32.0f, 27.0f, 8.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M14 24.5H20M17 21.5V27.5", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 2.6f, false, true, false), null),
            LgLayer.PathShape("M23 20.5H27.5C28.8 20.5 29.5 21.3 29.5 22.4C29.5 23.4 28.8 24.2 27.6 24.4C29 24.6 29.8 25.5 29.8 26.8C29.8 28.2 28.7 29.2 27 29.2H22.8", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 2.3f, false, true, true), null),
            LgLayer.RectShape(31.5f, 20.4f, 5.6f, 8.8f, 2.8f, LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 2.2f, false, false, false)),
            LgLayer.CircleShape(36.0f, 13.0f, 4.0f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.LIFE_BALANCE to listOf(
            LgLayer.CircleShape(24.0f, 15.5f, 9.5f, LgStyle(LgPaint.BLUE, 0.72f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(16.5f, 29.5f, 9.5f, LgStyle(LgPaint.CARE, 0.72f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(31.5f, 29.5f, 9.5f, LgStyle(LgPaint.TEAL, 0.72f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.5f, 6.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(24.0f, 24.5f, 2.2f, LgStyle(LgPaint.WHITE, 0.9f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.CALM_FOREST to listOf(
            LgLayer.PathShape("M24 7L35 23H28.5L36.5 34H11.5L19.5 23H13L24 7Z", LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 12L31.5 23H26.5L32.5 32H15.5L21.5 23H16.5L24 12Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null),
            LgLayer.RectShape(22.0f, 34.0f, 4.0f, 7.5f, 2.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.SHOPPING_BASKET to listOf(
            LgLayer.PathShape("M16 18L21 9M32 18L27 9", LgStyle(null, 1.0f, LgPaint.SLATE, 1.0f, 2.8f, false, true, false), null),
            LgLayer.PathShape("M7.5 18.5H40.5L37 36.5C36.4 39.2 34.1 41 31.3 41H16.7C13.9 41 11.6 39.2 11 36.5L7.5 18.5Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.RectShape(6.0f, 16.0f, 36.0f, 5.0f, 2.5f, LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M18 26V35M24 26V35M30 26V35", LgStyle(null, 1.0f, LgPaint.GLASS_INK_SOFT, 1.0f, 2.2f, false, true, false), null)
        ),
        OjasIcon.MOVE_TO_PANTRY to listOf(
            LgLayer.RectShape(9.0f, 14.0f, 30.0f, 27.0f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(13.0f, 9.0f, 22.0f, 6.0f, 3.0f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M24 33V21M24 21L19 26M24 21L29 26", LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 2.8f, false, true, true), null)
        ),
        OjasIcon.FRESH_PRODUCE to listOf(
            LgLayer.PathShape("M24 14C24 9.5 28 7 32 7C32 11.5 28 14 24 14Z", LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M13 24C13 17.5 17.8 13.5 24 13.5C30.2 13.5 35 17.5 35 24C35 32.5 29.5 40 24 40C18.5 40 13 32.5 13 24Z", LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.EllipseShape(19.5f, 20.5f, 3.2f, 1.8f, LgStyle(LgPaint.SHINE, 1.0f, null, 1.0f, 0f, false, false, false), LgRotate(-25.0f, 19.5f, 20.5f)),
            LgLayer.PathShape("M15.5 24C15.5 19.2 19.2 16 24 16C28.8 16 32.5 19.2 32.5 24C32.5 30.8 28.2 37 24 37C19.8 37 15.5 30.8 15.5 24Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null)
        ),
        OjasIcon.DAIRY_COLD to listOf(
            LgLayer.PathShape("M18 8H30L34 16V37C34 39.2 32.2 41 30 41H18C15.8 41 14 39.2 14 37V16L18 8Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.RectShape(17.0f, 6.0f, 14.0f, 3.5f, 1.75f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M15.5 25H32.5V36.5C32.5 38.2 31.2 39.5 29.5 39.5H18.5C16.8 39.5 15.5 38.2 15.5 36.5V25Z", LgStyle(LgPaint.BLUE, 0.35f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 20V28M20.5 22L27.5 26M27.5 22L20.5 26", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 1.8f, false, true, false), null)
        ),
        OjasIcon.EXPIRY_ALERT to listOf(
            LgLayer.PathShape("M24 7L41 38H7L24 7Z", LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 11.5L37.5 36H10.5L24 11.5Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null),
            LgLayer.PathShape("M24 19V27", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 3.0f, false, true, false), null),
            LgLayer.CircleShape(24.0f, 32.0f, 2.0f, LgStyle(LgPaint.WHITE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.EXPIRED to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 17.0f, LgStyle(LgPaint.ROSE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 13.5f, LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false)),
            LgLayer.PathShape("M18.5 18.5L29.5 29.5M29.5 18.5L18.5 29.5", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 3.2f, true, true, false), null)
        ),
        OjasIcon.PASTE_RECEIPT to listOf(
            LgLayer.PathShape("M11 8H37V39L32.5 36L28 39L24 36L20 39L15.5 36L11 39V8Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M16 15H32M16 21H28M16 27H24", LgStyle(null, 1.0f, LgPaint.GLASS_INK_SOFT, 1.0f, 2.4f, false, true, false), null),
            LgLayer.CircleShape(32.0f, 28.0f, 5.0f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M29.8 28L31.4 29.6L34.5 26.5", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 1.8f, false, true, true), null)
        ),
        OjasIcon.BARCODE_SCAN to listOf(
            LgLayer.PathShape("M9 16V11C9 9.3 10.3 8 12 8H17M31 8H36C37.7 8 39 9.3 39 11V16M9 32V37C9 38.7 10.3 40 12 40H17M31 40H36C37.7 40 39 38.7 39 37V32", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 2.8f, false, true, false), null),
            LgLayer.PathShape("M15 16V32M20 16V32M24.5 16V32M29.5 16V32M33 16V32", LgStyle(null, 1.0f, LgPaint.GLASS_INK, 1.0f, 2.0f, false, true, false), null),
            LgLayer.RectShape(7.0f, 22.5f, 34.0f, 3.0f, 1.5f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, true, false, false))
        ),
        OjasIcon.WALLET to listOf(
            LgLayer.RectShape(7.0f, 13.0f, 34.0f, 25.0f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M7 19H41", LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 2.5f, false, false, false), null),
            LgLayer.RectShape(29.0f, 23.0f, 13.0f, 9.0f, 4.5f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(33.5f, 27.5f, 2.0f, LgStyle(LgPaint.WHITE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.BALANCE_SYNC to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 16.5f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 13.5f, LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false)),
            LgLayer.PathShape("M17 20L24 14L31 20M31 28L24 34L17 28", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 2.6f, false, true, true), null),
            LgLayer.CircleShape(24.0f, 24.0f, 2.6f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.CASHFLOW_PACE to listOf(
            LgLayer.RectShape(7.0f, 10.0f, 34.0f, 28.0f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M12 30L19 23L25 26.5L35 16.5", LgStyle(null, 1.0f, LgPaint.GREEN, 1.0f, 3.0f, false, true, true), null),
            LgLayer.CircleShape(35.0f, 16.5f, 3.2f, LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.SAVINGS_TARGET to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 17.0f, LgStyle(LgPaint.BLUE, 0.22f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 16.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 10.0f, LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 2.6f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 4.5f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.EMERGENCY_FUND to listOf(
            LgLayer.PathShape("M24 6L38 12.5V24.5C38 33.4 31.8 39.5 24 42C16.2 39.5 10 33.4 10 24.5V12.5L24 6Z", LgStyle(LgPaint.GREEN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 8.8L35.2 14V24.5C35.2 31.8 30.2 36.8 24 39C17.8 36.8 12.8 31.8 12.8 24.5V14L24 8.8Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null),
            LgLayer.PathShape("M19.5 19H28.5M19.5 23H28.5M22.5 19C24.8 19 26.2 20.4 26.2 22.5C26.2 24.6 24.6 26 21.8 26L26.8 31", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 2.2f, false, true, true), null)
        ),
        OjasIcon.CATEGORY_SPEND to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 16.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M24 8A16 16 0 0 1 40 24H24V8Z", LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M40 24A16 16 0 0 1 24 40V24H40Z", LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(24.0f, 24.0f, 6.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, false, false, false))
        ),
        OjasIcon.QUICK_EXPENSE to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 17.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 13.5f, LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false)),
            LgLayer.PathShape("M18 18H30M18 22.5H30M22 18C24.8 18 26.5 19.6 26.5 22C26.5 24.4 24.6 26 21.2 26L27.5 32.5", LgStyle(null, 1.0f, LgPaint.WHITE, 1.0f, 2.5f, false, true, true), null)
        ),
        OjasIcon.WEEKLY_BARS to listOf(
            LgLayer.RectShape(8.0f, 25.0f, 7.0f, 15.0f, 3.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.RectShape(17.0f, 17.0f, 7.0f, 23.0f, 3.5f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(26.0f, 10.0f, 7.0f, 30.0f, 3.5f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.RectShape(35.0f, 20.0f, 7.0f, 20.0f, 3.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false))
        ),
        OjasIcon.SEALED_LETTER to listOf(
            LgLayer.RectShape(6.0f, 12.0f, 36.0f, 25.0f, 6.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M8 14L24 26L40 14", LgStyle(null, 1.0f, LgPaint.GLASS_INK_SOFT, 1.0f, 2.0f, false, true, true), null),
            LgLayer.CircleShape(24.0f, 25.5f, 5.0f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 25.5f, 2.0f, LgStyle(LgPaint.WHITE, 0.85f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.UNLOCK_LETTER to listOf(
            LgLayer.PathShape("M16.5 21V15.5C16.5 11.4 19.9 8 24 8C27.4 8 30.3 10.3 31.2 13.5", LgStyle(null, 1.0f, LgPaint.SLATE, 1.0f, 3.0f, false, true, false), null),
            LgLayer.RectShape(11.0f, 20.0f, 26.0f, 20.0f, 6.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(24.0f, 29.0f, 3.2f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M24 31.5V35", LgStyle(null, 1.0f, LgPaint.SUN, 1.0f, 2.4f, false, true, false), null)
        ),
        OjasIcon.PHOTO_MOMENTS to listOf(
            LgLayer.RectShape(7.0f, 10.0f, 34.0f, 28.0f, 7.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M10 33L18.5 23L25.5 30L31.5 24.5L38 33V34C38 35.7 36.7 37 35 37H13C11.3 37 10 35.7 10 34V33Z", LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(17.0f, 17.5f, 3.2f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.YEARS_AGO to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 16.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M14.5 16.5C17 13.2 20.8 11.5 25 11.8C31.6 12.2 36.5 17.8 36 24.5C35.5 31.2 29.8 36.2 23.2 35.8C18.5 35.5 14.5 32.5 12.8 28.2", LgStyle(null, 1.0f, LgPaint.LAVENDER, 1.0f, 2.8f, false, true, false), null),
            LgLayer.PathShape("M13 11.5V17.5H19", LgStyle(null, 1.0f, LgPaint.LAVENDER, 1.0f, 2.6f, false, true, true), null),
            LgLayer.PathShape("M24 18V24.5L28.5 27", LgStyle(null, 1.0f, LgPaint.GLASS_INK, 1.0f, 2.4f, false, true, false), null)
        ),
        OjasIcon.WISHES_GOALS to listOf(
            LgLayer.PathShape("M24 7L28.8 17.2L40 18.6L31.8 26.2L34 37.5L24 31.8L14 37.5L16.2 26.2L8 18.6L19.2 17.2L24 7Z", LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 11.5L27.5 18.8L35.5 19.8L29.6 25.4L31.2 33.4L24 29.3L16.8 33.4L18.4 25.4L12.5 19.8L20.5 18.8L24 11.5Z", LgStyle(LgPaint.GLASS_SOFT, 1.0f, LgPaint.GLASS_RIM, 1.0f, 0.9f, false, false, false), null)
        ),
        OjasIcon.ZEN_RIPPLE_POND to listOf(
            LgLayer.EllipseShape(24.0f, 28.0f, 17.0f, 10.5f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.EllipseShape(24.0f, 28.0f, 11.0f, 6.5f, LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 2.0f, false, false, false), null),
            LgLayer.EllipseShape(24.0f, 28.0f, 5.0f, 2.8f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.PathShape("M24 13C27 16 28.5 19 28.5 21.5C28.5 23.8 26.5 25.5 24 25.5C21.5 25.5 19.5 23.8 19.5 21.5C19.5 19 21 16 24 13Z", LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false), null)
        ),
        OjasIcon.GRATITUDE_JAR to listOf(
            LgLayer.RectShape(16.0f, 7.0f, 16.0f, 4.5f, 2.2f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.PathShape("M14 14C14 12.3 15.3 11 17 11H31C32.7 11 34 12.3 34 14V16L37 19.5V35C37 38.3 34.3 41 31 41H17C13.7 41 11 38.3 11 35V19.5L14 16V14Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M24 23.5L25.8 27.2L29.8 27.8L26.9 30.6L27.6 34.6L24 32.7L20.4 34.6L21.1 30.6L18.2 27.8L22.2 27.2L24 23.5Z", LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false), null)
        ),
        OjasIcon.PROMPT_DICE to listOf(
            LgLayer.RectShape(9.0f, 9.0f, 30.0f, 30.0f, 8.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.CircleShape(17.5f, 17.5f, 2.6f, LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(30.5f, 17.5f, 2.6f, LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(24.0f, 24.0f, 2.8f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(17.5f, 30.5f, 2.6f, LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(30.5f, 30.5f, 2.6f, LgStyle(LgPaint.LAVENDER, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.PEARL_LIGHT to listOf(
            LgLayer.CircleShape(24.0f, 24.0f, 10.5f, LgStyle(LgPaint.SUN, 1.0f, LgPaint.GLASS_RIM, 0.9f, 1.0f, true, false, false)),
            LgLayer.EllipseShape(21.0f, 20.5f, 4.2f, 2.2f, LgStyle(LgPaint.SHINE, 0.95f, null, 1.0f, 0f, false, false, false), LgRotate(-25.0f, 21.0f, 20.5f)),
            LgLayer.PathShape("M24 5.5V10M24 38V42.5M5.5 24H10M38 24H42.5M10.9 10.9L14.1 14.1M33.9 33.9L37.1 37.1M37.1 10.9L33.9 14.1M14.1 33.9L10.9 37.1", LgStyle(null, 1.0f, LgPaint.SUN, 1.0f, 2.8f, false, true, false), null)
        ),
        OjasIcon.TWILIGHT_DARK to listOf(
            LgLayer.PathShape("M28.5 8.5C19.6 9.8 12.8 17.4 12.8 26.2C12.8 35.6 20.5 41.4 29.8 40.2C33.8 39.7 37.2 37.7 39.5 34.8C33.6 36.2 27.6 33.2 24.8 27.6C21.8 21.6 23.4 13.8 28.5 8.5Z", LgStyle(LgPaint.LAVENDER, 1.0f, LgPaint.GLASS_RIM, 0.85f, 1.1f, true, false, false), null),
            LgLayer.PathShape("M33.5 10.5L35.1 14.7L39.3 16.3L35.1 17.9L33.5 22.1L31.9 17.9L27.7 16.3L31.9 14.7L33.5 10.5Z", LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false), null),
            LgLayer.CircleShape(38.2f, 24.2f, 1.8f, LgStyle(LgPaint.SUN, 0.9f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.SEVEN_THEMES to listOf(
            LgLayer.PathShape("M24 8C15.2 8 8 15.2 8 24C8 32.8 15.2 40 24 40C26.5 40 28.2 38.2 28.2 36C28.2 34.9 27.8 33.9 27.1 33.2C26.5 32.5 26.2 31.6 26.2 30.7C26.2 28.6 27.9 27 30 27H33.5C37.1 27 40 24.1 40 20.5C40 13.6 32.8 8 24 8Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.CircleShape(16.5f, 20.5f, 2.8f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(23.5f, 15.5f, 2.8f, LgStyle(LgPaint.SUN, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(31.5f, 19.0f, 2.8f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, false, false, false)),
            LgLayer.CircleShape(17.5f, 28.5f, 2.8f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.NOTIFICATIONS to listOf(
            LgLayer.PathShape("M24 8C17.9 8 13 12.9 13 19V27.5L9.5 32.5H38.5L35 27.5V19C35 12.9 30.1 8 24 8Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M20 35C20.8 37.3 22.2 39 24 39C25.8 39 27.2 37.3 28 35", LgStyle(null, 1.0f, LgPaint.SLATE, 1.0f, 2.6f, false, true, false), null),
            LgLayer.CircleShape(34.0f, 12.0f, 4.5f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, false, false, false))
        ),
        OjasIcon.QUIET_MODE to listOf(
            LgLayer.PathShape("M24 9C18.2 9 13.5 13.7 13.5 19.5V27.5L10 32H38L34.5 27.5V19.5C34.5 13.7 29.8 9 24 9Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M10 10L38 38", LgStyle(null, 1.0f, LgPaint.ROSE, 1.0f, 3.0f, false, true, false), null)
        ),
        OjasIcon.SHARE_QR to listOf(
            LgLayer.RectShape(10.0f, 19.0f, 28.0f, 21.0f, 6.0f, LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false)),
            LgLayer.PathShape("M24 29V8M24 8L17.5 14.5M24 8L30.5 14.5", LgStyle(null, 1.0f, LgPaint.BLUE, 1.0f, 3.0f, false, true, true), null)
        ),
        OjasIcon.CLOUD_SYNC to listOf(
            LgLayer.PathShape("M14 35H34C38.4 35 42 31.4 42 27C42 22.9 39 19.5 35 19C33.6 13.3 28.5 9 22.5 9C15.6 9 10 14.6 10 21.5C6.7 22.2 4.5 25.1 4.5 28.5C4.5 32.1 8.8 35 14 35Z", LgStyle(LgPaint.GLASS, 1.0f, LgPaint.GLASS_RIM, 1.0f, 1.15f, true, false, false), null),
            LgLayer.PathShape("M18.5 24.5L22.5 28.5L30.5 20.5", LgStyle(null, 1.0f, LgPaint.TEAL, 1.0f, 3.0f, false, true, true), null)
        ),
        OjasIcon.SETTINGS to listOf(
            LgLayer.PathShape("M8 14H40M8 24H40M8 34H40", LgStyle(null, 1.0f, LgPaint.GLASS_INK_SOFT, 1.0f, 3.0f, false, true, false), null),
            LgLayer.CircleShape(17.0f, 14.0f, 4.8f, LgStyle(LgPaint.BLUE, 1.0f, null, 1.0f, 0f, true, false, false)),
            LgLayer.CircleShape(31.0f, 24.0f, 4.8f, LgStyle(LgPaint.CARE, 1.0f, null, 1.0f, 0f, true, false, false)),
            LgLayer.CircleShape(20.0f, 34.0f, 4.8f, LgStyle(LgPaint.TEAL, 1.0f, null, 1.0f, 0f, true, false, false))
        ),
        )
    }

    internal fun layerCount(icon: OjasIcon): Int = layersFor(icon).size

    private fun layersFor(icon: OjasIcon): List<LgLayer> = map[icon].orEmpty()

    internal fun drawIconLayers(scope: DrawScope, icon: OjasIcon, isDark: Boolean, alpha: Float) {
        layersFor(icon).forEach { layer ->
            scope.drawLgLayer(layer, isDark = isDark, masterAlpha = alpha)
        }
    }

    /** Verifies every SVG path in all 64 icons parses cleanly (used by unit tests). */
    fun validateAllPaths(): Int {
        var count = 0
        fun visit(layer: LgLayer) {
            when (layer) {
                is LgLayer.PathShape -> {
                    val nodes = PathParser().parsePathString(layer.pathData).toNodes()
                    require(nodes.isNotEmpty()) { "Empty SVG path: ${layer.pathData}" }
                    count += 1
                }
                is LgLayer.Group -> layer.children.forEach(::visit)
                else -> count += 1
            }
        }
        OjasIcon.entries.forEach { icon ->
            layersFor(icon).forEach(::visit)
        }
        return count
    }
}
