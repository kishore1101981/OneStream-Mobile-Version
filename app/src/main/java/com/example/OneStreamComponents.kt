package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.OneStreamTheme
import com.example.ui.theme.OneStreamThemeStyle
import com.example.ui.theme.StatusGreenDark
import com.example.ui.theme.StatusGreenLight
import com.example.ui.theme.StatusRedDark
import com.example.ui.theme.StatusRedLight

internal enum class StatusKind {
  NEUTRAL,
  CONNECTED,
  ERROR,
}

internal data class StatusBanner(
  val message: String,
  val kind: StatusKind,
)

@Composable
internal fun LogonScreen(
  installedVersion: String,
  activeTheme: OneStreamThemeStyle,
  serverInput: String,
  savedServers: List<String>,
  isConnected: Boolean,
  isCheckingConnection: Boolean,
  isVpnActive: Boolean,
  bypassVpnCheck: Boolean,
  statusBanner: StatusBanner?,
  snackbarHostState: SnackbarHostState,
  onServerInputChange: (String) -> Unit,
  onSelectSavedServer: (String) -> Unit,
  onBypassVpnChange: (Boolean) -> Unit,
  onConnectClick: () -> Unit,
  onDisconnectClick: () -> Unit,
  onLogonClick: () -> Unit,
  onLogoffClick: () -> Unit,
  onVersionClick: () -> Unit,
  onOpenThemePicker: () -> Unit,
) {
  var showSavedServersMenu by remember { mutableStateOf(false) }
  var showMoreMenu by remember { mutableStateOf(false) }
  val isDark = isSystemInDarkTheme()
  val glass = LocalGlassTokens.current
  val buttonShape = RoundedCornerShape(glass.buttonCornerRadius)

  AppAmbientBackdrop {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        OneStreamTopBar(
          installedVersion = installedVersion,
          subtitle = activeTheme.displayName,
          showVersionPill = true,
          onVersionClick = onVersionClick,
          extraActions = {
            Box {
              GlassEllipsesButton(
                onClick = { showMoreMenu = true },
                modifier = Modifier.padding(end = 4.dp).testTag("logon_more_button"),
              )
              DropdownMenu(
                expanded = showMoreMenu,
                onDismissRequest = { showMoreMenu = false },
                containerColor = glass.menuGlass,
              ) {
                DropdownMenuItem(
                  text = {
                    Column {
                      Text(
                        text = stringResource(R.string.menu_theme_style),
                        fontWeight = FontWeight.Medium,
                      )
                      Text(
                        text = activeTheme.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  },
                  leadingIcon = {
                    Icon(
                      painter = painterResource(id = R.drawable.ic_palette),
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                    )
                  },
                  onClick = {
                    showMoreMenu = false
                    onOpenThemePicker()
                  },
                  modifier = Modifier.testTag("theme_menu_item"),
                )
                HorizontalDivider()
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.menu_check_updates, installedVersion)) },
                  leadingIcon = {
                    Icon(
                      painter = painterResource(id = R.drawable.ic_system_update),
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                    )
                  },
                  onClick = {
                    showMoreMenu = false
                    onVersionClick()
                  },
                )
              }
            }
          },
        )
      },
    ) { innerPadding ->
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = glass.cardCornerRadius,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              OneStreamGlassLogo(size = 56.dp, cornerRadius = 15.dp)
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = stringResource(R.string.subtitle_enterprise_client),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          val vpnColor =
            when {
              isVpnActive -> if (isDark) StatusGreenDark else StatusGreenLight
              bypassVpnCheck -> MaterialTheme.colorScheme.primary
              else -> if (isDark) StatusRedDark else StatusRedLight
            }
          val vpnText =
            when {
              isVpnActive -> stringResource(R.string.vpn_chip_connected)
              bypassVpnCheck -> stringResource(R.string.vpn_chip_bypass)
              else -> stringResource(R.string.vpn_chip_disconnected)
            }
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = vpnColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, vpnColor.copy(alpha = 0.38f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_vpn_key),
                contentDescription = null,
                tint = vpnColor,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = vpnText,
                color = vpnColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = glass.cardCornerRadius,
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Text(
                text = stringResource(R.string.authentication_header),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )

              Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                  value = serverInput,
                  onValueChange = onServerInputChange,
                  label = { Text(stringResource(R.string.server_address_label)) },
                  placeholder = { Text(stringResource(R.string.server_address_placeholder)) },
                  singleLine = true,
                  shape = RoundedCornerShape(glass.buttonCornerRadius),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                      unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.22f),
                      focusedBorderColor = MaterialTheme.colorScheme.primary,
                      unfocusedBorderColor = glass.glassBorderTop.copy(alpha = 0.65f),
                    ),
                  trailingIcon = {
                    IconButton(
                      onClick = { showSavedServersMenu = true },
                      modifier = Modifier.testTag("saved_servers_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = stringResource(R.string.saved_servers_desc),
                      )
                    }
                  },
                  keyboardOptions =
                    KeyboardOptions(
                      keyboardType = KeyboardType.Uri,
                      imeAction = ImeAction.Done,
                    ),
                  keyboardActions = KeyboardActions(onDone = { onConnectClick() }),
                  modifier = Modifier.fillMaxWidth().testTag("server_address_input"),
                )

                DropdownMenu(
                  expanded = showSavedServersMenu,
                  onDismissRequest = { showSavedServersMenu = false },
                  containerColor = glass.menuGlass,
                ) {
                  if (savedServers.isEmpty()) {
                    DropdownMenuItem(
                      text = { Text(stringResource(R.string.saved_servers_empty)) },
                      onClick = { showSavedServersMenu = false },
                    )
                  } else {
                    savedServers.forEach { url ->
                      DropdownMenuItem(
                        text = { Text(url, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        onClick = {
                          showSavedServersMenu = false
                          onSelectSavedServer(url)
                        },
                      )
                    }
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                  Text(
                    text = stringResource(R.string.bypass_vpn_label),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = stringResource(R.string.bypass_vpn_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = bypassVpnCheck,
                  onCheckedChange = onBypassVpnChange,
                  modifier = Modifier.testTag("bypass_vpn_switch"),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                if (!isConnected) {
                  Button(
                    onClick = onConnectClick,
                    enabled = !isCheckingConnection,
                    shape = buttonShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("connect_button"),
                  ) {
                    if (isCheckingConnection) {
                      CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                      )
                    } else {
                      Icon(
                        painter = painterResource(id = R.drawable.ic_link),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_connect), fontWeight = FontWeight.SemiBold)
                  }
                } else {
                  FilledTonalButton(
                    onClick = onConnectClick,
                    enabled = !isCheckingConnection,
                    shape = buttonShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("connect_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_connect), fontWeight = FontWeight.SemiBold)
                  }
                }

                OutlinedButton(
                  onClick = onDisconnectClick,
                  enabled = isConnected && !isCheckingConnection,
                  shape = buttonShape,
                  border = BorderStroke(1.dp, glass.glassBorderTop.copy(alpha = 0.5f)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("disconnect_button"),
                ) {
                  Text(stringResource(R.string.btn_disconnect), fontWeight = FontWeight.Medium)
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Button(
                  onClick = onLogonClick,
                  enabled = isConnected && !isCheckingConnection,
                  shape = buttonShape,
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.primary,
                    ),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("logon_button"),
                ) {
                  Icon(
                    painter = painterResource(id = R.drawable.ic_login),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(stringResource(R.string.btn_logon), fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                  onClick = onLogoffClick,
                  enabled = !isCheckingConnection,
                  shape = buttonShape,
                  border = BorderStroke(1.dp, glass.glassBorderTop.copy(alpha = 0.5f)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("logoff_button"),
                ) {
                  Text(stringResource(R.string.btn_logoff), fontWeight = FontWeight.Medium)
                }
              }

              AnimatedVisibility(visible = statusBanner != null) {
                statusBanner?.let { banner ->
                  val statusColor =
                    when (banner.kind) {
                      StatusKind.CONNECTED -> if (isDark) StatusGreenDark else StatusGreenLight
                      StatusKind.ERROR -> if (isDark) StatusRedDark else StatusRedLight
                      StatusKind.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                  Surface(
                    modifier = Modifier.fillMaxWidth().testTag("status_text"),
                    shape = RoundedCornerShape(12.dp),
                    color = statusColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      when (banner.kind) {
                        StatusKind.CONNECTED ->
                          Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp),
                          )
                        StatusKind.ERROR ->
                          Icon(
                            painter = painterResource(id = R.drawable.ic_error_outline),
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp),
                          )
                        StatusKind.NEUTRAL ->
                          Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp),
                          )
                      }
                      Text(
                        text = banner.message,
                        color = statusColor,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun LogonScreenPreview() {
  OneStreamTheme {
    LogonScreen(
      installedVersion = "1.0.48",
      activeTheme = OneStreamThemeStyle.IOS_LIQUID_GLASS,
      serverInput = OneStreamDefaults.DEFAULT_SERVER_URL,
      savedServers = listOf(OneStreamDefaults.DEFAULT_SERVER_URL),
      isConnected = false,
      isCheckingConnection = false,
      isVpnActive = false,
      bypassVpnCheck = true,
      statusBanner = null,
      snackbarHostState = remember { SnackbarHostState() },
      onServerInputChange = {},
      onSelectSavedServer = {},
      onBypassVpnChange = {},
      onConnectClick = {},
      onDisconnectClick = {},
      onLogonClick = {},
      onLogoffClick = {},
      onVersionClick = {},
      onOpenThemePicker = {},
    )
  }
}

@Composable
internal fun CiscoInstallDialog(
  onOpenPlayStore: () -> Unit,
  onBypass: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
    title = { Text(stringResource(R.string.vpn_dialog_title)) },
    text = { Text(stringResource(R.string.vpn_dialog_message)) },
    confirmButton = {
      TextButton(
        onClick = onOpenPlayStore,
        modifier = Modifier.testTag("cisco_install_button"),
      ) {
        Text(stringResource(R.string.vpn_dialog_install))
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(
          onClick = onBypass,
          modifier = Modifier.testTag("cisco_bypass_button"),
        ) {
          Text(stringResource(R.string.vpn_dialog_bypass))
        }
        TextButton(onClick = onDismiss) {
          Text(stringResource(R.string.vpn_dialog_cancel))
        }
      }
    },
  )
}

@Composable
internal fun UpdateAvailableDialog(
  update: ReleaseUpdateInfo,
  isDownloadingUpdate: Boolean,
  downloadedBytes: Long,
  totalUpdateBytes: Long,
  updateDownloadError: String?,
  onDownloadClick: () -> Unit,
  onBrowserClick: () -> Unit,
  onDismiss: () -> Unit,
) {
  val hostView = LocalView.current
  DisposableEffect(isDownloadingUpdate) {
    hostView.keepScreenOn = isDownloadingUpdate
    onDispose { hostView.keepScreenOn = false }
  }

  AlertDialog(
    onDismissRequest = { if (!isDownloadingUpdate) onDismiss() },
    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
    title = { Text(stringResource(R.string.update_dialog_title, update.tagName)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.update_dialog_message))
        if (isDownloadingUpdate) {
          if (totalUpdateBytes > 0L) {
            val pct = ((downloadedBytes * 100L) / totalUpdateBytes).toInt().coerceIn(0, 100)
            val dlMb = downloadedBytes / (1024f * 1024f)
            val totalMb = totalUpdateBytes / (1024f * 1024f)
            Text(
              text = stringResource(R.string.update_dialog_progress, pct, dlMb, totalMb),
              style = MaterialTheme.typography.bodySmall,
            )
            LinearProgressIndicator(
              progress = { (downloadedBytes.toFloat() / totalUpdateBytes.toFloat()).coerceIn(0f, 1f) },
              modifier = Modifier.fillMaxWidth(),
            )
          } else {
            Text(
              text = stringResource(R.string.update_dialog_downloading),
              style = MaterialTheme.typography.bodySmall,
            )
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
        }
        updateDownloadError?.let { errorMsg ->
          Text(
            text = stringResource(R.string.update_download_failed, errorMsg),
            color = if (isSystemInDarkTheme()) StatusRedDark else StatusRedLight,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        enabled = !isDownloadingUpdate,
        onClick = onDownloadClick,
        modifier = Modifier.testTag("update_download_button"),
      ) {
        Text(stringResource(R.string.update_dialog_download_btn))
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(
          enabled = !isDownloadingUpdate,
          onClick = onBrowserClick,
          modifier = Modifier.testTag("update_browser_button"),
        ) {
          Text(stringResource(R.string.update_dialog_browser_btn))
        }
        TextButton(
          enabled = !isDownloadingUpdate,
          onClick = onDismiss,
        ) {
          Text(stringResource(R.string.update_dialog_later_btn))
        }
      }
    },
  )
}
