import CFNetwork
import Foundation
import Network
import UIKit

enum OneStreamDefaults {
  static let defaultServerURL = "https://boydcorp.onestreamcloud.com"
  static let ciscoConnectURL = URL(string: "anyconnect://")!
  static let ciscoDisconnectURL = URL(string: "anyconnect://disconnect")!
  static let ciscoAppStoreURL = URL(
    string: "https://apps.apple.com/app/cisco-secure-client/id1135064690"
  )!
  static let githubLatestReleaseURL = URL(
    string: "https://api.github.com/repos/kishore1101981/OneStream-Mobile-Version/releases/latest"
  )!

  private static let savedServersKey = "onestream_saved_servers"
  private static let lastServerKey = "onestream_last_server"
  private static let themeStyleKey = "onestream_theme_style"

  static var appVersionName: String {
    (Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String) ?? "1.0.55"
  }

  static func normalizeServerURL(_ rawInput: String) -> String {
    let trimmed = rawInput.trimmingCharacters(in: .whitespacesAndNewlines)
    let base = trimmed.isEmpty ? defaultServerURL : trimmed
    let withScheme: String
    if base.lowercased().hasPrefix("https://") || base.lowercased().hasPrefix("http://") {
      withScheme = base
    } else {
      withScheme = "https://\(base)"
    }

    var clean = withScheme.trimmingCharacters(in: CharacterSet(charactersIn: "/"))
    let lower = clean.lowercased()
    if lower.hasSuffix("/onestreamweb") {
      clean = String(clean.dropLast("/onestreamweb".count)) + "/applications"
    } else if let range = clean.range(of: "/onestreamweb/", options: .caseInsensitive) {
      clean.replaceSubrange(range, with: "/applications/")
    } else if !lower.hasSuffix("/applications") {
      clean += "/applications"
    }
    return clean
  }

  static func getSavedServers() -> [String] {
    let stored = UserDefaults.standard.stringArray(forKey: savedServersKey) ?? []
    return stored.isEmpty ? [defaultServerURL] : stored.sorted()
  }

  static func getLastServer() -> String {
    UserDefaults.standard.string(forKey: lastServerKey) ?? defaultServerURL
  }

  static func saveServer(_ rawInput: String) {
    let clean = rawInput.trimmingCharacters(in: .whitespacesAndNewlines)
      .trimmingCharacters(in: CharacterSet(charactersIn: "/"))
    var existing = Set(UserDefaults.standard.stringArray(forKey: savedServersKey) ?? [])
    if !clean.isEmpty {
      existing.insert(clean)
    }
    UserDefaults.standard.set(Array(existing).sorted(), forKey: savedServersKey)
    UserDefaults.standard.set(clean.isEmpty ? defaultServerURL : clean, forKey: lastServerKey)
  }

  static func getSavedThemeStyle() -> String? {
    UserDefaults.standard.string(forKey: themeStyleKey)
  }

  static func saveThemeStyle(_ rawValue: String) {
    UserDefaults.standard.set(rawValue, forKey: themeStyleKey)
  }
}

@MainActor
final class VpnMonitor: ObservableObject {
  @Published private(set) var isVpnConnected: Bool = false

  private let pathMonitor = NWPathMonitor()
  private let queue = DispatchQueue(label: "com.boydcorp.onestream.vpnmonitor")

  init() {
    refresh()
    pathMonitor.pathUpdateHandler = { [weak self] _ in
      Task { @MainActor in
        self?.refresh()
      }
    }
    pathMonitor.start(queue: queue)
  }

  deinit {
    pathMonitor.cancel()
  }

  func refresh() {
    isVpnConnected = Self.detectActiveVpnTunnel()
  }

  static func detectActiveVpnTunnel() -> Bool {
    guard
      let cfDict = CFNetworkCopySystemProxySettings()?.takeRetainedValue() as? [String: Any],
      let scoped = cfDict["__SCOPED__"] as? [String: Any]
    else {
      return false
    }
    let prefixes = ["tap", "tun", "ppp", "ipsec", "utun"]
    return scoped.keys.contains { key in
      let lower = key.lowercased()
      return prefixes.contains { lower.hasPrefix($0) }
    }
  }

  static func isCiscoInstalled() -> Bool {
    UIApplication.shared.canOpenURL(OneStreamDefaults.ciscoConnectURL)
  }

  static func openCiscoToConnect() {
    if isCiscoInstalled() {
      UIApplication.shared.open(OneStreamDefaults.ciscoConnectURL)
    } else {
      UIApplication.shared.open(OneStreamDefaults.ciscoAppStoreURL)
    }
  }

  static func disconnectCiscoIfActive() {
    guard detectActiveVpnTunnel() else { return }
    if UIApplication.shared.canOpenURL(OneStreamDefaults.ciscoDisconnectURL) {
      UIApplication.shared.open(OneStreamDefaults.ciscoDisconnectURL)
    }
  }
}

enum ReachabilityResult {
  case success(normalizedURL: String, statusCode: Int)
  case failure(reason: String)
}

enum ServerReachabilityChecker {
  static func check(targetURL: String) async -> ReachabilityResult {
    guard let url = URL(string: targetURL) else {
      return .failure(reason: "Invalid server URL")
    }
    var request = URLRequest(url: url)
    request.httpMethod = "GET"
    request.timeoutInterval = 10
    request.setValue(
      "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1",
      forHTTPHeaderField: "User-Agent"
    )
    do {
      let (_, response) = try await URLSession.shared.data(for: request)
      let code = (response as? HTTPURLResponse)?.statusCode ?? 200
      if (200...499).contains(code) {
        // Pre-warm Microsoft Entra DNS lookup alongside VPN connection check
        Task.detached(priority: .utility) {
          if let entraURL = URL(string: "https://login.microsoftonline.com") {
            var head = URLRequest(url: entraURL)
            head.httpMethod = "HEAD"
            head.timeoutInterval = 5
            _ = try? await URLSession.shared.data(for: head)
          }
        }
        return .success(normalizedURL: targetURL, statusCode: code)
      }
      return .failure(reason: "HTTP \(code)")
    } catch {
      return .failure(reason: error.localizedDescription)
    }
  }
}
