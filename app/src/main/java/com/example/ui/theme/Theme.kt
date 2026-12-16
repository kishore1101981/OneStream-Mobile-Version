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
  IOS_LIQUID_GLASS("iOS Liquid Glass", "Translucent frosted glass & specular depth"),
  MATERIAL_DESIGN("Material Design 3", "Clean Material You tonal surfaces"),
  COLOR_OS("ColorOS", "Aquamorphic cyan glass & soft glow"),
  HYPER_OS("HyperOS", "Crisp cobalt squircles & high-contrast glass"),
  ONE_UI("One UI", "Bold royal navy geometry & calm surfaces"),
  OXYGEN_OS("OxygenOS", "Minimalist slate with crimson accents"),
  NOTHING_OS("Nothing OS", "Stark monochrome glass with red dot accent"),
  PIXEL_EXPERIENCE("Pixel Experience", "Warm periwinkle tonal pills & soft surfaces"),
  HARMONY_OS("HarmonyOS", "Aurora sapphire-violet frosted layers"),
  FLUENT_ACRYLIC("Fluent Acrylic", "Enterprise acrylic frost & steel azure"),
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
  val isTranslucent: Boolean,
)

private val DefaultGlassTokens =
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
    topBarGlass = Color(0xFF0E172A).copy(alpha = 0.72f),
    menuGlass = Color(0xFF131F38).copy(alpha = 0.94f),
    cardCornerRadius = 24.dp,
    buttonCornerRadius = 14.dp,
    isTranslucent = true,
  )

val LocalGlassTokens = staticCompositionLocalOf { DefaultGlassTokens }

private data class ThemeBundle(
  val lightScheme: ColorScheme,
  val darkScheme: ColorScheme,
  val lightGlass: GlassThemeTokens,
  val darkGlass: GlassThemeTokens,
)

private fun bundleFor(style: OneStreamThemeStyle): ThemeBundle {
  return when (style) {
    OneStreamThemeStyle.IOS_LIQUID_GLASS ->
      ThemeBundle(
        lightScheme =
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
          ),
        darkScheme =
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
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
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
            isTranslucent = true,
          ),
        darkGlass = DefaultGlassTokens,
      )

    OneStreamThemeStyle.MATERIAL_DESIGN ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = OneStreamLightPrimary,
            onPrimary = Color.White,
            background = OneStreamLightBackground,
            onBackground = OneStreamLightText,
            surface = OneStreamLightBackground,
            onSurface = OneStreamLightText,
            surfaceVariant = OneStreamLightSurfaceVariant,
            onSurfaceVariant = Color(0xFF4B5563),
            outline = SubtleBorderLight,
          ),
        darkScheme =
          darkColorScheme(
            primary = OneStreamDarkPrimary,
            onPrimary = Color(0xFF0F172A),
            background = OneStreamDarkBackground,
            onBackground = OneStreamDarkText,
            surface = OneStreamDarkBackground,
            onSurface = OneStreamDarkText,
            surfaceVariant = OneStreamDarkSurfaceVariant,
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = SubtleBorderDark,
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFF8FAFC),
            backdropMid = Color(0xFFFFFFFF),
            backdropEnd = Color(0xFFF1F5F9),
            backdropGlowPrimary = OneStreamLightPrimary.copy(alpha = 0.08f),
            backdropGlowSecondary = Color(0xFF60A5FA).copy(alpha = 0.08f),
            glassSurfaceTop = Color(0xFFF3F4F6),
            glassSurfaceBottom = Color(0xFFEFF2F7),
            glassPillFill = Color.White.copy(alpha = 0.16f),
            glassBorderTop = Color(0xFFD1D5DB),
            glassBorderBottom = Color(0xFFE5E7EB),
            topBarGlass = TopBarContainer,
            menuGlass = Color.White,
            cardCornerRadius = 18.dp,
            buttonCornerRadius = 12.dp,
            isTranslucent = false,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF0F172A),
            backdropMid = Color(0xFF131C31),
            backdropEnd = Color(0xFF0F172A),
            backdropGlowPrimary = OneStreamDarkPrimary.copy(alpha = 0.12f),
            backdropGlowSecondary = Color(0xFF1E40AF).copy(alpha = 0.12f),
            glassSurfaceTop = Color(0xFF1E293B).copy(alpha = 0.92f),
            glassSurfaceBottom = Color(0xFF172033).copy(alpha = 0.92f),
            glassPillFill = Color.White.copy(alpha = 0.12f),
            glassBorderTop = Color(0xFF475569).copy(alpha = 0.55f),
            glassBorderBottom = Color(0xFF334155).copy(alpha = 0.45f),
            topBarGlass = TopBarContainer.copy(alpha = 0.95f),
            menuGlass = Color(0xFF1E293B),
            cardCornerRadius = 18.dp,
            buttonCornerRadius = 12.dp,
            isTranslucent = false,
          ),
      )

    OneStreamThemeStyle.COLOR_OS ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF0891B2),
            onPrimary = Color.White,
            background = Color(0xFFE6FAFC),
            onBackground = Color(0xFF083344),
            surface = Color(0xFFF2FDFF),
            onSurface = Color(0xFF083344),
            surfaceVariant = Color.White.copy(alpha = 0.72f),
            onSurfaceVariant = Color(0xFF155E75),
            outline = Color(0xFF67E8F9),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF22D3EE),
            onPrimary = Color(0xFF042F2E),
            background = Color(0xFF041A24),
            onBackground = Color(0xFFECFEFF),
            surface = Color(0xFF082633),
            onSurface = Color(0xFFECFEFF),
            surfaceVariant = Color(0xFF0E3342).copy(alpha = 0.72f),
            onSurfaceVariant = Color(0xFFA5F3FC),
            outline = Color(0xFF155E75),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFD4F6FA),
            backdropMid = Color(0xFFEBFDFE),
            backdropEnd = Color(0xFFDFF7F4),
            backdropGlowPrimary = Color(0xFF06B6D4).copy(alpha = 0.22f),
            backdropGlowSecondary = Color(0xFF10B981).copy(alpha = 0.16f),
            glassSurfaceTop = Color.White.copy(alpha = 0.80f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.58f),
            glassPillFill = Color.White.copy(alpha = 0.65f),
            glassBorderTop = Color.White.copy(alpha = 0.95f),
            glassBorderBottom = Color(0xFF67E8F9).copy(alpha = 0.45f),
            topBarGlass = Color(0xFF0B3242).copy(alpha = 0.84f),
            menuGlass = Color(0xFFF0FDFF).copy(alpha = 0.96f),
            cardCornerRadius = 26.dp,
            buttonCornerRadius = 16.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF03141C),
            backdropMid = Color(0xFF062532),
            backdropEnd = Color(0xFF051C24),
            backdropGlowPrimary = Color(0xFF06B6D4).copy(alpha = 0.28f),
            backdropGlowSecondary = Color(0xFF14B8A6).copy(alpha = 0.20f),
            glassSurfaceTop = Color(0xFF67E8F9).copy(alpha = 0.14f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.05f),
            glassPillFill = Color(0xFF67E8F9).copy(alpha = 0.15f),
            glassBorderTop = Color(0xFFA5F3FC).copy(alpha = 0.40f),
            glassBorderBottom = Color.White.copy(alpha = 0.10f),
            topBarGlass = Color(0xFF07222E).copy(alpha = 0.78f),
            menuGlass = Color(0xFF092A38).copy(alpha = 0.95f),
            cardCornerRadius = 26.dp,
            buttonCornerRadius = 16.dp,
            isTranslucent = true,
          ),
      )

    OneStreamThemeStyle.HYPER_OS ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF2563EB),
            onPrimary = Color.White,
            background = Color(0xFFEEF2FF),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFF8FAFC),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color.White.copy(alpha = 0.78f),
            onSurfaceVariant = Color(0xFF334155),
            outline = Color(0xFF93C5FD),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF3B82F6),
            onPrimary = Color.White,
            background = Color(0xFF050814),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF0B1120),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF162036).copy(alpha = 0.80f),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF3B82F6).copy(alpha = 0.4f),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFE0E7FF),
            backdropMid = Color(0xFFF5F8FF),
            backdropEnd = Color(0xFFE8F0FE),
            backdropGlowPrimary = Color(0xFF2563EB).copy(alpha = 0.16f),
            backdropGlowSecondary = Color(0xFF60A5FA).copy(alpha = 0.16f),
            glassSurfaceTop = Color.White.copy(alpha = 0.84f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.64f),
            glassPillFill = Color.White.copy(alpha = 0.72f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFBFDBFE),
            topBarGlass = Color(0xFF0F172A).copy(alpha = 0.88f),
            menuGlass = Color(0xFFF8FAFC).copy(alpha = 0.96f),
            cardCornerRadius = 20.dp,
            buttonCornerRadius = 12.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF040712),
            backdropMid = Color(0xFF0A142D),
            backdropEnd = Color(0xFF060B19),
            backdropGlowPrimary = Color(0xFF2563EB).copy(alpha = 0.30f),
            backdropGlowSecondary = Color(0xFF38BDF8).copy(alpha = 0.18f),
            glassSurfaceTop = Color.White.copy(alpha = 0.13f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.05f),
            glassPillFill = Color.White.copy(alpha = 0.14f),
            glassBorderTop = Color(0xFF93C5FD).copy(alpha = 0.42f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            topBarGlass = Color(0xFF090F20).copy(alpha = 0.80f),
            menuGlass = Color(0xFF0F172A).copy(alpha = 0.96f),
            cardCornerRadius = 20.dp,
            buttonCornerRadius = 12.dp,
            isTranslucent = true,
          ),
      )

    OneStreamThemeStyle.ONE_UI ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF1D4ED8),
            onPrimary = Color.White,
            background = Color(0xFFF2F5FA),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color.White.copy(alpha = 0.86f),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFFCBD5E1),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF5B9DFF),
            onPrimary = Color(0xFF061633),
            background = Color(0xFF010612),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF111827),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF192236).copy(alpha = 0.88f),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF334155),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFE9EFFA),
            backdropMid = Color(0xFFF4F7FC),
            backdropEnd = Color(0xFFEDF2F7),
            backdropGlowPrimary = Color(0xFF1D4ED8).copy(alpha = 0.10f),
            backdropGlowSecondary = Color(0xFF3B82F6).copy(alpha = 0.10f),
            glassSurfaceTop = Color.White.copy(alpha = 0.88f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.72f),
            glassPillFill = Color.White.copy(alpha = 0.75f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFCBD5E1).copy(alpha = 0.65f),
            topBarGlass = Color(0xFF0F1B33).copy(alpha = 0.90f),
            menuGlass = Color.White.copy(alpha = 0.97f),
            cardCornerRadius = 28.dp,
            buttonCornerRadius = 20.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF01040C),
            backdropMid = Color(0xFF0B1426),
            backdropEnd = Color(0xFF030814),
            backdropGlowPrimary = Color(0xFF3B82F6).copy(alpha = 0.20f),
            backdropGlowSecondary = Color(0xFF1E40AF).copy(alpha = 0.18f),
            glassSurfaceTop = Color(0xFF1E293B).copy(alpha = 0.78f),
            glassSurfaceBottom = Color(0xFF0F172A).copy(alpha = 0.68f),
            glassPillFill = Color.White.copy(alpha = 0.12f),
            glassBorderTop = Color.White.copy(alpha = 0.28f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            topBarGlass = Color(0xFF0B1324).copy(alpha = 0.84f),
            menuGlass = Color(0xFF152036).copy(alpha = 0.96f),
            cardCornerRadius = 28.dp,
            buttonCornerRadius = 20.dp,
            isTranslucent = true,
          ),
      )

    OneStreamThemeStyle.OXYGEN_OS ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFFE11D48),
            onPrimary = Color.White,
            background = Color(0xFFF4F4F5),
            onBackground = Color(0xFF18181B),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF18181B),
            surfaceVariant = Color.White.copy(alpha = 0.78f),
            onSurfaceVariant = Color(0xFF52525B),
            outline = Color(0xFFD4D4D8),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFFFB7185),
            onPrimary = Color(0xFF2B0611),
            background = Color(0xFF0A0A0C),
            onBackground = Color(0xFFFAFAFA),
            surface = Color(0xFF141418),
            onSurface = Color(0xFFFAFAFA),
            surfaceVariant = Color(0xFF1F1F26).copy(alpha = 0.78f),
            onSurfaceVariant = Color(0xFFD4D4D8),
            outline = Color(0xFF3F3F46),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFECECEF),
            backdropMid = Color(0xFFF8F8FA),
            backdropEnd = Color(0xFFFDF2F4),
            backdropGlowPrimary = Color(0xFFE11D48).copy(alpha = 0.10f),
            backdropGlowSecondary = Color(0xFF71717A).copy(alpha = 0.10f),
            glassSurfaceTop = Color.White.copy(alpha = 0.82f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.62f),
            glassPillFill = Color.White.copy(alpha = 0.70f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFD4D4D8),
            topBarGlass = Color(0xFF18181B).copy(alpha = 0.90f),
            menuGlass = Color.White.copy(alpha = 0.97f),
            cardCornerRadius = 18.dp,
            buttonCornerRadius = 12.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF09090B),
            backdropMid = Color(0xFF141419),
            backdropEnd = Color(0xFF1A0E14),
            backdropGlowPrimary = Color(0xFFE11D48).copy(alpha = 0.22f),
            backdropGlowSecondary = Color(0xFF52525B).copy(alpha = 0.18f),
            glassSurfaceTop = Color.White.copy(alpha = 0.12f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.04f),
            glassPillFill = Color.White.copy(alpha = 0.13f),
            glassBorderTop = Color.White.copy(alpha = 0.34f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            topBarGlass = Color(0xFF141418).copy(alpha = 0.82f),
            menuGlass = Color(0xFF1D1D24).copy(alpha = 0.96f),
            cardCornerRadius = 18.dp,
            buttonCornerRadius = 12.dp,
            isTranslucent = true,
          ),
      )

    OneStreamThemeStyle.NOTHING_OS ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFFD92D20),
            onPrimary = Color.White,
            background = Color(0xFFF2F2F0),
            onBackground = Color(0xFF09090B),
            surface = Color(0xFFFAFAFA),
            onSurface = Color(0xFF09090B),
            surfaceVariant = Color.White.copy(alpha = 0.72f),
            onSurfaceVariant = Color(0xFF3F3F46),
            outline = Color(0xFFA1A1AA),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFFEF4444),
            onPrimary = Color.White,
            background = Color(0xFF050505),
            onBackground = Color(0xFFFAFAFA),
            surface = Color(0xFF0E0E10),
            onSurface = Color(0xFFFAFAFA),
            surfaceVariant = Color(0xFF18181B).copy(alpha = 0.76f),
            onSurfaceVariant = Color(0xFFD4D4D8),
            outline = Color(0xFF52525B),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFE7E7E4),
            backdropMid = Color(0xFFF5F5F3),
            backdropEnd = Color(0xFFEDEDEA),
            backdropGlowPrimary = Color(0xFFD92D20).copy(alpha = 0.10f),
            backdropGlowSecondary = Color(0xFF71717A).copy(alpha = 0.10f),
            glassSurfaceTop = Color.White.copy(alpha = 0.76f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.56f),
            glassPillFill = Color.White.copy(alpha = 0.65f),
            glassBorderTop = Color(0xFF18181B).copy(alpha = 0.25f),
            glassBorderBottom = Color(0xFF18181B).copy(alpha = 0.12f),
            topBarGlass = Color(0xFF09090B).copy(alpha = 0.92f),
            menuGlass = Color(0xFFFAFAFA).copy(alpha = 0.97f),
            cardCornerRadius = 22.dp,
            buttonCornerRadius = 24.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF020202),
            backdropMid = Color(0xFF0B0B0D),
            backdropEnd = Color(0xFF050506),
            backdropGlowPrimary = Color(0xFFEF4444).copy(alpha = 0.18f),
            backdropGlowSecondary = Color(0xFFA1A1AA).copy(alpha = 0.12f),
            glassSurfaceTop = Color.White.copy(alpha = 0.10f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.03f),
            glassPillFill = Color.White.copy(alpha = 0.12f),
            glassBorderTop = Color.White.copy(alpha = 0.36f),
            glassBorderBottom = Color.White.copy(alpha = 0.10f),
            topBarGlass = Color(0xFF09090B).copy(alpha = 0.84f),
            menuGlass = Color(0xFF141416).copy(alpha = 0.96f),
            cardCornerRadius = 22.dp,
            buttonCornerRadius = 24.dp,
            isTranslucent = true,
          ),
      )

    OneStreamThemeStyle.PIXEL_EXPERIENCE ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF4F46E5),
            onPrimary = Color.White,
            background = Color(0xFFF3F0FF),
            onBackground = Color(0xFF1E1B4B),
            surface = Color(0xFFFAF9FF),
            onSurface = Color(0xFF1E1B4B),
            surfaceVariant = Color.White.copy(alpha = 0.74f),
            onSurfaceVariant = Color(0xFF4338CA),
            outline = Color(0xFFC7D2FE),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFFA5B4FC),
            onPrimary = Color(0xFF1E1B4B),
            background = Color(0xFF111022),
            onBackground = Color(0xFFEEF2FF),
            surface = Color(0xFF191732),
            onSurface = Color(0xFFEEF2FF),
            surfaceVariant = Color(0xFF252347).copy(alpha = 0.76f),
            onSurfaceVariant = Color(0xFFC7D2FE),
            outline = Color(0xFF4338CA),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFE8E4FF),
            backdropMid = Color(0xFFF7F5FF),
            backdropEnd = Color(0xFFEDE9FE),
            backdropGlowPrimary = Color(0xFF6366F1).copy(alpha = 0.16f),
            backdropGlowSecondary = Color(0xFFA855F7).copy(alpha = 0.12f),
            glassSurfaceTop = Color.White.copy(alpha = 0.82f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.62f),
            glassPillFill = Color.White.copy(alpha = 0.68f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFC7D2FE),
            topBarGlass = Color(0xFF23204A).copy(alpha = 0.88f),
            menuGlass = Color(0xFFFAF9FF).copy(alpha = 0.96f),
            cardCornerRadius = 26.dp,
            buttonCornerRadius = 22.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF0E0D1D),
            backdropMid = Color(0xFF191736),
            backdropEnd = Color(0xFF121026),
            backdropGlowPrimary = Color(0xFF818CF8).copy(alpha = 0.24f),
            backdropGlowSecondary = Color(0xFFC084FC).copy(alpha = 0.16f),
            glassSurfaceTop = Color(0xFFC7D2FE).copy(alpha = 0.14f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.05f),
            glassPillFill = Color.White.copy(alpha = 0.14f),
            glassBorderTop = Color(0xFFC7D2FE).copy(alpha = 0.40f),
            glassBorderBottom = Color.White.copy(alpha = 0.10f),
            topBarGlass = Color(0xFF181633).copy(alpha = 0.80f),
            menuGlass = Color(0xFF211E42).copy(alpha = 0.96f),
            cardCornerRadius = 26.dp,
            buttonCornerRadius = 22.dp,
            isTranslucent = true,
          ),
      )

    OneStreamThemeStyle.HARMONY_OS ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF0A59F7),
            onPrimary = Color.White,
            background = Color(0xFFEAF0FF),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFF6F9FF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color.White.copy(alpha = 0.72f),
            onSurfaceVariant = Color(0xFF334155),
            outline = Color(0xFF93C5FD),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF5291FF),
            onPrimary = Color.White,
            background = Color(0xFF070C1C),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF101933),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF1A264A).copy(alpha = 0.74f),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF4F46E5).copy(alpha = 0.5f),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFDCE6FF),
            backdropMid = Color(0xFFEEF3FF),
            backdropEnd = Color(0xFFE5ECFF),
            backdropGlowPrimary = Color(0xFF0A59F7).copy(alpha = 0.18f),
            backdropGlowSecondary = Color(0xFF7C3AED).copy(alpha = 0.14f),
            glassSurfaceTop = Color.White.copy(alpha = 0.78f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.56f),
            glassPillFill = Color.White.copy(alpha = 0.65f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFA5B4FC).copy(alpha = 0.50f),
            topBarGlass = Color(0xFF121C3A).copy(alpha = 0.86f),
            menuGlass = Color(0xFFF5F8FF).copy(alpha = 0.96f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 16.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF060A18),
            backdropMid = Color(0xFF111C3D),
            backdropEnd = Color(0xFF131333),
            backdropGlowPrimary = Color(0xFF3B82F6).copy(alpha = 0.26f),
            backdropGlowSecondary = Color(0xFF8B5CF6).copy(alpha = 0.22f),
            glassSurfaceTop = Color.White.copy(alpha = 0.14f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.05f),
            glassPillFill = Color.White.copy(alpha = 0.14f),
            glassBorderTop = Color(0xFFA5B4FC).copy(alpha = 0.42f),
            glassBorderBottom = Color.White.copy(alpha = 0.09f),
            topBarGlass = Color(0xFF0D152E).copy(alpha = 0.78f),
            menuGlass = Color(0xFF162040).copy(alpha = 0.96f),
            cardCornerRadius = 24.dp,
            buttonCornerRadius = 16.dp,
            isTranslucent = true,
          ),
      )

    OneStreamThemeStyle.FLUENT_ACRYLIC ->
      ThemeBundle(
        lightScheme =
          lightColorScheme(
            primary = Color(0xFF0078D4),
            onPrimary = Color.White,
            background = Color(0xFFEFF3F8),
            onBackground = Color(0xFF111827),
            surface = Color(0xFFF9FBFD),
            onSurface = Color(0xFF111827),
            surfaceVariant = Color.White.copy(alpha = 0.72f),
            onSurfaceVariant = Color(0xFF374151),
            outline = Color(0xFFCBD5E1),
          ),
        darkScheme =
          darkColorScheme(
            primary = Color(0xFF4CC2FF),
            onPrimary = Color(0xFF042238),
            background = Color(0xFF11161D),
            onBackground = Color(0xFFF3F6FA),
            surface = Color(0xFF1B222C),
            onSurface = Color(0xFFF3F6FA),
            surfaceVariant = Color(0xFF242D3B).copy(alpha = 0.76f),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF475569),
          ),
        lightGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFFE2EAF4),
            backdropMid = Color(0xFFF3F6FB),
            backdropEnd = Color(0xFFE8EEF6),
            backdropGlowPrimary = Color(0xFF0078D4).copy(alpha = 0.14f),
            backdropGlowSecondary = Color(0xFF38BDF8).copy(alpha = 0.14f),
            glassSurfaceTop = Color.White.copy(alpha = 0.78f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.60f),
            glassPillFill = Color.White.copy(alpha = 0.68f),
            glassBorderTop = Color.White,
            glassBorderBottom = Color(0xFFCBD5E1),
            topBarGlass = Color(0xFF1B2636).copy(alpha = 0.88f),
            menuGlass = Color(0xFFF7FAFC).copy(alpha = 0.96f),
            cardCornerRadius = 14.dp,
            buttonCornerRadius = 10.dp,
            isTranslucent = true,
          ),
        darkGlass =
          GlassThemeTokens(
            style = style,
            backdropStart = Color(0xFF0E1319),
            backdropMid = Color(0xFF17212D),
            backdropEnd = Color(0xFF10161E),
            backdropGlowPrimary = Color(0xFF0078D4).copy(alpha = 0.24f),
            backdropGlowSecondary = Color(0xFF4CC2FF).copy(alpha = 0.16f),
            glassSurfaceTop = Color.White.copy(alpha = 0.12f),
            glassSurfaceBottom = Color.White.copy(alpha = 0.05f),
            glassPillFill = Color.White.copy(alpha = 0.13f),
            glassBorderTop = Color.White.copy(alpha = 0.30f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            topBarGlass = Color(0xFF161D26).copy(alpha = 0.82f),
            menuGlass = Color(0xFF202A36).copy(alpha = 0.96f),
            cardCornerRadius = 14.dp,
            buttonCornerRadius = 10.dp,
            isTranslucent = true,
          ),
      )
  }
}

@Composable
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
