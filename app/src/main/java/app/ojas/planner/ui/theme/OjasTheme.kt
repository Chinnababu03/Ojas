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
    OjasThemeId.MEADOW -> OjasColors(
        isDark = false,
        canvas = Color(0xFFF4EEE2),
        cardGlass = Color(0xC2FDFBF7),
        cardPaper = Color(0xFFFDFBF7),
        chromeGlass = Color(0xE0FDFBF7),
        insetWell = Color(0x99ECE4D5),
        border = Color(0xCCFFFFFF),
        specularTop = Color(0xF0FFFFFF),
        ink = Color(0xFF2F241B),
        inkMuted = Color(0xFF645344),
        accent = Color(0xFF516D40),
        accentSoft = Color(0x29516D40),
        onAccent = Color.White,
        orb1 = Color(0x4DA8C694),
        orb2 = Color(0x45F6CEAE),
        orb3 = Color(0x3BD6C8E8),
        warnBg = Color(0x29FF9500),
        warnFg = Color(0xFF9A4F00),
        dangerBg = Color(0x24FF3B30),
        dangerFg = Color(0xFFC22219),
        successBg = Color(0x24516D40),
        successFg = Color(0xFF394E2B),
    )
    OjasThemeId.MONSOON -> OjasColors(
        isDark = false,
        canvas = Color(0xFFE3EDF0),
        cardGlass = Color(0xC2F9FCFC),
        cardPaper = Color(0xFFF9FCFC),
        chromeGlass = Color(0xE0F9FCFC),
        insetWell = Color(0x99D6E4E9),
        border = Color(0xCCFFFFFF),
        specularTop = Color(0xF2FFFFFF),
        ink = Color(0xFF162930),
        inkMuted = Color(0xFF425B64),
        accent = Color(0xFF2D696D),
        accentSoft = Color(0x292D696D),
        onAccent = Color.White,
        orb1 = Color(0x4D84BCC4),
        orb2 = Color(0x42B6CEE8),
        orb3 = Color(0x3DB0DACC),
        warnBg = Color(0x29FF9500),
        warnFg = Color(0xFF9A4F00),
        dangerBg = Color(0x24FF3B30),
        dangerFg = Color(0xFFC22219),
        successBg = Color(0x242D696D),
        successFg = Color(0xFF1D494D),
    )
    OjasThemeId.SANDALWOOD -> OjasColors(
        isDark = false,
        canvas = Color(0xFFEFE2D2),
        cardGlass = Color(0xC2FCF7F0),
        cardPaper = Color(0xFFFCF7F0),
        chromeGlass = Color(0xE0FCF7F0),
        insetWell = Color(0x99E6D6C3),
        border = Color(0xCCFFFCF7),
        specularTop = Color(0xF2FFFDF9),
        ink = Color(0xFF311F15),
        inkMuted = Color(0xFF644737),
        accent = Color(0xFFA8522F),
        accentSoft = Color(0x29A8522F),
        onAccent = Color.White,
        orb1 = Color(0x4AE8AE86),
        orb2 = Color(0x45F2D0A2),
        orb3 = Color(0x38E0BAC2),
        warnBg = Color(0x29FF9500),
        warnFg = Color(0xFF9A4F00),
        dangerBg = Color(0x24FF3B30),
        dangerFg = Color(0xFFC22219),
        successBg = Color(0x24516D40),
        successFg = Color(0xFF394E2B),
    )
    OjasThemeId.LOTUS -> OjasColors(
        isDark = false,
        canvas = Color(0xFFF3E6EC),
        cardGlass = Color(0xC2FEFAFD),
        cardPaper = Color(0xFFFEFAFD),
        chromeGlass = Color(0xE0FEFAFD),
        insetWell = Color(0x99EAD8E0),
        border = Color(0xCCFFFFFF),
        specularTop = Color(0xF2FFFFFF),
        ink = Color(0xFF331F29),
        inkMuted = Color(0xFF654655),
        accent = Color(0xFF9D4E70),
        accentSoft = Color(0x299D4E70),
        onAccent = Color.White,
        orb1 = Color(0x4DEEB2CC),
        orb2 = Color(0x42D8C6EE),
        orb3 = Color(0x3DFAD4C0),
        warnBg = Color(0x29FF9500),
        warnFg = Color(0xFF9A4F00),
        dangerBg = Color(0x24FF3B30),
        dangerFg = Color(0xFFC22219),
        successBg = Color(0x24516D40),
        successFg = Color(0xFF394E2B),
    )
    OjasThemeId.MATCHA_NIGHT -> OjasColors(
        isDark = true,
        canvas = Color(0xFF101713),
        cardGlass = Color(0xB81D2721),
        cardPaper = Color(0xFF1D2721),
        chromeGlass = Color(0xDE1B241E),
        insetWell = Color(0x9926342B),
        border = Color(0x38FFFFFF),
        specularTop = Color(0x2EFFFFFF),
        ink = Color(0xFFECF2ED),
        inkMuted = Color(0xFFA0B3A5),
        accent = Color(0xFF92BF8B),
        accentSoft = Color(0x3392BF8B),
        onAccent = Color(0xFF101713),
        orb1 = Color(0x3392BF8B),
        orb2 = Color(0x2E588A6B),
        orb3 = Color(0x24D9A441),
        warnBg = Color(0x33FF9F0A),
        warnFg = Color(0xFFFFB340),
        dangerBg = Color(0x33FF453A),
        dangerFg = Color(0xFFFF6961),
        successBg = Color(0x3392BF8B),
        successFg = Color(0xFFB4DFAD),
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
