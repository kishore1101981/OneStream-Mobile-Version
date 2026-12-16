package com.example

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.ModePillBlue
import kotlinx.coroutines.launch

@Composable
internal fun OneStreamWorkspaceScreen(
  targetUrl: String,
  installedVersion: String,
  snackbarHostState: SnackbarHostState,
  onVersionClick: () -> Unit,
  onLogoff: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var isDesktopMode by remember { mutableStateOf(true) }
  var loadProgress by remember { mutableFloatStateOf(0f) }
  var isPageLoading by remember { mutableStateOf(true) }
  var hasCompletedInitialLoad by remember(targetUrl) { mutableStateOf(false) }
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

  val webViewStack = remember(targetUrl) { mutableStateListOf<WebView>() }

  lateinit var createConfiguredWebView: (Boolean) -> WebView
  createConfiguredWebView = { desktopMode ->
    WebView(context).apply {
      layoutParams =
        ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
      setBackgroundColor(android.graphics.Color.TRANSPARENT)
      overScrollMode = View.OVER_SCROLL_NEVER
      isVerticalScrollBarEnabled = true
      isHorizontalScrollBarEnabled = true
      OneStreamWebConfig.applySettings(this, desktopMode)

      webViewClient =
        object : WebViewClient() {
          override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            if (view === webViewStack.lastOrNull()) {
              isPageLoading = true
              loadProgress = 0.08f
            }
            OneStreamWebConfig.injectCompatShim(view)
          }

          override fun onPageFinished(view: WebView?, url: String?) {
            OneStreamWebConfig.injectCompatShim(view)
            if (view === webViewStack.lastOrNull()) {
              isPageLoading = false
              loadProgress = 1f
              hasCompletedInitialLoad = true
            }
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
            if (view === webViewStack.lastOrNull()) {
              loadProgress = (newProgress / 100f).coerceIn(0f, 1f)
              isPageLoading = newProgress in 1..99
              if (newProgress >= 90) {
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
              window.destroy()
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

  remember(targetUrl) {
    if (webViewStack.isEmpty()) {
      val rootWebView = createConfiguredWebView(isDesktopMode)
      rootWebView.loadUrl(targetUrl)
      webViewStack.add(rootWebView)
    }
    true
  }

  val currentWebView = webViewStack.lastOrNull()

  val closeTopPopup: () -> Unit = {
    if (webViewStack.size > 1) {
      val top = webViewStack.removeAt(webViewStack.lastIndex)
      top.stopLoading()
      top.destroy()
    }
  }

  val performLogoff: () -> Unit = {
    OneStreamWebConfig.clearAllSessionData(webViewStack.toList())
    webViewStack.toList().forEach { view ->
      view.stopLoading()
      view.destroy()
    }
    webViewStack.clear()
    onLogoff()
  }

  DisposableEffect(targetUrl) {
    onDispose {
      webViewStack.toList().forEach { view ->
        view.stopLoading()
        view.destroy()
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
      stringResource(R.string.workspace_subtitle)
    }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      OneStreamTopBar(
        installedVersion = installedVersion,
        subtitle = topBarSubtitle,
        showVersionPill = false,
        onVersionClick = onVersionClick,
        onBackClick = if (webViewStack.size > 1) closeTopPopup else null,
        extraActions = {
          IconButton(
            onClick = performLogoff,
            modifier = Modifier.testTag("workspace_logoff_button"),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_logout),
              contentDescription = stringResource(R.string.action_logoff_desc),
            )
          }

          Box {
            IconButton(
              onClick = { showOptionsMenu = true },
              modifier = Modifier.testTag("workspace_more_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(R.string.action_more_options_desc),
              )
            }

            DropdownMenu(
              expanded = showOptionsMenu,
              onDismissRequest = { showOptionsMenu = false },
            ) {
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
                    OneStreamWebConfig.applySettings(wv, isDesktopMode)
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
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        if (isPageLoading && hasCompletedInitialLoad) {
          LinearProgressIndicator(
            progress = { loadProgress },
            modifier = Modifier.fillMaxWidth().height(3.dp).testTag("workspace_progress"),
            color = ModePillBlue,
          )
        }

        if (currentWebView != null) {
          AndroidView(
            modifier = Modifier.fillMaxSize().weight(1f),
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

      AnimatedVisibility(
        visible = !hasCompletedInitialLoad,
        exit = fadeOut(),
        modifier = Modifier.fillMaxSize(),
      ) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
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

  WebPromptDialogHost(
    activePrompt = activePrompt,
    onDismissed = { activePrompt = null },
  )
}
