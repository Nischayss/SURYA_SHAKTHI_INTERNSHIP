package com.suryashakti.solar.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.suryashakti.solar.utils.ThemeManager

private val DarkColorScheme = darkColorScheme(
    primary = Yellow400,
    secondary = Green500,
    tertiary = Blue400,
    background = BgDark,
    surface = SurfaceDark,
    onPrimary = BgDark,
    onSecondary = BgDark,
    onTertiary = BgDark,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
)

private val LightColorScheme = lightColorScheme(
    primary = Yellow400,
    secondary = Green500,
    tertiary = Blue400,
    background = BgLight,
    surface = SurfaceLight,
    onPrimary = BgLight,
    onSecondary = BgLight,
    onTertiary = BgLight,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
)

@Composable
fun SuryaShaktiTheme(
    darkTheme: Boolean = ThemeManager.isDark(LocalContext.current),
    statusBarColor: Color? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Use provided statusBarColor (like Yellow for top bar) or theme background
            window.statusBarColor = (statusBarColor ?: colorScheme.background).toArgb()
            
            // If statusBarColor is provided (Yellow), we might want dark icons even in dark mode
            // but usually we want to respect the background brightness.
            // For Yellow (FBBF24), dark icons (AppearanceLightStatusBars = true) look better.
            val isLightStatusBar = if (statusBarColor != null) true else !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = isLightStatusBar
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
