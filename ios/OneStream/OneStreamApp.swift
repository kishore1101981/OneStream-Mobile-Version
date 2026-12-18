import Combine
import SwiftUI

@MainActor
final class OneStreamViewModel: ObservableObject {
  @Published var serverInput: String = OneStreamDefaults.getLastServer()
  @Published var savedServers: [String] = OneStreamDefaults.getSavedServers()
  @Published var isConnected: Bool = false
  @Published var isCheckingConnection: Bool = false
  @Published var isVpnConnected: Bool = false
  @Published var activeWorkspaceURL: String? = nil
  @Published var statusBanner: StatusBanner? = nil
  @Published var showCiscoInstallAlert: Bool = false
  @Published var showThemePicker: Bool = false
  @Published var activeTheme: OneStreamThemeStyle =
    OneStreamDefaults.getSavedThemeStyle().flatMap(OneStreamThemeStyle.init(rawValue:))
      ?? .iosLiquidGlass

  private var pendingConnectAfterVPN = false
  private let vpnMonitor = VpnMonitor()
  private var cancellables = Set<AnyCancellable>()

  init() {
    isVpnConnected = vpnMonitor.isVpnConnected
    vpnMonitor.$isVpnConnected
      .receive(on: DispatchQueue.main)
      .sink { [weak self] active in
        guard let self else { return }
        self.isVpnConnected = active
        if active && self.pendingConnectAfterVPN && !self.isConnected && !self.isCheckingConnection {
          self.performServerConnect()
        }
      }
      .store(in: &cancellables)
  }

  func onAppBecomeActive() {
    vpnMonitor.refresh()
    if isVpnConnected && pendingConnectAfterVPN && !isConnected && !isCheckingConnection {
      performServerConnect()
    } else if isVpnConnected && statusBanner?.kind == .error {
      statusBanner = nil
    }
  }

  func setTheme(_ theme: OneStreamThemeStyle) {
    activeTheme = theme
    OneStreamDefaults.saveThemeStyle(theme.rawValue)
  }

  func onServerAddressEdited() {
    if isConnected {
      isConnected = false
    }
  }

  func selectSavedServer(_ url: String) {
    if url != serverInput {
      serverInput = url
      isConnected = false
    }
  }

  func handleConnectTap() {
    vpnMonitor.refresh()
    guard VpnMonitor.detectActiveVpnTunnel() else {
      if VpnMonitor.isCiscoInstalled() {
        pendingConnectAfterVPN = true
        statusBanner = StatusBanner(
          message: "Cisco Secure Client VPN is not connected. Launching VPN client…",
          kind: .error
        )
        VpnMonitor.openCiscoToConnect()
      } else {
        pendingConnectAfterVPN = false
        showCiscoInstallAlert = true
        statusBanner = StatusBanner(message: "Cisco Secure Client Required", kind: .error)
      }
      return
    }
    performServerConnect()
  }

  func handleLogonTap() {
    vpnMonitor.refresh()
    guard isConnected else {
      statusBanner = StatusBanner(
        message: "Connect to a server first or enter a valid Server Address",
        kind: .error
      )
      return
    }
    guard VpnMonitor.detectActiveVpnTunnel() else {
      handleConnectTap()
      return
    }
    activeWorkspaceURL = OneStreamDefaults.normalizeServerURL(serverInput)
  }

  func handleDisconnectOrLogoffTap() {
    pendingConnectAfterVPN = false
    activeWorkspaceURL = nil
    isConnected = false
    VpnMonitor.disconnectCiscoIfActive()
    statusBanner = StatusBanner(message: "Disconnected and cleared workspace session", kind: .neutral)
  }

  private func performServerConnect() {
    pendingConnectAfterVPN = false
    let normalized = OneStreamDefaults.normalizeServerURL(serverInput)
    isCheckingConnection = true
    statusBanner = StatusBanner(message: "Checking server reachability…", kind: .neutral)

    Task {
      let result = await ServerReachabilityChecker.check(targetURL: normalized)
      isCheckingConnection = false
      switch result {
      case .success(let reachableURL, _):
        OneStreamDefaults.saveServer(serverInput.isEmpty ? OneStreamDefaults.defaultServerURL : serverInput)
        savedServers = OneStreamDefaults.getSavedServers()
        isConnected = true
        statusBanner = StatusBanner(message: "Connected to \(reachableURL)", kind: .connected)
      case .failure(let reason):
        isConnected = false
        statusBanner = StatusBanner(message: "Unable to reach server (\(reason))", kind: .error)
      }
    }
  }
}

@main
struct OneStreamApp: App {
  @Environment(\.scenePhase) private var scenePhase
  @StateObject private var viewModel = OneStreamViewModel()

  var body: some Scene {
    WindowGroup {
      AppAmbientBackdrop {
        if let workspaceURL = viewModel.activeWorkspaceURL {
          WorkspaceScreen(
            targetURL: workspaceURL,
            onOpenThemePicker: { viewModel.showThemePicker = true },
            onLogoff: { viewModel.handleDisconnectOrLogoffTap() }
          )
        } else {
          LogonView(viewModel: viewModel)
        }
      }
      .environment(\.oneStreamThemeStyle, viewModel.activeTheme)
      .sheet(isPresented: $viewModel.showThemePicker) {
        ThemePickerSheet(activeTheme: viewModel.activeTheme) { chosen in
          viewModel.setTheme(chosen)
        }
      }
      .onChange(of: scenePhase) { newPhase in
        if newPhase == .active {
          viewModel.onAppBecomeActive()
        }
      }
    }
  }
}
