package com.ugurbuga.turkishtvtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import turkishtvtracker.shared.generated.resources.Res
import turkishtvtracker.shared.generated.resources.outfit_bold
import turkishtvtracker.shared.generated.resources.outfit_extrabold
import turkishtvtracker.shared.generated.resources.outfit_medium
import turkishtvtracker.shared.generated.resources.outfit_regular
import turkishtvtracker.shared.generated.resources.outfit_semibold

// Modern TV Series Tracker Palette
// Primary: Vibrant Açık Mavi / Electric Sky Blue - Signature TV & broadcast accent
val SkyBlueLight = Color(0xFF0284C7)
val SkyBlueDark = Color(0xFF38BDF8)
val SkyBlueContainerLight = Color(0xFFE0F2FE)
val SkyBlueOnContainerLight = Color(0xFF0369A1)
val SkyBlueContainerDark = Color(0xFF0C4A6E)
val SkyBlueOnContainerDark = Color(0xFFBAE6FD)

// Secondary: Electric Violet - Modern entertainment & season premiere accent
val ElectricVioletLight = Color(0xFF7C3AED)
val ElectricVioletDark = Color(0xFFA78BFA)
val ElectricVioletContainerLight = Color(0xFFF3E8FF)
val ElectricVioletOnContainerLight = Color(0xFF5B21B6)
val ElectricVioletContainerDark = Color(0xFF4C1D95)
val ElectricVioletOnContainerDark = Color(0xFFEDE9FE)

// Tertiary: Primetime Gold / Amber - Awards, ratings podium, and star highlights
val PrimetimeAmberLight = Color(0xFFD97706)
val PrimetimeAmberDark = Color(0xFFF59E0B)
val PrimetimeAmberContainerLight = Color(0xFFFEF3C7)
val PrimetimeAmberOnContainerLight = Color(0xFF78350F)
val PrimetimeAmberContainerDark = Color(0xFF78350F)
val PrimetimeAmberOnContainerDark = Color(0xFFFEF3C7)

// Neutral Dark Surfaces (Pure Unified Black - Clean & Minimalist)
val NeutralDarkBackground = Color(0xFF000000)       // Pure Black background
val NeutralDarkSurface = Color(0xFF000000)          // Pure Black surface
val NeutralDarkContainerLow = Color(0xFF000000)     // Top bar and bottom navigation bar
val NeutralDarkContainer = Color(0xFF000000)        // Standard card container
val NeutralDarkContainerHigh = Color(0xFF000000)    // Elevated cards & search
val NeutralDarkContainerHighest = Color(0xFF18181B) // Active chips & toggles
val NeutralDarkTextPrimary = Color(0xFFF9FAFB)      // High-contrast primary text
val NeutralDarkTextSecondary = Color(0xFF9CA3AF)    // Legible neutral gray text
val NeutralDarkOutline = Color(0xFF3F3F46)          // Structural outline
val NeutralDarkOutlineVariant = Color(0xFF27272A)   // Subtle card borders

// Neutral Light Surfaces (Pure Unified White - Clean & Crisp)
val NeutralLightBackground = Color(0xFFFFFFFF)      // Pure White background
val NeutralLightSurface = Color(0xFFFFFFFF)         // Pure White cards
val NeutralLightContainerLow = Color(0xFFFFFFFF)    // Top bar and bottom navigation bar
val NeutralLightContainer = Color(0xFFFFFFFF)       // Standard card container
val NeutralLightContainerHigh = Color(0xFFFFFFFF)   // Elevated container
val NeutralLightContainerHighest = Color(0xFFF4F4F5)// Active chips & dividers
val NeutralLightTextPrimary = Color(0xFF111827)     // Deep slate primary text
val NeutralLightTextSecondary = Color(0xFF6B7280)   // Slate gray secondary text
val NeutralLightOutline = Color(0xFFD4D4D8)         // Structural outline
val NeutralLightOutlineVariant = Color(0xFFE4E4E7)  // Subtle card outline

// Semantic Error / Final Accent
val CinemaCrimsonLight = Color(0xFFDC2626)
val CinemaCrimsonDark = Color(0xFFEF4444)

val LightColorScheme = lightColorScheme(
    primary = SkyBlueLight,
    onPrimary = Color.White,
    primaryContainer = SkyBlueContainerLight,
    onPrimaryContainer = SkyBlueOnContainerLight,
    secondary = ElectricVioletLight,
    onSecondary = Color.White,
    secondaryContainer = ElectricVioletContainerLight,
    onSecondaryContainer = ElectricVioletOnContainerLight,
    tertiary = PrimetimeAmberLight,
    onTertiary = Color.White,
    tertiaryContainer = PrimetimeAmberContainerLight,
    onTertiaryContainer = PrimetimeAmberOnContainerLight,
    background = NeutralLightBackground,
    onBackground = NeutralLightTextPrimary,
    surface = NeutralLightSurface,
    onSurface = NeutralLightTextPrimary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = NeutralLightContainerLow,
    surfaceContainer = NeutralLightContainer,
    surfaceContainerHigh = NeutralLightContainerHigh,
    surfaceContainerHighest = NeutralLightContainerHighest,
    onSurfaceVariant = NeutralLightTextSecondary,
    outline = NeutralLightOutline,
    outlineVariant = NeutralLightOutlineVariant,
    error = CinemaCrimsonLight,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
)

val DarkColorScheme = darkColorScheme(
    primary = SkyBlueDark,
    onPrimary = Color(0xFF082F49),
    primaryContainer = SkyBlueContainerDark,
    onPrimaryContainer = SkyBlueOnContainerDark,
    secondary = ElectricVioletDark,
    onSecondary = Color(0xFF2E1065),
    secondaryContainer = ElectricVioletContainerDark,
    onSecondaryContainer = ElectricVioletOnContainerDark,
    tertiary = PrimetimeAmberDark,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = PrimetimeAmberContainerDark,
    onTertiaryContainer = PrimetimeAmberOnContainerDark,
    background = NeutralDarkBackground,
    onBackground = NeutralDarkTextPrimary,
    surface = NeutralDarkSurface,
    onSurface = NeutralDarkTextPrimary,
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = NeutralDarkContainerLow,
    surfaceContainer = NeutralDarkContainer,
    surfaceContainerHigh = NeutralDarkContainerHigh,
    surfaceContainerHighest = NeutralDarkContainerHighest,
    onSurfaceVariant = NeutralDarkTextSecondary,
    outline = NeutralDarkOutline,
    outlineVariant = NeutralDarkOutlineVariant,
    error = CinemaCrimsonDark,
    onError = Color.White,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

@Composable
fun getAppFontFamily(): FontFamily {
    return FontFamily(
        Font(Res.font.outfit_regular, FontWeight.Normal),
        Font(Res.font.outfit_medium, FontWeight.Medium),
        Font(Res.font.outfit_semibold, FontWeight.SemiBold),
        Font(Res.font.outfit_bold, FontWeight.Bold),
        Font(Res.font.outfit_extrabold, FontWeight.ExtraBold)
    )
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

@Composable
fun rememberTvTrackerTypography(): Typography {
    val fontFamily = getAppFontFamily()
    return remember(fontFamily) {
        Typography(
            displayLarge = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 57.sp,
                lineHeight = 64.sp
            ),
            displayMedium = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 45.sp,
                lineHeight = 52.sp
            ),
            displaySmall = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 44.sp
            ),
            headlineLarge = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 36.sp
            ),
            headlineSmall = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp
            ),
            titleLarge = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.15.sp
            ),
            titleMedium = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.1.sp
            ),
            titleSmall = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.5.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.25.sp
            ),
            bodySmall = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.4.sp
            ),
            labelLarge = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp,
            ),
            labelMedium = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.5.sp,
            ),
            labelSmall = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.5.sp,
            ),
        )
    }
}

@Composable
fun TvTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val typography = rememberTvTrackerTypography()
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalRippleConfiguration provides null
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content
        )
    }
}
