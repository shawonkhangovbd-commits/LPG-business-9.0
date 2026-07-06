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
    primary = EmeraldGreen80,
    secondary = GreenGrey80,
    tertiary = Amber80,
    background = DarkGreenBackground,
    surface = DarkGreenSurface,
    onPrimary = DarkGreenBackground,
    onSecondary = DarkGreenBackground,
    onBackground = Color(0xFFE2E3DE),
    onSurface = Color(0xFFE2E3DE)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldGreen40,
    secondary = GreenGrey40,
    tertiary = Amber40,
    background = LightGreenBackground,
    surface = LightGreenSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF191D1A),
    onSurface = Color(0xFF191D1A)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamicColor to ensure our custom beautiful brand colors are strictly used as designed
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
