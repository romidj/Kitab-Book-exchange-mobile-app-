package com.wonderfood.kitablastversion.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryColor,
    secondary = PrimaryLight,
    tertiary = PrimaryDark,
    background = OnBackgroundColor,
    surface = OnBackgroundColor,
    onPrimary = OnPrimaryColor,
    onSecondary = OnPrimaryColor,
    onBackground = BackgroundColor,
    onSurface = BackgroundColor
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryColor,
    secondary = PrimaryLight,
    tertiary = PrimaryDark,
    background = BackgroundColor,
    surface = SurfaceColor,
    onPrimary = OnPrimaryColor,
    onSecondary = OnPrimaryColor,
    onBackground = OnBackgroundColor,
    onSurface = OnBackgroundColor
)

@Composable
fun KitabLastVersionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled to enforce brand palette
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}