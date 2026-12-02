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
    val primary: Color,
    val primaryHover: Color,
    val secondary: Color,
    val lightLavender: Color,
    val lavenderBorder: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val border: Color,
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
    bgMain = Color(0xFFF8F9FC),
    bgSecondary = Color(0xFFF1F3F9),
    cardBg = Color(0xFFFFFFFF),
    primary = Color(0xFF5146D8),
    primaryHover = Color(0xFF4338CA),
    secondary = Color(0xFF7569ED),
    lightLavender = Color(0xFFEEF0FF),
    lavenderBorder = Color(0xFFD5D9FF),
    primaryText = Color(0xFF171A2B),
    secondaryText = Color(0xFF778091),
    mutedText = Color(0xFF778091),
    border = Color(0xFFE2E5ED),
    success = Color(0xFF20B486),
    successText = Color(0xFF13805D),
    successSoft = Color(0xFFEAF9F4),
    successBorder = Color(0xFFB9EAD9),
    warning = Color(0xFFEAB64B),
    warningText = Color(0xFFA47210),
    warningSoft = Color(0xFFFDF6E6),
    warningBorder = Color(0xFFF5DFA9),
    error = Color(0xFFE56A73),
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
    bgMain = Color(0xFF10131D),
    bgSecondary = Color(0xFF161B28),
    cardBg = Color(0xFF191E2B),
    primary = Color(0xFF8B82FF),
    primaryHover = Color(0xFF7569ED),
    secondary = Color(0xFFA59EFF),
    lightLavender = Color(0xFF252845),
    lavenderBorder = Color(0xFF3E426B),
    primaryText = Color(0xFFF5F6FC),
    secondaryText = Color(0xFFA5ADBD),
    mutedText = Color(0xFF8992A6),
    border = Color(0xFF303747),
    success = Color(0xFF20B486),
    successText = Color(0xFF4CE0B1),
    successSoft = Color(0xFF132D28),
    successBorder = Color(0xFF225449),
    warning = Color(0xFFEAB64B),
    warningText = Color(0xFFF7CE76),
    warningSoft = Color(0xFF2B2417),
    warningBorder = Color(0xFF564723),
    error = Color(0xFFE56A73),
    errorText = Color(0xFFFF8F97),
    errorSoft = Color(0xFF2E1B20),
    errorBorder = Color(0xFF5A2E37),
    sky = Color(0xFF38BDF8),
    skyText = Color(0xFF7DD3FC),
    skySoft = Color(0xFF162838),
    skyBorder = Color(0xFF254863)
)

val LocalLokifyPalette = staticCompositionLocalOf { LightLokifyPalette }

object LokifyTheme {
    val colors: LokifyPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLokifyPalette.current
}

// Legacy alias kept for minimal friction during migration; prefer LokifyTheme.colors
object LokifyColors {
    val PrimaryIndigo = Color(0xFF5146D8)
    val PrimaryIndigoDark = Color(0xFF3E34B5)
    val SecondaryEmerald = Color(0xFF20B486)
    val BgMain = Color(0xFFF8F9FC)
    val BgSecondary = Color(0xFFF1F3F9)
    val TextPrimary = Color(0xFF171A2B)
    val TextSecondary = Color(0xFF778091)
    val TextMuted = Color(0xFF778091)
    val BorderSubtle = Color(0xFFE2E5ED)
    val Rose = Color(0xFFE56A73)
    val RoseDark = Color(0xFFB93843)
    val RoseSoft = Color(0xFFFDF0F1)
    val RoseBorder = Color(0xFFF5C9CC)
    val Amber = Color(0xFFEAB64B)
    val AmberSoft = Color(0xFFFDF6E6)
    val AmberBorder = Color(0xFFF5DFA9)
    val EmeraldDark = Color(0xFF13805D)
    val EmeraldSoft = Color(0xFFEAF9F4)
    val EmeraldBorder = Color(0xFFB9EAD9)
    val PrimaryIndigoSoft = Color(0xFFEEF0FF)
    val PrimaryIndigoBorder = Color(0xFFD5D9FF)
    val Sky = Color(0xFF0284C7)
    val SkySoft = Color(0xFFE8F5FD)
    val SkyBorder = Color(0xFFBAE2FA)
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
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkLokifyPalette else LightLokifyPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = Color(0xFF10131D),
            primaryContainer = palette.lightLavender,
            onPrimaryContainer = palette.primaryText,
            secondary = palette.secondary,
            onSecondary = Color(0xFF10131D),
            secondaryContainer = palette.successSoft,
            onSecondaryContainer = palette.successText,
            background = palette.bgMain,
            onBackground = palette.primaryText,
            surface = palette.cardBg,
            onSurface = palette.primaryText,
            surfaceVariant = palette.bgSecondary,
            onSurfaceVariant = palette.secondaryText,
            outline = palette.border,
            error = palette.error,
            onError = Color.White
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
