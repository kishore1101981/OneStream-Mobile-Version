package com.example

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens

internal data class ChangelogEntry(
  val version: String,
  val buildCode: Int,
  val title: String,
  val changes: List<String>,
)

/** Complete ordered release history (newest always stays at the top). */
internal val OneStreamVersionHistory: List<ChangelogEntry> =
  listOf(
    ChangelogEntry(
      version = "v1.0.87",
      buildCode = 87,
      title = "Keyboard Search Visibility & Accurate VPN Health",
      changes =
        listOf(
          "Fixed duplicate keyboard inset padding on the Logon screen and enabled adjustResize so typing never hides the form behind the keyboard",
          "Auto-collapses the large brand header while the keyboard is open and upgraded the Company search picker to an edge-to-edge resizable dialog",
          "Upgraded VPN detection to distinguish VPN Connected, VPN Issue (suspended or incomplete tunnel), and VPN Disconnected instead of blindly trusting a raw VPN interface",
          "Added live VPN capability/link monitoring, a 900ms DNS settle delay, VPN-bound reachability checks with retry, and clearer VPN error guidance",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.86",
      buildCode = 86,
      title = "Force-Kill & Swipe-Up Reset + Verified Company Presets",
      changes =
        listOf(
          "Swiping OneStream away from Recents now immediately wipes all WebView cookies, storage, caches, and earlier server preferences and terminates the process",
          "Force-killing or cold-launching OneStream resets all earlier connection preferences and session data to a clean fresh state",
          "Trimmed company presets to DNS-verified tenants (Boyd Corporation, Capital One, Logitech, Nasdaq, Toyota) while keeping custom company concatenation and editable Server Address",
          "Added clearer UnknownHost guidance when a tenant host requires corporate VPN DNS or a custom subdomain/URL",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.85",
      buildCode = 85,
      title = "Instant Logoff & Exit to Home Screen",
      changes =
        listOf(
          "Removed the Logoff VPN confirmation dialog so pressing Logoff immediately logs out, exits, and returns straight to the Home screen",
          "Updated Disconnect so it no longer opens a VPN app or VPN Settings—instead disconnecting cleanly, wiping all session memory, and returning to the Home screen",
          "Enhanced clean exit transition so OneStream opens the Android Home launcher before removing the task and clearing process memory",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.84",
      buildCode = 84,
      title = "Worldwide Company Selector & Auto Server URL",
      changes =
        listOf(
          "Added a searchable & keyable Company Name selector featuring global OneStream enterprise presets (Boyd Corporation, Flex, Olam, General Mills, Logitech, EY, Caterpillar, and more)",
          "Automatically concatenates the typed or selected company name into https://<company>.onestreamcloud.com while keeping Server Address editable for custom tenants",
          "Updated the Company Easter Egg tab to match and show logos for worldwide enterprise tenants",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.83",
      buildCode = 83,
      title = "Stateless VPN Handling & Clean Exit to Home",
      changes =
        listOf(
          "Removed all remembered Last Used VPN state and badges so switching between VPN apps never recalls an older VPN",
          "Disconnect and Logoff now open Android VPN Settings whenever multiple VPN apps are installed, targeting whichever VPN is actually connected",
          "Removed automatic VPN relaunch on Activity destroy to prevent accidentally opening a prior VPN client",
          "Updated Exit / Logoff to wipe all WebView cookies, storage, cache, downloads, navigate cleanly to the Home screen, remove from Recents, and terminate the process from memory",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.82",
      buildCode = 82,
      title = "Clean APK Naming & Compact What's New",
      changes =
        listOf(
          "Renamed GitHub APK downloads and release assets from app-debug.apk to onestream.apk (artifact: onestream-apk)",
          "Updated What's New to show only the 3 most recent releases up front",
          "Grouped all earlier releases into a collapsible Previous Versions folder for cleaner browsing",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.81",
      buildCode = 81,
      title = "Chromium Renderer Crash Stability Fix",
      changes =
        listOf(
          "Disabled waived-when-hidden WebView renderer priority and enabled largeHeap + hardware acceleration to prevent Chromium renderer kills (code -1)",
          "Removed offscreen unattached WebView pre-warming that was causing background renderer process terminations",
          "Deferred WebView renderer recovery until the app returns to the foreground and properly wired WebView onPause/onResume lifecycle hooks",
          "Hardened popup close and session teardown to always detach and destroy WebViews asynchronously",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.80",
      buildCode = 80,
      title = "Universal VPN Disconnect & Logoff Check",
      changes =
        listOf(
          "Updated Disconnect to handle all supported enterprise VPN clients (not just Cisco) and fall back to Android VPN Settings for any other VPN provider",
          "Added server-side OneStream web logout before clearing local WebView cookies and exiting",
          "Added a double-check confirmation dialog on Log Off whenever a VPN tunnel is still active so VPN can be disconnected first before exiting the app",
          "Automatically completes exit once the active VPN disconnects",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.79",
      buildCode = 79,
      title = "Zero-Bloat Chime Sound Effects",
      changes =
        listOf(
          "Added distinct synthesized chime sound effects for Login (rising two-note chime) and Logout (descending two-note chime)",
          "Added separate triad chime sound effects for VPN Connected (rising triad) and VPN Disconnected (descending triad)",
          "Generated in pure Kotlin with AudioTrack — adds zero audio files to keep APK size minimal",
          "Automatically respects Silent and Vibrate ringer modes and only plays on real state transitions",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.78",
      buildCode = 78,
      title = "Firebase Cloud Messaging Instant Update Push",
      changes =
        listOf(
          "Connected Firebase Cloud Messaging (project onestream-f9108) using the provided google-services.json",
          "Automatically subscribes devices to the onestream_updates topic so newer release notifications arrive in seconds",
          "Verifies pushed versions against the installed version so devices already up to date aren't alerted unnecessarily",
          "Added an optional FCM push step to GitHub Actions after each release (runs automatically once FIREBASE_SERVICE_ACCOUNT secret is added)",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.77",
      buildCode = 77,
      title = "Faster Background Update Checks",
      changes =
        listOf(
          "Shortened periodic GitHub update checks from 1 hour to 15 minutes (Android's minimum JobScheduler interval) with a 5-minute flex window",
          "Automatically replaces any older 1-hour scheduled job on upgrade",
          "Added automatic reschedule receiver after app updates and device reboots so background checks stay active without reopening the app",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.76",
      buildCode = 76,
      title = "Dedicated Company VPN Tab in Easter Egg",
      changes =
        listOf(
          "Added a new Company VPN tab in the easter egg between Leadership (CEO) and App Developer",
          "When connected to VPN, automatically displays the Boyd logo for Boyd servers or fetches the matching company logo from the connected OneStream server domain",
          "Shows a clear VPN Disconnected status card and selected VPN client name when no VPN tunnel is active",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.75",
      buildCode = 75,
      title = "CEO Easter Egg Fix & Fit-to-Page Workspace",
      changes =
        listOf(
          "Fixed the easter egg so OneStream CEO Tom Shea's portrait and details always appear instead of being replaced by the Boyd logo when VPN is connected",
          "Enabled Fit-to-Page viewport scaling by default inside OneStream so wide screens like Transformation Rules and data grids fit horizontally without vertical text wrapping",
          "Added a Fit to Page toggle in the workspace menu while keeping Microsoft SSO sign-in screens large and readable",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.74",
      buildCode = 74,
      title = "Full-Width Brand Logo Header",
      changes =
        listOf(
          "Expanded the OneStream app logo and title across the horizontal width of the main screen header",
          "Dynamically scales the logo and wordmark for narrow phones, wide phones, and tablets while keeping the three-dot menu cleanly accessible in the top-right corner",
          "Kept sub-screen headers compact so the workspace, VPN page, and update screen retain maximum content height",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.73",
      buildCode = 73,
      title = "Larger Centered Header & Update Notifications",
      changes =
        listOf(
          "Removed the version badge from the top bar and enlarged the centered OneStream logo and app name",
          "Added periodic background update checks using Android JobScheduler",
          "Shows a heads-up notification at the top of the notification bar when a new GitHub release is available — tap it to jump straight to the update screen",
          "Tracks the last notified release so you are only alerted once per new version",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.72",
      buildCode = 72,
      title = "Centered Brand Header with Version Badge",
      changes =
        listOf(
          "Centered the OneStream app icon and title in the top bar with the version badge displayed right beneath the app name",
          "Kept the three-dot ellipses menu pinned neatly on the right side",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.71",
      buildCode = 71,
      title = "Enterprise VPN Page & WebView Crash Fix",
      changes =
        listOf(
          "Fixed Chromium WebView renderer process crash (code -1) by adding onRenderProcessGone handling to the warmup WebView, safe detach-before-destroy teardown, renderer priority policy, and capped auto-recovery",
          "Clicking Connect now opens a dedicated full-screen VPN Connection page listing installed and widely used corporate VPNs (GlobalProtect, Cisco Secure Client, FortiClient, Zscaler, Ivanti/Pulse Secure, Check Point Capsule, OpenVPN Connect, WireGuard, and Tailscale)",
          "Includes direct Connect Without VPN option, Open Android VPN Settings, and automatic Google Play Store redirect when any selected VPN app is not installed",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.70",
      buildCode = 70,
      title = "Universal VPN Flow & Android VPN Settings",
      changes =
        listOf(
          "Connect now checks server reachability first—works automatically for public HTTPS/SSO and any active VPN provider",
          "Added Open Android VPN Settings to the VPN chooser so users can pick any VPN app (GlobalProtect, Cisco, FortiClient, Zscaler, WireGuard, OpenVPN, and more)",
          "Logon now opens the workspace directly once server reachability is verified, without forcing a specific VPN vendor",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.69",
      buildCode = 69,
      title = "Visible Current Version During Updates",
      changes =
        listOf(
          "Kept the current installed version pill visible in the top bar throughout the full-screen update flow",
          "Added explicit Current and New version pills plus a Current → New label inside the live download progress card",
          "Added BuildConfig.VERSION_NAME fallback when reading the installed app version",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.68",
      buildCode = 68,
      title = "GlobalProtect & VPN Client Chooser",
      changes =
        listOf(
          "Added Palo Alto Networks GlobalProtect (com.paloaltonetworks.globalprotect) as an alternative VPN client alongside Cisco Secure Client",
          "Tapping Connect now opens a VPN picker showing both GlobalProtect and Cisco Secure Client with installation status and last-used memory",
          "Auto-resumes server connection once either VPN connects, and opens the right Play Store page if the chosen VPN app is not installed",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.67",
      buildCode = 67,
      title = "Major App Size Optimization",
      changes =
        listOf(
          "Converted all 12 AI developer portrait scenes, the main avatar, CEO portrait, Boyd logo, and glass icon to full-resolution WebP (11.4 MB → 1.3 MB)",
          "Kept 100% original image dimensions, crisp alpha transparency, and all animations untouched",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.66",
      buildCode = 66,
      title = "Developer Shades & Eyewear Collection",
      changes =
        listOf(
          "Updated 8 AI developer portrait scenes with varied sunglasses/shades styles (gold aviators, matte-black wayfarers, round tortoiseshell, blue-mirrored, rimless gradient, geometric acetate, translucent champagne, and brushed-silver navigators)",
          "Kept 4 classic-glasses scenes alongside the unchanged main developer avatar photo",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.65",
      buildCode = 65,
      title = "12 AI Developer Scenes, Bouncy Launch & Cleanup",
      changes =
        listOf(
          "Added 12 face-consistent AI-generated developer portrait scenes that appear at random when tapping the photo",
          "Removed the tap-photo hint text and the refresh icon from the easter egg",
          "Added a bouncy spring entrance animation every time the app opens or resumes",
          "Hardened What's New release note filtering against empty or placeholder entries during upgrades",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.64",
      buildCode = 64,
      title = "Top-Right Easter Egg Icons & Cleaner Photo View",
      changes =
        listOf(
          "Moved Close and Replay controls to vertical icon buttons at the top right so nothing touches the bottom of the screen",
          "Removed the animation style name label displayed above the developer photo",
          "Closing from the developer photo viewer now exits the easter egg straight back to the main window",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.63",
      buildCode = 63,
      title = "Two-Page Easter Egg, Direct Installer & Fixes",
      changes =
        listOf(
          "Separated the easter egg into two dedicated pages: CEO/Boyd Greeting and App Developer, with pinned bottom navigation so Close is always fully visible",
          "Slowed down all 6 random developer photo reveal animations for smoother viewing",
          "Removed empty placeholder bullets under What's New when GitHub release notes are blank",
          "Shows the app installer icon and opens the Android Package Installer directly after the completion flash",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.62",
      buildCode = 62,
      title = "Developer Avatar & Random Photo Animations",
      changes =
        listOf(
          "Added Kishore Kumar Sekar's portrait as a circular avatar icon inside the App Developer card",
          "Tapping the avatar opens the full-size portrait with one of 6 random animations (Elastic Zoom, 3D Card Flip, Swirl Bloom, Drop & Tilt, Iris Unfold, or Glass Rise)",
          "Added a Randomize button inside the viewer to replay with a different animation",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.61",
      buildCode = 61,
      title = "CEO & Boyd Easter Egg + Developer Info",
      changes =
        listOf(
          "Replaced the Matrix easter egg with the upscaled OneStream CEO (Tom Shea) portrait followed by the Apple-style cursive \"hello\" message",
          "When connected to Cisco Secure Client VPN, the triple-tap easter egg showcases the upscaled Boyd logo (\"BOYD TRUSTED INNOVATION\")",
          "Added App Developer Info card featuring Kishore Kumar Sekar and a clickable LinkedIn profile link",
          "Removed unused Matrix font asset to keep the APK compact",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.60",
      buildCode = 60,
      title = "Full Version Information in What's New",
      changes =
        listOf(
          "Added a complete Version Information card inside What's New with Version, Build Code, Package ID, Device OS, Supported Android range, Update Source, and Default Server",
          "Added build badges, version count, and complete release history covering every milestone including v1.0.54 and initial foundation releases",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.59",
      buildCode = 59,
      title = "What's New Menu & Matrix Fix",
      changes =
        listOf(
          "Added What's New release history under the three-dot (⋮) menu on both Logon and Workspace screens, with the newest update at the top",
          "Unified changelog data across the What's New dialog and the full-screen Upgrade page",
          "Fixed a crash in the Matrix easter egg by pre-measuring glyphs once and bounds-checking draw coordinates for smoother 60fps rain",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.58",
      buildCode = 58,
      title = "Matrix Easter Egg & Rich Release Notes",
      changes =
        listOf(
          "Added a hidden easter egg: tap the OneStream logo or title 3 times to launch white falling Matrix system text in Share Tech Mono",
          "Matrix rain fades into an Apple-style cursive \"hello\" greeting written left-to-right in pure white with a Replay button",
          "Populated the upgrade screen's What's New card with version highlights alongside live GitHub release notes",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.57",
      buildCode = 57,
      title = "Google Spiral Ring & Installer Chooser",
      changes =
        listOf(
          "Added a rotating Google-themed 4-color gradient spiral bar ring and matching gradient linear progress bar on the update screen",
          "Added a full-screen flash celebration animation with expanding ripple rings when the update download completes",
          "Switched post-download flow to a Ready to Install state with a Choose Installer & Install button that opens the Android Package Installer selector",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.56",
      buildCode = 56,
      title = "Full Black & White Concept",
      changes =
        listOf(
          "Removed the multi-theme picker and moved to a pure black-and-white OneStream desktop-inspired design",
          "Added charcoal top bar, dark sub-bar with VPN indicator, crisp white canvas, bordered Server Address input with square \"…\" selector, and monochrome buttons",
          "Upgraded update checking to full semver comparison with cache-busting and live GitHub release metadata (notes, date, APK size)",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.55",
      buildCode = 55,
      title = "Startup Error Fix & Companion iOS Project",
      changes =
        listOf(
          "Deferred WebView CookieManager initialization to eliminate the Chromium variations seed startup error",
          "Added a companion SwiftUI iOS project in ios/ with macOS build workflow",
          "Added curated iOS-inspired themes (later unified into the black-and-white desktop concept in v1.0.56)",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.54",
      buildCode = 54,
      title = "OneStream Charcoal Header Styling",
      changes =
        listOf(
          "Adopted the OneStream desktop charcoal header styling (#2D3033) for sharper brand alignment",
          "Streamlined the top bar layout with centered logo alignment and cleaner spacing",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.53",
      buildCode = 53,
      title = "Auto VPN Disconnect on Exit",
      changes =
        listOf(
          "Wired Cisco Secure Client disconnect (anyconnect://disconnect) into Disconnect, Logoff, and app exit/back actions",
          "Added manifest intent query for the anyconnect scheme for reliable Android 11+ handoff",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.52",
      buildCode = 52,
      title = "Centered Glass Launcher Icon",
      changes =
        listOf(
          "Fixed adaptive launcher icon centering with properly padded glass OneStream artwork across all density buckets",
          "Centered the glass OneStream S emblem in the update experience",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.51",
      buildCode = 51,
      title = "VPN DNS Pre-Warm & SSO Auto-Retry",
      changes =
        listOf(
          "Pre-warms Microsoft SSO DNS (login.microsoftonline.com) when verifying server reachability",
          "Discards failed warmup WebViews and auto-retries transient DNS/connect timeouts after VPN activation",
          "Added one-tap Connect auto-resume when returning from Cisco Secure Client",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.50",
      buildCode = 50,
      title = "Workspace WebView & Multi-Window Support",
      changes =
        listOf(
          "Full-featured OneStream Cloud WebView with Mobile/Desktop mode switch, reload, and progress bar",
          "Multi-window popup stack support, native alert/confirm/prompt dialogs, file chooser, and document download handler",
          "Persistent saved server addresses dropdown with automatic URL normalization to /applications",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.0",
      buildCode = 1,
      title = "Initial OneStream Mobile Release",
      changes =
        listOf(
          "Core Android Jetpack Compose client targeting OneStream Cloud (boydcorp.onestreamcloud.com)",
          "Mandatory Cisco Secure Client VPN check with Play Store prompt when not installed",
          "Automated GitHub Releases APK update checker and in-app downloader with FileProvider install handoff",
        ),
    ),
  )

@Composable
internal fun WhatsNewDialog(
  installedVersion: String,
  onDismiss: () -> Unit,
) {
  val mono = LocalMonoTokens.current
  val primary = MaterialTheme.colorScheme.primary
  val onPrimary = MaterialTheme.colorScheme.onPrimary
  val cardShape = RoundedCornerShape(mono.cardCornerRadius)
  val pillShape = RoundedCornerShape(mono.controlCornerRadius)
  val recentReleases = remember { OneStreamVersionHistory.take(3) }
  val previousReleases = remember { OneStreamVersionHistory.drop(3) }
  var showPreviousVersions by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = mono.cardSurface,
    shape = RoundedCornerShape(8.dp),
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.whats_new_dialog_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.whats_new_dialog_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Box(
          modifier =
            Modifier.clip(pillShape)
              .background(mono.cardMutedSurface)
              .border(1.dp, mono.border, pillShape)
              .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
          Text(
            text = "v$installedVersion",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    },
    text = {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp).testTag("whats_new_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Complete Version & Build Information card at the very top
        item(key = "version_info_card") {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(cardShape)
                .background(mono.cardMutedSurface)
                .border(width = 1.dp, color = mono.border, shape = cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = stringResource(R.string.whats_new_version_info_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.whats_new_version_count, OneStreamVersionHistory.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            HorizontalDivider(color = mono.borderSubtle)
            VersionInfoRow(
              label = stringResource(R.string.whats_new_info_version),
              value = "v$installedVersion",
            )
            VersionInfoRow(
              label = stringResource(R.string.whats_new_info_build),
              value = BuildConfig.VERSION_CODE.toString(),
            )
            VersionInfoRow(
              label = stringResource(R.string.whats_new_info_package),
              value = BuildConfig.APPLICATION_ID,
            )
            VersionInfoRow(
              label = stringResource(R.string.whats_new_info_device_os),
              value =
                stringResource(
                  R.string.whats_new_device_os_value,
                  Build.VERSION.RELEASE ?: "?",
                  Build.VERSION.SDK_INT,
                ),
            )
            VersionInfoRow(
              label = stringResource(R.string.whats_new_info_compat),
              value = stringResource(R.string.whats_new_info_compat_value),
            )
            VersionInfoRow(
              label = stringResource(R.string.whats_new_info_source),
              value = stringResource(R.string.whats_new_info_source_value),
            )
            VersionInfoRow(
              label = stringResource(R.string.whats_new_info_server),
              value = OneStreamDefaults.DEFAULT_SERVER_URL.removePrefix("https://"),
            )
          }
        }

        item(key = "release_history_header") {
          Text(
            text = stringResource(R.string.whats_new_release_history_title),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        itemsIndexed(recentReleases, key = { _, item -> item.version }) { index, entry ->
          ReleaseChangelogCard(
            entry = entry,
            isLatest = index == 0,
            primary = primary,
            onPrimary = onPrimary,
          )
        }

        if (previousReleases.isNotEmpty()) {
          item(key = "previous_versions_folder") {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 52.dp)
                  .clip(cardShape)
                  .background(mono.cardMutedSurface)
                  .border(1.dp, mono.border, cardShape)
                  .clickable { showPreviousVersions = !showPreviousVersions }
                  .padding(horizontal = 14.dp, vertical = 12.dp)
                  .testTag("whats_new_previous_versions_folder"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_folder),
                  contentDescription = null,
                  tint = primary,
                  modifier = Modifier.size(20.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = stringResource(R.string.whats_new_previous_versions_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text =
                      stringResource(
                        R.string.whats_new_previous_versions_count,
                        previousReleases.size,
                      ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Icon(
                imageVector =
                  if (showPreviousVersions) Icons.Filled.KeyboardArrowUp
                  else Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(R.string.whats_new_previous_versions_title),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          if (showPreviousVersions) {
            itemsIndexed(previousReleases, key = { _, item -> "prev_${item.version}" }) { _, entry ->
              ReleaseChangelogCard(
                entry = entry,
                isLatest = false,
                primary = primary,
                onPrimary = onPrimary,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("whats_new_close_button"),
      ) {
        Text(
          text = stringResource(R.string.whats_new_close_btn),
          color = primary,
          fontWeight = FontWeight.SemiBold,
        )
      }
    },
  )
}

@Composable
private fun ReleaseChangelogCard(
  entry: ChangelogEntry,
  isLatest: Boolean,
  primary: androidx.compose.ui.graphics.Color,
  onPrimary: androidx.compose.ui.graphics.Color,
) {
  val mono = LocalMonoTokens.current
  val cardShape = RoundedCornerShape(mono.cardCornerRadius)
  val pillShape = RoundedCornerShape(mono.controlCornerRadius)

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(cardShape)
        .background(if (isLatest) mono.cardMutedSurface else mono.cardSurface)
        .border(
          width = if (isLatest) 1.5.dp else 1.dp,
          color = if (isLatest) primary else mono.borderSubtle,
          shape = cardShape,
        )
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = entry.version,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Box(
          modifier =
            Modifier.clip(pillShape)
              .border(1.dp, mono.border, pillShape)
              .padding(horizontal = 6.dp, vertical = 1.dp),
        ) {
          Text(
            text = stringResource(R.string.whats_new_build_badge, entry.buildCode),
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
          )
        }
      }
      if (isLatest) {
        Box(
          modifier =
            Modifier.clip(pillShape)
              .background(primary)
              .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text(
            text = stringResource(R.string.whats_new_latest_badge),
            color = onPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
          )
        }
      }
    }

    Text(
      text = entry.title,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    HorizontalDivider(color = mono.borderSubtle)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      entry.changes.forEach { change ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier.padding(top = 6.dp)
                .size(4.5.dp)
                .clip(CircleShape)
                .background(primary)
          )
          Text(
            text = change,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun VersionInfoRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.End,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(start = 12.dp),
    )
  }
}
