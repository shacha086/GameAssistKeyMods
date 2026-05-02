package com.shacha.gakmod.ui.activity.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.highcapable.betterandroid.system.extension.utils.AndroidVersion

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryAccent,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = ThemeBackgroundDark,
    surface = ThemeBackgroundDark,
    onBackground = TextGrayDark,
    onSurface = TextGrayDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryAccent,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = ThemeBackgroundLight,
    surface = ThemeBackgroundLight,
    onBackground = TextGrayLight,
    onSurface = TextGrayLight
)

@Composable
fun GameAssistKeyModsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Keep dynamic disabled by default because the app defines its own palette.
        // If you still want dynamic colors, set dynamicColor=true.
        dynamicColor && AndroidVersion.isAtLeast(AndroidVersion.S) -> {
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