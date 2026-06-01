package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.ThemeStyle

private val LightColorScheme = lightColorScheme(
    primary = NavyBlue,
    onPrimary = Color.White,
    secondary = TealAccent,
    onSecondary = Color.White,
    background = Color(0xFFF8F9FA),
    surface = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE1E2EC),
    onSurfaceVariant = Color(0xFF43474E)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD3E3FD),
    onPrimary = Color(0xFF001D35),
    secondary = Color(0xFF7CA8FF),
    onSecondary = Color(0xFF001D35),
    tertiary = Color(0xFFA8C7FF),
    onTertiary = Color(0xFF001D35),
    background = Color(0xFF1B1B1F),
    surface = Color(0xFF2E3036),
    onBackground = Color(0xFFE3E3E3),
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF3E4759),
    onSurfaceVariant = Color(0xFFC4C6D0)
)

private val AmoledColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = Color.Black,
    secondary = TealAccent,
    onSecondary = Color.Black,
    background = AmoledBackground,
    surface = AmoledSurface,
    onBackground = Color(0xFFF2F0F4),
    onSurface = Color(0xFFF2F0F4),
    surfaceVariant = AmoledSurfaceRaised,
    onSurfaceVariant = Color(0xFFD0CBD5),
    outline = Color(0xFF222222)
)

private val DynamicTealColorScheme = darkColorScheme(
    primary = Color(0xFF26A69A),
    onPrimary = Color.Black,
    secondary = Color(0xFF00796B),
    onSecondary = Color.White,
    background = Color(0xFF002422),
    surface = Color(0xFF002E2B),
    onBackground = Color(0xFFE0F2F1),
    onSurface = Color(0xFFE0F2F1),
    surfaceVariant = Color(0xFF003D39),
    onSurfaceVariant = Color(0xFFB2DFDB)
)

@Composable
fun MyApplicationTheme(
    themeStyle: ThemeStyle = ThemeStyle.DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeStyle) {
        ThemeStyle.LIGHT -> LightColorScheme
        ThemeStyle.DARK -> DarkColorScheme
        ThemeStyle.AMOLED_BLACK -> AmoledColorScheme
        ThemeStyle.DYNAMIC_TEAL -> DynamicTealColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            
            val isLight = themeStyle == ThemeStyle.LIGHT
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = isLight
                isAppearanceLightNavigationBars = isLight
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
