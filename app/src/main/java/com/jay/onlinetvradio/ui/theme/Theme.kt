package com.jay.onlinetvradio.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme as TvMaterialTheme
import androidx.tv.material3.darkColorScheme as tvDarkColorScheme
import androidx.compose.material3.MaterialTheme as M3MaterialTheme
import androidx.compose.material3.darkColorScheme as m3DarkColorScheme

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun RadioTheme(
    content: @Composable () -> Unit,
) {
    val tvColors = tvDarkColorScheme(
        primary = SearchBarFocused,
        onPrimary = Color.White,
        background = AppBackground,
        surface = SectionGradientStart,
        onSurface = Color.White,
        onBackground = Color.White
    )
    val m3Colors = m3DarkColorScheme(
        primary = SearchBarFocused,
        onPrimary = Color.White,
        background = AppBackground,
        surface = SectionGradientStart,
        onSurface = Color.White,
        onBackground = Color.White
    )

    M3MaterialTheme(colorScheme = m3Colors) {
        TvMaterialTheme(
            colorScheme = tvColors,
            typography = Typography,
            content = content
        )
    }
}
