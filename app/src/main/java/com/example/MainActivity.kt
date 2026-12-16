package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.OneStreamTheme
import kotlinx.coroutines.launch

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
    OneStreamWorkspaceScreen(
      targetUrl = workspaceUrl,
      installedVersion = installedVersion,
      snackbarHostState = snackbarHostState,
      onVersionClick = { checkUpdates(manualTrigger = true) },
      onLogoff = onLogoffLocal,
    )
  }

  if (showCiscoInstallDialog) {
    CiscoInstallDialog(
      onOpenPlayStore = {
        showCiscoInstallDialog = false
        VpnHelper.openCiscoInPlayStore(context)
      },
      onBypass = {
        showCiscoInstallDialog = false
        bypassVpnCheck = true
        performServerConnect()
      },
      onDismiss = { showCiscoInstallDialog = false },
    )
  }

  availableUpdate?.let { update ->
    UpdateAvailableDialog(
      update = update,
      isDownloadingUpdate = isDownloadingUpdate,
      downloadedBytes = downloadedBytes,
      totalUpdateBytes = totalUpdateBytes,
      updateDownloadError = updateDownloadError,
      onDownloadClick = {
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
      onBrowserClick = {
        availableUpdate = null
        GitHubUpdater.openDownloadInBrowser(context, update.apkDownloadUrl)
      },
      onDismiss = { availableUpdate = null },
    )
  }
}
