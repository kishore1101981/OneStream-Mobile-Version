package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens

internal data class ChangelogEntry(
  val version: String,
  val title: String,
  val changes: List<String>,
)

/** Ordered newest-first so the latest update always stays at the top. */
internal val OneStreamVersionHistory: List<ChangelogEntry> =
  listOf(
    ChangelogEntry(
      version = "v1.0.59",
      title = "What's New History & Matrix Fix",
      changes =
        listOf(
          "Added What's New release history under the three-dot (⋮) menu on both Logon and Workspace screens, with the newest update at the top",
          "Unified changelog data across the What's New dialog and the full-screen Upgrade page",
          "Fixed a crash in the Matrix easter egg by pre-measuring glyphs once and bounds-checking draw coordinates for smoother 60fps rain",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.58",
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
      title = "Startup Error Fix & Companion iOS Project",
      changes =
        listOf(
          "Deferred WebView CookieManager initialization to eliminate the Chromium variations seed startup error",
          "Added a companion SwiftUI iOS project in ios/ with macOS build workflow",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.53",
      title = "Auto VPN Disconnect on Exit",
      changes =
        listOf(
          "Wired Cisco Secure Client disconnect (anyconnect://disconnect) into Disconnect, Logoff, and app exit/back actions",
          "Added manifest intent query for the anyconnect scheme for reliable Android 11+ handoff",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.52",
      title = "Centered Glass Launcher Icon",
      changes =
        listOf(
          "Fixed adaptive launcher icon centering with properly padded glass OneStream artwork across all density buckets",
          "Centered the glass OneStream S emblem in the update experience",
        ),
    ),
    ChangelogEntry(
      version = "v1.0.51",
      title = "VPN DNS Pre-Warm & SSO Auto-Retry",
      changes =
        listOf(
          "Pre-warms Microsoft SSO DNS (login.microsoftonline.com) when verifying server reachability",
          "Discards failed warmup WebViews and auto-retries transient DNS/connect timeouts after VPN activation",
          "Added one-tap Connect auto-resume when returning from Cisco Secure Client",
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
        modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).testTag("whats_new_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        itemsIndexed(OneStreamVersionHistory, key = { _, item -> item.version }) { index, entry ->
          val isLatest = index == 0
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
              Text(
                text = entry.version,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
              )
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
