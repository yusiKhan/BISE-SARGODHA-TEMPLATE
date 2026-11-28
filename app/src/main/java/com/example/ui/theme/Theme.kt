package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BiseLightColorScheme = lightColorScheme(
    primary = BiseNavy,
    onPrimary = Color.White,
    primaryContainer = BiseNavyContainer,
    onPrimaryContainer = BiseNavyDeep,
    secondary = BiseSecondaryBlue,
    onSecondary = Color.White,
    secondaryContainer = BiseCyanContainer,
    onSecondaryContainer = BiseNavy,
    tertiary = BiseBrightBlue,
    onTertiary = Color.White,
    tertiaryContainer = BiseOrangeContainer,
    onTertiaryContainer = BiseNavyDeep,
    background = BiseBackground,
    onBackground = BiseTextPrimary,
    surface = BiseSurface,
    onSurface = BiseTextPrimary,
    surfaceVariant = BiseSurfaceVariant,
    onSurfaceVariant = BiseTextSecondary,
    outline = BiseOutline,
    outlineVariant = BiseOutline.copy(alpha = 0.55f),
    error = BiseRed,
    onError = Color.White,
    errorContainer = BiseRedContainer,
    onErrorContainer = BiseRed
)

private val BiseDarkColorScheme = darkColorScheme(
    primary = BiseCyan,
    onPrimary = BiseNavyDeep,
    primaryContainer = BiseNavy,
    onPrimaryContainer = Color.White,
    secondary = BiseBrightBlue,
    onSecondary = Color.White,
    secondaryContainer = BiseDarkSurfaceVariant,
    onSecondaryContainer = BiseCyan,
    tertiary = BiseOrange,
    onTertiary = BiseNavyDeep,
    background = BiseDarkBackground,
    onBackground = BiseDarkTextPrimary,
    surface = BiseDarkSurface,
    onSurface = BiseDarkTextPrimary,
    surfaceVariant = BiseDarkSurfaceVariant,
    onSurfaceVariant = BiseDarkTextSecondary,
    outline = BiseDarkOutline,
    outlineVariant = BiseDarkOutline.copy(alpha = 0.6f),
    error = BiseRed,
    onError = Color.White,
    errorContainer = Color(0xFF4F131A),
    onErrorContainer = Color(0xFFFFDAD9)
)

val BiseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BiseSargodhaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BiseDarkColorScheme else BiseLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BiseTypography,
        shapes = BiseShapes,
        content = content
    )
}
