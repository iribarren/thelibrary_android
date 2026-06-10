package com.biblioteca.android.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// MVP ships dark-only (per spec). The light branch mirrors the dark scheme so
// the app stays usable if the system forces light mode.
private val BibliotecaDarkColors = darkColorScheme(
    primary = MutedGold,
    onPrimary = InkBlack,
    secondary = MutedGoldDim,
    onSecondary = Parchment,
    background = InkBlack,
    onBackground = Parchment,
    surface = LeatherBrown,
    onSurface = Parchment,
    surfaceVariant = LeatherBrownLight,
    onSurfaceVariant = ParchmentDim,
    error = ErrorRed,
    onError = InkBlack,
)

@Composable
fun BibliotecaTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = BibliotecaDarkColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BibliotecaTypography,
        content = content,
    )
}
