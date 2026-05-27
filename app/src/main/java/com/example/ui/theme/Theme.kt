package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = TangerinePrimary,
    onPrimary = Color.White,
    secondary = RiderNeonBlue,
    onSecondary = Color.White,
    tertiary = ActiveGreen,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onBackground = Color(0xFFECEFF1),
    onSurface = Color(0xFFECEFF1)
)

private val LightColorScheme = lightColorScheme(
    primary = TangerinePrimary,
    onPrimary = Color.White,
    secondary = ChefPurple,
    onSecondary = Color.White,
    tertiary = ActiveGreen,
    onTertiary = Color.White,
    background = WarmSandBg,
    surface = Color.White,
    onBackground = DarkGrayText,
    onSurface = DarkGrayText,
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = LightGraySubText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our handcrafted branding
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
