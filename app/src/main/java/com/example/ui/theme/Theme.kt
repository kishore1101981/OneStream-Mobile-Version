package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = OneStreamDarkPrimary,
  onPrimary = Color(0xFF0F172A),
  background = OneStreamDarkBackground,
  onBackground = OneStreamDarkText,
  surface = OneStreamDarkBackground,
  onSurface = OneStreamDarkText,
  surfaceVariant = OneStreamDarkSurfaceVariant,
  onSurfaceVariant = OneStreamDarkText,
  outline = SubtleBorderDark,
)

private val LightColorScheme = lightColorScheme(
  primary = OneStreamLightPrimary,
  onPrimary = Color.White,
  background = OneStreamLightBackground,
  onBackground = OneStreamLightText,
  surface = OneStreamLightBackground,
  onSurface = OneStreamLightText,
  surfaceVariant = OneStreamLightSurfaceVariant,
  onSurfaceVariant = OneStreamLightText,
  outline = SubtleBorderLight,
)

@Composable
fun OneStreamTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content,
  )
}
