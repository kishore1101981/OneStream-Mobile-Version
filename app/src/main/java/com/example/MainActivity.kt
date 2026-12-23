package com.example

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Bundle
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.OneStreamTheme
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val openUpdateTrigger = mutableIntStateOf(0)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    OneStreamDefaults.clearLegacyVpnPreference(this)
    UpdateNotifier.createChannel(this)
    UpdateNotifier.schedulePeriodicUpdateCheck(this)
    OneStreamMessagingService.subscribeToUpdatesTopic()
    consumeOpenUpdateIntent(intent)
    enableEdgeToEdge()
    setContent {
      OneStreamApp(
        openUpdateTrigger = openUpdateTrigger.intValue,
      )
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    consumeOpenUpdateIntent(intent)
  }

  private fun consumeOpenUpdateIntent(incoming: Intent?) {
    if (incoming?.getBooleanExtra(UpdateNotifier.EXTRA_OPEN_UPDATE, false) == true) {
      incoming.removeExtra(UpdateNotifier.EXTRA_OPEN_UPDATE)
      UpdateNotifier.cancelUpdateNotification(this)
      openUpdateTrigger.intValue += 1
    }
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

private fun exitAppCleanly(context: Context, goToHomeScreen: Boolean = true) {
  val activity = context.findActivity()
  if (goToHomeScreen) {
    val homeIntent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
      }
    runCatching { context.startActivity(homeIntent) }
  }
  activity?.finishAndRemoveTask()
  android.os.Process.killProcess(android.os.Process.myPid())
  kotlin.system.exitProcess(0)
}

@Composable
fun OneStreamApp(
  openUpdateTrigger: Int = 0,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { /* handled gracefully */ }

  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !UpdateNotifier.hasNotificationPermission(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val installedVersion = remember(context) { OneStreamDefaults.getAppVersionName(context) }
  var serverInput by remember { mutableStateOf(OneStreamDefaults.getLastServer(context)) }
  var companyInput by remember {
    mutableStateOf(
      OneStreamCompanyDirectory.inferCompanyNameFromServerUrl(serverInput)
        .ifBlank { "Boyd Corporation" }
    )
  }
  var savedServers by remember { mutableStateOf(OneStreamDefaults.getSavedServers(context)) }
  var isConnected by remember { mutableStateOf(false) }
  var isCheckingConnection by remember { mutableStateOf(false) }
  var isVpnActive by remember(context) { mutableStateOf(VpnHelper.isVpnConnected(context)) }
  val lastKnownVpnState = remember(context) { AtomicBoolean(VpnHelper.isVpnConnected(context)) }
  val isExiting = remember { AtomicBoolean(false) }
  var pendingConnectAfterVpn by remember { mutableStateOf(false) }
  var pendingExitAfterVpnDisconnect by remember { mutableStateOf(false) }
  var showLogoffVpnDialog by remember { mutableStateOf(false) }
  var activeWorkspaceUrl by remember { mutableStateOf<String?>(null) }
  var preloadedWebView by remember { mutableStateOf<WebView?>(null) }
  var activeWorkspaceWebView by remember { mutableStateOf<WebView?>(null) }
  var statusBanner by remember { mutableStateOf<StatusBanner?>(null) }
  var showVpnConnectPage by remember { mutableStateOf(false) }

  var availableUpdate by remember { mutableStateOf<ReleaseUpdateInfo?>(null) }
  var downloadedApkFile by remember { mutableStateOf<File?>(null) }
  var isDownloadingUpdate by remember { mutableStateOf(false) }
  var downloadedBytes by remember { mutableLongStateOf(0L) }
  var totalUpdateBytes by remember { mutableLongStateOf(-1L) }
  var updateDownloadError by remember { mutableStateOf<String?>(null) }
  var showEasterEgg by remember { mutableStateOf(false) }
  var showWhatsNewDialog by remember { mutableStateOf(false) }
  var appBounceTrigger by remember { mutableIntStateOf(0) }

  val appBounceScale = remember { Animatable(0.86f) }
  val appBounceOffsetY = remember { Animatable(52f) }
  val appBounceAlpha = remember { Animatable(0.35f) }

  LaunchedEffect(appBounceTrigger) {
    appBounceScale.snapTo(0.86f)
    appBounceOffsetY.snapTo(52f)
    appBounceAlpha.snapTo(0.35f)
    launch {
      appBounceAlpha.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 220),
      )
    }
    launch {
      appBounceOffsetY.animateTo(
        targetValue = 0f,
        animationSpec =
          spring(
            dampingRatio = 0.50f,
            stiffness = Spring.StiffnessMediumLow,
          ),
      )
    }
    appBounceScale.animateTo(
      targetValue = 1f,
      animationSpec =
        spring(
          dampingRatio = 0.46f,
          stiffness = Spring.StiffnessMediumLow,
        ),
    )
  }

  fun disposePreloadedWebView() {
    val existing = preloadedWebView
    preloadedWebView = null
    OneStreamWebConfig.safeDestroy(existing)
  }

  @Suppress("UNUSED_PARAMETER")
  fun warmUpWorkspaceWebView(normalizedUrl: String) {
    // Avoid creating an offscreen unattached WebView renderer, which Android LMK kills with code -1.
    disposePreloadedWebView()
  }

  fun checkUpdates(manualTrigger: Boolean) {
    scope.launch {
      when (val result = GitHubUpdater.checkLatestRelease(installedVersion)) {
        is UpdateCheckOutcome.UpdateAvailable -> {
          updateDownloadError = null
          if (availableUpdate?.tagName != result.info.tagName) {
            downloadedApkFile = null
          }
          availableUpdate = result.info
          UpdateNotifier.showUpdateNotification(
            context = context,
            info = result.info,
            installedVersion = installedVersion,
          )
        }
        is UpdateCheckOutcome.UpToDate -> {
          UpdateNotifier.cancelUpdateNotification(context)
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

  LaunchedEffect(openUpdateTrigger) {
    if (openUpdateTrigger > 0) {
      checkUpdates(manualTrigger = false)
    }
  }

  val performServerConnect: (Boolean) -> Unit = { openPickerOnFailure ->
    pendingConnectAfterVpn = false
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
          showVpnConnectPage = false
          warmUpWorkspaceWebView(reachability.normalizedUrl)
          statusBanner =
            StatusBanner(
              context.getString(R.string.status_connected, reachability.normalizedUrl),
              StatusKind.CONNECTED,
            )
        }
        is ReachabilityResult.Failure -> {
          isConnected = false
          disposePreloadedWebView()
          val vpnNow = VpnHelper.isVpnConnected(context)
          isVpnActive = vpnNow
          statusBanner =
            StatusBanner(
              context.getString(R.string.status_connection_failed, reachability.reason),
              StatusKind.ERROR,
            )
          if (openPickerOnFailure) {
            showVpnConnectPage = true
          }
        }
      }
      isCheckingConnection = false
    }
  }

  val finishExitNow: (Boolean) -> Unit = { playLogoutChime ->
    if (!isExiting.compareAndSet(false, true)) {
      // Exit already in progress
    } else {
      pendingExitAfterVpnDisconnect = false
      showLogoffVpnDialog = false
      val isInForeground =
        lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
      if (playLogoutChime) {
        OneStreamSoundEffects.play(context, SoundEffect.LOGGED_OUT)
      }
      scope.launch {
        delay(480L)
        exitAppCleanly(context, goToHomeScreen = isInForeground)
      }
    }
  }

  // Real-time VPN state observer so Connect & Disconnect react automatically across all VPN apps
  DisposableEffect(context) {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val request =
      NetworkRequest.Builder()
        .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
        .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
        .build()
    val callback =
      object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
          scope.launch {
            val wasActive = lastKnownVpnState.getAndSet(true)
            isVpnActive = true
            if (!wasActive) {
              OneStreamSoundEffects.play(context, SoundEffect.VPN_CONNECTED)
            }
            if (pendingConnectAfterVpn && !isConnected && !isCheckingConnection) {
              performServerConnect(false)
            }
          }
        }

        override fun onLost(network: Network) {
          scope.launch {
            val vpnNow = VpnHelper.isVpnConnected(context)
            val wasActive = lastKnownVpnState.getAndSet(vpnNow)
            isVpnActive = vpnNow
            if (wasActive && !vpnNow) {
              OneStreamSoundEffects.play(context, SoundEffect.VPN_DISCONNECTED)
            }
            if (pendingExitAfterVpnDisconnect && !vpnNow) {
              finishExitNow(false)
            }
          }
        }
      }
    runCatching { cm?.registerNetworkCallback(request, callback) }
    onDispose { runCatching { cm?.unregisterNetworkCallback(callback) } }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        appBounceTrigger += 1
        val vpnNow = VpnHelper.isVpnConnected(context)
        val wasActive = lastKnownVpnState.getAndSet(vpnNow)
        isVpnActive = vpnNow
        if (!wasActive && vpnNow) {
          OneStreamSoundEffects.play(context, SoundEffect.VPN_CONNECTED)
        } else if (wasActive && !vpnNow) {
          OneStreamSoundEffects.play(context, SoundEffect.VPN_DISCONNECTED)
        }
        if (pendingExitAfterVpnDisconnect && !vpnNow) {
          finishExitNow(false)
          return@LifecycleEventObserver
        }
        if (vpnNow && pendingConnectAfterVpn && !isConnected && !isCheckingConnection) {
          performServerConnect(false)
        } else if (vpnNow && statusBanner?.kind == StatusKind.ERROR) {
          statusBanner = null
        }
        checkUpdates(manualTrigger = false)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      disposePreloadedWebView()
    }
  }

  val launchOrPromptVpn: (VpnClient) -> Unit = { client ->
    val launchIntent = VpnHelper.resolveLaunchIntent(context, client)
    val clientName = context.getString(client.labelRes)
    if (launchIntent != null) {
      pendingConnectAfterVpn = true
      statusBanner =
        StatusBanner(context.getString(R.string.status_vpn_required, clientName), StatusKind.ERROR)
      context.startActivity(launchIntent)
    } else {
      pendingConnectAfterVpn = false
      VpnHelper.openVpnInPlayStore(context, client)
    }
  }

  val onConnectClick: () -> Unit = {
    isVpnActive = VpnHelper.isVpnConnected(context)
    showVpnConnectPage = true
  }

  val clearOneStreamSession: suspend () -> Unit = {
    pendingConnectAfterVpn = false
    showVpnConnectPage = false
    availableUpdate = null
    statusBanner = null
    val liveWebView = activeWorkspaceWebView ?: preloadedWebView
    if (liveWebView != null) {
      OneStreamWebConfig.triggerServerLogoff(liveWebView, activeWorkspaceUrl ?: serverInput)
      delay(260L)
      OneStreamWebConfig.clearAllSessionData(
        context,
        listOfNotNull(activeWorkspaceWebView, preloadedWebView),
      )
    } else {
      OneStreamWebConfig.clearAllSessionData(context, emptyList())
    }
    val toDestroy = activeWorkspaceWebView
    activeWorkspaceWebView = null
    activeWorkspaceUrl = null
    isConnected = false
    disposePreloadedWebView()
    if (toDestroy != null && toDestroy !== preloadedWebView) {
      OneStreamWebConfig.safeDestroy(toDestroy)
    }
  }

  val disconnectVpnAndExit: () -> Unit = {
    showLogoffVpnDialog = false
    scope.launch {
      clearOneStreamSession()
      val vpnCurrentlyOn = VpnHelper.isVpnConnected(context)
      if (!vpnCurrentlyOn) {
        lastKnownVpnState.set(false)
        isVpnActive = false
        finishExitNow(true)
      } else {
        OneStreamSoundEffects.play(context, SoundEffect.LOGGED_OUT)
        when (val result = VpnHelper.disconnectVpn(context)) {
          is VpnDisconnectResult.AlreadyDisconnected -> {
            lastKnownVpnState.set(false)
            isVpnActive = false
            finishExitNow(false)
          }
          is VpnDisconnectResult.SilentDisconnectSent -> {
            delay(1_100L)
            if (!VpnHelper.isVpnConnected(context)) {
              lastKnownVpnState.set(false)
              isVpnActive = false
              OneStreamSoundEffects.play(context, SoundEffect.VPN_DISCONNECTED)
              delay(480L)
              exitAppCleanly(context, goToHomeScreen = true)
            } else {
              pendingExitAfterVpnDisconnect = true
              VpnHelper.openSystemVpnSettings(context)
              statusBanner =
                StatusBanner(
                  context.getString(R.string.vpn_disconnect_opened_settings),
                  StatusKind.NEUTRAL,
                )
            }
          }
          is VpnDisconnectResult.OpenedVpnClient -> {
            pendingExitAfterVpnDisconnect = true
            val name = context.getString(result.client.labelRes)
            statusBanner =
              StatusBanner(context.getString(R.string.vpn_disconnect_opened_app, name), StatusKind.NEUTRAL)
          }
          is VpnDisconnectResult.OpenedSystemSettings -> {
            pendingExitAfterVpnDisconnect = true
            statusBanner =
              StatusBanner(context.getString(R.string.vpn_disconnect_opened_settings), StatusKind.NEUTRAL)
          }
          is VpnDisconnectResult.Failed -> {
            finishExitNow(false)
          }
        }
      }
    }
  }

  val requestLogoff: () -> Unit = {
    val vpnNow = VpnHelper.isVpnConnected(context)
    isVpnActive = vpnNow
    if (vpnNow) {
      showLogoffVpnDialog = true
    } else {
      scope.launch {
        clearOneStreamSession()
        finishExitNow(true)
      }
    }
  }

  val onLogonClick: () -> Unit = {
    isVpnActive = VpnHelper.isVpnConnected(context)
    if (!isConnected) {
      statusBanner = StatusBanner(context.getString(R.string.status_connect_first), StatusKind.ERROR)
    } else {
      OneStreamSoundEffects.play(context, SoundEffect.LOGGED_IN)
      activeWorkspaceUrl = OneStreamDefaults.normalizeServerUrl(serverInput)
    }
  }

  OneStreamTheme {
    Box(
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          scaleX = appBounceScale.value
          scaleY = appBounceScale.value
          translationY = appBounceOffsetY.value
          alpha = appBounceAlpha.value
        }
    ) {
      val workspaceUrl = activeWorkspaceUrl
      if (workspaceUrl == null) {
        LogonScreen(
        installedVersion = installedVersion,
        companyInput = companyInput,
        serverInput = serverInput,
        savedServers = savedServers,
        isConnected = isConnected,
        isCheckingConnection = isCheckingConnection,
        isVpnActive = isVpnActive,
        statusBanner = statusBanner,
        snackbarHostState = snackbarHostState,
        onCompanyInputChange = { updatedCompany ->
          companyInput = updatedCompany
          val concatenatedUrl = OneStreamCompanyDirectory.buildServerUrl(updatedCompany)
          if (concatenatedUrl != serverInput) {
            serverInput = concatenatedUrl
            if (isConnected) {
              isConnected = false
              disposePreloadedWebView()
            }
          }
        },
        onSelectCompanyPreset = { preset ->
          companyInput = preset.name
          if (preset.serverUrl != serverInput) {
            serverInput = preset.serverUrl
            if (isConnected) {
              isConnected = false
              disposePreloadedWebView()
            }
          }
        },
        onServerInputChange = { updated ->
          if (updated != serverInput) {
            serverInput = updated
            val inferred = OneStreamCompanyDirectory.inferCompanyNameFromServerUrl(updated)
            if (inferred.isNotBlank()) {
              companyInput = inferred
            }
            if (isConnected) {
              isConnected = false
              disposePreloadedWebView()
            }
          }
        },
        onSelectSavedServer = { chosen ->
          if (chosen != serverInput) {
            serverInput = chosen
            val inferred = OneStreamCompanyDirectory.inferCompanyNameFromServerUrl(chosen)
            if (inferred.isNotBlank()) {
              companyInput = inferred
            }
            isConnected = false
            disposePreloadedWebView()
          }
        },
        onConnectClick = onConnectClick,
        onDisconnectClick = disconnectVpnAndExit,
        onLogonClick = onLogonClick,
        onLogoffClick = requestLogoff,
        onVersionClick = { checkUpdates(manualTrigger = true) },
        onBrandTripleTap = { showEasterEgg = true },
        onOpenWhatsNew = { showWhatsNewDialog = true },
      )
    } else {
      OneStreamWorkspaceScreen(
        targetUrl = workspaceUrl,
        installedVersion = installedVersion,
        preloadedWebView = preloadedWebView,
        onConsumePreloadedWebView = { preloadedWebView = null },
        snackbarHostState = snackbarHostState,
        onVersionClick = { checkUpdates(manualTrigger = true) },
        onBrandTripleTap = { showEasterEgg = true },
        onOpenWhatsNew = { showWhatsNewDialog = true },
        onActiveWebViewChanged = { activeWorkspaceWebView = it },
        onLogoff = requestLogoff,
      )
      }
    }

    AnimatedVisibility(
      visible = showVpnConnectPage,
      enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 12 },
      exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { it / 14 },
    ) {
      val installedMap =
        remember(showVpnConnectPage, isVpnActive) {
          VpnClient.entries.associateWith { client -> VpnHelper.isClientInstalled(context, client) }
        }
      VpnConnectPage(
        installedVersion = installedVersion,
        serverUrl = OneStreamDefaults.normalizeServerUrl(serverInput),
        isVpnActive = isVpnActive,
        isCheckingConnection = isCheckingConnection,
        installedMap = installedMap,
        statusBanner = statusBanner,
        onConnectDirectly = {
          performServerConnect(false)
        },
        onSelectClient = { client ->
          launchOrPromptVpn(client)
        },
        onOpenVpnSettings = {
          pendingConnectAfterVpn = true
          VpnHelper.openSystemVpnSettings(context)
        },
        onBack = { showVpnConnectPage = false },
        onBrandTripleTap = { showEasterEgg = true },
      )
    }

    AnimatedVisibility(
      visible = availableUpdate != null,
      enter = fadeIn(tween(260)) + slideInVertically(tween(300)) { it / 10 },
      exit = fadeOut(tween(200)) + slideOutVertically(tween(220)) { it / 12 },
    ) {
      availableUpdate?.let { update ->
        FullScreenUpdatePage(
          installedVersion = installedVersion,
          update = update,
          isDownloadingUpdate = isDownloadingUpdate,
          isDownloadComplete = downloadedApkFile != null,
          downloadedBytes = downloadedBytes,
          totalUpdateBytes = totalUpdateBytes,
          updateDownloadError = updateDownloadError,
          onDownloadClick = {
            isDownloadingUpdate = true
            downloadedApkFile = null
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
                  downloadedApkFile = apkFile
                }
                .onFailure { err ->
                  updateDownloadError = err.localizedMessage ?: "Download error"
                }
            }
          },
          onInstallClick = {
            downloadedApkFile?.let { apkFile ->
              runCatching {
                GitHubUpdater.launchApkInstaller(
                  context = context,
                  apkFile = apkFile,
                )
              }.onFailure { err ->
                scope.launch {
                  snackbarHostState.showSnackbar(
                    context.getString(
                      R.string.update_installer_launch_failed,
                      err.localizedMessage ?: "Installer error",
                    )
                  )
                }
              }
            }
          },
          onBrowserClick = {
            downloadedApkFile = null
            availableUpdate = null
            GitHubUpdater.openDownloadInBrowser(context, update.apkDownloadUrl)
          },
          onDismiss = {
            downloadedApkFile = null
            availableUpdate = null
            UpdateNotifier.cancelUpdateNotification(context)
          },
          onBrandTripleTap = { showEasterEgg = true },
        )
      }
    }

    if (showWhatsNewDialog) {
      WhatsNewDialog(
        installedVersion = installedVersion,
        onDismiss = { showWhatsNewDialog = false },
      )
    }

    if (showEasterEgg) {
      OneStreamEasterEggDialog(
        installedVersion = installedVersion,
        isVpnActive = isVpnActive,
        serverUrl = serverInput,
        onDismiss = { showEasterEgg = false },
      )
    }

    if (showLogoffVpnDialog) {
      AlertDialog(
        onDismissRequest = { showLogoffVpnDialog = false },
        title = { Text(stringResource(R.string.logoff_vpn_check_title)) },
        text = { Text(stringResource(R.string.logoff_vpn_check_message)) },
        confirmButton = {
          Button(
            onClick = disconnectVpnAndExit,
            modifier = Modifier.testTag("logoff_disconnect_vpn_confirm"),
          ) {
            Text(stringResource(R.string.logoff_vpn_check_confirm))
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              showLogoffVpnDialog = false
              scope.launch {
                clearOneStreamSession()
                finishExitNow(true)
              }
            },
            modifier = Modifier.testTag("logoff_exit_only_button"),
          ) {
            Text(stringResource(R.string.logoff_vpn_check_exit_only))
          }
        },
      )
    }
  }
}
