package com.jeevabindu.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandRed = Color(0xFFEF4444)
val BrandGreen = Color(0xFF22C55E)
val BrandGray = Color(0xFFF9FAFB)
val SlateGray = Color(0xFF64748B)
val Slate900 = Color(0xFF0F172A)
val Slate800 = Color(0xFF1E293B)
val Slate400 = Color(0xFF94A3B8)
val Slate100 = Color(0xFFF1F5F9)
val Slate50 = Color(0xFFF8FAFC)
val White = Color(0xFFFFFFFF)
val Red50 = Color(0xFFFEF2F2)
val Red100 = Color(0xFFFEE2E2)
val Green50 = Color(0xFFF0FDF4)
val Green100 = Color(0xFFDCFCE7)
val Blue100 = Color(0xFFDBEAFE)
val linkBlue = Color(0xFF0096FF)
val transparent = Color(0x00000000)

private val LightColorScheme = lightColorScheme(
    primary = Slate900,
    onPrimary = White,
    secondary = BrandRed,
    onSecondary = White,
    tertiary = BrandGreen,
    background = BrandGray,
    surface = White,
    onBackground = Slate900,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    outline = Slate100
)

@Composable
fun JeevaBinduTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
