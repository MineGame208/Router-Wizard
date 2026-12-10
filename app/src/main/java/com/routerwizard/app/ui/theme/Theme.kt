package com.routerwizard.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.routerwizard.app.data.AccentColor

private val LightColors = lightColorScheme(
    primary = Color(0xFF00639B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDE5FF),
    onPrimaryContainer = Color(0xFF001D33),
    secondary = Color(0xFF50606E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3E5F5),
    onSecondaryContainer = Color(0xFF0C1D29),
    tertiary = Color(0xFF00696B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF9CF1F3),
    onTertiaryContainer = Color(0xFF002020),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF191C1F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C1F),
    surfaceVariant = Color(0xFFDDE3EA),
    onSurfaceVariant = Color(0xFF41484E),
    outline = Color(0xFF72787E),
    outlineVariant = Color(0xFFC1C7CE),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF96CCFF),
    onPrimary = Color(0xFF003354),
    primaryContainer = Color(0xFF004A75),
    onPrimaryContainer = Color(0xFFCDE5FF),
    secondary = Color(0xFFB7C9D9),
    onSecondary = Color(0xFF22323F),
    secondaryContainer = Color(0xFF394956),
    onSecondaryContainer = Color(0xFFD3E5F5),
    tertiary = Color(0xFF80D4D6),
    onTertiary = Color(0xFF003738),
    tertiaryContainer = Color(0xFF004F51),
    onTertiaryContainer = Color(0xFF9CF1F3),
    background = Color(0xFF101418),
    onBackground = Color(0xFFE1E2E8),
    surface = Color(0xFF191C20),
    onSurface = Color(0xFFE1E2E8),
    surfaceVariant = Color(0xFF41484E),
    onSurfaceVariant = Color(0xFFC1C7CE),
    outline = Color(0xFF8B9198),
    outlineVariant = Color(0xFF41484E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

@Composable
fun RouterWizardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accent: AccentColor = AccentColor.BLUE,
    content: @Composable () -> Unit,
) {
    val base = if (darkTheme) DarkColors else LightColors
    val colors = if (accent == AccentColor.BLUE) {
        base
    } else {
        val a = accentOf(accent, darkTheme)
        base.copy(
            primary = a.primary,
            onPrimary = a.onPrimary,
            primaryContainer = a.container,
            onPrimaryContainer = a.onContainer,
        )
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content,
    )
}

/** Набор оттенков акцента для светлой/тёмной темы. */
data class AccentTones(
    val primary: Color,
    val onPrimary: Color,
    val container: Color,
    val onContainer: Color,
)

fun accentTones(accent: AccentColor, darkTheme: Boolean): AccentTones = when (accent) {
    AccentColor.BLUE -> if (darkTheme)
        AccentTones(Color(0xFF96CCFF), Color(0xFF003354), Color(0xFF004A75), Color(0xFFCDE5FF))
    else
        AccentTones(Color(0xFF00639B), Color.White, Color(0xFFCDE5FF), Color(0xFF001D33))
    AccentColor.TEAL -> if (darkTheme)
        AccentTones(Color(0xFF80D4D6), Color(0xFF003738), Color(0xFF004F51), Color(0xFF9CF1F3))
    else
        AccentTones(Color(0xFF00696B), Color.White, Color(0xFF9CF1F3), Color(0xFF002020))
    AccentColor.GREEN -> if (darkTheme)
        AccentTones(Color(0xFF8FD98F), Color(0xFF00390F), Color(0xFF1B5E20), Color(0xFFB9F0B9))
    else
        AccentTones(Color(0xFF2E7D32), Color.White, Color(0xFFB9F0B9), Color(0xFF002106))
    AccentColor.PURPLE -> if (darkTheme)
        AccentTones(Color(0xFFCABEFF), Color(0xFF2E1A66), Color(0xFF4A3A8C), Color(0xFFE7DDFF))
    else
        AccentTones(Color(0xFF5B4FCF), Color.White, Color(0xFFE4DDFF), Color(0xFF1C1147))
    AccentColor.ORANGE -> if (darkTheme)
        AccentTones(Color(0xFFFFC46B), Color(0xFF3E2500), Color(0xFF7A4A00), Color(0xFFFFE1B0))
    else
        AccentTones(Color(0xFFB26A00), Color.White, Color(0xFFFFE1B0), Color(0xFF2A1700))
    AccentColor.PINK -> if (darkTheme)
        AccentTones(Color(0xFFFFB4C8), Color(0xFF5E1130), Color(0xFF8E2B50), Color(0xFFFFD9E2))
    else
        AccentTones(Color(0xFFB3265E), Color.White, Color(0xFFFFD9E2), Color(0xFF3E0018))
}

private fun accentOf(accent: AccentColor, darkTheme: Boolean): AccentTones =
    accentTones(accent, darkTheme)
