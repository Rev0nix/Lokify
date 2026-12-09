package com.rev0nix.civictrack.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.R

val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold)
)

data class LokifyPalette(
    val isDark: Boolean,
    val bgMain: Color,
    val bgSecondary: Color,
    val cardBg: Color,
    val elevatedSurface: Color,
    val primary: Color,
    val primaryHover: Color,
    val secondary: Color,
    val lightLavender: Color,
    val lavenderBorder: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val border: Color,
    val divider: Color,
    val success: Color,
    val successText: Color,
    val successSoft: Color,
    val successBorder: Color,
    val warning: Color,
    val warningText: Color,
    val warningSoft: Color,
    val warningBorder: Color,
    val error: Color,
    val errorText: Color,
    val errorSoft: Color,
    val errorBorder: Color,
    val sky: Color,
    val skyText: Color,
    val skySoft: Color,
    val skyBorder: Color
)

val LightLokifyPalette = LokifyPalette(
    isDark = false,
    bgMain = Color(0xFFF6F9FC),
    bgSecondary = Color(0xFFEDF3F8),
    cardBg = Color(0xFFFFFFFF),
    elevatedSurface = Color(0xFFE2E8F0),
    primary = Color(0xFF0077B6),
    primaryHover = Color(0xFF025E91),
    secondary = Color(0xFF0EA5E9),
    lightLavender = Color(0xFFE6F4FA),
    lavenderBorder = Color(0xFFB6E0F5),
    primaryText = Color(0xFF0F172A),
    secondaryText = Color(0xFF64748B),
    mutedText = Color(0xFF777777),
    border = Color(0xFFE2E8F0),
    divider = Color(0xFFE2E8F0),
    success = Color(0xFF20B486),
    successText = Color(0xFF13805D),
    successSoft = Color(0xFFEAF9F4),
    successBorder = Color(0xFFB9EAD9),
    warning = Color(0xFFEAB64B),
    warningText = Color(0xFFA47210),
    warningSoft = Color(0xFFFDF6E6),
    warningBorder = Color(0xFFF5DFA9),
    error = Color(0xFFD98E98),
    errorText = Color(0xFFB93843),
    errorSoft = Color(0xFFFDF0F1),
    errorBorder = Color(0xFFF5C9CC),
    sky = Color(0xFF0284C7),
    skyText = Color(0xFF0369A1),
    skySoft = Color(0xFFE8F5FD),
    skyBorder = Color(0xFFBAE2FA)
)

val DarkLokifyPalette = LokifyPalette(
    isDark = true,
    bgMain = Color(0xFF101010),
    bgSecondary = Color(0xFF292929),
    cardBg = Color(0xFF202020),
    elevatedSurface = Color(0xFF353535),
    primary = Color(0xFF0EA5E9),
    primaryHover = Color(0xFF0284C7),
    secondary = Color(0xFF38BDF8),
    lightLavender = Color(0xFF0E2438),
    lavenderBorder = Color(0xFF1B4366),
    primaryText = Color(0xFFF5F5F5),
    secondaryText = Color(0xFFAAAAAA),
    mutedText = Color(0xFF777777),
    border = Color(0xFF303030),
    divider = Color(0xFF303030),
    success = Color(0xFF20B486),
    successText = Color(0xFF4CE0B1),
    successSoft = Color(0xFF132D28),
    successBorder = Color(0xFF225449),
    warning = Color(0xFFEAB64B),
    warningText = Color(0xFFEAB64B),
    warningSoft = Color(0xFF282217),
    warningBorder = Color(0xFF473B22),
    error = Color(0xFFD98E98),
    errorText = Color(0xFFD98E98),
    errorSoft = Color(0xFF2A1D20),
    errorBorder = Color(0xFF4C3035),
    sky = Color(0xFF38BDF8),
    skyText = Color(0xFF7DD3FC),
    skySoft = Color(0xFF0E2438),
    skyBorder = Color(0xFF1B4366)
)

val LocalLokifyPalette = staticCompositionLocalOf { DarkLokifyPalette }

object LokifyTheme {
    val colors: LokifyPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLokifyPalette.current
}

// Legacy alias kept for minimal friction during migration; prefer LokifyTheme.colors
object LokifyColors {
    val PrimaryIndigo = Color(0xFF0077B6)
    val PrimaryIndigoDark = Color(0xFF025E91)
    val SecondaryEmerald = Color(0xFF20B486)
    val BgMain = Color(0xFF101010)
    val BgSecondary = Color(0xFF292929)
    val TextPrimary = Color(0xFFF5F5F5)
    val TextSecondary = Color(0xFFAAAAAA)
    val TextMuted = Color(0xFF777777)
    val BorderSubtle = Color(0xFF303030)
    val Rose = Color(0xFFD98E98)
    val RoseDark = Color(0xFFD98E98)
    val RoseSoft = Color(0xFF2A1D20)
    val RoseBorder = Color(0xFF4C3035)
    val Amber = Color(0xFFEAB64B)
    val AmberSoft = Color(0xFF282217)
    val AmberBorder = Color(0xFF473B22)
    val EmeraldDark = Color(0xFF20B486)
    val EmeraldSoft = Color(0xFF132D28)
    val EmeraldBorder = Color(0xFF225449)
    val PrimaryIndigoSoft = Color(0xFF0E2438)
    val PrimaryIndigoBorder = Color(0xFF1B4366)
    val Sky = Color(0xFF0EA5E9)
    val SkySoft = Color(0xFF0E2438)
    val SkyBorder = Color(0xFF1B4366)
}

private fun buildTypography(palette: LokifyPalette): Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = palette.primaryText
    ),
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = palette.primaryText
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = palette.primaryText
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = palette.secondaryText
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun LokifyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkLokifyPalette else LightLokifyPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.lightLavender,
            onPrimaryContainer = palette.primaryText,
            secondary = palette.secondary,
            onSecondary = Color.White,
            secondaryContainer = palette.successSoft,
            onSecondaryContainer = palette.successText,
            background = palette.bgMain,
            onBackground = palette.primaryText,
            surface = palette.cardBg,
            onSurface = palette.primaryText,
            surfaceVariant = palette.bgSecondary,
            onSurfaceVariant = palette.secondaryText,
            surfaceContainer = palette.cardBg,
            surfaceContainerHigh = palette.elevatedSurface,
            surfaceContainerHighest = palette.elevatedSurface,
            outline = palette.border,
            outlineVariant = palette.divider,
            error = palette.error,
            onError = Color(0xFF101010)
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.lightLavender,
            onPrimaryContainer = palette.primary,
            secondary = palette.secondary,
            onSecondary = Color.White,
            secondaryContainer = palette.successSoft,
            onSecondaryContainer = palette.successText,
            background = palette.bgMain,
            onBackground = palette.primaryText,
            surface = palette.cardBg,
            onSurface = palette.primaryText,
            surfaceVariant = palette.bgSecondary,
            onSurfaceVariant = palette.secondaryText,
            outline = palette.border,
            outlineVariant = palette.divider,
            error = palette.error,
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalLokifyPalette provides palette,
        LocalTextStyle provides TextStyle(fontFamily = InterFontFamily, color = palette.primaryText)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(palette),
            content = content
        )
    }
}
