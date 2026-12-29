package com.example.smartcalculator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Bảng màu phong cách máy tính Casio (thân máy, phím, màn hình LCD). */
data class CasioColors(
    val body: Color,          // thân máy / nền màn hình
    val panel: Color,         // thẻ, ô nhập
    val lcd: Color,           // màn hình LCD (trên)
    val lcdDeep: Color,       // màn hình LCD (dưới, tạo gradient)
    val lcdFrame: Color,      // viền LCD
    val lcdText: Color,
    val lcdDim: Color,
    val lcdError: Color,
    val keyLight: Color,      // phím trắng (+ − × ÷)
    val keyLightText: Color,
    val keyDark: Color,       // phím xám
    val keyDarkText: Color,
    val accent: Color,        // phím "=" / Calculate
    val accentText: Color,
    val danger: Color,        // AC / Delete
    val dangerText: Color,
    val shift: Color,         // nhãn xanh lá kiểu SHIFT
    val alpha: Color,         // nhãn xanh dương kiểu ALPHA
    val textPrimary: Color,
    val textSecondary: Color,
)

val CasioDark = CasioColors(
    body = Color(0xFF1B1E23), panel = Color(0xFF262A31),
    lcd = Color(0xFFBCC9AC), lcdDeep = Color(0xFFA3B392), lcdFrame = Color(0xFF0E1013),
    lcdText = Color(0xFF1A2618), lcdDim = Color(0xFF55664E), lcdError = Color(0xFF8E1C1C),
    keyLight = Color(0xFFEDEFF2), keyLightText = Color(0xFF15181C),
    keyDark = Color(0xFF3B4049), keyDarkText = Color(0xFFF1F3F5),
    accent = Color(0xFF3DA9FC), accentText = Color(0xFF0B1A2A),
    danger = Color(0xFFFF7A59), dangerText = Color(0xFF2A0F08),
    shift = Color(0xFF9BE15D), alpha = Color(0xFF6EC6FF),
    textPrimary = Color(0xFFF1F3F5), textSecondary = Color(0xFF9AA3AE),
)

val CasioLight = CasioColors(
    body = Color(0xFFE7E9EC), panel = Color(0xFFFFFFFF),
    lcd = Color(0xFFC3D0B3), lcdDeep = Color(0xFFAEBD9C), lcdFrame = Color(0xFF3B4049),
    lcdText = Color(0xFF1A2618), lcdDim = Color(0xFF55664E), lcdError = Color(0xFF8E1C1C),
    keyLight = Color(0xFFFFFFFF), keyLightText = Color(0xFF15181C),
    keyDark = Color(0xFF454B55), keyDarkText = Color(0xFFF7F8FA),
    accent = Color(0xFF1E88E5), accentText = Color(0xFFFFFFFF),
    danger = Color(0xFFE85C3A), dangerText = Color(0xFFFFFFFF),
    shift = Color(0xFF4E9A1E), alpha = Color(0xFF1976D2),
    textPrimary = Color(0xFF15181C), textSecondary = Color(0xFF5D6670),
)

val LocalCasio = staticCompositionLocalOf { CasioDark }

object Casio {
    val colors: CasioColors
        @Composable get() = LocalCasio.current
}

@Composable
fun CasioTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) CasioDark else CasioLight
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.accent, onPrimary = c.accentText,
            secondary = c.shift, onSecondary = c.lcdText,
            background = c.body, onBackground = c.textPrimary,
            surface = c.body, onSurface = c.textPrimary,
            surfaceVariant = c.panel, onSurfaceVariant = c.textSecondary,
            surfaceContainer = c.panel, surfaceContainerHigh = c.panel, surfaceContainerHighest = c.keyDark,
            error = c.danger, onError = c.dangerText,
            errorContainer = c.danger, onErrorContainer = c.dangerText,
            primaryContainer = c.lcd, onPrimaryContainer = c.lcdText,
            outline = c.keyDark,
        )
    } else {
        lightColorScheme(
            primary = c.accent, onPrimary = c.accentText,
            secondary = c.shift, onSecondary = Color.White,
            background = c.body, onBackground = c.textPrimary,
            surface = c.body, onSurface = c.textPrimary,
            surfaceVariant = c.panel, onSurfaceVariant = c.textSecondary,
            surfaceContainer = c.panel, surfaceContainerHigh = c.panel, surfaceContainerHighest = c.panel,
            error = c.danger, onError = c.dangerText,
            errorContainer = c.danger, onErrorContainer = c.dangerText,
            primaryContainer = c.lcd, onPrimaryContainer = c.lcdText,
            outline = Color(0xFFB5BBC3),
        )
    }
    CompositionLocalProvider(LocalCasio provides c) {
        MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
    }
}
