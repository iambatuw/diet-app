package com.sofraplan.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sofraplan.app.R

val DisplayFontFamily = FontFamily(
    Font(R.font.bricolage_semibold, FontWeight.SemiBold),
    Font(R.font.bricolage_bold, FontWeight.Bold),
    Font(R.font.bricolage_extrabold, FontWeight.ExtraBold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.onest_regular, FontWeight.Normal),
    Font(R.font.onest_medium, FontWeight.Medium),
    Font(R.font.onest_semibold, FontWeight.SemiBold),
    Font(R.font.onest_bold, FontWeight.Bold)
)

val MonoFigureFontFamily = FontFamily(
    Font(R.font.plex_mono_regular, FontWeight.Normal),
    Font(R.font.plex_mono_medium, FontWeight.Medium)
)

@Immutable
data class SofraPalette(
    val canvas: Color = Color(0xFFFFFBF5),
    val surface: Color = Color(0xFFFFFFFF),
    val surfaceWell: Color = Color(0xFFF5EFE6),
    val borderSubtle: Color = Color(0xFFE6DACB),
    val ruleStrong: Color = Color(0xFF2B2520),
    val primary: Color = Color(0xFFF26419),
    val primaryPressed: Color = Color(0xFFB8420A),
    val primarySoft: Color = Color(0xFFFFEFE3),
    val sage: Color = Color(0xFF236E4E),
    val sageSoft: Color = Color(0xFFE8F4EE),
    val honey: Color = Color(0xFFB45309),
    val honeySoft: Color = Color(0xFFFEF3DF),
    val danger: Color = Color(0xFFC82828),
    val dangerSoft: Color = Color(0xFFFDEAEA),
    val inkPrimary: Color = Color(0xFF1C1917),
    val inkSecondary: Color = Color(0xFF4F4944),
    // WCAG AA >= 4.5:1 kontrast için koyulaştırılmış ikincil metin tonu
    val inkMuted: Color = Color(0xFF6B635C)
)

val LocalSofraPalette = staticCompositionLocalOf { SofraPalette() }

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFF26419),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFEFE3),
    onPrimaryContainer = Color(0xFF9A3412),
    secondary = Color(0xFF236E4E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8F4EE),
    onSecondaryContainer = Color(0xFF14532D),
    tertiary = Color(0xFFB45309),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFFFBF5),
    onBackground = Color(0xFF1C1917),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFF5EFE6),
    onSurfaceVariant = Color(0xFF4F4944),
    outline = Color(0xFFE6DACB),
    outlineVariant = Color(0xFFEFE6DA),
    error = Color(0xFFC82828),
    onError = Color(0xFFFFFFFF)
)

private val SofraTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-1.0).sp
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 31.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.8).sp
    ),
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.15).sp
    ),
    titleSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

fun TextStyle.monoFigure(): TextStyle = copy(
    fontFamily = MonoFigureFontFamily,
    fontFeatureSettings = "tnum"
)

@Composable
fun SofraPlanTheme(
    content: @Composable () -> Unit
) {
    val palette = SofraPalette()
    androidx.compose.runtime.CompositionLocalProvider(LocalSofraPalette provides palette) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = SofraTypography,
            content = content
        )
    }
}
