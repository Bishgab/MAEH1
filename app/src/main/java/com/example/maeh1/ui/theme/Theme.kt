package com.example.maeh1.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/*
 * ============================================================
 * MIDLANDS ACADEMIC EXCELLENCE HUB
 * Custom Material 3 Color Theme
 * ============================================================
 */

// Light Theme
private val LightColorScheme = lightColorScheme(

    // Main application color
    primary = BluePrimary,

    // Secondary buttons and components
    secondary = TealSecondary,

    // Highlights and accents
    tertiary = GoldAccent,

    // Main screen background
    background = AppBackground,

    // Cards and surfaces
    surface = CardWhite,

    // Text/icons on primary-colored components
    onPrimary = White,

    // Text/icons on secondary-colored components
    onSecondary = White,

    // Text/icons on tertiary-colored components
    onTertiary = DarkText,

    // Main background text
    onBackground = DarkText,

    // Text on cards
    onSurface = DarkText
)


// Dark Theme
private val DarkColorScheme = darkColorScheme(

    primary = BlueLight,

    secondary = TealLight,

    tertiary = GoldLight,

    background = DarkBackground,

    surface = DarkCard,

    onPrimary = White,

    onSecondary = White,

    onTertiary = DarkText,

    onBackground = White,

    onSurface = White
)


@Composable
fun MAEH1Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),

    // Set to false so the application keeps
    // its own school colors on every device.
    dynamicColor: Boolean = false,

    content: @Composable () -> Unit
) {

    val colorScheme = when {

        darkTheme -> DarkColorScheme

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
