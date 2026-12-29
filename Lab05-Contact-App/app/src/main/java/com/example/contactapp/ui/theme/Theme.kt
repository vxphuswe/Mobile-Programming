package com.example.contactapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = SteelBlue,
    onPrimary = Color.White,
    primaryContainer = SteelBlueContainer,
    onPrimaryContainer = OnSteelBlueContainer,
    secondary = Color(0xFF47607A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2EBF4),
    onSecondaryContainer = Color(0xFF1D3044),
    background = BackgroundLight,
    onBackground = Color(0xFF141C24),
    surface = SurfaceLight,
    onSurface = Color(0xFF141C24),
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF4C5B6C),
    outline = OutlineLight,
    error = DeleteRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = SteelBlueLight,
    onPrimary = Color(0xFF0A243C),
    primaryContainer = Color(0xFF1B3F60),
    onPrimaryContainer = Color(0xFFD6E7F8),
    secondary = Color(0xFFAEC6DE),
    onSecondary = Color(0xFF183047),
    secondaryContainer = Color(0xFF28384A),
    onSecondaryContainer = Color(0xFFDCE8F4),
    background = BackgroundDark,
    onBackground = Color(0xFFE6ECF3),
    surface = SurfaceDark,
    onSurface = Color(0xFFE6ECF3),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFAAB8C8),
    outline = OutlineDark,
    error = DeleteRedDark,
    onError = Color(0xFF490000)
)

@Composable
fun ContactAppTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
