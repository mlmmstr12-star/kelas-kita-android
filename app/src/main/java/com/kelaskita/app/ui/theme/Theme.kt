package com.kelaskita.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KelasKitaColors = lightColorScheme(
    primary = Blue700,
    onPrimary = White,
    primaryContainer = Blue50,
    onPrimaryContainer = Blue900,
    secondary = Blue500,
    onSecondary = White,
    secondaryContainer = Blue100,
    onSecondaryContainer = Blue900,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    surfaceVariant = Blue50,
    onSurfaceVariant = TextMuted,
    surfaceContainer = White,
    surfaceContainerLow = White,
    surfaceContainerHigh = White,
    outline = Outline,
    outlineVariant = Outline,
    error = Danger
)

private val KelasKitaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

/** Tema Biru (#1565C0) & Putih (#FFFFFF / #F5F9FF) aplikasi Kelas Kita. */
@Composable
fun KelasKitaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KelasKitaColors,
        typography = KelasKitaTypography,
        shapes = KelasKitaShapes,
        content = content
    )
}
