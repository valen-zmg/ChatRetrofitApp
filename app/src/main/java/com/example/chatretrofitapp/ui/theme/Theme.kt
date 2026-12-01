package com.example.chatretrofitapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = Color.White,
    secondary = TealSecondaryLight,
    onSecondary = Color.White,
    tertiary = AmberTertiary,
    background = BackgroundLight,
    onBackground = Color.Black,
    surface = SurfaceLight,
    onSurface = Color.Black
)

private val DarkColors = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = Color.Black,
    secondary = TealSecondaryDark,
    onSecondary = Color.Black,
    tertiary = AmberTertiary,
    background = BackgroundDark,
    onBackground = Color.White,
    surface = SurfaceDark,
    onSurface = Color.White
)

@Composable
fun ChatRetrofitAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}