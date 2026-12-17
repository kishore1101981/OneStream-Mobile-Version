import SwiftUI

enum OneStreamColors {
  static let charcoalHeader = Color(red: 45 / 255, green: 48 / 255, blue: 51 / 255)
  static let corporateBlue = Color(red: 0 / 255, green: 85 / 255, blue: 150 / 255)
  static let darkCorporateBlue = Color(red: 25 / 255, green: 103 / 255, blue: 168 / 255)
  static let statusGreenLight = Color(red: 21 / 255, green: 128 / 255, blue: 61 / 255)
  static let statusGreenDark = Color(red: 74 / 255, green: 222 / 255, blue: 128 / 255)
  static let statusRedLight = Color(red: 220 / 255, green: 38 / 255, blue: 38 / 255)
  static let statusRedDark = Color(red: 248 / 255, green: 113 / 255, blue: 113 / 255)
}

struct AppAmbientBackdrop<Content: View>: View {
  @Environment(\.colorScheme) private var colorScheme
  let content: () -> Content

  init(@ViewBuilder content: @escaping () -> Content) {
    self.content = content
  }

  var body: some View {
    ZStack {
      LinearGradient(
        colors: colorScheme == .dark
          ? [
            Color(red: 23 / 255, green: 25 / 255, blue: 27 / 255),
            Color(red: 34 / 255, green: 37 / 255, blue: 40 / 255),
            Color(red: 26 / 255, green: 28 / 255, blue: 30 / 255),
          ]
          : [
            Color(red: 243 / 255, green: 244 / 255, blue: 246 / 255),
            Color.white,
            Color(red: 235 / 255, green: 238 / 255, blue: 242 / 255),
          ],
        startPoint: .top,
        endPoint: .bottom
      )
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
  var cornerRadius: CGFloat = 20
  let content: () -> Content

  init(cornerRadius: CGFloat = 20, @ViewBuilder content: @escaping () -> Content) {
    self.cornerRadius = cornerRadius
    self.content = content
  }

  var body: some View {
    VStack(spacing: 0) {
      content()
    }
    .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
    .overlay(
      RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
        .stroke(
          LinearGradient(
            colors: colorScheme == .dark
              ? [Color.white.opacity(0.30), Color.white.opacity(0.09)]
              : [Color.white, Color.gray.opacity(0.28)],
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
      .background(OneStreamColors.charcoalHeader.opacity(0.94))

      Divider()
        .background(Color.white.opacity(0.16))
    }
  }
}
