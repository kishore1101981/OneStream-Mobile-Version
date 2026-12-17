# OneStream iOS (SwiftUI)

Companion native iOS project matching the **OneStream** Android app (`https://boydcorp.onestreamcloud.com`).

## Features
- Native **SwiftUI** UI with OneStream's `#2D3033` charcoal header, frosted glass `.ultraThinMaterial` cards, and the glass `S` app icon.
- **Cisco Secure Client** integration (`anyconnect://` connect & `anyconnect://disconnect`) with live tunnel detection (`utun`/`ipsec`) and automatic Connect resume when returning from Cisco.
- **`WKWebView`** workspace with Mobile default + Desktop view toggle, SSO cookie persistence, popup window stack, automatic DNS/connect retry, and file export via the iOS share sheet.

## Build in Xcode (macOS)
1. Install XcodeGen if needed: `brew install xcodegen`
2. Generate the Xcode project:
   ```bash
   cd ios
   xcodegen generate
   open OneStream.xcodeproj
   ```
3. Select your Apple Developer signing team under **Signing & Capabilities** and run on an iPhone/iPad or archive for TestFlight / Enterprise MDM.
