package com.rev0nix.civictrack.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object LokifyColors {
    val BgMain = Color(0xFFF8FAFC)
    val BgSecondary = Color(0xFFF1F5F9)
    val SurfaceCard = Color(0xFFFFFFFF)
    val PrimaryIndigo = Color(0xFF4F46E5)
    val PrimaryIndigoHover = Color(0xFF4338CA)
    val PrimaryIndigoDark = Color(0xFF3730A3)
    val PrimaryIndigoSoft = Color(0xFFEEF2FF)
    val PrimaryIndigoBorder = Color(0xFFC7D2FE)
    val SecondaryEmerald = Color(0xFF10B981)
    val EmeraldDark = Color(0xFF047857)
    val EmeraldSoft = Color(0xFFECFDF5)
    val EmeraldBorder = Color(0xFFA7F3D0)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
    val TextMuted = Color(0xFF64748B)
    val BorderSubtle = Color(0xFFE2E8F0)
    val Amber = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFEF3C7)
    val AmberBorder = Color(0xFFFDE68A)
    val Rose = Color(0xFFEF4444)
    val RoseDark = Color(0xFFB91C1C)
    val RoseSoft = Color(0xFFFEF2F2)
    val RoseBorder = Color(0xFFFECACA)
    val Sky = Color(0xFF0284C7)
    val SkySoft = Color(0xFFE0F2FE)
    val SkyBorder = Color(0xFFBAE6FD)
}

private val LightCivicScheme = lightColorScheme(
    primary = LokifyColors.PrimaryIndigo,
    onPrimary = Color.White,
    primaryContainer = LokifyColors.PrimaryIndigoSoft,
    onPrimaryContainer = LokifyColors.PrimaryIndigoDark,
    secondary = LokifyColors.SecondaryEmerald,
    onSecondary = Color.White,
    secondaryContainer = LokifyColors.EmeraldSoft,
    onSecondaryContainer = LokifyColors.EmeraldDark,
    background = LokifyColors.BgMain,
    onBackground = LokifyColors.TextPrimary,
    surface = LokifyColors.SurfaceCard,
    onSurface = LokifyColors.TextPrimary,
    surfaceVariant = LokifyColors.BgSecondary,
    onSurfaceVariant = LokifyColors.TextSecondary,
    outline = LokifyColors.BorderSubtle,
    error = LokifyColors.Rose,
    onError = Color.White,
)

private val LokifyTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = LokifyColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = LokifyColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = LokifyColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = LokifyColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun LokifyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightCivicScheme,
        typography = LokifyTypography,
        content = content
    )
}
