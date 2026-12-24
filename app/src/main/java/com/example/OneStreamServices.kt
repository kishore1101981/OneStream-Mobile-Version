package com.example

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object OneStreamDefaults {
  const val DEFAULT_SERVER_URL = "https://boydcorp.onestreamcloud.com"
  const val CISCO_PACKAGE_NAME = "com.cisco.anyconnect.vpn.android.avf"
  const val GLOBAL_PROTECT_PACKAGE_NAME = "com.paloaltonetworks.globalprotect"
  const val GITHUB_LATEST_RELEASE_URL =
    "https://api.github.com/repos/kishore1101981/OneStream-Mobile-Version/releases/latest"
  private const val PREFS_NAME = "onestream_mobile_prefs"
  private const val KEY_SAVED_SERVERS = "saved_servers"
  private const val KEY_LAST_SERVER = "last_server"
  private const val KEY_LAST_NOTIFIED_VERSION = "last_notified_version"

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

  fun clearLegacyVpnPreference(context: Context) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    if (prefs.contains("last_vpn_client")) {
      prefs.edit().remove("last_vpn_client").commit()
    }
  }

  fun resetConnectionPreferences(context: Context) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit()
      .remove(KEY_SAVED_SERVERS)
      .remove(KEY_LAST_SERVER)
      .remove("last_vpn_client")
      .commit()
  }

  fun getLastNotifiedVersion(context: Context): String {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getString(KEY_LAST_NOTIFIED_VERSION, "").orEmpty()
  }

  fun saveLastNotifiedVersion(context: Context, tagName: String) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(KEY_LAST_NOTIFIED_VERSION, tagName).apply()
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
      info.versionName?.takeIf { it.isNotBlank() } ?: BuildConfig.VERSION_NAME
    } catch (_: Exception) {
      BuildConfig.VERSION_NAME
    }
  }
}

enum class VpnClient(
  val packageName: String,
  val labelRes: Int,
  val vendorRes: Int,
  val alternatePackages: List<String> = emptyList(),
) {
  GLOBAL_PROTECT(
    packageName = OneStreamDefaults.GLOBAL_PROTECT_PACKAGE_NAME,
    labelRes = R.string.vpn_client_globalprotect,
    vendorRes = R.string.vpn_client_globalprotect_vendor,
  ),
  CISCO(
    packageName = OneStreamDefaults.CISCO_PACKAGE_NAME,
    labelRes = R.string.vpn_client_cisco,
    vendorRes = R.string.vpn_client_cisco_vendor,
  ),
  FORTICLIENT(
    packageName = "com.fortinet.forticlient_vpn",
    labelRes = R.string.vpn_client_forticlient,
    vendorRes = R.string.vpn_client_forticlient_vendor,
    alternatePackages = listOf("com.fortinet.forticlient", "com.fortinet.forticlient.lite"),
  ),
  ZSCALER(
    packageName = "zscaler.com.zscaler",
    labelRes = R.string.vpn_client_zscaler,
    vendorRes = R.string.vpn_client_zscaler_vendor,
  ),
  IVANTI(
    packageName = "net.pulsesecure.pulsesecure",
    labelRes = R.string.vpn_client_ivanti,
    vendorRes = R.string.vpn_client_ivanti_vendor,
  ),
  CHECKPOINT(
    packageName = "com.checkpoint.VPN",
    labelRes = R.string.vpn_client_checkpoint,
    vendorRes = R.string.vpn_client_checkpoint_vendor,
  ),
  OPENVPN(
    packageName = "net.openvpn.openvpn",
    labelRes = R.string.vpn_client_openvpn,
    vendorRes = R.string.vpn_client_openvpn_vendor,
  ),
  WIREGUARD(
    packageName = "com.wireguard.android",
    labelRes = R.string.vpn_client_wireguard,
    vendorRes = R.string.vpn_client_wireguard_vendor,
  ),
  TAILSCALE(
    packageName = "com.tailscale.ipn",
    labelRes = R.string.vpn_client_tailscale,
    vendorRes = R.string.vpn_client_tailscale_vendor,
  ),
}

sealed class VpnCheckResult {
  data object Connected : VpnCheckResult()
  data class LaunchRequired(val launchIntent: Intent, val client: VpnClient) : VpnCheckResult()
  data class NotInstalled(val client: VpnClient) : VpnCheckResult()
}

sealed class VpnDisconnectResult {
  data object AlreadyDisconnected : VpnDisconnectResult()
  data object SilentDisconnectSent : VpnDisconnectResult()
  data class OpenedVpnClient(val client: VpnClient) : VpnDisconnectResult()
  data object OpenedSystemSettings : VpnDisconnectResult()
  data object Failed : VpnDisconnectResult()
}

enum class VpnState {
  DISCONNECTED,
  CONNECTED,
  ISSUE,
}

object VpnHelper {
  fun findVpnNetwork(context: Context): Network? {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return null
    val active = cm.activeNetwork
    if (active != null && cm.getNetworkCapabilities(active)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
      return active
    }
    @Suppress("DEPRECATION")
    return cm.allNetworks.firstOrNull { network ->
      cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    }
  }

  fun findActiveVpnNetwork(context: Context): Network? {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return null
    @Suppress("DEPRECATION")
    val candidates =
      buildList {
        cm.activeNetwork?.let { add(it) }
        addAll(cm.allNetworks)
      }.distinct()
    return candidates.firstOrNull { network ->
      val caps = cm.getNetworkCapabilities(network) ?: return@firstOrNull false
      if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return@firstOrNull false
      val notSuspended =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
        } else {
          true
        }
      val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
      val hasAddress = cm.getLinkProperties(network)?.linkAddresses?.isNotEmpty() == true
      notSuspended && hasInternet && hasAddress
    }
  }

  fun inspectVpnState(context: Context): VpnState {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return VpnState.DISCONNECTED
    @Suppress("DEPRECATION")
    val vpnNetworks =
      buildList {
        cm.activeNetwork?.let { add(it) }
        addAll(cm.allNetworks)
      }.distinct().filter { network ->
        cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
      }

    if (vpnNetworks.isEmpty()) return VpnState.DISCONNECTED

    val hasHealthyTunnel =
      vpnNetworks.any { network ->
        val caps = cm.getNetworkCapabilities(network) ?: return@any false
        val notSuspended =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
          } else {
            true
          }
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val hasAddress = cm.getLinkProperties(network)?.linkAddresses?.isNotEmpty() == true
        notSuspended && hasInternet && hasAddress
      }

    return if (hasHealthyTunnel) VpnState.CONNECTED else VpnState.ISSUE
  }

  fun isVpnConnected(context: Context): Boolean {
    return inspectVpnState(context) == VpnState.CONNECTED
  }

  fun resolveLaunchIntent(context: Context, client: VpnClient): Intent? {
    val pm = context.packageManager
    val primary = pm.getLaunchIntentForPackage(client.packageName)
    if (primary != null) return primary
    for (altPkg in client.alternatePackages) {
      val altIntent = pm.getLaunchIntentForPackage(altPkg)
      if (altIntent != null) return altIntent
    }
    return null
  }

  fun isClientInstalled(context: Context, client: VpnClient): Boolean {
    return resolveLaunchIntent(context, client) != null
  }

  fun checkVpnStatus(
    context: Context,
    client: VpnClient,
  ): VpnCheckResult {
    if (isVpnConnected(context)) {
      return VpnCheckResult.Connected
    }
    val launchIntent = resolveLaunchIntent(context, client)
    return if (launchIntent != null) {
      VpnCheckResult.LaunchRequired(launchIntent, client)
    } else {
      VpnCheckResult.NotInstalled(client)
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

  fun openVpnInPlayStore(
    context: Context,
    client: VpnClient,
  ) {
    val marketIntent =
      Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=${client.packageName}"),
      ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
      context.startActivity(marketIntent)
    } catch (_: Exception) {
      val webIntent =
        Intent(
          Intent.ACTION_VIEW,
          Uri.parse("https://play.google.com/store/apps/details?id=${client.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(webIntent)
    }
  }

  fun getInstalledClients(context: Context): List<VpnClient> {
    return VpnClient.entries.filter { isClientInstalled(context, it) }
  }

  private fun tryCiscoSilentDisconnect(context: Context): Boolean {
    val targetedDisconnect =
      Intent(Intent.ACTION_VIEW, Uri.parse("anyconnect://disconnect")).apply {
        setPackage(OneStreamDefaults.CISCO_PACKAGE_NAME)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      }
    if (targetedDisconnect.resolveActivity(context.packageManager) != null) {
      return runCatching { context.startActivity(targetedDisconnect) }.isSuccess
    }
    val genericDisconnect =
      Intent(Intent.ACTION_VIEW, Uri.parse("anyconnect://disconnect")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      }
    if (genericDisconnect.resolveActivity(context.packageManager) != null) {
      return runCatching { context.startActivity(genericDisconnect) }.isSuccess
    }
    return false
  }

  fun disconnectVpn(context: Context): VpnDisconnectResult {
    if (!isVpnConnected(context)) return VpnDisconnectResult.AlreadyDisconnected

    // Never recall a stale "last VPN" from memory; if multiple (or zero listed) VPNs are installed,
    // open Android System VPN Settings so the user always disconnects whichever VPN is actually connected.
    val installedClients = getInstalledClients(context)
    if (installedClients.size == 1) {
      val soleClient = installedClients.first()
      if (soleClient == VpnClient.CISCO && tryCiscoSilentDisconnect(context)) {
        return VpnDisconnectResult.SilentDisconnectSent
      }
      val soleIntent = resolveLaunchIntent(context, soleClient)
      if (soleIntent != null) {
        soleIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(soleIntent) }.isSuccess) {
          return VpnDisconnectResult.OpenedVpnClient(soleClient)
        }
      }
    }

    return if (openSystemVpnSettings(context)) {
      VpnDisconnectResult.OpenedSystemSettings
    } else {
      VpnDisconnectResult.Failed
    }
  }

  fun openSystemVpnSettings(context: Context): Boolean {
    val vpnSettingsIntent =
      Intent(Settings.ACTION_VPN_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (runCatching { context.startActivity(vpnSettingsIntent) }.isSuccess) {
      return true
    }
    val wirelessFallback =
      Intent(Settings.ACTION_WIRELESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching { context.startActivity(wirelessFallback) }.isSuccess
  }
}

sealed class ReachabilityResult {
  data class Success(val normalizedUrl: String, val statusCode: Int) : ReachabilityResult()
  data class Failure(val reason: String) : ReachabilityResult()
}

suspend fun checkServerReachability(
  targetUrl: String,
  context: Context? = null,
): ReachabilityResult =
  withContext(Dispatchers.IO) {
    val host = runCatching { URL(targetUrl).host }.getOrNull().orEmpty().ifBlank { targetUrl }
    val maxAttempts = 2
    var lastError: Exception? = null

    for (attempt in 1..maxAttempts) {
      val vpnState = context?.let { VpnHelper.inspectVpnState(it) } ?: VpnState.DISCONNECTED
      val vpnNetwork = if (attempt == 1 && context != null) VpnHelper.findActiveVpnNetwork(context) else null
      var connection: HttpURLConnection? = null
      try {
        val url = URL(targetUrl)
        val rawConn =
          if (vpnNetwork != null) {
            runCatching { vpnNetwork.openConnection(url) }.getOrNull() ?: url.openConnection()
          } else {
            url.openConnection()
          }
        connection =
          (rawConn as HttpURLConnection).apply {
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
          runCatching { java.net.InetAddress.getByName("login.microsoftonline.com") }
          return@withContext ReachabilityResult.Success(targetUrl, code)
        } else {
          return@withContext ReachabilityResult.Failure(
            "Server error (HTTP $code) — check your VPN session or try again"
          )
        }
      } catch (e: java.net.UnknownHostException) {
        lastError = e
        if (attempt < maxAttempts) {
          delay(900L)
          continue
        }
        val msg =
          when (vpnState) {
            VpnState.CONNECTED ->
              "VPN is active, but \"$host\" could not be resolved. Verify your VPN is signed in to the right gateway or check Server Address"
            VpnState.ISSUE ->
              "VPN tunnel has an issue (suspended or no routes). Reconnect your VPN app and try again"
            VpnState.DISCONNECTED ->
              "Host \"$host\" not found — connect your company VPN first or check your organization's exact OneStream Server Address"
          }
        return@withContext ReachabilityResult.Failure(msg)
      } catch (e: javax.net.ssl.SSLException) {
        return@withContext ReachabilityResult.Failure(
          "Secure connection (SSL) failed for \"$host\". Verify your VPN session or Server Address"
        )
      } catch (e: Exception) {
        lastError = e
        if (attempt < maxAttempts && (e is java.net.SocketTimeoutException || e is java.net.ConnectException)) {
          delay(900L)
          continue
        }
        val msg =
          when {
            e is java.net.SocketTimeoutException || e is java.net.ConnectException -> {
              when (vpnState) {
                VpnState.CONNECTED ->
                  "VPN is connected, but \"$host\" did not respond. Reconnect your VPN app or check Server Address"
                VpnState.ISSUE ->
                  "VPN tunnel issue detected. Please disconnect and reconnect your VPN app"
                VpnState.DISCONNECTED ->
                  "Timed out reaching \"$host\". Connect your company VPN and try again"
              }
            }
            else -> e.localizedMessage ?: "Network error"
          }
        return@withContext ReachabilityResult.Failure(msg)
      } finally {
        connection?.disconnect()
      }
    }

    ReachabilityResult.Failure(lastError?.localizedMessage ?: "Network error")
  }

data class ReleaseUpdateInfo(
  val tagName: String,
  val apkDownloadUrl: String,
  val apkFileName: String,
  val apkSizeBytes: Long = -1L,
  val releaseNotes: String = "",
  val publishedAt: String = "",
  val releasePageUrl: String = "",
)

sealed class UpdateCheckOutcome {
  data class UpdateAvailable(val info: ReleaseUpdateInfo) : UpdateCheckOutcome()
  data object UpToDate : UpdateCheckOutcome()
  data class Error(val message: String) : UpdateCheckOutcome()
}

object GitHubUpdater {
  private fun parseVersionParts(versionString: String): List<Int> {
    val cleaned = versionString.trim().removePrefix("v").removePrefix("V")
    return cleaned
      .substringBefore('-')
      .substringBefore('+')
      .split('.')
      .mapNotNull { segment -> segment.takeWhile { it.isDigit() }.toIntOrNull() }
  }

  internal fun isRemoteNewer(remoteVersion: String, localVersion: String): Boolean {
    val remote = parseVersionParts(remoteVersion)
    val local = parseVersionParts(localVersion)
    if (remote.isEmpty() || local.isEmpty()) return false
    val maxLen = maxOf(remote.size, local.size)
    for (i in 0 until maxLen) {
      val r = remote.getOrElse(i) { 0 }
      val l = local.getOrElse(i) { 0 }
      if (r != l) return r > l
    }
    return false
  }

  suspend fun checkLatestRelease(installedVersion: String): UpdateCheckOutcome =
    withContext(Dispatchers.IO) {
      var connection: HttpURLConnection? = null
      try {
        val cacheBuster = System.currentTimeMillis()
        val url = URL("${OneStreamDefaults.GITHUB_LATEST_RELEASE_URL}?t=$cacheBuster")
        connection =
          (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            useCaches = false
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Cache-Control", "no-cache")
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
        fun JSONObject.optCleanString(key: String): String {
          if (isNull(key)) return ""
          val cleaned =
            optString(key, "")
              .replace(Regex("[\\u200B-\\u200D\\uFEFF]"), "")
              .trim()
          val stripped = cleaned.trim('"', '\'', '`', '(', ')', '[', ']', '.').trim()
          return if (
            stripped.isEmpty() ||
              stripped.equals("null", ignoreCase = true) ||
              stripped.equals("nil", ignoreCase = true) ||
              stripped.equals("none", ignoreCase = true) ||
              stripped.equals("undefined", ignoreCase = true) ||
              stripped.equals("n/a", ignoreCase = true)
          ) {
            ""
          } else {
            cleaned
          }
        }

        val tagName = json.optCleanString("tag_name")

        if (!isRemoteNewer(tagName, installedVersion)) {
          return@withContext UpdateCheckOutcome.UpToDate
        }

        val releaseNotes = json.optCleanString("body")
        val publishedRaw = json.optCleanString("published_at")
        val publishedDate = publishedRaw.substringBefore('T').takeIf { it.isNotBlank() }.orEmpty()
        val releasePageUrl = json.optCleanString("html_url")

        val assets = json.optJSONArray("assets")
        if (assets != null) {
          for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            val name = asset.optCleanString("name")
            val downloadUrl = asset.optCleanString("browser_download_url")
            val sizeBytes = asset.optLong("size", -1L)
            if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
              return@withContext UpdateCheckOutcome.UpdateAvailable(
                ReleaseUpdateInfo(
                  tagName = tagName,
                  apkDownloadUrl = downloadUrl,
                  apkFileName = name,
                  apkSizeBytes = sizeBytes,
                  releaseNotes = releaseNotes,
                  publishedAt = publishedDate,
                  releasePageUrl = releasePageUrl,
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

  private fun openFollowingRedirects(
    startUrl: String,
    rangeStart: Long,
  ): HttpURLConnection {
    var currentUrl = startUrl
    repeat(6) {
      val conn =
        (URL(currentUrl).openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 20_000
          readTimeout = 45_000
          instanceFollowRedirects = false
          setRequestProperty("User-Agent", "OneStreamMobile-Android")
          setRequestProperty("Accept", "application/octet-stream, */*")
          setRequestProperty("Accept-Encoding", "identity")
          if (rangeStart > 0L) {
            setRequestProperty("Range", "bytes=$rangeStart-")
          }
        }
      val code = conn.responseCode
      if (code in listOf(301, 302, 303, 307, 308)) {
        val location = conn.getHeaderField("Location")
        conn.disconnect()
        if (location.isNullOrBlank()) {
          throw IllegalStateException("Redirect without Location header (HTTP $code)")
        }
        currentUrl = URL(URL(currentUrl), location).toString()
      } else {
        return conn
      }
    }
    throw IllegalStateException("Too many redirects while downloading update")
  }

  suspend fun downloadApkToCache(
    context: Context,
    update: ReleaseUpdateInfo,
    onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> },
  ): Result<File> =
    withContext(Dispatchers.IO) {
      val safeName = update.apkFileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
      val outFile = File(context.cacheDir, safeName)
      val partFile = File(context.cacheDir, "$safeName.part")
      if (partFile.exists() && update.apkSizeBytes > 0L && partFile.length() > update.apkSizeBytes) {
        partFile.delete()
      }

      var lastError: Exception? = null
      val maxAttempts = 5
      for (attempt in 1..maxAttempts) {
        var connection: HttpURLConnection? = null
        try {
          val existingBytes = if (partFile.exists()) partFile.length() else 0L
          connection = openFollowingRedirects(update.apkDownloadUrl, existingBytes)
          val code = connection.responseCode

          val appendMode = code == HttpURLConnection.HTTP_PARTIAL && existingBytes > 0L
          if (code != HttpURLConnection.HTTP_OK && !appendMode) {
            if (code == 416 && partFile.exists() && update.apkSizeBytes > 0L && partFile.length() == update.apkSizeBytes) {
              if (outFile.exists()) outFile.delete()
              partFile.renameTo(outFile)
              return@withContext Result.success(outFile)
            }
            throw IllegalStateException("HTTP $code")
          }

          if (!appendMode && partFile.exists()) {
            partFile.delete()
          }

          val baseBytes = if (appendMode) existingBytes else 0L
          val contentLen = connection.contentLengthLong
          val totalBytes =
            when {
              update.apkSizeBytes > 0L -> update.apkSizeBytes
              contentLen > 0L -> baseBytes + contentLen
              else -> -1L
            }

          var downloaded = baseBytes
          onProgress(downloaded, totalBytes)

          val buffer = ByteArray(64 * 1024)
          connection.inputStream.use { input ->
            FileOutputStream(partFile, appendMode).use { output ->
              while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                output.write(buffer, 0, read)
                downloaded += read
                onProgress(downloaded, totalBytes)
              }
              output.flush()
            }
          }

          if (totalBytes > 0L && partFile.length() < totalBytes) {
            throw IllegalStateException(
              "Incomplete download (${partFile.length()} / $totalBytes bytes)"
            )
          }

          if (outFile.exists()) outFile.delete()
          if (!partFile.renameTo(outFile)) {
            partFile.copyTo(outFile, overwrite = true)
            partFile.delete()
          }
          return@withContext Result.success(outFile)
        } catch (e: Exception) {
          lastError = e
          if (attempt < maxAttempts) {
            kotlinx.coroutines.delay(1_200L * attempt)
          }
        } finally {
          connection?.disconnect()
        }
      }
      Result.failure(lastError ?: IllegalStateException("Download failed"))
    }

  fun openDownloadInBrowser(context: Context, downloadUrl: String) {
    val intent =
      Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
  }

  fun launchApkInstaller(
    context: Context,
    apkFile: File,
    chooserTitle: String? = null,
  ) {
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
    val targetIntent =
      if (!chooserTitle.isNullOrBlank()) {
        Intent.createChooser(installIntent, chooserTitle).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      } else {
        installIntent
      }
    context.startActivity(targetIntent)
  }
}
