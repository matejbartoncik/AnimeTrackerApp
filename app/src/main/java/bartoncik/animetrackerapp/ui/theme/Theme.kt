package bartoncik.animetrackerapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Tmavý režim
private val DarkColorScheme = darkColorScheme(
    primary = AnimePurple,
    background = AnimeBackgroundDark,
    surface = Color(0xFF1E1E1E), // Tmavší karty v noci
    onSurface = TextLight,
    onBackground = TextLight
)

// Světlý režim
private val LightColorScheme = lightColorScheme(
    primary = AnimePurple,
    background = AnimeBackgroundLight,
    surface = AnimeBeige, // Tvá béžová
    onSurface = TextDark,
    onBackground = TextDark
)

@Composable
fun AnimeTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Nastavení barvy status baru (lišty nahoře)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}