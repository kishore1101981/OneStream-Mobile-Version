import SwiftUI
import WebKit

private let desktopUserAgent =
  "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Safari/605.1.15"

struct WorkspaceScreen: View {
  @Environment(\.colorScheme) private var colorScheme
  @Environment(\.oneStreamThemeStyle) private var themeStyle
  let targetURL: String
  let onOpenThemePicker: () -> Void
  let onLogoff: () -> Void

  @State private var isDesktopMode = false
  @State private var loadProgress: Double = 0.1
  @State private var isPageLoading = true
  @State private var hasCompletedInitialLoad = false
  @State private var loadErrorMessage: String? = nil
  @State private var autoRetryCount = 0
  @State private var reloadTrigger = UUID()
  @State private var popupCount = 1
  @State private var shareFileURL: URL? = nil

  var body: some View {
    VStack(spacing: 0) {
      OneStreamTopBar(
        subtitle: popupCount > 1 ? "Window \(popupCount)" : nil,
        showBackButton: popupCount > 1,
        onBack: { NotificationCenter.default.post(name: .oneStreamClosePopup, object: nil) }
      ) {
        HStack(spacing: 6) {
          GlassIconButton(
            systemName: "rectangle.portrait.and.arrow.right",
            accessibilityLabel: "Logoff",
            action: performLogoff
          )

          Menu {
            Button(action: onOpenThemePicker) {
              Label("Theme Style (\(themeStyle.displayName))", systemImage: "paintpalette")
            }

            Button {
              isDesktopMode.toggle()
              reloadTrigger = UUID()
            } label: {
              Label(
                isDesktopMode ? "Switch to Mobile View" : "Switch to Desktop View",
                systemImage: isDesktopMode ? "iphone" : "desktopcomputer"
              )
            }

            Button {
              autoRetryCount = 0
              loadErrorMessage = nil
              hasCompletedInitialLoad = false
              reloadTrigger = UUID()
            } label: {
              Label("Reload Workspace", systemImage: "arrow.clockwise")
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

      ZStack {
        VStack(spacing: 0) {
          if isPageLoading && hasCompletedInitialLoad {
            ProgressView(value: loadProgress)
              .tint(themeStyle.palette(for: colorScheme).primary)
          }

          OneStreamWKWebViewContainer(
            targetURL: targetURL,
            isDesktopMode: isDesktopMode,
            reloadTrigger: reloadTrigger,
            loadProgress: $loadProgress,
            isPageLoading: $isPageLoading,
            hasCompletedInitialLoad: $hasCompletedInitialLoad,
            loadErrorMessage: $loadErrorMessage,
            autoRetryCount: $autoRetryCount,
            popupCount: $popupCount,
            shareFileURL: $shareFileURL
          )
        }

        if let errorMsg = loadErrorMessage {
          Color(.systemBackground).ignoresSafeArea()
          GlassCard {
            VStack(spacing: 14) {
              Image(systemName: "exclamationmark.triangle.fill")
                .font(.system(size: 40))
                .foregroundColor(.red)
              Text("Unable to load OneStream")
                .font(.headline)
              Text(errorMsg)
                .font(.caption)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
              HStack(spacing: 12) {
                Button("Retry") {
                  autoRetryCount = 0
                  loadErrorMessage = nil
                  hasCompletedInitialLoad = false
                  reloadTrigger = UUID()
                }
                .buttonStyle(.borderedProminent)
                .tint(themeStyle.palette(for: colorScheme).primary)

                Button("Logoff", action: performLogoff)
                  .buttonStyle(.bordered)
              }
            }
            .padding(24)
          }
          .padding(24)
        } else if !hasCompletedInitialLoad {
          Color(.systemBackground).ignoresSafeArea()
          GlassCard {
            VStack(spacing: 16) {
              OneStreamGlassLogo(size: 68, cornerRadius: 18)
              Text("Connecting to OneStream…")
                .font(.headline)
              ProgressView(value: max(loadProgress, 0.15))
                .frame(width: 200)
                .tint(themeStyle.palette(for: colorScheme).primary)
            }
            .padding(28)
          }
          .padding(24)
        }
      }
    }
    .sheet(item: Binding(
      get: { shareFileURL.map(ShareableURL.init) },
      set: { if $0 == nil { shareFileURL = nil } }
    )) { item in
      ShareSheet(activityItems: [item.url])
    }
  }

  private func performLogoff() {
    let dataTypes = WKWebsiteDataStore.allWebsiteDataTypes()
    WKWebsiteDataStore.default().removeData(ofTypes: dataTypes, modifiedSince: .distantPast) {
      onLogoff()
    }
  }
}

private struct ShareableURL: Identifiable {
  let id = UUID()
  let url: URL
}

private struct ShareSheet: UIViewControllerRepresentable {
  let activityItems: [Any]

  func makeUIViewController(context: Context) -> UIActivityViewController {
    UIActivityViewController(activityItems: activityItems, applicationActivities: nil)
  }

  func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}

private extension Notification.Name {
  static let oneStreamClosePopup = Notification.Name("oneStreamClosePopup")
}

private struct OneStreamWKWebViewContainer: UIViewRepresentable {
  let targetURL: String
  let isDesktopMode: Bool
  let reloadTrigger: UUID
  @Binding var loadProgress: Double
  @Binding var isPageLoading: Bool
  @Binding var hasCompletedInitialLoad: Bool
  @Binding var loadErrorMessage: String?
  @Binding var autoRetryCount: Int
  @Binding var popupCount: Int
  @Binding var shareFileURL: URL?

  func makeCoordinator() -> Coordinator {
    Coordinator(parent: self)
  }

  func makeUIView(context: Context) -> UIView {
    let container = UIView()
    let config = WKWebViewConfiguration()
    config.websiteDataStore = .default()
    config.allowsInlineMediaPlayback = true
    config.preferences.javaScriptCanOpenWindowsAutomatically = true

    let webView = WKWebView(frame: .zero, configuration: config)
    webView.navigationDelegate = context.coordinator
    webView.uiDelegate = context.coordinator
    webView.allowsBackForwardNavigationGestures = true
    webView.customUserAgent = isDesktopMode ? desktopUserAgent : nil
    webView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
    webView.frame = container.bounds
    container.addSubview(webView)

    context.coordinator.container = container
    context.coordinator.stack = [webView]
    context.coordinator.observe(webView)

    if let url = URL(string: targetURL) {
      webView.load(URLRequest(url: url))
    }
    return container
  }

  func updateUIView(_ uiView: UIView, context: Context) {
    context.coordinator.parent = self
    guard let top = context.coordinator.stack.last else { return }
    let desiredUA = isDesktopMode ? desktopUserAgent : nil
    if top.customUserAgent != desiredUA {
      context.coordinator.stack.forEach { $0.customUserAgent = desiredUA }
    }
    if context.coordinator.lastReloadTrigger != reloadTrigger {
      context.coordinator.lastReloadTrigger = reloadTrigger
      if top.url == nil, let url = URL(string: targetURL) {
        top.load(URLRequest(url: url))
      } else {
        top.reload()
      }
    }
  }

  final class Coordinator: NSObject, WKNavigationDelegate, WKUIDelegate, WKDownloadDelegate {
    var parent: OneStreamWKWebViewContainer
    weak var container: UIView?
    var stack: [WKWebView] = []
    var lastReloadTrigger: UUID
    private var progressObservation: NSKeyValueObservation?
    private var downloadedDestination: URL?
    private var popupObserver: NSObjectProtocol?

    init(parent: OneStreamWKWebViewContainer) {
      self.parent = parent
      self.lastReloadTrigger = parent.reloadTrigger
      super.init()
      popupObserver = NotificationCenter.default.addObserver(
        forName: .oneStreamClosePopup,
        object: nil,
        queue: .main
      ) { [weak self] _ in
        self?.closeTopPopup()
      }
    }

    deinit {
      progressObservation?.invalidate()
      if let popupObserver {
        NotificationCenter.default.removeObserver(popupObserver)
      }
    }

    func observe(_ webView: WKWebView) {
      progressObservation?.invalidate()
      progressObservation = webView.observe(\.estimatedProgress, options: [.new]) { [weak self] wv, _ in
        Task { @MainActor in
          guard let self, wv === self.stack.last, self.parent.loadErrorMessage == nil else { return }
          self.parent.loadProgress = wv.estimatedProgress
          self.parent.isPageLoading = wv.estimatedProgress < 1.0
          if wv.estimatedProgress >= 0.35 {
            self.parent.hasCompletedInitialLoad = true
          }
        }
      }
    }

    func closeTopPopup() {
      guard stack.count > 1, let top = stack.popLast() else { return }
      top.removeFromSuperview()
      parent.popupCount = stack.count
      if let nextTop = stack.last {
        observe(nextTop)
      }
    }

    func webView(_ webView: WKWebView, didCommit navigation: WKNavigation!) {
      if webView === stack.last && parent.loadErrorMessage == nil {
        parent.hasCompletedInitialLoad = true
      }
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
      if webView === stack.last {
        parent.isPageLoading = false
        parent.loadProgress = 1.0
        if parent.loadErrorMessage == nil {
          parent.autoRetryCount = 0
          parent.hasCompletedInitialLoad = true
        }
      }
    }

    func webView(
      _ webView: WKWebView,
      didFailProvisionalNavigation navigation: WKNavigation!,
      withError error: Error
    ) {
      let nsError = error as NSError
      if nsError.domain == NSURLErrorDomain && nsError.code == NSURLErrorCancelled { return }
      let isTransientDNS = [
        NSURLErrorCannotFindHost,
        NSURLErrorCannotConnectToHost,
        NSURLErrorTimedOut,
        NSURLErrorDNSLookupFailed,
      ].contains(nsError.code)

      if isTransientDNS && parent.autoRetryCount < 3 {
        parent.autoRetryCount += 1
        parent.hasCompletedInitialLoad = false
        parent.loadErrorMessage = nil
        let retryURL = webView.url ?? URL(string: parent.targetURL)
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.65) { [weak webView] in
          guard let retryURL else { return }
          webView?.load(URLRequest(url: retryURL))
        }
        return
      }
      parent.isPageLoading = false
      parent.hasCompletedInitialLoad = true
      parent.loadErrorMessage = error.localizedDescription
    }

    func webView(
      _ webView: WKWebView,
      decidePolicyFor navigationResponse: WKNavigationResponse,
      decisionHandler: @escaping (WKNavigationResponsePolicy) -> Void
    ) {
      if !navigationResponse.canShowMIMEType {
        decisionHandler(.download)
      } else {
        decisionHandler(.allow)
      }
    }

    func webView(
      _ webView: WKWebView,
      navigationResponse: WKNavigationResponse,
      didBecome download: WKDownload
    ) {
      download.delegate = self
    }

    func download(
      _ download: WKDownload,
      decideDestinationUsing response: URLResponse,
      suggestedFilename: String,
      completionHandler: @escaping (URL?) -> Void
    ) {
      let dest = FileManager.default.temporaryDirectory.appendingPathComponent(suggestedFilename)
      try? FileManager.default.removeItem(at: dest)
      downloadedDestination = dest
      completionHandler(dest)
    }

    func downloadDidFinish(_ download: WKDownload) {
      if let dest = downloadedDestination {
        parent.shareFileURL = dest
      }
    }

    func webView(
      _ webView: WKWebView,
      createWebViewWith configuration: WKWebViewConfiguration,
      for navigationAction: WKNavigationAction,
      windowFeatures: WKWindowFeatures
    ) -> WKWebView? {
      guard let container else { return nil }
      let popup = WKWebView(frame: container.bounds, configuration: configuration)
      popup.navigationDelegate = self
      popup.uiDelegate = self
      popup.customUserAgent = parent.isDesktopMode ? desktopUserAgent : nil
      popup.autoresizingMask = [.flexibleWidth, .flexibleHeight]
      container.addSubview(popup)
      stack.append(popup)
      parent.popupCount = stack.count
      observe(popup)
      return popup
    }

    func webViewDidClose(_ webView: WKWebView) {
      if let idx = stack.firstIndex(of: webView), idx > 0 {
        stack.remove(at: idx)
        webView.removeFromSuperview()
        parent.popupCount = stack.count
        if let top = stack.last {
          observe(top)
        }
      }
    }
  }
}
