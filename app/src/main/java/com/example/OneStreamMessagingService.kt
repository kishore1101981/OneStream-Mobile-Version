package com.example

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.runBlocking

class OneStreamMessagingService : FirebaseMessagingService() {
  override fun onNewToken(token: String) {
    super.onNewToken(token)
    subscribeToUpdatesTopic()
  }

  override fun onMessageReceived(message: RemoteMessage) {
    super.onMessageReceived(message)
    val installedVersion = OneStreamDefaults.getAppVersionName(this)
    val pushedTag =
      message.data["tag_name"]
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: message.data["version"]
          ?.trim()
          ?.takeIf { it.isNotBlank() }
          ?.let { if (it.startsWith("v", ignoreCase = true)) it else "v$it" }

    if (pushedTag != null) {
      if (GitHubUpdater.isRemoteNewer(pushedTag, installedVersion)) {
        val info =
          ReleaseUpdateInfo(
            tagName = pushedTag,
            apkDownloadUrl = message.data["apk_url"].orEmpty(),
            apkFileName = "OneStream-$pushedTag.apk",
            releaseNotes = message.data["notes"].orEmpty(),
          )
        UpdateNotifier.showUpdateNotification(
          context = this,
          info = info,
          installedVersion = installedVersion,
        )
      }
      return
    }

    runBlocking {
      when (val result = GitHubUpdater.checkLatestRelease(installedVersion)) {
        is UpdateCheckOutcome.UpdateAvailable -> {
          UpdateNotifier.showUpdateNotification(
            context = this@OneStreamMessagingService,
            info = result.info,
            installedVersion = installedVersion,
          )
        }
        is UpdateCheckOutcome.UpToDate -> {
          UpdateNotifier.cancelUpdateNotification(this@OneStreamMessagingService)
        }
        is UpdateCheckOutcome.Error -> Unit
      }
    }
  }

  companion object {
    const val UPDATES_TOPIC = "onestream_updates"

    fun subscribeToUpdatesTopic() {
      runCatching {
        FirebaseMessaging.getInstance().subscribeToTopic(UPDATES_TOPIC)
      }
    }
  }
}
