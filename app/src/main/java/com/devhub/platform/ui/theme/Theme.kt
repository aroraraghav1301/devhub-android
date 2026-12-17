package com.devhub.platform.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object DevHubColors {
    // Mostly Cream & White Canvas
    val CreamBackground = Color(0xFFFCFBF7)
    val PureWhite = Color(0xFFFFFFFF)
    val WarmCreamSurface = Color(0xFFF3EFE4)
    val SoftIvory = Color(0xFFF9F6EE)
    val CreamBorder = Color(0xFFE2DAC8)

    // Official Dark Blue (Navy)
    val NavyPrimary = Color(0xFF0B1F3A)
    val NavySecondary = Color(0xFF16355E)
    val NavyLightContainer = Color(0xFFE7EEF7)
    val NavyText = Color(0xFF0E1B2E)
    val SlateMuted = Color(0xFF536278)

    // Official Yellow / Gold Accent
    val OfficialGold = Color(0xFFF5B700)
    val GoldHover = Color(0xFFD99E00)
    val SoftGoldContainer = Color(0xFFFFF3C4)
    val GoldOnSoft = Color(0xFF644800)

    // Semantic Status Colors
    val SuccessGreen = Color(0xFF18794E)
    val SoftGreenBg = Color(0xFFE6F4EC)
    val ErrorCrimson = Color(0xFFB3261E)
    val SoftRedBg = Color(0xFFFCE8E6)
}

private val DevHubLightColorScheme = lightColorScheme(
    primary = DevHubColors.NavyPrimary,
    onPrimary = DevHubColors.PureWhite,
    primaryContainer = DevHubColors.NavyLightContainer,
    onPrimaryContainer = DevHubColors.NavyPrimary,
    secondary = DevHubColors.OfficialGold,
    onSecondary = DevHubColors.NavyPrimary,
    secondaryContainer = DevHubColors.SoftGoldContainer,
    onSecondaryContainer = DevHubColors.GoldOnSoft,
    tertiary = DevHubColors.NavySecondary,
    onTertiary = DevHubColors.PureWhite,
    background = DevHubColors.CreamBackground,
    onBackground = DevHubColors.NavyText,
    surface = DevHubColors.PureWhite,
    onSurface = DevHubColors.NavyText,
    surfaceVariant = DevHubColors.WarmCreamSurface,
    onSurfaceVariant = DevHubColors.SlateMuted,
    outline = DevHubColors.CreamBorder,
    error = DevHubColors.ErrorCrimson,
    onError = DevHubColors.PureWhite,
    errorContainer = DevHubColors.SoftRedBg,
    onErrorContainer = DevHubColors.ErrorCrimson
)

private val DevHubTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

private val DevHubShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun DevHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DevHubLightColorScheme,
        typography = DevHubTypography,
        shapes = DevHubShapes,
        content = content
    )
}
