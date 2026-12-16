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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.StorageController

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
  var activeWorkspaceUrl by remember { mutableStateOf<String?>(null) }
  var statusBanner by remember { mutableStateOf<StatusBanner?>(null) }
  var showCiscoInstallDialog by remember { mutableStateOf(false) }

  var availableUpdate by remember { mutableStateOf<ReleaseUpdateInfo?>(null) }
  var isDownloadingUpdate by remember { mutableStateOf(false) }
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
        checkUpdates(manualTrigger = false)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val onConnectClick: () -> Unit = {
    when (val vpn = VpnHelper.checkVpnStatus(context)) {
      is VpnCheckResult.NotInstalled -> {
        showCiscoInstallDialog = true
        statusBanner = StatusBanner(context.getString(R.string.vpn_dialog_title), StatusKind.ERROR)
      }
      is VpnCheckResult.LaunchRequired -> {
        statusBanner = StatusBanner(context.getString(R.string.status_vpn_required), StatusKind.ERROR)
        context.startActivity(vpn.launchIntent)
      }
      is VpnCheckResult.Connected -> {
        val normalized = OneStreamDefaults.normalizeServerUrl(serverInput)
        isCheckingConnection = true
        statusBanner = StatusBanner(context.getString(R.string.status_connecting), StatusKind.NEUTRAL)
        scope.launch {
          when (val reachability = checkServerReachability(normalized)) {
            is ReachabilityResult.Success -> {
              OneStreamDefaults.saveServer(context, serverInput.ifBlank { OneStreamDefaults.DEFAULT_SERVER_URL })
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
    }
  }

  val onDisconnectClick: () -> Unit = {
    isConnected = false
    statusBanner = StatusBanner(context.getString(R.string.status_disconnected), StatusKind.NEUTRAL)
  }

  val onLogonClick: () -> Unit = {
    if (!isConnected) {
      statusBanner = StatusBanner(context.getString(R.string.status_connect_first), StatusKind.ERROR)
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
        TextButton(onClick = { showCiscoInstallDialog = false }) {
          Text(stringResource(R.string.vpn_dialog_cancel))
        }
      },
    )
  }

  availableUpdate?.let { update ->
    AlertDialog(
      onDismissRequest = {
        if (!isDownloadingUpdate) availableUpdate = null
      },
      title = { Text(stringResource(R.string.update_dialog_title, update.tagName)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(stringResource(R.string.update_dialog_message))
          if (isDownloadingUpdate) {
            Text(
              text = stringResource(R.string.update_dialog_downloading),
              style = MaterialTheme.typography.bodySmall,
            )
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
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
            updateDownloadError = null
            scope.launch {
              val downloadResult = GitHubUpdater.downloadApkToCache(context, update)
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
        TextButton(
          enabled = !isDownloadingUpdate,
          onClick = { availableUpdate = null },
        ) {
          Text(stringResource(R.string.update_dialog_later_btn))
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OneStreamTopBar(
  installedVersion: String,
  onVersionClick: () -> Unit,
  extraActions: @Composable () -> Unit = {},
) {
  val context = LocalContext.current
  val launcherBitmap = remember(context) {
    ContextCompat.getDrawable(context, R.mipmap.ic_launcher)?.toBitmap(96, 96)?.asImageBitmap()
  }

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
        if (launcherBitmap != null) {
          Image(
            bitmap = launcherBitmap,
            contentDescription = stringResource(R.string.app_icon_desc),
            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)),
          )
        }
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
  statusBanner: StatusBanner?,
  snackbarHostState: SnackbarHostState,
  onServerInputChange: (String) -> Unit,
  onSelectSavedServer: (String) -> Unit,
  onConnectClick: () -> Unit,
  onDisconnectClick: () -> Unit,
  onLogonClick: () -> Unit,
  onLogoffClick: () -> Unit,
  onVersionClick: () -> Unit,
) {
  var showSavedServersMenu by remember { mutableStateOf(false) }
  val isDark = isSystemInDarkTheme()
  val buttonShape = RoundedCornerShape(3.dp)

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
          .padding(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Text(
            text = stringResource(R.string.authentication_header),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = serverInput,
              onValueChange = onServerInputChange,
              label = { Text(stringResource(R.string.server_address_label)) },
              placeholder = { Text(stringResource(R.string.server_address_placeholder)) },
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(
                  keyboardType = KeyboardType.Uri,
                  imeAction = ImeAction.Done,
                ),
              keyboardActions = KeyboardActions(onDone = { onConnectClick() }),
              modifier = Modifier.weight(1f).testTag("server_address_input"),
            )

            Box {
              OutlinedButton(
                onClick = { showSavedServersMenu = true },
                shape = buttonShape,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier =
                  Modifier
                    .heightIn(min = 56.dp)
                    .widthIn(min = 48.dp)
                    .testTag("saved_servers_button"),
              ) {
                Text(
                  text = "...",
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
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
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedButton(
              onClick = onConnectClick,
              enabled = !isCheckingConnection,
              shape = buttonShape,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  contentColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("connect_button"),
            ) {
              if (isCheckingConnection) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
              }
              Text(stringResource(R.string.btn_connect), fontWeight = FontWeight.Medium)
            }

            OutlinedButton(
              onClick = onDisconnectClick,
              enabled = isConnected && !isCheckingConnection,
              shape = buttonShape,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("disconnect_button"),
            ) {
              Text(stringResource(R.string.btn_disconnect), fontWeight = FontWeight.Medium)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedButton(
              onClick = onLogonClick,
              enabled = isConnected && !isCheckingConnection,
              shape = buttonShape,
              border =
                BorderStroke(
                  1.dp,
                  if (isConnected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline,
                ),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  contentColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("logon_button"),
            ) {
              Text(stringResource(R.string.btn_logon), fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
              onClick = onLogoffClick,
              enabled = !isCheckingConnection,
              shape = buttonShape,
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
            Text(
              text = banner.message,
              color = statusColor,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .border(
                    width = 1.dp,
                    color = statusColor.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(3.dp),
                  )
                  .padding(horizontal = 10.dp, vertical = 8.dp)
                  .testTag("status_text"),
            )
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
  val runtime = remember(context) { GeckoRuntime.getDefault(context.applicationContext) }
  var isDesktopMode by remember { mutableStateOf(true) }
  var loadProgress by remember { mutableFloatStateOf(0f) }
  var isPageLoading by remember { mutableStateOf(true) }
  var canGoBack by remember { mutableStateOf(false) }
  var geckoViewHost by remember { mutableStateOf<GeckoView?>(null) }

  val session = remember(targetUrl) {
    GeckoSession(
      GeckoSessionSettings.Builder()
        .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_DESKTOP)
        .viewportMode(GeckoSessionSettings.VIEWPORT_MODE_DESKTOP)
        .build()
    ).apply {
      progressDelegate =
        object : GeckoSession.ProgressDelegate {
          override fun onPageStart(session: GeckoSession, url: String) {
            isPageLoading = true
            loadProgress = 0.08f
          }

          override fun onProgressChange(session: GeckoSession, progress: Int) {
            loadProgress = (progress / 100f).coerceIn(0f, 1f)
            isPageLoading = progress in 1..99
          }

          override fun onPageStop(session: GeckoSession, success: Boolean) {
            isPageLoading = false
            loadProgress = 1f
          }
        }
      navigationDelegate =
        object : GeckoSession.NavigationDelegate {
          override fun onCanGoBack(session: GeckoSession, canGoBackValue: Boolean) {
            canGoBack = canGoBackValue
          }
        }
      open(runtime)
      loadUri(targetUrl)
    }
  }

  val performLogoff: () -> Unit = {
    geckoViewHost?.releaseSession()
    runtime.storageController.clearData(StorageController.ClearFlags.ALL)
    session.close()
    onLogoff()
  }

  DisposableEffect(session) {
    onDispose {
      geckoViewHost?.releaseSession()
      session.close()
    }
  }

  BackHandler {
    if (canGoBack) {
      session.goBack()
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
          Box(
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .padding(end = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ModePillBlue)
                .clickable {
                  isDesktopMode = !isDesktopMode
                  if (isDesktopMode) {
                    session.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
                    session.settings.viewportMode = GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
                  } else {
                    session.settings.userAgentMode = GeckoSessionSettings.USER_AGENT_MODE_MOBILE
                    session.settings.viewportMode = GeckoSessionSettings.VIEWPORT_MODE_MOBILE
                  }
                  session.reload()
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
            onClick = { session.reload() },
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

      AndroidView(
        modifier = Modifier.fillMaxSize().weight(1f),
        factory = { ctx ->
          GeckoView(ctx).apply {
            layoutParams =
              ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              )
            setSession(session)
            geckoViewHost = this
          }
        },
        update = { view ->
          geckoViewHost = view
          if (view.session !== session) {
            view.releaseSession()
            view.setSession(session)
          }
        },
      )
    }
  }
}
