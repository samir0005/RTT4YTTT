package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = SleekPrimaryDark,
    secondary = SleekSecondaryDark,
    tertiary = SleekAlertDark,
    background = SleekDarkBg,
    surface = SleekDarkSurface,
    onPrimary = SleekOnPrimaryDark,
    onSecondary = SleekOnSecondaryDark,
    onBackground = SleekOnBackgroundDark,
    onSurface = SleekOnSurfaceDark,
    outline = SleekBorderDark,
    outlineVariant = SleekBorderDark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SleekPrimary,
    secondary = SleekSecondary,
    tertiary = SleekAlert,
    background = SleekLightBg,
    surface = SleekLightSurface,
    onPrimary = SleekOnPrimary,
    onSecondary = SleekOnSecondary,
    onBackground = SleekOnBackground,
    onSurface = SleekOnSurface,
    outline = SleekBorder,
    outlineVariant = SleekBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled to enforce our custom Sleek interface design
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
