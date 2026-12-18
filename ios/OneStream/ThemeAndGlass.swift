import SwiftUI

enum OneStreamThemeStyle: String, CaseIterable, Identifiable {
  case iosLiquidGlass = "IOS_LIQUID_GLASS"
  case iosSierraBlue = "IOS_SIERRA_BLUE"
  case iosTitanium = "IOS_TITANIUM"
  case iosMidnight = "IOS_MIDNIGHT"
  case iosDesertGold = "IOS_DESERT_GOLD"
  case iosClassicCharcoal = "IOS_CLASSIC_CHARCOAL"

  var id: String { rawValue }

  var displayName: String {
    switch self {
    case .iosLiquidGlass: return "iOS Liquid Glass"
    case .iosSierraBlue: return "iOS Sierra Blue"
    case .iosTitanium: return "iOS Natural Titanium"
    case .iosMidnight: return "iOS Midnight"
    case .iosDesertGold: return "iOS Desert Titanium"
    case .iosClassicCharcoal: return "iOS Charcoal Classic"
    }
  }

  var subtitle: String {
    switch self {
    case .iosLiquidGlass: return "Translucent frosted glass & system blue"
    case .iosSierraBlue: return "Soft alpine sky frost & serene slate"
    case .iosTitanium: return "Brushed silver titanium & neutral frost"
    case .iosMidnight: return "Deep obsidian navy & indigo glass"
    case .iosDesertGold: return "Warm champagne frost & bronze accents"
    case .iosClassicCharcoal: return "OneStream charcoal bar & glass cards"
    }
  }

  func palette(for colorScheme: ColorScheme) -> ThemePalette {
    let isDark = colorScheme == .dark
    switch self {
    case .iosLiquidGlass:
      return isDark
        ? ThemePalette(
          primary: Color(red: 10 / 255, green: 132 / 255, blue: 255 / 255),
          backdropStart: Color(red: 7 / 255, green: 13 / 255, blue: 31 / 255),
          backdropMid: Color(red: 13 / 255, green: 27 / 255, blue: 56 / 255),
          backdropEnd: Color(red: 17 / 255, green: 26 / 255, blue: 46 / 255),
          glowPrimary: Color(red: 10 / 255, green: 132 / 255, blue: 255 / 255).opacity(0.28),
          glowSecondary: Color(red: 56 / 255, green: 189 / 255, blue: 248 / 255).opacity(0.18),
          topBar: Color(red: 14 / 255, green: 23 / 255, blue: 42 / 255).opacity(0.76),
          borderTop: Color.white.opacity(0.42),
          borderBottom: Color.white.opacity(0.10),
          cornerRadius: 24
        )
        : ThemePalette(
          primary: Color(red: 0 / 255, green: 122 / 255, blue: 255 / 255),
          backdropStart: Color(red: 220 / 255, green: 235 / 255, blue: 255 / 255),
          backdropMid: Color(red: 238 / 255, green: 245 / 255, blue: 255 / 255),
          backdropEnd: Color(red: 226 / 255, green: 236 / 255, blue: 252 / 255),
          glowPrimary: Color(red: 0 / 255, green: 122 / 255, blue: 255 / 255).opacity(0.18),
          glowSecondary: Color(red: 56 / 255, green: 189 / 255, blue: 248 / 255).opacity(0.18),
          topBar: Color(red: 20 / 255, green: 33 / 255, blue: 61 / 255).opacity(0.84),
          borderTop: Color.white.opacity(0.95),
          borderBottom: Color(red: 147 / 255, green: 197 / 255, blue: 253 / 255).opacity(0.45),
          cornerRadius: 24
        )

    case .iosSierraBlue:
      return isDark
        ? ThemePalette(
          primary: Color(red: 124 / 255, green: 180 / 255, blue: 222 / 255),
          backdropStart: Color(red: 10 / 255, green: 20 / 255, blue: 30 / 255),
          backdropMid: Color(red: 20 / 255, green: 36 / 255, blue: 52 / 255),
          backdropEnd: Color(red: 14 / 255, green: 27 / 255, blue: 40 / 255),
          glowPrimary: Color(red: 124 / 255, green: 180 / 255, blue: 222 / 255).opacity(0.22),
          glowSecondary: Color(red: 74 / 255, green: 124 / 255, blue: 164 / 255).opacity(0.20),
          topBar: Color(red: 18 / 255, green: 35 / 255, blue: 51 / 255).opacity(0.84),
          borderTop: Color(red: 203 / 255, green: 226 / 255, blue: 243 / 255).opacity(0.40),
          borderBottom: Color.white.opacity(0.10),
          cornerRadius: 24
        )
        : ThemePalette(
          primary: Color(red: 59 / 255, green: 116 / 255, blue: 160 / 255),
          backdropStart: Color(red: 214 / 255, green: 230 / 255, blue: 242 / 255),
          backdropMid: Color(red: 239 / 255, green: 245 / 255, blue: 250 / 255),
          backdropEnd: Color(red: 225 / 255, green: 236 / 255, blue: 245 / 255),
          glowPrimary: Color(red: 105 / 255, green: 148 / 255, blue: 181 / 255).opacity(0.22),
          glowSecondary: Color(red: 167 / 255, green: 199 / 255, blue: 224 / 255).opacity(0.24),
          topBar: Color(red: 29 / 255, green: 53 / 255, blue: 74 / 255).opacity(0.86),
          borderTop: Color.white.opacity(0.95),
          borderBottom: Color(red: 167 / 255, green: 199 / 255, blue: 224 / 255).opacity(0.52),
          cornerRadius: 24
        )

    case .iosTitanium:
      return isDark
        ? ThemePalette(
          primary: Color(red: 194 / 255, green: 198 / 255, blue: 206 / 255),
          backdropStart: Color(red: 16 / 255, green: 17 / 255, blue: 20 / 255),
          backdropMid: Color(red: 28 / 255, green: 30 / 255, blue: 35 / 255),
          backdropEnd: Color(red: 20 / 255, green: 21 / 255, blue: 25 / 255),
          glowPrimary: Color(red: 158 / 255, green: 163 / 255, blue: 174 / 255).opacity(0.16),
          glowSecondary: Color(red: 107 / 255, green: 112 / 255, blue: 123 / 255).opacity(0.16),
          topBar: Color(red: 28 / 255, green: 30 / 255, blue: 36 / 255).opacity(0.86),
          borderTop: Color.white.opacity(0.36),
          borderBottom: Color.white.opacity(0.08),
          cornerRadius: 24
        )
        : ThemePalette(
          primary: Color(red: 82 / 255, green: 88 / 255, blue: 102 / 255),
          backdropStart: Color(red: 225 / 255, green: 225 / 255, blue: 227 / 255),
          backdropMid: Color(red: 242 / 255, green: 242 / 255, blue: 244 / 255),
          backdropEnd: Color(red: 232 / 255, green: 232 / 255, blue: 234 / 255),
          glowPrimary: Color(red: 142 / 255, green: 146 / 255, blue: 155 / 255).opacity(0.16),
          glowSecondary: Color(red: 210 / 255, green: 211 / 255, blue: 214 / 255).opacity(0.24),
          topBar: Color(red: 44 / 255, green: 46 / 255, blue: 51 / 255).opacity(0.88),
          borderTop: Color.white,
          borderBottom: Color(red: 189 / 255, green: 192 / 255, blue: 199 / 255).opacity(0.55),
          cornerRadius: 24
        )

    case .iosMidnight:
      return isDark
        ? ThemePalette(
          primary: Color(red: 129 / 255, green: 140 / 255, blue: 248 / 255),
          backdropStart: Color(red: 3 / 255, green: 4 / 255, blue: 10 / 255),
          backdropMid: Color(red: 13 / 255, green: 17 / 255, blue: 40 / 255),
          backdropEnd: Color(red: 8 / 255, green: 11 / 255, blue: 26 / 255),
          glowPrimary: Color(red: 99 / 255, green: 102 / 255, blue: 241 / 255).opacity(0.28),
          glowSecondary: Color(red: 56 / 255, green: 189 / 255, blue: 248 / 255).opacity(0.14),
          topBar: Color(red: 10 / 255, green: 13 / 255, blue: 30 / 255).opacity(0.84),
          borderTop: Color(red: 165 / 255, green: 180 / 255, blue: 252 / 255).opacity(0.38),
          borderBottom: Color.white.opacity(0.08),
          cornerRadius: 24
        )
        : ThemePalette(
          primary: Color(red: 79 / 255, green: 70 / 255, blue: 229 / 255),
          backdropStart: Color(red: 221 / 255, green: 224 / 255, blue: 245 / 255),
          backdropMid: Color(red: 240 / 255, green: 241 / 255, blue: 252 / 255),
          backdropEnd: Color(red: 229 / 255, green: 232 / 255, blue: 247 / 255),
          glowPrimary: Color(red: 79 / 255, green: 70 / 255, blue: 229 / 255).opacity(0.16),
          glowSecondary: Color(red: 99 / 255, green: 102 / 255, blue: 241 / 255).opacity(0.14),
          topBar: Color(red: 19 / 255, green: 23 / 255, blue: 46 / 255).opacity(0.88),
          borderTop: Color.white,
          borderBottom: Color(red: 165 / 255, green: 180 / 255, blue: 252 / 255).opacity(0.48),
          cornerRadius: 24
        )

    case .iosDesertGold:
      return isDark
        ? ThemePalette(
          primary: Color(red: 214 / 255, green: 174 / 255, blue: 130 / 255),
          backdropStart: Color(red: 19 / 255, green: 14 / 255, blue: 10 / 255),
          backdropMid: Color(red: 36 / 255, green: 27 / 255, blue: 20 / 255),
          backdropEnd: Color(red: 26 / 255, green: 20 / 255, blue: 15 / 255),
          glowPrimary: Color(red: 214 / 255, green: 174 / 255, blue: 130 / 255).opacity(0.20),
          glowSecondary: Color(red: 156 / 255, green: 114 / 255, blue: 72 / 255).opacity(0.16),
          topBar: Color(red: 34 / 255, green: 26 / 255, blue: 20 / 255).opacity(0.86),
          borderTop: Color(red: 231 / 255, green: 206 / 255, blue: 179 / 255).opacity(0.36),
          borderBottom: Color.white.opacity(0.08),
          cornerRadius: 24
        )
        : ThemePalette(
          primary: Color(red: 156 / 255, green: 114 / 255, blue: 72 / 255),
          backdropStart: Color(red: 236 / 255, green: 224 / 255, blue: 211 / 255),
          backdropMid: Color(red: 248 / 255, green: 242 / 255, blue: 235 / 255),
          backdropEnd: Color(red: 240 / 255, green: 230 / 255, blue: 218 / 255),
          glowPrimary: Color(red: 194 / 255, green: 155 / 255, blue: 112 / 255).opacity(0.22),
          glowSecondary: Color(red: 223 / 255, green: 199 / 255, blue: 174 / 255).opacity(0.26),
          topBar: Color(red: 56 / 255, green: 44 / 255, blue: 34 / 255).opacity(0.88),
          borderTop: Color.white,
          borderBottom: Color(red: 214 / 255, green: 185 / 255, blue: 155 / 255).opacity(0.54),
          cornerRadius: 24
        )

    case .iosClassicCharcoal:
      return isDark
        ? ThemePalette(
          primary: Color(red: 25 / 255, green: 103 / 255, blue: 168 / 255),
          backdropStart: Color(red: 23 / 255, green: 25 / 255, blue: 27 / 255),
          backdropMid: Color(red: 34 / 255, green: 37 / 255, blue: 40 / 255),
          backdropEnd: Color(red: 26 / 255, green: 28 / 255, blue: 30 / 255),
          glowPrimary: Color(red: 214 / 255, green: 158 / 255, blue: 46 / 255).opacity(0.08),
          glowSecondary: Color(red: 156 / 255, green: 163 / 255, blue: 175 / 255).opacity(0.08),
          topBar: Color(red: 45 / 255, green: 48 / 255, blue: 51 / 255).opacity(0.92),
          borderTop: Color.white.opacity(0.30),
          borderBottom: Color.white.opacity(0.09),
          cornerRadius: 20
        )
        : ThemePalette(
          primary: Color(red: 0 / 255, green: 85 / 255, blue: 150 / 255),
          backdropStart: Color(red: 243 / 255, green: 244 / 255, blue: 246 / 255),
          backdropMid: Color.white,
          backdropEnd: Color(red: 235 / 255, green: 238 / 255, blue: 242 / 255),
          glowPrimary: Color(red: 0 / 255, green: 85 / 255, blue: 150 / 255).opacity(0.06),
          glowSecondary: Color(red: 214 / 255, green: 158 / 255, blue: 46 / 255).opacity(0.06),
          topBar: Color(red: 45 / 255, green: 48 / 255, blue: 51 / 255).opacity(0.92),
          borderTop: Color.white,
          borderBottom: Color.gray.opacity(0.35),
          cornerRadius: 20
        )
    }
  }
}

struct ThemePalette {
  let primary: Color
  let backdropStart: Color
  let backdropMid: Color
  let backdropEnd: Color
  let glowPrimary: Color
  let glowSecondary: Color
  let topBar: Color
  let borderTop: Color
  let borderBottom: Color
  let cornerRadius: CGFloat
}

private struct ThemeStyleKey: EnvironmentKey {
  static let defaultValue: OneStreamThemeStyle = .iosLiquidGlass
}

extension EnvironmentValues {
  var oneStreamThemeStyle: OneStreamThemeStyle {
    get { self[ThemeStyleKey.self] }
    set { self[ThemeStyleKey.self] = newValue }
  }
}

enum OneStreamColors {
  static let statusGreenLight = Color(red: 21 / 255, green: 128 / 255, blue: 61 / 255)
  static let statusGreenDark = Color(red: 74 / 255, green: 222 / 255, blue: 128 / 255)
  static let statusRedLight = Color(red: 220 / 255, green: 38 / 255, blue: 38 / 255)
  static let statusRedDark = Color(red: 248 / 255, green: 113 / 255, blue: 113 / 255)
}

struct AppAmbientBackdrop<Content: View>: View {
  @Environment(\.colorScheme) private var colorScheme
  @Environment(\.oneStreamThemeStyle) private var themeStyle
  let content: () -> Content

  init(@ViewBuilder content: @escaping () -> Content) {
    self.content = content
  }

  var body: some View {
    let palette = themeStyle.palette(for: colorScheme)
    ZStack {
      LinearGradient(
        colors: [palette.backdropStart, palette.backdropMid, palette.backdropEnd],
        startPoint: .top,
        endPoint: .bottom
      )
      .ignoresSafeArea()

      GeometryReader { geo in
        Circle()
          .fill(
            RadialGradient(
              colors: [palette.glowPrimary, .clear],
              center: .center,
              startRadius: 0,
              endRadius: max(geo.size.width, geo.size.height) * 0.58
            )
          )
          .frame(
            width: max(geo.size.width, geo.size.height) * 1.1,
            height: max(geo.size.width, geo.size.height) * 1.1
          )
          .position(x: geo.size.width * 0.18, y: geo.size.height * 0.18)

        Circle()
          .fill(
            RadialGradient(
              colors: [palette.glowSecondary, .clear],
              center: .center,
              startRadius: 0,
              endRadius: max(geo.size.width, geo.size.height) * 0.55
            )
          )
          .frame(
            width: max(geo.size.width, geo.size.height) * 1.0,
            height: max(geo.size.width, geo.size.height) * 1.0
          )
          .position(x: geo.size.width * 0.85, y: geo.size.height * 0.80)
      }
      .ignoresSafeArea()

      content()
    }
  }
}

struct OneStreamGlassLogo: View {
  var size: CGFloat = 34
  var cornerRadius: CGFloat = 10

  var body: some View {
    Image("OneStreamLogo")
      .resizable()
      .scaledToFit()
      .frame(width: size, height: size)
      .background(Color.black)
      .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
      .overlay(
        RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
          .stroke(
            LinearGradient(
              colors: [
                Color.white.opacity(0.55),
                Color.white.opacity(0.14),
                Color.white.opacity(0.32),
              ],
              startPoint: .topLeading,
              endPoint: .bottomTrailing
            ),
            lineWidth: 1
          )
      )
  }
}

struct GlassCard<Content: View>: View {
  @Environment(\.colorScheme) private var colorScheme
  @Environment(\.oneStreamThemeStyle) private var themeStyle
  let content: () -> Content

  init(@ViewBuilder content: @escaping () -> Content) {
    self.content = content
  }

  var body: some View {
    let palette = themeStyle.palette(for: colorScheme)
    VStack(spacing: 0) {
      content()
    }
    .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: palette.cornerRadius, style: .continuous))
    .overlay(
      RoundedRectangle(cornerRadius: palette.cornerRadius, style: .continuous)
        .stroke(
          LinearGradient(
            colors: [palette.borderTop, palette.borderBottom],
            startPoint: .top,
            endPoint: .bottom
          ),
          lineWidth: 1
        )
    )
  }
}

struct GlassIconButton: View {
  let systemName: String
  let accessibilityLabel: String
  let action: () -> Void

  var body: some View {
    Button(action: action) {
      Image(systemName: systemName)
        .font(.system(size: 16, weight: .semibold))
        .foregroundColor(.white)
        .frame(width: 36, height: 36)
        .background(
          LinearGradient(
            colors: [Color.white.opacity(0.24), Color.white.opacity(0.08)],
            startPoint: .top,
            endPoint: .bottom
          ),
          in: RoundedRectangle(cornerRadius: 11, style: .continuous)
        )
        .overlay(
          RoundedRectangle(cornerRadius: 11, style: .continuous)
            .stroke(
              LinearGradient(
                colors: [Color.white.opacity(0.52), Color.white.opacity(0.14)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
              ),
              lineWidth: 0.9
            )
        )
    }
    .frame(minWidth: 44, minHeight: 44)
    .accessibilityLabel(accessibilityLabel)
  }
}

struct GlassPill: View {
  let text: String

  var body: some View {
    Text(text)
      .font(.caption2.weight(.semibold))
      .foregroundColor(.white)
      .padding(.horizontal, 10)
      .padding(.vertical, 6)
      .background(
        LinearGradient(
          colors: [Color.white.opacity(0.22), Color.white.opacity(0.08)],
          startPoint: .top,
          endPoint: .bottom
        ),
        in: RoundedRectangle(cornerRadius: 14, style: .continuous)
      )
      .overlay(
        RoundedRectangle(cornerRadius: 14, style: .continuous)
          .stroke(Color.white.opacity(0.38), lineWidth: 0.9)
      )
  }
}

struct OneStreamTopBar<Actions: View>: View {
  @Environment(\.colorScheme) private var colorScheme
  @Environment(\.oneStreamThemeStyle) private var themeStyle
  var subtitle: String? = nil
  var showBackButton: Bool = false
  var onBack: (() -> Void)? = nil
  let actions: () -> Actions

  init(
    subtitle: String? = nil,
    showBackButton: Bool = false,
    onBack: (() -> Void)? = nil,
    @ViewBuilder actions: @escaping () -> Actions
  ) {
    self.subtitle = subtitle
    self.showBackButton = showBackButton
    self.onBack = onBack
    self.actions = actions
  }

  var body: some View {
    let palette = themeStyle.palette(for: colorScheme)
    VStack(spacing: 0) {
      HStack(spacing: 12) {
        if showBackButton, let onBack {
          GlassIconButton(
            systemName: "chevron.left",
            accessibilityLabel: "Close Popup Window",
            action: onBack
          )
        }

        OneStreamGlassLogo(size: 34, cornerRadius: 10)

        VStack(alignment: .leading, spacing: 1) {
          Text("OneStream")
            .font(.system(size: 18, weight: .semibold))
            .foregroundColor(.white)
          if let subtitle, !subtitle.isEmpty {
            Text(subtitle)
              .font(.caption2)
              .foregroundColor(.white.opacity(0.75))
          }
        }

        Spacer()

        actions()
      }
      .padding(.horizontal, 14)
      .padding(.vertical, 10)
      .background(palette.topBar)

      Divider()
        .background(Color.white.opacity(0.16))
    }
  }
}

struct ThemePickerSheet: View {
  @Environment(\.dismiss) private var dismiss
  @Environment(\.colorScheme) private var colorScheme
  let activeTheme: OneStreamThemeStyle
  let onSelect: (OneStreamThemeStyle) -> Void

  var body: some View {
    NavigationStack {
      List(OneStreamThemeStyle.allCases) { style in
        let isSelected = style == activeTheme
        let swatch = style.palette(for: colorScheme)
        Button {
          onSelect(style)
        } label: {
          HStack(spacing: 12) {
            ZStack {
              RoundedRectangle(cornerRadius: 10, style: .continuous)
                .fill(
                  LinearGradient(
                    colors: [swatch.backdropStart, swatch.backdropMid, swatch.backdropEnd],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                  )
                )
                .frame(width: 38, height: 38)
                .overlay(
                  RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .stroke(swatch.borderTop, lineWidth: 1)
                )
              Circle()
                .fill(swatch.primary)
                .frame(width: 14, height: 14)
            }

            VStack(alignment: .leading, spacing: 2) {
              Text(style.displayName)
                .font(.body.weight(.semibold))
                .foregroundStyle(.primary)
              Text(style.subtitle)
                .font(.caption)
                .foregroundStyle(.secondary)
            }

            Spacer()

            if isSelected {
              Image(systemName: "checkmark")
                .font(.body.weight(.semibold))
                .foregroundColor(swatch.primary)
            }
          }
          .padding(.vertical, 4)
        }
      }
      .navigationTitle("Choose iOS Theme")
      .navigationBarTitleDisplayMode(.inline)
      .toolbar {
        ToolbarItem(placement: .confirmationAction) {
          Button("Done") { dismiss() }
        }
      }
    }
  }
}
