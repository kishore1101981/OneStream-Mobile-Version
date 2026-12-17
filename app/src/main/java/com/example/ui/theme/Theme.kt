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
data class GlassThemeTokens(
  val backdropStart: Color,
  val backdropMid: Color,
  val backdropEnd: Color,
  val backdropGlowPrimary: Color,
  val backdropGlowSecondary: Color,
  val glassSurfaceTop: Color,
  val glassSurfaceBottom: Color,
  val glassPillFill: Color,
  val glassBorderTop: Color,
  val glassBorderBottom: Color,
  val topBarGlass: Color,
  val menuGlass: Color,
  val cardCornerRadius: Dp,
  val buttonCornerRadius: Dp,
)

private val LightGlassTokens =
  GlassThemeTokens(
    backdropStart = Color(0xFFDCEBFF),
    backdropMid = Color(0xFFEEF5FF),
    backdropEnd = Color(0xFFE2ECFC),
    backdropGlowPrimary = Color(0xFF007AFF).copy(alpha = 0.16f),
    backdropGlowSecondary = Color(0xFF38BDF8).copy(alpha = 0.18f),
    glassSurfaceTop = Color.White.copy(alpha = 0.78f),
    glassSurfaceBottom = Color.White.copy(alpha = 0.56f),
    glassPillFill = Color.White.copy(alpha = 0.68f),
    glassBorderTop = Color.White.copy(alpha = 0.95f),
    glassBorderBottom = Color(0xFF93C5FD).copy(alpha = 0.45f),
    topBarGlass = Color(0xFF14213D).copy(alpha = 0.84f),
    menuGlass = Color(0xFFF8FBFF).copy(alpha = 0.96f),
    cardCornerRadius = 24.dp,
    buttonCornerRadius = 14.dp,
  )

private val DarkGlassTokens =
  GlassThemeTokens(
    backdropStart = Color(0xFF070D1F),
    backdropMid = Color(0xFF0D1B38),
    backdropEnd = Color(0xFF111A2E),
    backdropGlowPrimary = Color(0xFF0A84FF).copy(alpha = 0.28f),
    backdropGlowSecondary = Color(0xFF38BDF8).copy(alpha = 0.18f),
    glassSurfaceTop = Color.White.copy(alpha = 0.15f),
    glassSurfaceBottom = Color.White.copy(alpha = 0.06f),
    glassPillFill = Color.White.copy(alpha = 0.14f),
    glassBorderTop = Color.White.copy(alpha = 0.42f),
    glassBorderBottom = Color.White.copy(alpha = 0.10f),
    topBarGlass = Color(0xFF0E172A).copy(alpha = 0.72f),
    menuGlass = Color(0xFF131F38).copy(alpha = 0.94f),
    cardCornerRadius = 24.dp,
    buttonCornerRadius = 14.dp,
  )

val LocalGlassTokens = staticCompositionLocalOf { DarkGlassTokens }

private val LightColorScheme =
  lightColorScheme(
    primary = Color(0xFF007AFF),
    onPrimary = Color.White,
    background = Color(0xFFEAF2FF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF6FAFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color.White.copy(alpha = 0.68f),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF3898FF),
    onPrimary = Color.White,
    background = Color(0xFF070D1F),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF172542).copy(alpha = 0.72f),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569),
  )

@Composable
fun OneStreamTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val glassTokens = if (darkTheme) DarkGlassTokens else LightGlassTokens
  CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
