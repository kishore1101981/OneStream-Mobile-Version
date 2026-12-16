package com.example

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object OneStreamDefaults {
  const val DEFAULT_SERVER_URL = "https://boydcorp.onestreamcloud.com"
  const val CISCO_PACKAGE_NAME = "com.cisco.anyconnect.vpn.android.avf"
  const val GITHUB_LATEST_RELEASE_URL =
    "https://api.github.com/repos/kishore1101981/OneStream-Mobile-Version/releases/latest"
  private const val PREFS_NAME = "onestream_mobile_prefs"
  private const val KEY_SAVED_SERVERS = "saved_servers"
  private const val KEY_LAST_SERVER = "last_server"

  fun normalizeServerUrl(rawInput: String): String {
    val trimmed = rawInput.trim().ifBlank { DEFAULT_SERVER_URL }
    val withScheme =
      if (
        trimmed.startsWith("https://", ignoreCase = true) ||
          trimmed.startsWith("http://", ignoreCase = true)
      ) {
        trimmed
      } else {
        "https://$trimmed"
      }

    var clean = withScheme.trimEnd('/')
    val lower = clean.lowercase()
    clean =
      when {
        lower.endsWith("/onestreamweb") ->
          clean.substring(0, clean.length - "/onestreamweb".length) + "/applications"
        lower.contains("/onestreamweb/") ->
          clean.replace(Regex("/onestreamweb/", RegexOption.IGNORE_CASE), "/applications/")
        lower.endsWith("/applications") -> clean
        else -> "$clean/applications"
      }
    return clean
  }

  fun getSavedServers(context: Context): List<String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val stored = prefs.getStringSet(KEY_SAVED_SERVERS, null)?.toList().orEmpty()
    return if (stored.isEmpty()) {
      listOf(DEFAULT_SERVER_URL)
    } else {
      stored.sorted()
    }
  }

  fun getLastServer(context: Context): String {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getString(KEY_LAST_SERVER, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
  }

  fun saveServer(context: Context, url: String) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val existing = prefs.getStringSet(KEY_SAVED_SERVERS, emptySet())?.toMutableSet() ?: mutableSetOf()
    val cleanInput = url.trim().trimEnd('/')
    if (cleanInput.isNotEmpty()) {
      existing.add(cleanInput)
    }
    prefs.edit()
      .putStringSet(KEY_SAVED_SERVERS, existing)
      .putString(KEY_LAST_SERVER, cleanInput.ifEmpty { DEFAULT_SERVER_URL })
      .apply()
  }

  fun getAppVersionName(context: Context): String {
    return try {
      val info =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.PackageInfoFlags.of(0),
          )
        } else {
          @Suppress("DEPRECATION")
          context.packageManager.getPackageInfo(context.packageName, 0)
        }
      info.versionName ?: "1.0.0"
    } catch (_: Exception) {
      "1.0.0"
    }
  }
}

sealed class VpnCheckResult {
  data object Connected : VpnCheckResult()
  data class LaunchRequired(val launchIntent: Intent) : VpnCheckResult()
  data object NotInstalled : VpnCheckResult()
}

object VpnHelper {
  fun isVpnConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    @Suppress("DEPRECATION")
    return cm.allNetworks.any { network ->
      cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    }
  }

  fun checkVpnStatus(context: Context): VpnCheckResult {
    if (isVpnConnected(context)) {
      return VpnCheckResult.Connected
    }
    val launchIntent = context.packageManager.getLaunchIntentForPackage(OneStreamDefaults.CISCO_PACKAGE_NAME)
    return if (launchIntent != null) {
      VpnCheckResult.LaunchRequired(launchIntent)
    } else {
      VpnCheckResult.NotInstalled
    }
  }

  fun isPlayStoreInstalled(context: Context): Boolean {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
          "com.android.vending",
          android.content.pm.PackageManager.PackageInfoFlags.of(0),
        )
      } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo("com.android.vending", 0)
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  fun openCiscoInPlayStore(context: Context) {
    val marketIntent =
      Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=${OneStreamDefaults.CISCO_PACKAGE_NAME}"),
      ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
      context.startActivity(marketIntent)
    } catch (_: Exception) {
      val webIntent =
        Intent(
          Intent.ACTION_VIEW,
          Uri.parse("https://play.google.com/store/apps/details?id=${OneStreamDefaults.CISCO_PACKAGE_NAME}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(webIntent)
    }
  }
}

sealed class ReachabilityResult {
  data class Success(val normalizedUrl: String, val statusCode: Int) : ReachabilityResult()
  data class Failure(val reason: String) : ReachabilityResult()
}

suspend fun checkServerReachability(targetUrl: String): ReachabilityResult =
  withContext(Dispatchers.IO) {
    var connection: HttpURLConnection? = null
    try {
      val url = URL(targetUrl)
      connection =
        (url.openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 10_000
          readTimeout = 10_000
          instanceFollowRedirects = true
          setRequestProperty(
            "User-Agent",
            "Mozilla/5.0 (X11; Linux x86_64; rv:136.0) Gecko/20100101 Firefox/136.0",
          )
          setRequestProperty(
            "Accept",
            "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
          )
        }
      val code = connection.responseCode
      if (code in 200..499) {
        ReachabilityResult.Success(targetUrl, code)
      } else {
        ReachabilityResult.Failure("HTTP $code")
      }
    } catch (e: Exception) {
      ReachabilityResult.Failure(e.localizedMessage ?: "Network error")
    } finally {
      connection?.disconnect()
    }
  }

data class ReleaseUpdateInfo(
  val tagName: String,
  val apkDownloadUrl: String,
  val apkFileName: String,
)

sealed class UpdateCheckOutcome {
  data class UpdateAvailable(val info: ReleaseUpdateInfo) : UpdateCheckOutcome()
  data object UpToDate : UpdateCheckOutcome()
  data class Error(val message: String) : UpdateCheckOutcome()
}

object GitHubUpdater {
  private fun extractBuildNumberAfterLastDot(versionString: String): Int? {
    val cleaned = versionString.trim().removePrefix("v").removePrefix("V")
    val lastDotIndex = cleaned.lastIndexOf('.')
    if (lastDotIndex == -1 || lastDotIndex == cleaned.lastIndex) return null
    val suffix = cleaned.substring(lastDotIndex + 1).takeWhile { it.isDigit() }
    return suffix.toIntOrNull()
  }

  suspend fun checkLatestRelease(installedVersion: String): UpdateCheckOutcome =
    withContext(Dispatchers.IO) {
      var connection: HttpURLConnection? = null
      try {
        val url = URL(OneStreamDefaults.GITHUB_LATEST_RELEASE_URL)
        connection =
          (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "OneStreamMobile-Android")
          }
        val code = connection.responseCode
        if (code == 404) {
          return@withContext UpdateCheckOutcome.UpToDate
        }
        if (code !in 200..299) {
          return@withContext UpdateCheckOutcome.Error("HTTP $code")
        }

        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        val tagName = json.optString("tag_name", "")
        val remoteBuild = extractBuildNumberAfterLastDot(tagName)
        val localBuild = extractBuildNumberAfterLastDot(installedVersion)

        if (remoteBuild == null || localBuild == null || remoteBuild <= localBuild) {
          return@withContext UpdateCheckOutcome.UpToDate
        }

        val assets = json.optJSONArray("assets")
        if (assets != null) {
          for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            val name = asset.optString("name", "")
            val downloadUrl = asset.optString("browser_download_url", "")
            if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
              return@withContext UpdateCheckOutcome.UpdateAvailable(
                ReleaseUpdateInfo(
                  tagName = tagName,
                  apkDownloadUrl = downloadUrl,
                  apkFileName = name,
                )
              )
            }
          }
        }
        UpdateCheckOutcome.UpToDate
      } catch (e: Exception) {
        UpdateCheckOutcome.Error(e.localizedMessage ?: "Network error")
      } finally {
        connection?.disconnect()
      }
    }

  suspend fun downloadApkToCache(context: Context, update: ReleaseUpdateInfo): Result<File> =
    withContext(Dispatchers.IO) {
      var connection: HttpURLConnection? = null
      try {
        val url = URL(update.apkDownloadUrl)
        connection =
          (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "OneStreamMobile-Android")
          }
        val code = connection.responseCode
        if (code !in 200..299) {
          return@withContext Result.failure(IllegalStateException("HTTP $code"))
        }

        val safeName = update.apkFileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val outFile = File(context.cacheDir, safeName)
        connection.inputStream.use { input ->
          FileOutputStream(outFile).use { output ->
            input.copyTo(output)
          }
        }
        Result.success(outFile)
      } catch (e: Exception) {
        Result.failure(e)
      } finally {
        connection?.disconnect()
      }
    }

  fun launchApkInstaller(context: Context, apkFile: File) {
    val contentUri =
      FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        apkFile,
      )
    val installIntent =
      Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(contentUri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    context.startActivity(installIntent)
  }
}
