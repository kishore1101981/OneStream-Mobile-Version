import SwiftUI

enum StatusKind {
  case neutral
  case connected
  case error
}

struct StatusBanner: Equatable {
  let message: String
  let kind: StatusKind
}

struct LogonView: View {
  @Environment(\.colorScheme) private var colorScheme
  @Environment(\.oneStreamThemeStyle) private var themeStyle
  @ObservedObject var viewModel: OneStreamViewModel

  var body: some View {
    let primaryColor = themeStyle.palette(for: colorScheme).primary
    let vpnColor = viewModel.isVpnConnected
      ? (colorScheme == .dark ? OneStreamColors.statusGreenDark : OneStreamColors.statusGreenLight)
      : (colorScheme == .dark ? OneStreamColors.statusRedDark : OneStreamColors.statusRedLight)

    VStack(spacing: 0) {
      OneStreamTopBar {
        HStack(spacing: 6) {
          GlassPill(text: "v\(OneStreamDefaults.appVersionName)")
          Menu {
            Button {
              viewModel.showThemePicker = true
            } label: {
              Label("Theme Style (\(themeStyle.displayName))", systemImage: "paintpalette")
            }
            Divider()
            Text("Version v\(OneStreamDefaults.appVersionName)")
          } label: {
            Image(systemName: "ellipsis")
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
                  .stroke(Color.white.opacity(0.42), lineWidth: 0.9)
              )
          }
        }
      }

      ScrollView {
        VStack(spacing: 16) {
          GlassCard {
            HStack(spacing: 16) {
              OneStreamGlassLogo(size: 56, cornerRadius: 15)
              VStack(alignment: .leading, spacing: 2) {
                Text("OneStream")
                  .font(.title2.weight(.bold))
                Text("Enterprise Mobile")
                  .font(.footnote)
                  .foregroundStyle(.secondary)
              }
              Spacer()
            }
            .padding(.horizontal, 18)
            .padding(.vertical, 14)
          }

          HStack(spacing: 10) {
            Image(systemName: "key.fill")
              .font(.subheadline.weight(.semibold))
            Text(viewModel.isVpnConnected ? "Cisco VPN Connected" : "Cisco VPN Disconnected")
              .font(.subheadline.weight(.semibold))
            Spacer()
          }
          .foregroundColor(vpnColor)
          .padding(.horizontal, 14)
          .padding(.vertical, 12)
          .background(vpnColor.opacity(0.14), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
          .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
              .stroke(vpnColor.opacity(0.38), lineWidth: 1)
          )

          GlassCard {
            VStack(alignment: .leading, spacing: 16) {
              Text("Authentication")
                .font(.headline.weight(.semibold))

              VStack(alignment: .leading, spacing: 6) {
                Text("Server Address")
                  .font(.caption.weight(.medium))
                  .foregroundStyle(.secondary)

                HStack(spacing: 8) {
                  TextField("https://boydcorp.onestreamcloud.com", text: $viewModel.serverInput)
                    .keyboardType(.URL)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .submitLabel(.done)
                    .onChange(of: viewModel.serverInput) { _ in
                      viewModel.onServerAddressEdited()
                    }
                    .onSubmit {
                      viewModel.handleConnectTap()
                    }

                  Menu {
                    if viewModel.savedServers.isEmpty {
                      Text("No saved server addresses")
                    } else {
                      ForEach(viewModel.savedServers, id: \.self) { url in
                        Button(url) {
                          viewModel.selectSavedServer(url)
                        }
                      }
                    }
                  } label: {
                    Image(systemName: "chevron.down.circle.fill")
                      .font(.title3)
                      .foregroundStyle(.secondary)
                  }
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 11)
                .background(
                  Color(.secondarySystemBackground).opacity(0.65),
                  in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                )
                .overlay(
                  RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .stroke(Color(.separator), lineWidth: 1)
                )
              }

              HStack(spacing: 12) {
                Button {
                  viewModel.handleConnectTap()
                } label: {
                  HStack(spacing: 8) {
                    if viewModel.isCheckingConnection {
                      ProgressView()
                        .tint(viewModel.isConnected ? primaryColor : .white)
                    } else {
                      Image(systemName: viewModel.isConnected ? "checkmark.circle.fill" : "link")
                    }
                    Text("Connect")
                      .fontWeight(.semibold)
                  }
                  .frame(maxWidth: .infinity, minHeight: 46)
                  .foregroundColor(viewModel.isConnected ? primaryColor : .white)
                  .background(
                    viewModel.isConnected ? primaryColor.opacity(0.16) : primaryColor,
                    in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                  )
                }
                .disabled(viewModel.isCheckingConnection)

                Button {
                  viewModel.handleDisconnectOrLogoffTap()
                } label: {
                  Text("Disconnect")
                    .fontWeight(.medium)
                    .frame(maxWidth: .infinity, minHeight: 46)
                    .foregroundColor(.primary)
                    .overlay(
                      RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .stroke(Color(.separator), lineWidth: 1)
                    )
                }
                .disabled(!(viewModel.isConnected || viewModel.isVpnConnected) || viewModel.isCheckingConnection)
              }

              HStack(spacing: 12) {
                Button {
                  viewModel.handleLogonTap()
                } label: {
                  HStack(spacing: 8) {
                    Image(systemName: "arrow.right.square")
                    Text("Logon")
                      .fontWeight(.semibold)
                  }
                  .frame(maxWidth: .infinity, minHeight: 46)
                  .foregroundColor(
                    (viewModel.isConnected && !viewModel.isCheckingConnection)
                      ? .white
                      : Color.primary.opacity(0.38)
                  )
                  .background(
                    (viewModel.isConnected && !viewModel.isCheckingConnection)
                      ? primaryColor
                      : Color.primary.opacity(0.12),
                    in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                  )
                }
                .disabled(!viewModel.isConnected || viewModel.isCheckingConnection)

                Button {
                  viewModel.handleDisconnectOrLogoffTap()
                } label: {
                  Text("Logoff")
                    .fontWeight(.medium)
                    .frame(maxWidth: .infinity, minHeight: 46)
                    .foregroundColor(.primary)
                    .overlay(
                      RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .stroke(Color(.separator), lineWidth: 1)
                    )
                }
                .disabled(viewModel.isCheckingConnection)
              }

              if let banner = viewModel.statusBanner {
                let bannerColor: Color = {
                  switch banner.kind {
                  case .connected:
                    return colorScheme == .dark ? OneStreamColors.statusGreenDark : OneStreamColors.statusGreenLight
                  case .error:
                    return colorScheme == .dark ? OneStreamColors.statusRedDark : OneStreamColors.statusRedLight
                  case .neutral:
                    return .secondary
                  }
                }()

                HStack(spacing: 8) {
                  Image(
                    systemName: banner.kind == .connected
                      ? "checkmark.circle.fill"
                      : (banner.kind == .error ? "exclamationmark.circle.fill" : "info.circle.fill")
                  )
                  Text(banner.message)
                    .font(.caption.weight(.medium))
                  Spacer()
                }
                .foregroundColor(bannerColor)
                .padding(.horizontal, 12)
                .padding(.vertical, 10)
                .background(bannerColor.opacity(0.12), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                .overlay(
                  RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .stroke(bannerColor.opacity(0.35), lineWidth: 1)
                )
              }
            }
            .padding(20)
          }
        }
        .frame(maxWidth: 520)
        .padding(.horizontal, 20)
        .padding(.vertical, 24)
      }
    }
    .alert("Cisco Secure Client Required", isPresented: $viewModel.showCiscoInstallAlert) {
      Button("Open App Store") {
        UIApplication.shared.open(OneStreamDefaults.ciscoAppStoreURL)
      }
      Button("Cancel", role: .cancel) {}
    } message: {
      Text(
        "OneStream Cloud requires an active Cisco Secure Client VPN connection. Please install Cisco Secure Client from the App Store and connect before signing in."
      )
    }
  }
}
