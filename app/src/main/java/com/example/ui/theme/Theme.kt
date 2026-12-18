package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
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

enum class OneStreamThemeStyle(
  val displayName: String,
  val subtitle: String,
) {
  IOS_LIQUID_GLASS("iOS Liquid Glass", "Translucent frosted glass & system blue"),
  IOS_SIERRA_BLUE("iOS Sierra Blue", "Soft alpine sky frost & serene slate"),
  IOS_TITANIUM("iOS Natural Titanium", "Brushed silver titanium & neutral frost"),
  IOS_MIDNIGHT("iOS Midnight", "Deep obsidian navy & indigo glass"),
  IOS_DESERT_GOLD("iOS Desert Titanium", "Warm champagne frost & bronze accents"),
  IOS_CLASSIC_CHARCOAL("iOS Charcoal Classic", "OneStream charcoal bar & glass cards"),
}

@Immutable
data class GlassThemeTokens(
  val style: OneStreamThemeStyle,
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

private val DefaultDarkGlassTokens =
  GlassThemeTokens(
    style = OneStreamThemeStyle.IOS_LIQUID_GLASS,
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
    topBarGlass = Color(0xFF0E172A).copy(alpha = 0.74f),
    menuGlass = Color(0xFF131F38).copy(alpha = 0.95f),
    cardCornerRadius = 24.dp,
    buttonCornerRadius = 14.dp,
  )

val LocalGlassTokens = staticCompositionLocalOf { DefaultDarkGlassTokens }

private data class ThemeBundle(
  val lightScheme: ColorScheme,
  val darkScheme: ColorScheme,
  val lightGlass: GlassThemeTokens,
  val darkGlass: GlassThemeTokens,
)

private fun bundleFor(style: OneStreamThemeStyle): ThemeBundle =
  when (style) {
    OneStreamThemeStyle.IOS_LIQUID_GLASS ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF007AFF),
            onPrimary = Color.White,
            secondary = Color(0xFF5856D6),
            onSecondary = Color.White,
            background = Color(0xFFEAF2FF),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFF6FAFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color.White.copy(alpha = 0.72f),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFF94A3B8),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF0A84FF),
            onPrimary = Color.White,
            secondary = Color(0xFF5E5CE6),
            onSecondary = Color.White,
            background = Color(0xFF070D1F),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF0F172A),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF172542).copy(alpha = 0.72f),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF475569),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFDCEBFF),
            backdropMid = Color(0xFFEEF5FF),
            backdropEnd = Color(0xFFE2ECFC),
            backdropGlowPrimary = Color(0xFF007AFF).copy(alpha = 0.18f),
            backdropGlowSecondary = Color(0xFF38BDF8).copy(alpha = 0.18f),
            glassSurfaceTop = Color.White.copy(alpha = 0.80f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.58f),
            glassPillFill = Color.White.copy(alpha = 0.68f),
            glassBorderTop = Color.White.copy(alpha = 0.96f),
            glassBorderBottom = Color(0xFF93C5FD).copy(alpha = 0.45f),
            topBarGlass = Color(0xFF14213D).copy(alpha = 0.84f),
            menuGlass = Color(0xFFF8FBFF).copy(alpha = 0.96f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
        darkGlass = DefaultDarkGlassTokens,
      )

    OneStreamThemeStyle.IOS_SIERRA_BLUE ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF3B74A0),
            onPrimary = Color.White,
            secondary = Color(0xFF6994B5),
            onSecondary = Color.White,
            background = Color(0xFFEBF2F7),
            onBackground = Color(0xFF132230),
            surface = Color(0xFFF4F8FB),
            onSurface = Color(0xFF132230),
            surfaceVariant = Color.White.copy(alpha = 0.76f),
            onSurfaceVariant = Color(0xFF435B70),
            outline = Color(0xFF93ADC1),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF7CB4DE),
            onPrimary = Color(0xFF0A1D2E),
            secondary = Color(0xFF9AC5E4),
            onSecondary = Color(0xFF0A1D2E),
            background = Color(0xFF0D1824),
            onBackground = Color(0xFFF1F6FA),
            surface = Color(0xFF152536),
            onSurface = Color(0xFFF1F6FA),
            surfaceVariant = Color(0xFF1F3449).copy(alpha = 0.78f),
            onSurfaceVariant = Color(0xFFBFD3E4),
            outline = Color(0xFF486680),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFD6E6F2),
            backdropMid = Color(0xFFEFF5FA),
            backdropEnd = Color(0xFFE1ECF5),
            backdropGlowPrimary = Color(0xFF6994B5).copy(alpha = 0.22f),
            backdropGlowSecondary = Color(0xFFA7C7E0).copy(alpha = 0.24f),
            glassSurfaceTop = Color.White.copy(alpha = 0.80f),
            glassSurfaceBottom = Color(0xFFF2F7FB).copy(alpha = 0.58f),
            glassPillFill = Color.White.copy(alpha = 0.68f),
            glassBorderTop = Color.White.copy(alpha = 0.96f),
            glassBorderBottom = Color(0xFFA7C7E0).copy(alpha = 0.52f),
            topBarGlass = Color(0xFF1D354A).copy(alpha = 0.86f),
            menuGlass = Color(0xFFF4F8FB).copy(alpha = 0.97f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF0A141E),
            backdropMid = Color(0xFF142434),
            backdropEnd = Color(0xFF0E1B28),
            backdropGlowPrimary = Color(0xFF7CB4DE).copy(alpha = 0.22f),
            backdropGlowSecondary = Color(0xFF4A7CA4).copy(alpha = 0.20f),
            glassSurfaceTop = Color(0xFFCBE2F3).copy(alpha = 0.14f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.05f),
            glassPillFill = Color.White.copy(alpha = 0.14f),
            glassBorderTop = Color(0xFFCBE2F3).copy(alpha = 0.40f),
            glassBorderBottom = Color.White.copy(alpha = 0.10f),
            topBarGlass = Color(0xFF122333).copy(alpha = 0.82f),
            menuGlass = Color(0xFF162A3D).copy(alpha = 0.96f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
      )

    OneStreamThemeStyle.IOS_TITANIUM ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF525866),
            onPrimary = Color.White,
            secondary = Color(0xFF737B8C),
            onSecondary = Color.White,
            background = Color(0xFFECECED),
            onBackground = Color(0xFF18191D),
            surface = Color(0xFFF7F7F8),
            onSurface = Color(0xFF18191D),
            surfaceVariant = Color.White.copy(alpha = 0.82f),
            onSurfaceVariant = Color(0xFF525660),
            outline = Color(0xFFA0A4AD),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFFC2C6CE),
            onPrimary = Color(0xFF18191D),
            secondary = Color(0xFF9EA3AE),
            onSecondary = Color(0xFF18191D),
            background = Color(0xFF121316),
            onBackground = Color(0xFFF5F5F7),
            surface = Color(0xFF1C1D22),
            onSurface = Color(0xFFF5F5F7),
            surfaceVariant = Color(0xFF282A30).copy(alpha = 0.80f),
            onSurfaceVariant = Color(0xFFC5C7CE),
            outline = Color(0xFF5B5F69),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFE1E1E3),
            backdropMid = Color(0xFFF2F2F4),
            backdropEnd = Color(0xFFE8E8EA),
            backdropGlowPrimary = Color(0xFF8E929B).copy(alpha = 0.16f),
            backdropGlowSecondary = Color(0xFFD2D3D6).copy(alpha = 0.24f),
            glassSurfaceTop = Color.White.copy(alpha = 0.82f),
            glassSurfaceBottom = Color(0xFFF4F4F6).copy(alpha = 0.64f),
            glassPillFill = Color.White.copy(alpha = 0.70f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFBDC0C7).copy(alpha = 0.55f),
            topBarGlass = Color(0xFF2C2E33).copy(alpha = 0.88f),
            menuGlass = Color(0xFFF8F8FA).copy(alpha = 0.97f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF101114),
            backdropMid = Color(0xFF1C1E23),
            backdropEnd = Color(0xFF141519),
            backdropGlowPrimary = Color(0xFF9EA3AE).copy(alpha = 0.16f),
            backdropGlowSecondary = Color(0xFF6B707B).copy(alpha = 0.16f),
            glassSurfaceTop = Color.White.copy(alpha = 0.13f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.04f),
            glassPillFill = Color.White.copy(alpha = 0.13f),
            glassBorderTop = Color(0xFFDCDDE1).copy(alpha = 0.36f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            topBarGlass = Color(0xFF1C1E24).copy(alpha = 0.84f),
            menuGlass = Color(0xFF23252C).copy(alpha = 0.96f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
      )

    OneStreamThemeStyle.IOS_MIDNIGHT ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF4F46E5),
            onPrimary = Color.White,
            secondary = Color(0xFF1E293B),
            onSecondary = Color.White,
            background = Color(0xFFEAEAF5),
            onBackground = Color(0xFF121528),
            surface = Color(0xFFF4F4FC),
            onSurface = Color(0xFF121528),
            surfaceVariant = Color.White.copy(alpha = 0.74f),
            onSurfaceVariant = Color(0xFF434866),
            outline = Color(0xFF9BA1BE),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF818CF8),
            onPrimary = Color(0xFF0E1024),
            secondary = Color(0xFF6366F1),
            onSecondary = Color.White,
            background = Color(0xFF050711),
            onBackground = Color(0xFFF4F6FF),
            surface = Color(0xFF0C1022),
            onSurface = Color(0xFFF4F6FF),
            surfaceVariant = Color(0xFF151B36).copy(alpha = 0.78f),
            onSurfaceVariant = Color(0xFFC2C8E8),
            outline = Color(0xFF454E7A),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFDDE0F5),
            backdropMid = Color(0xFFF0F1FC),
            backdropEnd = Color(0xFFE5E8F7),
            backdropGlowPrimary = Color(0xFF4F46E5).copy(alpha = 0.16f),
            backdropGlowSecondary = Color(0xFF6366F1).copy(alpha = 0.14f),
            glassSurfaceTop = Color.White.copy(alpha = 0.80f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.58f),
            glassPillFill = Color.White.copy(alpha = 0.68f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFA5B4FC).copy(alpha = 0.48f),
            topBarGlass = Color(0xFF13172E).copy(alpha = 0.88f),
            menuGlass = Color(0xFFF6F6FC).copy(alpha = 0.97f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF03040A),
            backdropMid = Color(0xFF0D1128),
            backdropEnd = Color(0xFF080B1A),
            backdropGlowPrimary = Color(0xFF6366F1).copy(alpha = 0.28f),
            backdropGlowSecondary = Color(0xFF38BDF8).copy(alpha = 0.14f),
            glassSurfaceTop = Color(0xFFA5B4FC).copy(alpha = 0.13f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.04f),
            glassPillFill = Color.White.copy(alpha = 0.13f),
            glassBorderTop = Color(0xFFA5B4FC).copy(alpha = 0.38f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            topBarGlass = Color(0xFF0A0D1E).copy(alpha = 0.84f),
            menuGlass = Color(0xFF121730).copy(alpha = 0.96f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
      )

    OneStreamThemeStyle.IOS_DESERT_GOLD ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF9C7248),
            onPrimary = Color.White,
            secondary = Color(0xFF7B5A3A),
            onSecondary = Color.White,
            background = Color(0xFFF6EFE7),
            onBackground = Color(0xFF281F16),
            surface = Color(0xFFFDF8F2),
            onSurface = Color(0xFF281F16),
            surfaceVariant = Color.White.copy(alpha = 0.78f),
            onSurfaceVariant = Color(0xFF645342),
            outline = Color(0xFFC4B09B),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFFD6AE82),
            onPrimary = Color(0xFF261A0E),
            secondary = Color(0xFFBF976C),
            onSecondary = Color(0xFF261A0E),
            background = Color(0xFF17120E),
            onBackground = Color(0xFFFAF3EC),
            surface = Color(0xFF231B15),
            onSurface = Color(0xFFFAF3EC),
            surfaceVariant = Color(0xFF32271F).copy(alpha = 0.80f),
            onSurfaceVariant = Color(0xFFDCC9B6),
            outline = Color(0xFF745D47),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFECE0D3),
            backdropMid = Color(0xFFF8F2EB),
            backdropEnd = Color(0xFFF0E6DA),
            backdropGlowPrimary = Color(0xFFC29B70).copy(alpha = 0.22f),
            backdropGlowSecondary = Color(0xFFDFC7AE).copy(alpha = 0.26f),
            glassSurfaceTop = Color.White.copy(alpha = 0.82f),
            glassSurfaceBottom = Color(0xFFFDF7F0).copy(alpha = 0.62f),
            glassPillFill = Color.White.copy(alpha = 0.68f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFD6B99B).copy(alpha = 0.54f),
            topBarGlass = Color(0xFF382C22).copy(alpha = 0.88f),
            menuGlass = Color(0xFFFDF8F2).copy(alpha = 0.97f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF130E0A),
            backdropMid = Color(0xFF241B14),
            backdropEnd = Color(0xFF1A140F),
            backdropGlowPrimary = Color(0xFFD6AE82).copy(alpha = 0.20f),
            backdropGlowSecondary = Color(0xFF9C7248).copy(alpha = 0.16f),
            glassSurfaceTop = Color(0xFFF3DEC8).copy(alpha = 0.13f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.04f),
            glassPillFill = Color.White.copy(alpha = 0.13f),
            glassBorderTop = Color(0xFFE7CEB3).copy(alpha = 0.36f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            topBarGlass = Color(0xFF221A14).copy(alpha = 0.84f),
            menuGlass = Color(0xFF2C221A).copy(alpha = 0.96f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 14.dp,
          ),
      )

    OneStreamThemeStyle.IOS_CLASSIC_CHARCOAL ->
      ThemeBundle(
        lightScheme =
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
          ),
        darkScheme =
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
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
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
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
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
          ),
      )
  }

fun glassTokensForPreview(
  style: OneStreamThemeStyle,
  darkTheme: Boolean,
): Pair<ColorScheme, GlassThemeTokens> {
  val bundle = bundleFor(style)
  return if (darkTheme) bundle.darkScheme to bundle.darkGlass
  else bundle.lightScheme to bundle.lightGlass
}

@Composable
fun OneStreamTheme(
  themeStyle: OneStreamThemeStyle = OneStreamThemeStyle.IOS_LIQUID_GLASS,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val bundle = bundleFor(themeStyle)
  val colorScheme = if (darkTheme) bundle.darkScheme else bundle.lightScheme
  val glassTokens = if (darkTheme) bundle.darkGlass else bundle.lightGlass
  CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
