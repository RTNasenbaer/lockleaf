package app.lockleaf.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.unit.sp
import app.lockleaf.R

/** Brand tokens from docs/brand-guidelines.md. */
@Immutable
data class Palette(
    val paper: Color,
    val sheet: Color,
    val ink: Color,
    val inkSoft: Color,
    val rule: Color,
    val wax: Color,
    val waxDeep: Color,
    val verdigris: Color,
)

val LightPalette = Palette(
    paper = Color(0xFFF3EDE2), sheet = Color(0xFFFBF8F2), ink = Color(0xFF1C1A16),
    inkSoft = Color(0xFF5E584D), rule = Color(0xFFDDD4C3), wax = Color(0xFFB8392A),
    waxDeep = Color(0xFF8E2A1F), verdigris = Color(0xFF2D6E61),
)

val DarkPalette = Palette(
    paper = Color(0xFF16140F), sheet = Color(0xFF221F18), ink = Color(0xFFEDE6D8),
    inkSoft = Color(0xFFA69E8E), rule = Color(0xFF38332A), wax = Color(0xFFE0644F),
    waxDeep = Color(0xFFB8392A), verdigris = Color(0xFF6FB3A2),
)

val LocalPalette = staticCompositionLocalOf { LightPalette }

@OptIn(ExperimentalTextApi::class)
private fun fraunces(weight: Int) = Font(
    R.font.fraunces,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight),
        FontVariation.Setting("opsz", 72f),
        FontVariation.Setting("SOFT", 50f),
    ),
)

val Fraunces = FontFamily(fraunces(400), fraunces(600))

private val typography = Typography(
    displayMedium = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.W600, fontSize = 44.sp, lineHeight = 48.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.W600, fontSize = 28.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.W400, fontSize = 20.sp, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.W600, letterSpacing = 0.2.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp),
)

@Composable
fun LockleafTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else LightPalette
    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = p.ink, onPrimary = p.paper,
        background = p.paper, onBackground = p.ink,
        surface = p.sheet, onSurface = p.ink, onSurfaceVariant = p.inkSoft,
        outline = p.rule, outlineVariant = p.rule,
        error = p.wax, onError = p.paper,
    )
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
