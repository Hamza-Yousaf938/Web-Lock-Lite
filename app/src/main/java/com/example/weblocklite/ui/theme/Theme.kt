package com.example.weblocklite.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// One central theme for the whole app. Screens never use hard-coded colors or sizes.
private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = White,
    secondary = Accent,
    onSecondary = White,
    background = ScreenBackground,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    surfaceVariant = ChipGrey,
    onSurfaceVariant = TextGrey,
    error = Danger,
    onError = White,
    outline = BorderGrey
)

@Composable
fun WebLockLiteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
