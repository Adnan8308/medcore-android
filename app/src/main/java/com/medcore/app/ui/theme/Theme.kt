package com.medcore.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object MedCoreColors {
    val Background = Color(0xFF0B0D14)      // Adapted from Trackables 1925098757 dark ground
    val Surface = Color(0xFF131622)         // Elevated card surface
    val SurfaceElevated = Color(0xFF1B1F30) // Search pill & modal sheet surface (Google 1851038948)
    val Border = Color(0xFF282E42)
    val TextPrimary = Color(0xFFF2F4F8)
    val TextSecondary = Color(0xFF9EA7B8)
    val TextMuted = Color(0xFF737D94)

    val AccentBlue = Color(0xFF38BDF8)
    val WarningAmber = Color(0xFFFBBF24)
    val WarningSurface = Color(0xFF292112)
    val SuccessEmerald = Color(0xFF34D399)
    val DangerRose = Color(0xFFFB7185)

    // Tag pill colors
    val TagHighYield = Color(0xFFFBBF24)
    val TagViva = Color(0xFF38BDF8)
    val TagPastQuestion = Color(0xFFA78BFA)
    val TagWeakTopic = Color(0xFFFB7185)
}

object MedCoreShapes {
    val CardRadius = 24.dp
    val ExpandedRadius = 0.dp
    val SearchPillRadius = 28.dp
    val ChipRadius = 14.dp
    val SheetRadius = 28.dp
}

private val MedCoreDarkScheme = darkColorScheme(
    primary = MedCoreColors.AccentBlue,
    onPrimary = MedCoreColors.Background,
    background = MedCoreColors.Background,
    onBackground = MedCoreColors.TextPrimary,
    surface = MedCoreColors.Surface,
    onSurface = MedCoreColors.TextPrimary,
    surfaceVariant = MedCoreColors.SurfaceElevated,
    onSurfaceVariant = MedCoreColors.TextSecondary,
    outline = MedCoreColors.Border,
    error = MedCoreColors.DangerRose
)

private val MedCoreTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun MedCoreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MedCoreDarkScheme,
        typography = MedCoreTypography,
        content = content
    )
}
