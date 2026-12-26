package app.ojas.planner.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.SurfaceStyle

/**
 * Layer 0: Authentic iOS Liquid Glass atmospheric frost mesh canvas.
 * Uses Android 12+ RenderEffect GPU blur on ambient light orbs so every translucent
 * frost glass card above refracts serene, luminous depth.
 */
@Composable
fun OjasAmbientCanvas(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = LocalOjasColors.current
    val surface = LocalSurfaceStyle.current

    Box(modifier = modifier.fillMaxSize().background(c.canvas)) {
        if (surface == SurfaceStyle.FROST) {
            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.fillMaxSize().blur(48.dp)
            } else {
                Modifier.fillMaxSize()
            }
            Canvas(modifier = blurMod) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.orb1, Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.10f),
                        radius = size.width * 0.78f,
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.14f, size.height * 0.10f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.orb2, Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.30f),
                        radius = size.width * 0.72f,
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.90f, size.height * 0.30f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.orb3, Color.Transparent),
                        center = Offset(size.width * 0.44f, size.height * 0.86f),
                        radius = size.width * 0.82f,
                    ),
                    radius = size.width * 0.82f,
                    center = Offset(size.width * 0.44f, size.height * 0.86f),
                )
            }
        }
        content()
    }
}

/**
 * Layer 1: Multi-stop iOS 26 Liquid Glass Card with vertical optical frost gradient,
 * 1dp specular rim gradient, subtle inner top highlight, and diffused shadow.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalOjasColors.current
    val surface = LocalSurfaceStyle.current
    val shape = RoundedCornerShape(cornerRadius)

    val bgBrush = if (surface == SurfaceStyle.FROST) {
        Brush.verticalGradient(
            colors = listOf(
                c.cardGlass.copy(alpha = if (c.isDark) 0.76f else 0.78f),
                c.cardGlass.copy(alpha = if (c.isDark) 0.56f else 0.58f),
            ),
        )
    } else {
        Brush.verticalGradient(listOf(c.cardPaper, c.cardPaper))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (c.isDark) 12.dp else 9.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (c.isDark) 0.38f else 0.08f),
                spotColor = Color.Black.copy(alpha = if (c.isDark) 0.48f else 0.11f),
            )
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        c.specularTop,
                        c.border.copy(alpha = if (c.isDark) 0.28f else 0.55f),
                    ),
                ),
                shape = shape,
            )
            .drawBehind {
                if (surface == SurfaceStyle.FROST) {
                    drawLine(
                        color = c.specularTop,
                        start = Offset(28f, 1.5f),
                        end = Offset(size.width - 28f, 1.5f),
                        strokeWidth = 2.2f,
                    )
                }
            }
            .padding(contentPadding),
        content = content,
    )
}

/** Pure iOS frosted recessed glass input field (zero boxy Material outlines). */
@Composable
fun OjasGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = LocalOjasColors.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) c.accent else c.border.copy(alpha = if (c.isDark) 0.35f else 0.72f),
        label = "glassFieldBorder",
    )
    val shape = RoundedCornerShape(16.dp)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (label != null) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = c.inkMuted,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (minLines > 1) (minLines * 24 + 24).dp else 46.dp)
                .clip(shape)
                .background(
                    if (focused) c.cardPaper.copy(alpha = if (c.isDark) 0.85f else 0.92f) else c.insetWell,
                )
                .border(if (focused) 1.4.dp else 1.dp, borderColor, shape)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = if (minLines > 1) Alignment.Top else Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leading != null) leading()
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 13.5.sp,
                        color = c.inkMuted.copy(alpha = 0.72f),
                        maxLines = if (singleLine) 1 else minLines,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    minLines = minLines,
                    textStyle = TextStyle(
                        color = c.ink,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                    ),
                    cursorBrush = SolidColor(c.accent),
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    interactionSource = interaction,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (trailing != null) trailing()
        }
    }
}

/** Tactile iOS Liquid Glass pill button with specular top rim and spring press bounce. */
@Composable
fun OjasGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    loading: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val c = LocalOjasColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "btnScale",
    )

    val bgBrush = when {
        primary -> Brush.verticalGradient(
            listOf(c.accent.copy(alpha = if (enabled) 0.96f else 0.45f), c.accent.copy(alpha = if (enabled) 1f else 0.45f)),
        )
        else -> Brush.verticalGradient(
            listOf(c.chromeGlass, c.cardGlass),
        )
    }

    Row(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (primary) Color.White.copy(alpha = 0.34f) else c.specularTop,
                shape = CircleShape,
            )
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = if (primary) c.onAccent else c.accent,
            )
        } else {
            content()
        }
    }
}

/** Authentic iOS spring-sliding Liquid Switch. */
@Composable
fun OjasLiquidSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalOjasColors.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) c.accent else c.insetWell,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
        label = "switchThumb",
    )

    Box(
        modifier = modifier
            .width(48.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, if (checked) Color.White.copy(alpha = 0.25f) else c.border, CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

/** iOS-style frosted segmented control pill with spring highlight morph. */
@Composable
fun <T> OjasSegmentedPill(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalOjasColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(c.insetWell)
            .border(1.dp, c.specularTop.copy(alpha = 0.65f), CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { (id, label) ->
            val active = id == selected
            val bg by animateColorAsState(
                targetValue = if (active) c.cardPaper else Color.Transparent,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "segBg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable { onSelect(id) }
                    .padding(vertical = 9.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (active) c.ink else c.inkMuted,
                    maxLines = 1,
                )
            }
        }
    }
}
