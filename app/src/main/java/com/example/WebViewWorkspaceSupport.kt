package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.MimeTypeMap
import android.webkit.ServiceWorkerController
import android.webkit.URLUtil
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object OneStreamWebConfig {
  const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

  @SuppressLint("SetJavaScriptEnabled")
  fun applySettings(
    webView: WebView,
    isDesktopMode: Boolean,
    fitToPage: Boolean = true,
  ) {
    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(webView, true)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      runCatching {
        ServiceWorkerController.getInstance().serviceWorkerWebSettings.apply {
          allowContentAccess = true
          allowFileAccess = true
          blockNetworkLoads = false
          cacheMode = WebSettings.LOAD_DEFAULT
        }
      }
    }

    runCatching {
      webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
    }

    val useOverview = fitToPage || isDesktopMode
    webView.settings.apply {
      javaScriptEnabled = true
      domStorageEnabled = true
      @Suppress("DEPRECATION")
      databaseEnabled = true
      allowContentAccess = true
      allowFileAccess = true
      cacheMode = WebSettings.LOAD_DEFAULT
      javaScriptCanOpenWindowsAutomatically = true
      setSupportMultipleWindows(true)
      useWideViewPort = useOverview
      loadWithOverviewMode = useOverview
      layoutAlgorithm = WebSettings.LayoutAlgorithm.NORMAL
      textZoom = 100
      setSupportZoom(true)
      builtInZoomControls = true
      displayZoomControls = false
      mediaPlaybackRequiresUserGesture = false
      mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
      userAgentString =
        if (isDesktopMode) DESKTOP_USER_AGENT
        else WebSettings.getDefaultUserAgent(webView.context)
    }
  }

  private fun isIdentityHost(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val lower = url.lowercase()
    return lower.contains("login.microsoftonline.com") ||
      lower.contains("login.microsoft.com") ||
      lower.contains("microsoftonline.com") ||
      lower.contains("login.live.com") ||
      lower.contains("okta.com") ||
      lower.contains("pingidentity.com")
  }

  fun applyFitToPageViewport(
    webView: WebView?,
    fitToPage: Boolean,
    targetWidthPx: Int = 1280,
  ) {
    if (webView == null) return
    val currentUrl = runCatching { webView.url }.getOrNull()
    if (isIdentityHost(currentUrl)) return

    val dm = webView.resources.displayMetrics
    val widthDp =
      if (webView.width > 0) webView.width / dm.density
      else dm.widthPixels / dm.density
    val scale = (widthDp / targetWidthPx.toFloat()).coerceIn(0.25f, 1.0f)
    val scaleFormatted = String.format(java.util.Locale.US, "%.3f", scale)

    val js =
      if (fitToPage) {
        """
        (function() {
          try {
            var meta = document.querySelector('meta[name="viewport"]');
            if (!meta) {
              meta = document.createElement('meta');
              meta.name = 'viewport';
              (document.head || document.documentElement).appendChild(meta);
            }
            if (meta) {
              meta.setAttribute('content', 'width=$targetWidthPx, initial-scale=$scaleFormatted, minimum-scale=0.2, maximum-scale=5.0, user-scalable=yes');
            }
          } catch (e) {}
        })();
        """.trimIndent()
      } else {
        """
        (function() {
          try {
            var meta = document.querySelector('meta[name="viewport"]');
            if (meta) {
              meta.setAttribute('content', 'width=device-width, initial-scale=1.0, maximum-scale=5.0, user-scalable=yes');
            }
          } catch (e) {}
        })();
        """.trimIndent()
      }
    runCatching { webView.evaluateJavascript(js, null) }
  }

  fun flushCookies() {
    runCatching { CookieManager.getInstance().flush() }
  }

  fun triggerServerLogoff(webView: WebView?, serverUrl: String?) {
    if (webView == null) return
    val baseOrigin =
      runCatching {
        val raw = serverUrl?.takeIf { it.isNotBlank() } ?: webView.url ?: return@runCatching ""
        val uri = android.net.Uri.parse(raw)
        if (!uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()) "${uri.scheme}://${uri.host}" else ""
      }.getOrDefault("")

    val js =
      """
      (function() {
        try {
          var candidates = document.querySelectorAll('a, button, [role="menuitem"], [role="button"]');
          for (var i = 0; i < candidates.length; i++) {
            var el = candidates[i];
            var txt = ((el.innerText || '') + ' ' + (el.getAttribute('aria-label') || '') + ' ' + (el.getAttribute('title') || '')).toLowerCase();
            if (txt.indexOf('log off') >= 0 || txt.indexOf('logoff') >= 0 || txt.indexOf('log out') >= 0 || txt.indexOf('logout') >= 0 || txt.indexOf('sign out') >= 0) {
              el.click();
              break;
            }
          }
          var origin = '$baseOrigin';
          if (origin) {
            fetch(origin + '/OneStreamWeb/Logoff', { method: 'POST', credentials: 'include' }).catch(function(){});
            fetch(origin + '/logoff', { method: 'GET', credentials: 'include' }).catch(function(){});
            fetch(origin + '/logout', { method: 'GET', credentials: 'include' }).catch(function(){});
          }
        } catch (e) {}
      })();
      """.trimIndent()
    runCatching { webView.evaluateJavascript(js, null) }
  }

  fun clearAllSessionData(context: Context, webViews: List<WebView>) {
    runCatching {
      CookieManager.getInstance().apply {
        removeSessionCookies(null)
        removeAllCookies(null)
        flush()
      }
    }
    runCatching { WebStorage.getInstance().deleteAllData() }
    runCatching {
      @Suppress("DEPRECATION")
      android.webkit.WebViewDatabase.getInstance(context).apply {
        clearHttpAuthUsernamePassword()
        clearFormData()
      }
    }
    webViews.forEach { view ->
      runCatching {
        view.clearCache(true)
        view.clearHistory()
        view.clearFormData()
      }
    }
    runCatching { File(context.cacheDir, "downloads").deleteRecursively() }
    runCatching { OneStreamDefaults.resetConnectionPreferences(context) }
  }

  fun safeDestroy(webView: WebView?) {
    if (webView == null) return
    runCatching {
      (webView.parent as? ViewGroup)?.removeView(webView)
      webView.stopLoading()
      webView.onPause()
      webView.clearHistory()
      webView.removeAllViews()
      webView.destroy()
    }
  }
}

sealed class ActiveWebPrompt {
  data class Alert(
    val message: String,
    val result: JsResult,
  ) : ActiveWebPrompt()

  data class Confirm(
    val message: String,
    val result: JsResult,
  ) : ActiveWebPrompt()

  data class TextInput(
    val message: String,
    val defaultValue: String,
    val result: JsPromptResult,
  ) : ActiveWebPrompt()
}

@Composable
fun WebPromptDialogHost(
  activePrompt: ActiveWebPrompt?,
  onDismissed: () -> Unit,
) {
  if (activePrompt == null) return

  when (activePrompt) {
    is ActiveWebPrompt.Alert -> {
      AlertDialog(
        onDismissRequest = {
          activePrompt.result.confirm()
          onDismissed()
        },
        title = { Text(stringResource(R.string.app_name)) },
        text = { Text(activePrompt.message) },
        confirmButton = {
          TextButton(
            onClick = {
              activePrompt.result.confirm()
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.prompt_ok))
          }
        },
      )
    }

    is ActiveWebPrompt.Confirm -> {
      AlertDialog(
        onDismissRequest = {
          activePrompt.result.cancel()
          onDismissed()
        },
        title = { Text(stringResource(R.string.app_name)) },
        text = { Text(activePrompt.message) },
        confirmButton = {
          TextButton(
            onClick = {
              activePrompt.result.confirm()
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.prompt_ok))
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              activePrompt.result.cancel()
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.vpn_dialog_cancel))
          }
        },
      )
    }

    is ActiveWebPrompt.TextInput -> {
      var text by remember(activePrompt) { mutableStateOf(activePrompt.defaultValue) }
      AlertDialog(
        onDismissRequest = {
          activePrompt.result.cancel()
          onDismissed()
        },
        title = { Text(stringResource(R.string.app_name)) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (activePrompt.message.isNotBlank()) {
              Text(activePrompt.message)
            }
            OutlinedTextField(
              value = text,
              onValueChange = { text = it },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        },
        confirmButton = {
          TextButton(
            onClick = {
              activePrompt.result.confirm(text)
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.prompt_ok))
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              activePrompt.result.cancel()
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.vpn_dialog_cancel))
          }
        },
      )
    }
  }
}

suspend fun downloadAndOpenWebFile(
  context: Context,
  url: String,
  userAgent: String,
  contentDisposition: String?,
  mimeType: String?,
): Result<String> =
  withContext(Dispatchers.IO) {
    var connection: HttpURLConnection? = null
    try {
      val cookies = CookieManager.getInstance().getCookie(url)
      connection =
        (URL(url).openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 20_000
          readTimeout = 45_000
          instanceFollowRedirects = true
          setRequestProperty("User-Agent", userAgent)
          if (!cookies.isNullOrBlank()) {
            setRequestProperty("Cookie", cookies)
          }
        }
      val code = connection.responseCode
      if (code !in 200..299) {
        return@withContext Result.failure(IllegalStateException("HTTP $code"))
      }

      val resolvedMime =
        mimeType?.substringBefore(';')?.trim()?.takeIf { it.isNotBlank() && it != "application/octet-stream" }
          ?: connection.contentType?.substringBefore(';')?.trim()
      val guessedName =
        URLUtil.guessFileName(url, contentDisposition, resolvedMime)
          .replace(Regex("[^A-Za-z0-9._ -]"), "_")
          .ifBlank { "OneStream_Document_${System.currentTimeMillis()}" }

      val downloadsDir = File(context.cacheDir, "downloads").apply { mkdirs() }
      val targetFile = File(downloadsDir, guessedName)
      connection.inputStream.use { input ->
        FileOutputStream(targetFile).use { output ->
          input.copyTo(output)
        }
      }

      val finalMime =
        resolvedMime
          ?: MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(targetFile.extension.lowercase())
          ?: "*/*"

      val contentUri =
        FileProvider.getUriForFile(
          context,
          "${context.packageName}.provider",
          targetFile,
        )

      val viewIntent =
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(contentUri, finalMime)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }

      withContext(Dispatchers.Main) {
        try {
          context.startActivity(viewIntent)
        } catch (_: Exception) {
          val chooser =
            Intent.createChooser(viewIntent, guessedName)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(chooser)
        }
      }

      Result.success(guessedName)
    } catch (e: Exception) {
      Result.failure(e)
    } finally {
      connection?.disconnect()
    }
  }
