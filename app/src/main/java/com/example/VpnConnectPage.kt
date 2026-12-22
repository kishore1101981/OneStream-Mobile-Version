package com.example

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens
import com.example.ui.theme.TopBarContent

@Composable
internal fun VpnConnectPage(
  installedVersion: String,
  serverUrl: String,
  isVpnActive: Boolean,
  isCheckingConnection: Boolean,
  lastSelectedClient: VpnClient,
  installedMap: Map<VpnClient, Boolean>,
  statusBanner: StatusBanner?,
  onConnectDirectly: () -> Unit,
  onSelectClient: (VpnClient) -> Unit,
  onOpenVpnSettings: () -> Unit,
  onBack: () -> Unit,
  onBrandTripleTap: () -> Unit = {},
) {
  BackHandler(onBack = onBack)

  val mono = LocalMonoTokens.current
  val controlShape = RoundedCornerShape(mono.controlCornerRadius)

  val installedClients =
    remember(installedMap, lastSelectedClient) {
      VpnClient.entries
        .filter { installedMap[it] == true }
        .sortedByDescending { it == lastSelectedClient }
    }
  val otherClients =
    remember(installedMap) {
      VpnClient.entries.filter { installedMap[it] != true }
    }

  AppAmbientBackdrop(
    modifier = Modifier.fillMaxSize().testTag("vpn_connect_page"),
  ) {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        Column {
          OneStreamTopBar(
            installedVersion = installedVersion,
            subtitle = stringResource(R.string.vpn_page_eyebrow),
            showVersionPill = true,
            onVersionClick = {},
            onBackClick = onBack,
            onBrandTripleTap = onBrandTripleTap,
          )
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(mono.subBar)
                .padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(8.dp)
                    .clip(CircleShape)
                    .background(if (isVpnActive) Color.White else Color.White.copy(alpha = 0.35f))
              )
              Text(
                text =
                  if (isVpnActive) stringResource(R.string.vpn_chip_connected)
                  else stringResource(R.string.vpn_chip_disconnected),
                color = TopBarContent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
              )
            }
            Text(
              text = serverUrl.removePrefix("https://").removePrefix("http://"),
              color = TopBarContent.copy(alpha = 0.65f),
              fontSize = 11.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(start = 12.dp),
            )
          }
          HorizontalDivider(thickness = 1.dp, color = mono.borderSubtle)
        }
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 560.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.vpn_page_title),
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(R.string.vpn_page_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Primary direct/active-VPN connection card
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint =
                    if (isVpnActive) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text =
                    stringResource(
                      if (isVpnActive) R.string.vpn_page_active_ready
                      else R.string.vpn_page_direct_hint
                    ),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              if (statusBanner != null && statusBanner.kind == StatusKind.ERROR) {
                Text(
                  text = statusBanner.message,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onBackground,
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(controlShape)
                      .background(mono.cardMutedSurface)
                      .border(1.dp, MaterialTheme.colorScheme.onBackground, controlShape)
                      .padding(horizontal = 10.dp, vertical = 8.dp),
                )
              }

              if (isVpnActive) {
                Button(
                  onClick = onConnectDirectly,
                  enabled = !isCheckingConnection,
                  shape = controlShape,
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.primary,
                      contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                  elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                  contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                  modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vpn_page_connect_now"),
                ) {
                  if (isCheckingConnection) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(16.dp),
                      strokeWidth = 2.dp,
                      color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                  }
                  Text(stringResource(R.string.vpn_page_connect_to_server), fontWeight = FontWeight.SemiBold)
                }
              } else {
                OutlinedButton(
                  onClick = onConnectDirectly,
                  enabled = !isCheckingConnection,
                  shape = controlShape,
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      containerColor = mono.secondaryButtonBg,
                      contentColor = mono.secondaryButtonContent,
                    ),
                  border = BorderStroke(1.dp, mono.border),
                  contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                  modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vpn_page_connect_direct"),
                ) {
                  if (isCheckingConnection) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(16.dp),
                      strokeWidth = 2.dp,
                      color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                  }
                  Text(stringResource(R.string.vpn_page_connect_direct), fontWeight = FontWeight.Medium)
                }
              }
            }
          }

          // Installed VPN apps floated to the top
          if (installedClients.isNotEmpty()) {
            SectionLabel(stringResource(R.string.vpn_page_section_installed))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              installedClients.forEach { client ->
                VpnClientCard(
                  client = client,
                  isInstalled = true,
                  isLastUsed = client == lastSelectedClient,
                  onClick = { onSelectClient(client) },
                )
              }
            }
          }

          // Universal Android VPN Settings card
          SectionLabel(stringResource(R.string.vpn_page_section_system))
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(controlShape)
                .background(mono.cardSurface)
                .border(1.dp, mono.border, controlShape)
                .clickable(onClick = onOpenVpnSettings)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("vpn_page_system_settings"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(controlShape)
                  .background(mono.secondaryButtonBg)
                  .border(1.dp, mono.border, controlShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = stringResource(R.string.vpn_picker_open_settings),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.vpn_picker_open_settings_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          // Popular enterprise VPNs not yet installed
          if (otherClients.isNotEmpty()) {
            SectionLabel(stringResource(R.string.vpn_page_section_popular))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              otherClients.forEach { client ->
                VpnClientCard(
                  client = client,
                  isInstalled = false,
                  isLastUsed = client == lastSelectedClient,
                  onClick = { onSelectClient(client) },
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun SectionLabel(text: String) {
  Text(
    text = text.uppercase(),
    style =
      MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
      ),
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.padding(top = 4.dp),
  )
}

@Composable
private fun VpnClientCard(
  client: VpnClient,
  isInstalled: Boolean,
  isLastUsed: Boolean,
  onClick: () -> Unit,
) {
  val mono = LocalMonoTokens.current
  val controlShape = RoundedCornerShape(mono.controlCornerRadius)

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 66.dp)
        .clip(controlShape)
        .background(if (isInstalled || isLastUsed) mono.cardMutedSurface else mono.cardSurface)
        .border(
          width = if (isLastUsed) 1.5.dp else 1.dp,
          color = if (isLastUsed) MaterialTheme.colorScheme.onBackground else mono.border,
          shape = controlShape,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 12.dp)
        .testTag("vpn_page_option_${client.name.lowercase()}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(controlShape)
          .background(
            if (isInstalled) MaterialTheme.colorScheme.primary else mono.secondaryButtonBg
          )
          .border(1.dp, mono.border, controlShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        painter = painterResource(id = R.drawable.ic_vpn_key),
        contentDescription = null,
        tint =
          if (isInstalled) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = stringResource(client.labelRes),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = stringResource(client.vendorRes),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Column(
      horizontalAlignment = Alignment.End,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(4.dp))
            .background(
              if (isInstalled) MaterialTheme.colorScheme.primary else Color.Transparent
            )
            .border(1.dp, if (isInstalled) MaterialTheme.colorScheme.primary else mono.border, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
      ) {
        Text(
          text =
            stringResource(
              if (isInstalled) R.string.vpn_picker_open_app else R.string.vpn_page_get_app
            ),
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          color =
            if (isInstalled) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (isLastUsed) {
        Text(
          text = stringResource(R.string.vpn_picker_last_used),
          fontSize = 10.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
