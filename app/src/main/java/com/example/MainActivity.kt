package com.example

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.ModePillBlue
import com.example.ui.theme.OneStreamTheme
import com.example.ui.theme.StatusGreenDark
import com.example.ui.theme.StatusGreenLight
import com.example.ui.theme.StatusRedDark
import com.example.ui.theme.StatusRedLight
import com.example.ui.theme.TopBarContainer
import com.example.ui.theme.TopBarContent
import com.example.ui.theme.VersionPillBg
import kotlinx.coroutines.launch
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebResponse

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      OneStreamTheme {
        OneStreamApp()
      }
    }
  }
}

private enum class StatusKind {
  NEUTRAL,
  CONNECTED,
  ERROR,
}

private data class StatusBanner(
  val message: String,
  val kind: StatusKind,
)

@Composable
fun OneStreamApp() {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val installedVersion = remember(context) { OneStreamDefaults.getAppVersionName(context) }
  var serverInput by remember { mutableStateOf(OneStreamDefaults.getLastServer(context)) }
  var savedServers by remember { mutableStateOf(OneStreamDefaults.getSavedServers(context)) }
  var isConnected by remember { mutableStateOf(false) }
  var isCheckingConnection by remember { mutableStateOf(false) }
  var isVpnActive by remember(context) { mutableStateOf(VpnHelper.isVpnConnected(context)) }
  var activeWorkspaceUrl by remember { mutableStateOf<String?>(null) }
  var statusBanner by remember { mutableStateOf<StatusBanner?>(null) }
  var showCiscoInstallDialog by remember { mutableStateOf(false) }
  var bypassVpnCheck by remember(context) {
    mutableStateOf(!VpnHelper.isPlayStoreInstalled(context))
  }

  var availableUpdate by remember { mutableStateOf<ReleaseUpdateInfo?>(null) }
  var isDownloadingUpdate by remember { mutableStateOf(false) }
  var downloadedBytes by remember { mutableLongStateOf(0L) }
  var totalUpdateBytes by remember { mutableLongStateOf(-1L) }
  var updateDownloadError by remember { mutableStateOf<String?>(null) }

  fun checkUpdates(manualTrigger: Boolean) {
    scope.launch {
      when (val result = GitHubUpdater.checkLatestRelease(installedVersion)) {
        is UpdateCheckOutcome.UpdateAvailable -> {
          updateDownloadError = null
          availableUpdate = result.info
        }
        is UpdateCheckOutcome.UpToDate -> {
          if (manualTrigger) {
            snackbarHostState.showSnackbar(
              context.getString(R.string.update_check_up_to_date, "v$installedVersion")
            )
          }
        }
        is UpdateCheckOutcome.Error -> {
          if (manualTrigger) {
            snackbarHostState.showSnackbar(
              context.getString(R.string.update_check_failed, result.message)
            )
          }
        }
      }
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        isVpnActive = VpnHelper.isVpnConnected(context)
        checkUpdates(manualTrigger = false)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val performServerConnect: () -> Unit = {
    val normalized = OneStreamDefaults.normalizeServerUrl(serverInput)
    isCheckingConnection = true
    statusBanner = StatusBanner(context.getString(R.string.status_connecting), StatusKind.NEUTRAL)
    scope.launch {
      when (val reachability = checkServerReachability(normalized)) {
        is ReachabilityResult.Success -> {
          OneStreamDefaults.saveServer(
            context,
            serverInput.ifBlank { OneStreamDefaults.DEFAULT_SERVER_URL },
          )
          savedServers = OneStreamDefaults.getSavedServers(context)
          isConnected = true
          statusBanner =
            StatusBanner(
              context.getString(R.string.status_connected, reachability.normalizedUrl),
              StatusKind.CONNECTED,
            )
        }
        is ReachabilityResult.Failure -> {
          isConnected = false
          statusBanner =
            StatusBanner(
              context.getString(R.string.status_connection_failed, reachability.reason),
              StatusKind.ERROR,
            )
        }
      }
      isCheckingConnection = false
    }
  }

  val onConnectClick: () -> Unit = {
    isVpnActive = VpnHelper.isVpnConnected(context)
    if (bypassVpnCheck) {
      performServerConnect()
    } else {
      when (val vpn = VpnHelper.checkVpnStatus(context)) {
        is VpnCheckResult.NotInstalled -> {
          showCiscoInstallDialog = true
          statusBanner = StatusBanner(context.getString(R.string.vpn_dialog_title), StatusKind.ERROR)
        }
        is VpnCheckResult.LaunchRequired -> {
          statusBanner = StatusBanner(context.getString(R.string.status_vpn_required), StatusKind.ERROR)
          context.startActivity(vpn.launchIntent)
        }
        is VpnCheckResult.Connected -> performServerConnect()
      }
    }
  }

  val onDisconnectClick: () -> Unit = {
    isConnected = false
    statusBanner = StatusBanner(context.getString(R.string.status_disconnected), StatusKind.NEUTRAL)
  }

  val onLogonClick: () -> Unit = {
    isVpnActive = VpnHelper.isVpnConnected(context)
    if (!isConnected) {
      statusBanner = StatusBanner(context.getString(R.string.status_connect_first), StatusKind.ERROR)
    } else if (bypassVpnCheck) {
      activeWorkspaceUrl = OneStreamDefaults.normalizeServerUrl(serverInput)
    } else {
      when (val vpn = VpnHelper.checkVpnStatus(context)) {
        is VpnCheckResult.NotInstalled -> {
          showCiscoInstallDialog = true
        }
        is VpnCheckResult.LaunchRequired -> {
          statusBanner = StatusBanner(context.getString(R.string.status_vpn_required), StatusKind.ERROR)
          context.startActivity(vpn.launchIntent)
        }
        is VpnCheckResult.Connected -> {
          activeWorkspaceUrl = OneStreamDefaults.normalizeServerUrl(serverInput)
        }
      }
    }
  }

  val onLogoffLocal: () -> Unit = {
    activeWorkspaceUrl = null
    isConnected = false
    statusBanner = StatusBanner(context.getString(R.string.status_logged_off), StatusKind.NEUTRAL)
  }

  val workspaceUrl = activeWorkspaceUrl
  if (workspaceUrl == null) {
    LogonScreen(
      installedVersion = installedVersion,
      serverInput = serverInput,
      savedServers = savedServers,
      isConnected = isConnected,
      isCheckingConnection = isCheckingConnection,
      isVpnActive = isVpnActive,
      bypassVpnCheck = bypassVpnCheck,
      statusBanner = statusBanner,
      snackbarHostState = snackbarHostState,
      onServerInputChange = {
        serverInput = it
        if (isConnected) isConnected = false
      },
      onSelectSavedServer = {
        serverInput = it
        isConnected = false
      },
      onBypassVpnChange = { bypassVpnCheck = it },
      onConnectClick = onConnectClick,
      onDisconnectClick = onDisconnectClick,
      onLogonClick = onLogonClick,
      onLogoffClick = onLogoffLocal,
      onVersionClick = { checkUpdates(manualTrigger = true) },
    )
  } else {
    OneStreamGeckoWorkspaceScreen(
      targetUrl = workspaceUrl,
      installedVersion = installedVersion,
      snackbarHostState = snackbarHostState,
      onVersionClick = { checkUpdates(manualTrigger = true) },
      onLogoff = onLogoffLocal,
    )
  }

  if (showCiscoInstallDialog) {
    AlertDialog(
      onDismissRequest = { showCiscoInstallDialog = false },
      title = { Text(stringResource(R.string.vpn_dialog_title)) },
      text = { Text(stringResource(R.string.vpn_dialog_message)) },
      confirmButton = {
        TextButton(
          onClick = {
            showCiscoInstallDialog = false
            VpnHelper.openCiscoInPlayStore(context)
          },
          modifier = Modifier.testTag("cisco_install_button"),
        ) {
          Text(stringResource(R.string.vpn_dialog_install))
        }
      },
      dismissButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          TextButton(
            onClick = {
              showCiscoInstallDialog = false
              bypassVpnCheck = true
              performServerConnect()
            },
            modifier = Modifier.testTag("cisco_bypass_button"),
          ) {
            Text(stringResource(R.string.vpn_dialog_bypass))
          }
          TextButton(onClick = { showCiscoInstallDialog = false }) {
            Text(stringResource(R.string.vpn_dialog_cancel))
          }
        }
      },
    )
  }

  availableUpdate?.let { update ->
    val hostView = LocalView.current
    DisposableEffect(isDownloadingUpdate) {
      hostView.keepScreenOn = isDownloadingUpdate
      onDispose { hostView.keepScreenOn = false }
    }

    AlertDialog(
      onDismissRequest = {
        if (!isDownloadingUpdate) availableUpdate = null
      },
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
          onClick = {
            isDownloadingUpdate = true
            downloadedBytes = 0L
            totalUpdateBytes = update.apkSizeBytes
            updateDownloadError = null
            scope.launch {
              val downloadResult =
                GitHubUpdater.downloadApkToCache(context, update) { dl, total ->
                  downloadedBytes = dl
                  if (total > 0L) totalUpdateBytes = total
                }
              isDownloadingUpdate = false
              downloadResult
                .onSuccess { apkFile ->
                  availableUpdate = null
                  GitHubUpdater.launchApkInstaller(context, apkFile)
                }
                .onFailure { err ->
                  updateDownloadError = err.localizedMessage ?: "Download error"
                }
            }
          },
          modifier = Modifier.testTag("update_download_button"),
        ) {
          Text(stringResource(R.string.update_dialog_download_btn))
        }
      },
      dismissButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          TextButton(
            enabled = !isDownloadingUpdate,
            onClick = {
              availableUpdate = null
              GitHubUpdater.openDownloadInBrowser(context, update.apkDownloadUrl)
            },
            modifier = Modifier.testTag("update_browser_button"),
          ) {
            Text(stringResource(R.string.update_dialog_browser_btn))
          }
          TextButton(
            enabled = !isDownloadingUpdate,
            onClick = { availableUpdate = null },
          ) {
            Text(stringResource(R.string.update_dialog_later_btn))
          }
        }
      },
    )
  }
}

@Composable
private fun OneStreamGlassLogo(
  size: Dp,
  cornerRadius: Dp,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val launcherBitmap = remember(context) {
    runCatching {
      ContextCompat.getDrawable(context, R.mipmap.ic_launcher)?.toBitmap(192, 192)?.asImageBitmap()
    }.getOrNull()
  }
  val shape = RoundedCornerShape(cornerRadius)
  if (launcherBitmap != null) {
    Box(
      modifier =
        modifier
          .size(size)
          .clip(shape)
          .border(0.75.dp, Color.White.copy(alpha = 0.28f), shape),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        bitmap = launcherBitmap,
        contentDescription = stringResource(R.string.app_icon_desc),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().scale(1.62f),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OneStreamTopBar(
  installedVersion: String,
  onVersionClick: () -> Unit,
  extraActions: @Composable () -> Unit = {},
) {
  TopAppBar(
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = TopBarContainer,
        titleContentColor = TopBarContent,
        actionIconContentColor = TopBarContent,
      ),
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OneStreamGlassLogo(size = 30.dp, cornerRadius = 8.dp)
        Text(
          text = stringResource(R.string.app_bar_title),
          fontWeight = FontWeight.SemiBold,
          fontSize = 18.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    },
    actions = {
      extraActions()
      Box(
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .padding(end = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(VersionPillBg)
            .clickable(onClick = onVersionClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("version_pill"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "v$installedVersion",
          color = TopBarContent,
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          maxLines = 1,
        )
      }
    },
  )
}

@Composable
private fun LogonScreen(
  installedVersion: String,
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
) {
  var showSavedServersMenu by remember { mutableStateOf(false) }
  val isDark = isSystemInDarkTheme()
  val buttonShape = RoundedCornerShape(10.dp)

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      OneStreamTopBar(
        installedVersion = installedVersion,
        onVersionClick = onVersionClick,
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Branded Android App Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          OneStreamGlassLogo(size = 54.dp, cornerRadius = 14.dp)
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

        // Live Cisco VPN / Preview Status Pill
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
          shape = RoundedCornerShape(12.dp),
          color = vpnColor.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, vpnColor.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.VpnKey,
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

        ElevatedCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors =
            CardDefaults.elevatedCardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
          elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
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
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.btn_connect), fontWeight = FontWeight.SemiBold)
              }

              OutlinedButton(
                onClick = onDisconnectClick,
                enabled = isConnected && !isCheckingConnection,
                shape = buttonShape,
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
                  imageVector = Icons.AutoMirrored.Filled.Login,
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
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("logoff_button"),
              ) {
                Text(stringResource(R.string.btn_logoff), fontWeight = FontWeight.Medium)
              }
            }

            statusBanner?.let { banner ->
              val statusColor =
                when (banner.kind) {
                  StatusKind.CONNECTED -> if (isDark) StatusGreenDark else StatusGreenLight
                  StatusKind.ERROR -> if (isDark) StatusRedDark else StatusRedLight
                  StatusKind.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
                }
              val statusIcon =
                when (banner.kind) {
                  StatusKind.CONNECTED -> Icons.Filled.CheckCircle
                  StatusKind.ERROR -> Icons.Filled.ErrorOutline
                  StatusKind.NEUTRAL -> Icons.Filled.Info
                }
              Surface(
                modifier = Modifier.fillMaxWidth().testTag("status_text"),
                shape = RoundedCornerShape(10.dp),
                color = statusColor.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(18.dp),
                  )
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

@Composable
private fun OneStreamGeckoWorkspaceScreen(
  targetUrl: String,
  installedVersion: String,
  snackbarHostState: SnackbarHostState,
  onVersionClick: () -> Unit,
  onLogoff: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val runtime = remember(context) { GeckoRuntimeHolder.getOrCreate(context) }

  var isDesktopMode by remember { mutableStateOf(true) }
  var loadProgress by remember { mutableFloatStateOf(0f) }
  var isPageLoading by remember { mutableStateOf(true) }
  var canGoBack by remember { mutableStateOf(false) }
  var geckoViewHost by remember { mutableStateOf<GeckoView?>(null) }
  var activePrompt by remember { mutableStateOf<ActiveGeckoPrompt?>(null) }

  val sessionStack = remember(targetUrl) { mutableStateListOf<GeckoSession>() }
  val promptDelegate = remember(targetUrl) {
    OneStreamPromptDelegate { prompt -> activePrompt = prompt }
  }

  lateinit var attachDelegates: (GeckoSession) -> Unit
  attachDelegates = { geckoSession ->
    geckoSession.promptDelegate = promptDelegate
    geckoSession.progressDelegate =
      object : GeckoSession.ProgressDelegate {
        override fun onPageStart(session: GeckoSession, url: String) {
          if (session === sessionStack.lastOrNull()) {
            isPageLoading = true
            loadProgress = 0.08f
          }
        }

        override fun onProgressChange(session: GeckoSession, progress: Int) {
          if (session === sessionStack.lastOrNull()) {
            loadProgress = (progress / 100f).coerceIn(0f, 1f)
            isPageLoading = progress in 1..99
          }
        }

        override fun onPageStop(session: GeckoSession, success: Boolean) {
          if (session === sessionStack.lastOrNull()) {
            isPageLoading = false
            loadProgress = 1f
          }
        }
      }

    geckoSession.navigationDelegate =
      object : GeckoSession.NavigationDelegate {
        override fun onCanGoBack(session: GeckoSession, canGoBackValue: Boolean) {
          if (session === sessionStack.lastOrNull()) {
            canGoBack = canGoBackValue
          }
        }

        override fun onNewSession(session: GeckoSession, uri: String): GeckoResult<GeckoSession> {
          val childSession = GeckoSession(buildOneStreamSessionSettings(isDesktopMode))
          attachDelegates(childSession)
          sessionStack.add(childSession)
          canGoBack = false
          return GeckoResult.fromValue(childSession)
        }
      }

    geckoSession.contentDelegate =
      object : GeckoSession.ContentDelegate {
        override fun onCloseRequest(session: GeckoSession) {
          if (sessionStack.size > 1) {
            sessionStack.remove(session)
            session.close()
          }
        }

        override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
          scope.launch {
            saveAndOpenExternalResponse(context, response)
              .onSuccess { fileName ->
                snackbarHostState.showSnackbar(
                  context.getString(R.string.download_success, fileName)
                )
              }
              .onFailure { err ->
                snackbarHostState.showSnackbar(
                  context.getString(
                    R.string.download_failed,
                    err.localizedMessage ?: "Download error",
                  )
                )
              }
          }
        }

        override fun onCrash(session: GeckoSession) {
          session.open(runtime)
          session.reload()
        }

        override fun onKill(session: GeckoSession) {
          session.open(runtime)
          session.reload()
        }
      }
  }

  remember(targetUrl) {
    if (sessionStack.isEmpty()) {
      val rootSession = GeckoSession(buildOneStreamSessionSettings(isDesktopMode))
      attachDelegates(rootSession)
      rootSession.open(runtime)
      rootSession.loadUri(targetUrl)
      sessionStack.add(rootSession)
    }
    true
  }

  val currentSession = sessionStack.lastOrNull()

  val closeTopPopup: () -> Unit = {
    if (sessionStack.size > 1) {
      val top = sessionStack.removeAt(sessionStack.lastIndex)
      geckoViewHost?.releaseSession()
      top.close()
    }
  }

  val performLogoff: () -> Unit = {
    geckoViewHost?.releaseSession()
    runtime.storageController.clearData(StorageController.ClearFlags.ALL)
    sessionStack.toList().forEach { it.close() }
    sessionStack.clear()
    onLogoff()
  }

  DisposableEffect(targetUrl) {
    onDispose {
      geckoViewHost?.releaseSession()
      sessionStack.toList().forEach { it.close() }
      sessionStack.clear()
    }
  }

  BackHandler {
    val active = currentSession
    if (canGoBack && active != null) {
      active.goBack()
    } else if (sessionStack.size > 1) {
      closeTopPopup()
    } else {
      performLogoff()
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      OneStreamTopBar(
        installedVersion = installedVersion,
        onVersionClick = onVersionClick,
        extraActions = {
          if (sessionStack.size > 1) {
            Row(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .padding(end = 6.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(VersionPillBg)
                  .clickable(onClick = closeTopPopup)
                  .padding(horizontal = 8.dp, vertical = 5.dp)
                  .testTag("close_popup_pill"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = stringResource(R.string.popup_badge_label, sessionStack.size),
                color = TopBarContent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
              )
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.popup_close_tab_desc),
                tint = TopBarContent,
                modifier = Modifier.size(14.dp),
              )
            }
          }

          Box(
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .padding(end = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ModePillBlue)
                .clickable {
                  isDesktopMode = !isDesktopMode
                  sessionStack.forEach { s ->
                    if (isDesktopMode) {
                      s.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
                      s.settings.viewportMode = GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
                    } else {
                      s.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_MOBILE
                      s.settings.viewportMode = GeckoSessionSettings.VIEWPORT_MODE_MOBILE
                    }
                  }
                  currentSession?.reload()
                }
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("mode_toggle_pill"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text =
                if (isDesktopMode) stringResource(R.string.mode_desktop)
                else stringResource(R.string.mode_mobile),
              color = TopBarContent,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
            )
          }

          IconButton(
            onClick = { currentSession?.reload() },
            modifier = Modifier.testTag("refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = stringResource(R.string.action_refresh_desc),
            )
          }

          IconButton(
            onClick = performLogoff,
            modifier = Modifier.testTag("workspace_logoff_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Logout,
              contentDescription = stringResource(R.string.action_logoff_desc),
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
    ) {
      if (isPageLoading) {
        LinearProgressIndicator(
          progress = { loadProgress },
          modifier = Modifier.fillMaxWidth().height(3.dp).testTag("workspace_progress"),
          color = ModePillBlue,
        )
      }

      if (currentSession != null) {
        AndroidView(
          modifier = Modifier.fillMaxSize().weight(1f),
          factory = { ctx ->
            GeckoView(ctx).apply {
              layoutParams =
                ViewGroup.LayoutParams(
                  ViewGroup.LayoutParams.MATCH_PARENT,
                  ViewGroup.LayoutParams.MATCH_PARENT,
                )
              setSession(currentSession)
              geckoViewHost = this
            }
          },
          update = { view ->
            geckoViewHost = view
            if (view.session !== currentSession) {
              view.releaseSession()
              view.setSession(currentSession)
            }
          },
        )
      }
    }
  }

  GeckoPromptDialogHost(
    activePrompt = activePrompt,
    onDismissed = { activePrompt = null },
  )
}
