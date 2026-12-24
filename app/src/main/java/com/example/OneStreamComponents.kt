package com.example

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens
import com.example.ui.theme.OneStreamTheme
import com.example.ui.theme.TopBarContent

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
  companyInput: String,
  serverInput: String,
  savedServers: List<String>,
  isConnected: Boolean,
  isCheckingConnection: Boolean,
  isVpnActive: Boolean,
  vpnState: VpnState = if (isVpnActive) VpnState.CONNECTED else VpnState.DISCONNECTED,
  statusBanner: StatusBanner?,
  snackbarHostState: SnackbarHostState,
  onCompanyInputChange: (String) -> Unit,
  onSelectCompanyPreset: (OneStreamCompanyPreset) -> Unit,
  onServerInputChange: (String) -> Unit,
  onSelectSavedServer: (String) -> Unit,
  onConnectClick: () -> Unit,
  onDisconnectClick: () -> Unit,
  onLogonClick: () -> Unit,
  onLogoffClick: () -> Unit,
  onVersionClick: () -> Unit,
  onBrandTripleTap: () -> Unit = {},
  onOpenWhatsNew: () -> Unit = {},
) {
  BackHandler(onBack = onLogoffClick)

  var showCompanyPickerDialog by remember { mutableStateOf(false) }
  var showSavedServersMenu by remember { mutableStateOf(false) }
  var showMoreMenu by remember { mutableStateOf(false) }
  val mono = LocalMonoTokens.current
  val controlShape = RoundedCornerShape(mono.controlCornerRadius)
  val imeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

  val vpnLabel =
    when (vpnState) {
      VpnState.CONNECTED -> stringResource(R.string.vpn_chip_connected)
      VpnState.ISSUE -> stringResource(R.string.vpn_chip_issue)
      VpnState.DISCONNECTED -> stringResource(R.string.vpn_chip_disconnected)
    }

  AppAmbientBackdrop {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        Column {
          OneStreamTopBar(
            installedVersion = installedVersion,
            subtitle = null,
            showVersionPill = false,
            expandedBrandHeader = !imeOpen,
            onVersionClick = onVersionClick,
            onBrandTripleTap = onBrandTripleTap,
            extraActions = {
              Box {
                GlassEllipsesButton(
                  onClick = { showMoreMenu = true },
                  modifier = Modifier.padding(end = 4.dp).testTag("logon_more_button"),
                )
                DropdownMenu(
                  expanded = showMoreMenu,
                  onDismissRequest = { showMoreMenu = false },
                  containerColor = mono.menuSurface,
                ) {
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_whats_new), fontWeight = FontWeight.Medium) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                      )
                    },
                    onClick = {
                      showMoreMenu = false
                      onOpenWhatsNew()
                    },
                    modifier = Modifier.testTag("whats_new_menu_item"),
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
          // Crisp charcoal sub-bar echoing the OneStream desktop reference bar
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
                text = stringResource(R.string.logon_subbar_label, installedVersion),
                color = TopBarContent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = vpnLabel,
              color =
                when (vpnState) {
                  VpnState.CONNECTED -> TopBarContent
                  VpnState.ISSUE -> TopBarContent.copy(alpha = 0.88f)
                  VpnState.DISCONNECTED -> TopBarContent.copy(alpha = 0.62f)
                },
              fontSize = 11.sp,
              fontWeight = if (vpnState != VpnState.DISCONNECTED) FontWeight.SemiBold else FontWeight.Normal,
              maxLines = 1,
            )
          }
          HorizontalDivider(thickness = 1.dp, color = mono.borderSubtle)
        }
      },
    ) { innerPadding ->
      Box(
        modifier =
          Modifier.fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 560.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = if (imeOpen) 12.dp else 22.dp),
          verticalArrangement = Arrangement.spacedBy(if (imeOpen) 12.dp else 18.dp),
        ) {
          // Crisp bold heading on white/black canvas matching reference
          Text(
            text = stringResource(R.string.authentication_header),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
          )

          // Worldwide Company selector (dropdown preset OR keyable text that concatenates Server Address)
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = stringResource(R.string.company_label),
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = companyInput,
                onValueChange = onCompanyInputChange,
                placeholder = {
                  Text(
                    text = stringResource(R.string.company_placeholder),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                singleLine = true,
                shape = controlShape,
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = mono.cardSurface,
                    unfocusedContainerColor = mono.cardSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedBorderColor = mono.border,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    cursorColor = MaterialTheme.colorScheme.onBackground,
                  ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f).testTag("company_name_input"),
              )

              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(54.dp)
                    .clip(controlShape)
                    .background(mono.secondaryButtonBg)
                    .border(1.dp, mono.border, controlShape)
                    .clickable { showCompanyPickerDialog = true }
                    .testTag("company_dropdown_button"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.ArrowDropDown,
                  contentDescription = stringResource(R.string.company_dropdown_desc),
                  tint = mono.secondaryButtonContent,
                  modifier = Modifier.size(24.dp),
                )
              }
            }

            Text(
              text = stringResource(R.string.company_auto_url_hint),
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Server Address field + square saved-servers "..." trigger button
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = stringResource(R.string.server_address_label),
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = serverInput,
                onValueChange = onServerInputChange,
                placeholder = {
                  Text(
                    text = stringResource(R.string.server_address_placeholder),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                singleLine = true,
                shape = controlShape,
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = mono.cardSurface,
                    unfocusedContainerColor = mono.cardSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedBorderColor = mono.border,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    cursorColor = MaterialTheme.colorScheme.onBackground,
                  ),
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                  ),
                keyboardActions = KeyboardActions(onDone = { onConnectClick() }),
                modifier = Modifier.weight(1f).testTag("server_address_input"),
              )

              Box {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .size(54.dp)
                      .clip(controlShape)
                      .background(mono.secondaryButtonBg)
                      .border(1.dp, mono.border, controlShape)
                      .clickable { showSavedServersMenu = true }
                      .testTag("saved_servers_button"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "…",
                    color = mono.secondaryButtonContent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }

                DropdownMenu(
                  expanded = showSavedServersMenu,
                  onDismissRequest = { showSavedServersMenu = false },
                  containerColor = mono.menuSurface,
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
            }
          }

          // Action Row 1: Connect / Disconnect (matches desktop reference layout)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onConnectClick,
              enabled = !isCheckingConnection,
              shape = controlShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor =
                    if (isConnected) mono.secondaryButtonBg else MaterialTheme.colorScheme.primary,
                  contentColor =
                    if (isConnected) mono.secondaryButtonContent else MaterialTheme.colorScheme.onPrimary,
                  disabledContainerColor = mono.disabledButtonBg,
                  disabledContentColor = mono.disabledButtonContent,
                ),
              border = if (isConnected) BorderStroke(1.dp, mono.border) else null,
              elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("connect_button"),
            ) {
              if (isCheckingConnection) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.width(8.dp))
              } else if (isConnected) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
              }
              Text(stringResource(R.string.btn_connect), fontWeight = FontWeight.Medium)
            }

            OutlinedButton(
              onClick = onDisconnectClick,
              enabled = (isConnected || isVpnActive) && !isCheckingConnection,
              shape = controlShape,
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = mono.secondaryButtonBg,
                  contentColor = mono.secondaryButtonContent,
                  disabledContainerColor = mono.disabledButtonBg,
                  disabledContentColor = mono.disabledButtonContent,
                ),
              border =
                BorderStroke(
                  1.dp,
                  if ((isConnected || isVpnActive) && !isCheckingConnection) mono.border
                  else mono.disabledButtonBorder,
                ),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("disconnect_button"),
            ) {
              Text(stringResource(R.string.btn_disconnect), fontWeight = FontWeight.Medium)
            }
          }

          // Action Row 2: Logon / Logoff
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onLogonClick,
              enabled = isConnected && !isCheckingConnection,
              shape = controlShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  disabledContainerColor = mono.disabledButtonBg,
                  disabledContentColor = mono.disabledButtonContent,
                ),
              border =
                if (!isConnected || isCheckingConnection) BorderStroke(1.dp, mono.disabledButtonBorder)
                else null,
              elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("logon_button"),
            ) {
              Text(stringResource(R.string.btn_logon), fontWeight = FontWeight.Medium)
            }

            OutlinedButton(
              onClick = onLogoffClick,
              enabled = !isCheckingConnection,
              shape = controlShape,
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = mono.secondaryButtonBg,
                  contentColor = mono.secondaryButtonContent,
                  disabledContainerColor = mono.disabledButtonBg,
                  disabledContentColor = mono.disabledButtonContent,
                ),
              border =
                BorderStroke(1.dp, if (!isCheckingConnection) mono.border else mono.disabledButtonBorder),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("logoff_button"),
            ) {
              Text(stringResource(R.string.btn_logoff), fontWeight = FontWeight.Medium)
            }
          }

          HorizontalDivider(color = mono.borderSubtle)

          // Clean monochrome VPN status row
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(controlShape)
                .background(mono.cardMutedSurface)
                .border(1.dp, mono.borderSubtle, controlShape)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_vpn_key),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = vpnLabel,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
              )
              if (vpnState == VpnState.ISSUE) {
                Text(
                  text = stringResource(R.string.vpn_status_issue_hint),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontSize = 11.sp,
                )
              }
            }
          }

          // Monochrome status feedback banner
          AnimatedVisibility(visible = statusBanner != null) {
            statusBanner?.let { banner ->
              val isSolid = banner.kind == StatusKind.CONNECTED
              val container =
                if (isSolid) MaterialTheme.colorScheme.primary else mono.cardMutedSurface
              val contentColor =
                if (isSolid) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onBackground
              val borderColor =
                when (banner.kind) {
                  StatusKind.CONNECTED -> MaterialTheme.colorScheme.primary
                  StatusKind.ERROR -> MaterialTheme.colorScheme.onBackground
                  StatusKind.NEUTRAL -> mono.border
                }

              Surface(
                modifier = Modifier.fillMaxWidth().testTag("status_text"),
                shape = controlShape,
                color = container,
                border = BorderStroke(if (banner.kind == StatusKind.ERROR) 1.5.dp else 1.dp, borderColor),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  when (banner.kind) {
                    StatusKind.CONNECTED ->
                      Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                      )
                    StatusKind.ERROR ->
                      Icon(
                        painter = painterResource(id = R.drawable.ic_error_outline),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                      )
                    StatusKind.NEUTRAL ->
                      Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                      )
                  }
                  Text(
                    text = banner.message,
                    color = contentColor,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }
  }

  if (showCompanyPickerDialog) {
    CompanyPickerDialog(
      currentServerUrl = serverInput,
      currentCompanyInput = companyInput,
      onSelectPreset = onSelectCompanyPreset,
      onApplyCustomCompany = onCompanyInputChange,
      onDismiss = { showCompanyPickerDialog = false },
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun LogonScreenPreview() {
  OneStreamTheme {
    LogonScreen(
      installedVersion = "1.0.87",
      companyInput = "Boyd Corporation",
      serverInput = OneStreamDefaults.DEFAULT_SERVER_URL,
      savedServers = listOf(OneStreamDefaults.DEFAULT_SERVER_URL),
      isConnected = false,
      isCheckingConnection = false,
      isVpnActive = false,
      statusBanner = null,
      snackbarHostState = remember { SnackbarHostState() },
      onCompanyInputChange = {},
      onSelectCompanyPreset = {},
      onServerInputChange = {},
      onSelectSavedServer = {},
      onConnectClick = {},
      onDisconnectClick = {},
      onLogonClick = {},
      onLogoffClick = {},
      onVersionClick = {},
    )
  }
}

@Composable
internal fun VpnPickerDialog(
  isVpnActive: Boolean,
  showUnreachableHint: Boolean = false,
  installedMap: Map<VpnClient, Boolean>,
  onConnectWithActiveVpn: () -> Unit,
  onSelectClient: (VpnClient, Boolean) -> Unit,
  onOpenVpnSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  val mono = LocalMonoTokens.current
  val controlShape = RoundedCornerShape(mono.controlCornerRadius)
  val orderedClients = remember { listOf(VpnClient.GLOBAL_PROTECT, VpnClient.CISCO) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(10.dp),
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.vpn_picker_title),
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text =
            stringResource(
              if (showUnreachableHint && !isVpnActive) R.string.vpn_picker_unreachable_hint
              else R.string.vpn_picker_subtitle
            ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().testTag("vpn_picker_dialog"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (isVpnActive) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(controlShape)
                .background(mono.cardMutedSurface)
                .border(1.dp, mono.border, controlShape)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(R.string.vpn_picker_active_banner),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Button(
              onClick = onConnectWithActiveVpn,
              shape = controlShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vpn_picker_connect_now"),
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(stringResource(R.string.vpn_picker_connect_now), fontWeight = FontWeight.SemiBold)
            }
          }
        }

        orderedClients.forEach { client ->
          val isInstalled = installedMap[client] == true
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 68.dp)
                .clip(controlShape)
                .background(mono.cardSurface)
                .border(
                  width = 1.dp,
                  color = mono.border,
                  shape = controlShape,
                )
                .clickable { onSelectClient(client, isVpnActive) }
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag("vpn_option_${client.name.lowercase()}"),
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
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp),
              ) {
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(4.dp))
                      .background(
                        if (isInstalled) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)
                        else Color.Transparent
                      )
                      .border(1.dp, mono.border, RoundedCornerShape(4.dp))
                      .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                  Text(
                    text =
                      stringResource(
                        if (isInstalled) R.string.vpn_picker_installed
                        else R.string.vpn_picker_not_installed
                      ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        // Universal fallback: Android VPN Settings works for any VPN app on the device
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 58.dp)
              .clip(controlShape)
              .background(mono.cardSurface)
              .border(1.dp, mono.border, controlShape)
              .clickable(onClick = onOpenVpnSettings)
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("vpn_option_system_settings"),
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

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(R.string.vpn_picker_open_settings),
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = stringResource(R.string.vpn_picker_open_settings_desc),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    },
    confirmButton = {},
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("vpn_picker_cancel"),
      ) {
        Text(stringResource(R.string.vpn_dialog_cancel))
      }
    },
  )
}

@Composable
internal fun VpnInstallDialog(
  client: VpnClient,
  onOpenPlayStore: () -> Unit,
  onDismiss: () -> Unit,
) {
  val clientName = stringResource(client.labelRes)
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(8.dp),
    title = { Text(stringResource(R.string.vpn_dialog_title, clientName), fontWeight = FontWeight.SemiBold) },
    text = { Text(stringResource(R.string.vpn_dialog_message, clientName)) },
    confirmButton = {
      TextButton(
        onClick = onOpenPlayStore,
        modifier = Modifier.heightIn(min = 48.dp).testTag("vpn_install_button"),
      ) {
        Text(stringResource(R.string.vpn_dialog_install), fontWeight = FontWeight.SemiBold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Text(stringResource(R.string.vpn_dialog_cancel))
      }
    },
  )
}
