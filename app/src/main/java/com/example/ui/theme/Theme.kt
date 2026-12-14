package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = MvsMagenta,
    onPrimary = Color.White,
    primaryContainer = MvsMagentaContainer,
    onPrimaryContainer = MvsOnMagentaContainer,
    secondary = MedicalTeal,
    onSecondary = Color.White,
    secondaryContainer = MedicalTealContainer,
    onSecondaryContainer = MedicalOnTealContainer,
    tertiary = TrustGreen,
    onTertiary = Color.White,
    tertiaryContainer = TrustGreenBg,
    onTertiaryContainer = Color(0xFF0A4A22),
    background = SurfaceCanvas,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    outlineVariant = Color(0xFFEDF0F4),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMagenta,
    onPrimary = Color(0xFF3E0033),
    primaryContainer = DarkMagentaContainer,
    onPrimaryContainer = Color(0xFFFFD8F4),
    secondary = DarkTeal,
    onSecondary = Color(0xFF003732),
    secondaryContainer = DarkTealContainer,
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFF4ADE80),
    onTertiary = Color(0xFF052E16),
    tertiaryContainer = Color(0xFF14532D),
    onTertiaryContainer = Color(0xFFDCFCE7),
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF2B2635),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val MvsShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MvsHealthcareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MvsTypography,
        shapes = MvsShapes,
        content = content
    )
}
