package com.example

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.LocalMonoTokens
import com.example.ui.theme.TopBarContent
import kotlinx.coroutines.launch

@Composable
internal fun OneStreamWorkspaceScreen(
  targetUrl: String,
  installedVersion: String,
  preloadedWebView: WebView?,
  onConsumePreloadedWebView: () -> Unit,
  snackbarHostState: SnackbarHostState,
  onVersionClick: () -> Unit,
  onBrandTripleTap: () -> Unit = {},
  onOpenWhatsNew: () -> Unit = {},
  onActiveWebViewChanged: (WebView?) -> Unit = {},
  onLogoff: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val mono = LocalMonoTokens.current
  val webBgColor = MaterialTheme.colorScheme.background.toArgb()

  // Default to Mobile UA with Fit-to-Page viewport so wide OneStream grids fit horizontally without desktop WASM stalls
  var isDesktopMode by remember { mutableStateOf(false) }
  var fitToPage by remember { mutableStateOf(true) }
  var loadProgress by remember { mutableFloatStateOf(0f) }
  var isPageLoading by remember { mutableStateOf(true) }
  var hasCompletedInitialLoad by remember(targetUrl) { mutableStateOf(false) }
  var loadErrorMessage by remember(targetUrl) { mutableStateOf<String?>(null) }
  var autoRetryCount by remember(targetUrl) { mutableStateOf(0) }
  var isScheduledRetryPending by remember(targetUrl) { mutableStateOf(false) }
  var showOptionsMenu by remember { mutableStateOf(false) }
  var activePrompt by remember { mutableStateOf<ActiveWebPrompt?>(null) }
  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

  val fileChooserLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      val callback = pendingFileCallback
      pendingFileCallback = null
      if (callback != null) {
        val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        callback.onReceiveValue(uris)
      }
    }

  val lifecycleOwner = LocalLifecycleOwner.current
  val webViewStack = remember(targetUrl) { mutableStateListOf<WebView>() }
  var renderCrashCount by remember(targetUrl) { mutableIntStateOf(0) }
  var pendingRendererRecoveryUrl by remember(targetUrl) { mutableStateOf<String?>(null) }

  lateinit var attachClients: (WebView) -> WebView
  lateinit var createConfiguredWebView: (Boolean) -> WebView

  attachClients = { webView ->
    webView.apply {
      layoutParams =
        ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
      setBackgroundColor(webBgColor)
      overScrollMode = View.OVER_SCROLL_NEVER
      isVerticalScrollBarEnabled = true
      isHorizontalScrollBarEnabled = true
      OneStreamWebConfig.applySettings(this, isDesktopMode, fitToPage)

      webViewClient =
        object : WebViewClient() {
          override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            if (view === webViewStack.lastOrNull()) {
              isScheduledRetryPending = false
              isPageLoading = true
              loadProgress = 0.08f
              loadErrorMessage = null
            }
          }

          override fun onPageCommitVisible(view: WebView?, url: String?) {
            if (view === webViewStack.lastOrNull() && loadErrorMessage == null && !isScheduledRetryPending) {
              hasCompletedInitialLoad = true
              OneStreamWebConfig.applyFitToPageViewport(view, fitToPage)
            }
          }

          override fun onPageFinished(view: WebView?, url: String?) {
            OneStreamWebConfig.flushCookies()
            if (view === webViewStack.lastOrNull()) {
              if (isScheduledRetryPending) {
                return
              }
              isPageLoading = false
              loadProgress = 1f
              if (loadErrorMessage == null) {
                autoRetryCount = 0
                hasCompletedInitialLoad = true
                OneStreamWebConfig.applyFitToPageViewport(view, fitToPage)
              }
            }
          }

          override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?,
          ) {
            if (request?.isForMainFrame == true && view === webViewStack.lastOrNull()) {
              val errCode = error?.errorCode ?: 0
              val isTransientDnsOrConnect =
                errCode == ERROR_HOST_LOOKUP ||
                  errCode == ERROR_CONNECT ||
                  errCode == ERROR_TIMEOUT
              val failingUrl = request.url?.toString() ?: targetUrl
              if (isTransientDnsOrConnect && autoRetryCount < 3) {
                isScheduledRetryPending = true
                autoRetryCount += 1
                isPageLoading = true
                hasCompletedInitialLoad = false
                loadErrorMessage = null
                view?.postDelayed({
                  if (view === webViewStack.lastOrNull()) {
                    view.loadUrl(failingUrl)
                  }
                }, 650L)
                return
              }
              isScheduledRetryPending = false
              isPageLoading = false
              hasCompletedInitialLoad = true
              loadErrorMessage =
                error?.description?.toString()?.ifBlank { null }
                  ?: context.getString(R.string.workspace_error_title)
            }
          }

          override fun onRenderProcessGone(
            view: WebView?,
            detail: RenderProcessGoneDetail?,
          ): Boolean {
            if (view != null) {
              val index = webViewStack.indexOf(view)
              if (index < 0) {
                view.post { OneStreamWebConfig.safeDestroy(view) }
                return true
              }
              val savedUrl = runCatching { view.url }.getOrNull()?.takeIf { it.isNotBlank() } ?: targetUrl
              val didCrash = detail?.didCrash() == true
              val canAutoRecover = !didCrash || renderCrashCount < 2
              webViewStack.removeAt(index)
              view.post {
                OneStreamWebConfig.safeDestroy(view)
                val isForeground =
                  lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                if (!canAutoRecover) {
                  isPageLoading = false
                  hasCompletedInitialLoad = true
                  loadErrorMessage = context.getString(R.string.workspace_renderer_crashed)
                } else if (!isForeground) {
                  // Defer recreation until user returns to the app so background LMK doesn't kill it again
                  pendingRendererRecoveryUrl = savedUrl
                } else {
                  if (didCrash) renderCrashCount += 1
                  isPageLoading = true
                  hasCompletedInitialLoad = false
                  loadErrorMessage = null
                  val replacement = createConfiguredWebView(isDesktopMode)
                  val safeIndex = index.coerceIn(0, webViewStack.size)
                  webViewStack.add(safeIndex, replacement)
                  replacement.loadUrl(savedUrl)
                }
              }
            }
            return true
          }

          override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?,
          ): Boolean {
            val uri = request?.url ?: return false
            val scheme = uri.scheme?.lowercase()
            if (scheme == "http" || scheme == "https") {
              return false
            }
            runCatching {
              context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              )
            }
            return true
          }
        }

      webChromeClient =
        object : WebChromeClient() {
          override fun onProgressChanged(view: WebView?, newProgress: Int) {
            if (view === webViewStack.lastOrNull() && !isScheduledRetryPending && loadErrorMessage == null) {
              loadProgress = (newProgress / 100f).coerceIn(0f, 1f)
              isPageLoading = newProgress in 1..99
              if (newProgress >= 35) {
                hasCompletedInitialLoad = true
              }
            }
          }

          override fun onCreateWindow(
            view: WebView?,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: Message?,
          ): Boolean {
            val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
            val childWebView = createConfiguredWebView(isDesktopMode)
            webViewStack.add(childWebView)
            transport.webView = childWebView
            resultMsg.sendToTarget()
            return true
          }

          override fun onCloseWindow(window: WebView?) {
            if (window != null && webViewStack.size > 1) {
              webViewStack.remove(window)
              window.post { OneStreamWebConfig.safeDestroy(window) }
            }
          }

          override fun onJsAlert(
            view: WebView?,
            url: String?,
            message: String?,
            result: JsResult?,
          ): Boolean {
            if (result == null) return false
            activePrompt = ActiveWebPrompt.Alert(message ?: "", result)
            return true
          }

          override fun onJsConfirm(
            view: WebView?,
            url: String?,
            message: String?,
            result: JsResult?,
          ): Boolean {
            if (result == null) return false
            activePrompt = ActiveWebPrompt.Confirm(message ?: "", result)
            return true
          }

          override fun onJsPrompt(
            view: WebView?,
            url: String?,
            message: String?,
            defaultValue: String?,
            result: JsPromptResult?,
          ): Boolean {
            if (result == null) return false
            activePrompt = ActiveWebPrompt.TextInput(message ?: "", defaultValue ?: "", result)
            return true
          }

          override fun onShowFileChooser(
            webView: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>?,
            fileChooserParams: FileChooserParams?,
          ): Boolean {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = filePathCallback
            val intent =
              runCatching { fileChooserParams?.createIntent() }.getOrNull()
                ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                  addCategory(Intent.CATEGORY_OPENABLE)
                  type = "*/*"
                }
            return try {
              fileChooserLauncher.launch(intent)
              true
            } catch (_: Exception) {
              pendingFileCallback = null
              false
            }
          }
        }

      setDownloadListener { downloadUrl, userAgent, contentDisposition, mimetype, _ ->
        scope.launch {
          downloadAndOpenWebFile(
            context = context,
            url = downloadUrl,
            userAgent = userAgent.ifBlank { settings.userAgentString },
            contentDisposition = contentDisposition,
            mimeType = mimetype,
          ).onSuccess { fileName ->
            snackbarHostState.showSnackbar(context.getString(R.string.download_success, fileName))
          }.onFailure { err ->
            snackbarHostState.showSnackbar(
              context.getString(R.string.download_failed, err.localizedMessage ?: "Download error")
            )
          }
        }
      }
    }
  }

  createConfiguredWebView = { desktopMode ->
    WebView(context).also { wv ->
      OneStreamWebConfig.applySettings(wv, desktopMode, fitToPage)
      attachClients(wv)
    }
  }

  LaunchedEffect(targetUrl) {
    if (webViewStack.isEmpty()) {
      val adopted = preloadedWebView
      if (adopted != null) {
        onConsumePreloadedWebView()
        attachClients(adopted)
        val initialProgress = adopted.progress
        if (initialProgress >= 35 || !adopted.url.isNullOrBlank()) {
          hasCompletedInitialLoad = true
        }
        loadProgress = (initialProgress / 100f).coerceIn(0.08f, 1f)
        isPageLoading = initialProgress in 1..99
        webViewStack.add(adopted)
        if (adopted.url.isNullOrBlank()) {
          adopted.loadUrl(targetUrl)
        }
      } else {
        val rootWebView = createConfiguredWebView(isDesktopMode)
        webViewStack.add(rootWebView)
        rootWebView.loadUrl(targetUrl)
      }
    }
  }

  val currentWebView = webViewStack.lastOrNull()

  LaunchedEffect(currentWebView) {
    onActiveWebViewChanged(currentWebView)
  }

  val closeTopPopup: () -> Unit = {
    if (webViewStack.size > 1) {
      val top = webViewStack.removeAt(webViewStack.lastIndex)
      OneStreamWebConfig.safeDestroy(top)
    }
  }

  val performLogoff: () -> Unit = {
    onLogoff()
  }

  DisposableEffect(lifecycleOwner, targetUrl) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> {
          webViewStack.forEach { runCatching { it.onResume() } }
          val recoveryUrl = pendingRendererRecoveryUrl
          if (recoveryUrl != null && webViewStack.isEmpty()) {
            pendingRendererRecoveryUrl = null
            isPageLoading = true
            hasCompletedInitialLoad = false
            loadErrorMessage = null
            val replacement = createConfiguredWebView(isDesktopMode)
            webViewStack.add(replacement)
            replacement.loadUrl(recoveryUrl)
          }
        }
        Lifecycle.Event.ON_PAUSE -> {
          webViewStack.forEach { runCatching { it.onPause() } }
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      onActiveWebViewChanged(null)
      webViewStack.toList().forEach { view ->
        OneStreamWebConfig.safeDestroy(view)
      }
      webViewStack.clear()
    }
  }

  BackHandler {
    val active = currentWebView
    if (active != null && active.canGoBack()) {
      active.goBack()
    } else if (webViewStack.size > 1) {
      closeTopPopup()
    } else {
      performLogoff()
    }
  }

  val topBarSubtitle =
    if (webViewStack.size > 1) {
      stringResource(R.string.workspace_popup_subtitle, webViewStack.size)
    } else {
      null
    }

  AppAmbientBackdrop {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        OneStreamTopBar(
          installedVersion = installedVersion,
          subtitle = topBarSubtitle,
          showVersionPill = false,
          onVersionClick = onVersionClick,
          onBackClick = if (webViewStack.size > 1) closeTopPopup else null,
          onBrandTripleTap = onBrandTripleTap,
          extraActions = {
            GlassIconButton(
              onClick = performLogoff,
              contentDescription = stringResource(R.string.action_logoff_desc),
              modifier = Modifier.testTag("workspace_logoff_button"),
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_logout),
                contentDescription = stringResource(R.string.action_logoff_desc),
                tint = TopBarContent,
                modifier = Modifier.size(20.dp),
              )
            }

            Box {
              GlassEllipsesButton(
                onClick = { showOptionsMenu = true },
                modifier = Modifier.padding(end = 4.dp).testTag("workspace_more_button"),
              )

              DropdownMenu(
                expanded = showOptionsMenu,
                onDismissRequest = { showOptionsMenu = false },
                containerColor = mono.menuSurface,
              ) {

                DropdownMenuItem(
                  text = {
                    Text(
                      if (fitToPage) stringResource(R.string.menu_fit_to_page_on)
                      else stringResource(R.string.menu_fit_to_page_off),
                      fontWeight = if (fitToPage) FontWeight.SemiBold else FontWeight.Normal,
                    )
                  },
                  leadingIcon = {
                    Icon(
                      painter = painterResource(id = R.drawable.ic_fit_screen),
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    fitToPage = !fitToPage
                    webViewStack.forEach { wv ->
                      OneStreamWebConfig.applySettings(wv, isDesktopMode, fitToPage)
                      OneStreamWebConfig.applyFitToPageViewport(wv, fitToPage)
                    }
                  },
                  modifier = Modifier.testTag("fit_to_page_toggle"),
                )

                DropdownMenuItem(
                  text = {
                    Text(
                      if (isDesktopMode) stringResource(R.string.menu_switch_to_mobile)
                      else stringResource(R.string.menu_switch_to_desktop)
                    )
                  },
                  leadingIcon = {
                    Icon(
                      painter =
                        painterResource(
                          id = if (isDesktopMode) R.drawable.ic_smartphone else R.drawable.ic_desktop
                        ),
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    isDesktopMode = !isDesktopMode
                    webViewStack.forEach { wv ->
                      OneStreamWebConfig.applySettings(wv, isDesktopMode, fitToPage)
                    }
                    currentWebView?.reload()
                  },
                  modifier = Modifier.testTag("mode_toggle_pill"),
                )

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.menu_reload_workspace)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Filled.Refresh,
                      contentDescription = null,
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    autoRetryCount = 0
                    isScheduledRetryPending = false
                    loadErrorMessage = null
                    currentWebView?.reload()
                  },
                  modifier = Modifier.testTag("refresh_button"),
                )

                if (webViewStack.size > 1) {
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.popup_close_tab_desc)) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                      )
                    },
                    onClick = {
                      showOptionsMenu = false
                      closeTopPopup()
                    },
                    modifier = Modifier.testTag("close_popup_pill"),
                  )
                }

                HorizontalDivider()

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
                    showOptionsMenu = false
                    onOpenWhatsNew()
                  },
                  modifier = Modifier.testTag("whats_new_menu_item"),
                )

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
                    showOptionsMenu = false
                    onVersionClick()
                  },
                  modifier = Modifier.testTag("version_pill"),
                )
              }
            }
          },
        )
      },
    ) { innerPadding ->
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(innerPadding),
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          if (isPageLoading && hasCompletedInitialLoad) {
            LinearProgressIndicator(
              progress = { loadProgress },
              modifier = Modifier.fillMaxWidth().height(3.dp).testTag("workspace_progress"),
              color = MaterialTheme.colorScheme.primary,
            )
          }

          if (currentWebView != null) {
            AndroidView(
              modifier = Modifier.fillMaxWidth().weight(1f),
              factory = { ctx ->
                android.widget.FrameLayout(ctx).apply {
                  layoutParams =
                    ViewGroup.LayoutParams(
                      ViewGroup.LayoutParams.MATCH_PARENT,
                      ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                  (currentWebView.parent as? ViewGroup)?.removeView(currentWebView)
                  addView(currentWebView)
                }
              },
              update = { container ->
                val shown = if (container.childCount > 0) container.getChildAt(0) else null
                if (shown !== currentWebView) {
                  container.removeAllViews()
                  (currentWebView.parent as? ViewGroup)?.removeView(currentWebView)
                  container.addView(currentWebView)
                }
              },
            )
          }
        }

        loadErrorMessage?.let { errorMsg ->
          Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize(),
          ) {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(24.dp),
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(
                    painter = painterResource(id = R.drawable.ic_error_outline),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(44.dp),
                  )
                  Text(
                    text = stringResource(R.string.workspace_error_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                      onClick = {
                        autoRetryCount = 0
                        renderCrashCount = 0
                        isScheduledRetryPending = false
                        loadErrorMessage = null
                        hasCompletedInitialLoad = false
                        val active = currentWebView
                        if (active != null) {
                          active.reload()
                        } else {
                          val replacement = createConfiguredWebView(isDesktopMode)
                          webViewStack.add(replacement)
                          replacement.loadUrl(targetUrl)
                        }
                      }
                    ) {
                      Text(stringResource(R.string.workspace_retry_btn))
                    }
                    OutlinedButton(onClick = performLogoff) {
                      Text(stringResource(R.string.btn_logoff))
                    }
                  }
                }
              }
            }
          }
        }

        AnimatedVisibility(
          visible = !hasCompletedInitialLoad && loadErrorMessage == null,
          exit = fadeOut(),
          modifier = Modifier.fillMaxSize(),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize(),
          ) {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              GlassCard(modifier = Modifier.fillMaxWidth(0.85f)) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(28.dp),
                  verticalArrangement = Arrangement.spacedBy(16.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  OneStreamGlassLogo(size = 68.dp, cornerRadius = 18.dp)
                  Text(
                    text = stringResource(R.string.workspace_connecting_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  LinearProgressIndicator(
                    progress = { loadProgress.coerceAtLeast(0.15f) },
                    modifier = Modifier.width(200.dp).height(4.dp),
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  WebPromptDialogHost(
    activePrompt = activePrompt,
    onDismissed = { activePrompt = null },
  )
}
