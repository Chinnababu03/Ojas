package app.ojas.planner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.OjasThemeId
import app.ojas.planner.domain.model.SurfaceStyle

@Immutable
data class OjasColors(
    val isDark: Boolean,
    val canvas: Color,
    val cardGlass: Color,
    val cardPaper: Color,
    val chromeGlass: Color,
    val insetWell: Color,
    val border: Color,
    val specularTop: Color,
    val ink: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val orb1: Color,
    val orb2: Color,
    val orb3: Color,
    val warnBg: Color,
    val warnFg: Color,
    val dangerBg: Color,
    val dangerFg: Color,
    val successBg: Color,
    val successFg: Color,
)

fun paletteFor(theme: OjasThemeId): OjasColors = when (theme) {
    OjasThemeId.PEARL -> OjasColors(
        isDark = false,
        canvas = Color(0xFFE8ECF4),
        cardGlass = Color(0xBDFFFFFF),
        cardPaper = Color(0xFFFFFFFF),
        chromeGlass = Color(0xD9FFFFFF),
        insetWell = Color(0x99EEF2F9),
        border = Color(0xB8FFFFFF),
        specularTop = Color(0xF2FFFFFF),
        ink = Color(0xFF0E1117),
        inkMuted = Color(0xFF535B6E),
        accent = Color(0xFF007AFF),
        accentSoft = Color(0x26007AFF),
        onAccent = Color.White,
        orb1 = Color(0x474A8DFF),
        orb2 = Color(0x3B9A7BFF),
        orb3 = Color(0x3DFFB08A),
        warnBg = Color(0x29FF9500),
        warnFg = Color(0xFF9A4F00),
        dangerBg = Color(0x24FF3B30),
        dangerFg = Color(0xFFC22219),
        successBg = Color(0x241B8A4B),
        successFg = Color(0xFF146C3A),
    )
    OjasThemeId.TWILIGHT -> OjasColors(
        isDark = true,
        canvas = Color(0xFF0A0D16),
        cardGlass = Color(0xB31C202E),
        cardPaper = Color(0xFF1C202E),
        chromeGlass = Color(0xD91A1F2E),
        insetWell = Color(0x99252B3F),
        border = Color(0x3DFFFFFF),
        specularTop = Color(0x33FFFFFF),
        ink = Color(0xFFF5F7FB),
        inkMuted = Color(0xFFA0A8BC),
        accent = Color(0xFF0A84FF),
        accentSoft = Color(0x330A84FF),
        onAccent = Color.White,
        orb1 = Color(0x400A84FF),
        orb2 = Color(0x335E5CE6),
        orb3 = Color(0x2630D158),
        warnBg = Color(0x33FF9F0A),
        warnFg = Color(0xFFFFB340),
        dangerBg = Color(0x33FF453A),
        dangerFg = Color(0xFFFF6961),
        successBg = Color(0x3330D158),
        successFg = Color(0xFF5CD68D),
    )
}

val LocalOjasColors = staticCompositionLocalOf { paletteFor(OjasThemeId.PEARL) }
val LocalSurfaceStyle = staticCompositionLocalOf { SurfaceStyle.FROST }

private val OjasTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

@Composable
fun OjasTheme(
    themeId: OjasThemeId,
    surfaceStyle: SurfaceStyle,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(themeId)
    val scheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.cardPaper,
            onSurface = palette.ink,
            surfaceVariant = palette.insetWell,
            onSurfaceVariant = palette.inkMuted,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.cardPaper,
            onSurface = palette.ink,
            surfaceVariant = palette.insetWell,
            onSurfaceVariant = palette.inkMuted,
        )
    }

    CompositionLocalProvider(
        LocalOjasColors provides palette,
        LocalSurfaceStyle provides surfaceStyle,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = OjasTypography,
            content = content,
        )
    }
}
