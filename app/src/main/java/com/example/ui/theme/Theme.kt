package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class MonochromeTokens(
  val backdrop: Color,
  val cardSurface: Color,
  val cardMutedSurface: Color,
  val border: Color,
  val borderSubtle: Color,
  val topBar: Color,
  val subBar: Color,
  val menuSurface: Color,
  val secondaryButtonBg: Color,
  val secondaryButtonContent: Color,
  val disabledButtonBg: Color,
  val disabledButtonContent: Color,
  val disabledButtonBorder: Color,
  val cardCornerRadius: Dp,
  val controlCornerRadius: Dp,
)

private val LightMonoTokens =
  MonochromeTokens(
    backdrop = MonoWhite,
    cardSurface = MonoWhite,
    cardMutedSurface = MonoSurfaceLight,
    border = MonoBorderLight,
    borderSubtle = MonoBorderSubtle,
    topBar = MonoCharcoal,
    subBar = MonoSubBar,
    menuSurface = MonoWhite,
    secondaryButtonBg = MonoSurfaceMutedLight,
    secondaryButtonContent = MonoBlack,
    disabledButtonBg = Color(0xFFF7F7F7),
    disabledButtonContent = Color(0xFF9E9E9E),
    disabledButtonBorder = Color(0xFFDEDEDE),
    cardCornerRadius = 6.dp,
    controlCornerRadius = 4.dp,
  )

private val DarkMonoTokens =
  MonochromeTokens(
    backdrop = MonoDarkCanvas,
    cardSurface = MonoDarkSurface,
    cardMutedSurface = MonoDarkSurfaceMuted,
    border = MonoDarkBorder,
    borderSubtle = Color(0xFF2E2E2E),
    topBar = MonoDarkTopBar,
    subBar = MonoDarkSubBar,
    menuSurface = Color(0xFF1F1F1F),
    secondaryButtonBg = MonoDarkSurfaceMuted,
    secondaryButtonContent = MonoWhite,
    disabledButtonBg = Color(0xFF181818),
    disabledButtonContent = Color(0xFF6B6B6B),
    disabledButtonBorder = Color(0xFF2C2C2C),
    cardCornerRadius = 6.dp,
    controlCornerRadius = 4.dp,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = MonoBlack,
    onPrimary = MonoWhite,
    secondary = MonoCharcoal,
    onSecondary = MonoWhite,
    background = MonoWhite,
    onBackground = MonoBlack,
    surface = MonoWhite,
    onSurface = MonoBlack,
    surfaceVariant = MonoSurfaceMutedLight,
    onSurfaceVariant = MonoDarkGray,
    outline = MonoBorderLight,
    outlineVariant = MonoBorderSubtle,
    error = MonoBlack,
    onError = MonoWhite,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = MonoWhite,
    onPrimary = MonoBlack,
    secondary = Color(0xFFD8D8D8),
    onSecondary = MonoBlack,
    background = MonoDarkCanvas,
    onBackground = MonoWhite,
    surface = MonoDarkSurface,
    onSurface = MonoWhite,
    surfaceVariant = MonoDarkSurfaceMuted,
    onSurfaceVariant = MonoDarkMutedText,
    outline = MonoDarkBorder,
    outlineVariant = Color(0xFF2E2E2E),
    error = MonoWhite,
    onError = MonoBlack,
  )

val LocalMonoTokens = staticCompositionLocalOf { LightMonoTokens }

@Composable
fun OneStreamTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val monoTokens = if (darkTheme) DarkMonoTokens else LightMonoTokens
  CompositionLocalProvider(LocalMonoTokens provides monoTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
