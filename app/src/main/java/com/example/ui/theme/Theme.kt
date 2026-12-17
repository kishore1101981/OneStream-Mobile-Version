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

// OneStream classic light theme: crisp light workspace panels + #2D3033 charcoal header + frosted glass depth
private val LightGlassTokens =
  GlassThemeTokens(
    backdropStart = Color(0xFFF3F4F6),
    backdropMid = Color(0xFFFFFFFF),
    backdropEnd = Color(0xFFEBEEF2),
    backdropGlowPrimary = Color(0xFF005596).copy(alpha = 0.06f),
    backdropGlowSecondary = Color(0xFFD69E2E).copy(alpha = 0.06f),
    glassSurfaceTop = Color.White.copy(alpha = 0.90f),
    glassSurfaceBottom = Color(0xFFF8F9FA).copy(alpha = 0.80f),
    glassPillFill = Color.White.copy(alpha = 0.16f),
    glassBorderTop = Color.White,
    glassBorderBottom = Color(0xFFD1D5DB).copy(alpha = 0.85f),
    topBarGlass = Color(0xFF2D3033).copy(alpha = 0.92f),
    menuGlass = Color(0xFFFCFCFD).copy(alpha = 0.97f),
    cardCornerRadius = 20.dp,
    buttonCornerRadius = 12.dp,
  )

// OneStream dark charcoal theme: #2D3033 charcoal header + neutral graphite backdrop + frosted glass cards
private val DarkGlassTokens =
  GlassThemeTokens(
    backdropStart = Color(0xFF17191B),
    backdropMid = Color(0xFF222528),
    backdropEnd = Color(0xFF1A1C1E),
    backdropGlowPrimary = Color(0xFFD69E2E).copy(alpha = 0.08f),
    backdropGlowSecondary = Color(0xFF9CA3AF).copy(alpha = 0.08f),
    glassSurfaceTop = Color.White.copy(alpha = 0.10f),
    glassSurfaceBottom = Color.White.copy(alpha = 0.04f),
    glassPillFill = Color.White.copy(alpha = 0.14f),
    glassBorderTop = Color.White.copy(alpha = 0.30f),
    glassBorderBottom = Color.White.copy(alpha = 0.09f),
    topBarGlass = Color(0xFF2D3033).copy(alpha = 0.90f),
    menuGlass = Color(0xFF26292C).copy(alpha = 0.96f),
    cardCornerRadius = 20.dp,
    buttonCornerRadius = 12.dp,
  )

val LocalGlassTokens = staticCompositionLocalOf { DarkGlassTokens }

private val LightColorScheme =
  lightColorScheme(
    primary = OneStreamLightPrimary,
    onPrimary = Color.White,
    secondary = Color(0xFF2D3033),
    onSecondary = Color.White,
    background = Color(0xFFF3F4F6),
    onBackground = Color(0xFF1E2022),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E2022),
    surfaceVariant = OneStreamLightSurfaceVariant,
    onSurfaceVariant = Color(0xFF4B5563),
    outline = SubtleBorderLight,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF1967A8),
    onPrimary = Color.White,
    secondary = Color(0xFFD69E2E),
    onSecondary = Color(0xFF1C1917),
    background = Color(0xFF17191B),
    onBackground = Color(0xFFF5F6F7),
    surface = Color(0xFF222528),
    onSurface = Color(0xFFF5F6F7),
    surfaceVariant = Color(0xFF2D3033),
    onSurfaceVariant = Color(0xFFD1D5DB),
    outline = Color(0xFF4B5563),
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
