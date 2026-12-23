package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

object UpdateNotifier {
  const val CHANNEL_ID = "onestream_updates"
  const val NOTIFICATION_ID = 1073
  const val EXTRA_OPEN_UPDATE = "extra_open_update"
  private const val JOB_ID = 7301
  private val CHECK_INTERVAL_MS = TimeUnit.MINUTES.toMillis(15)
  private val FLEX_INTERVAL_MS = TimeUnit.MINUTES.toMillis(5)

  fun createChannel(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channel =
      NotificationChannel(
        CHANNEL_ID,
        context.getString(R.string.update_notif_channel_name),
        NotificationManager.IMPORTANCE_HIGH,
      ).apply {
        description = context.getString(R.string.update_notif_channel_desc)
        enableVibration(true)
        setShowBadge(true)
      }
    manager.createNotificationChannel(channel)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  @SuppressLint("MissingPermission")
  fun showUpdateNotification(
    context: Context,
    info: ReleaseUpdateInfo,
    installedVersion: String,
    force: Boolean = false,
  ) {
    createChannel(context)
    if (!hasNotificationPermission(context)) return
    if (!force && OneStreamDefaults.getLastNotifiedVersion(context) == info.tagName) {
      return
    }

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
          Intent.FLAG_ACTIVITY_CLEAR_TOP or
          Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(EXTRA_OPEN_UPDATE, true)
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        NOTIFICATION_ID,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val title = context.getString(R.string.update_notif_title, info.tagName)
    val body = context.getString(R.string.update_notif_body, installedVersion)

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_system_update)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_STATUS)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

    runCatching {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
      OneStreamDefaults.saveLastNotifiedVersion(context, info.tagName)
    }
  }

  fun cancelUpdateNotification(context: Context) {
    runCatching {
      NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
  }

  fun schedulePeriodicUpdateCheck(context: Context) {
    val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
    val existing = scheduler.allPendingJobs.firstOrNull { it.id == JOB_ID }
    if (existing != null && existing.intervalMillis == CHECK_INTERVAL_MS) return

    val component = ComponentName(context, UpdateCheckJobService::class.java)
    val jobInfo =
      JobInfo.Builder(JOB_ID, component)
        .setPeriodic(CHECK_INTERVAL_MS, FLEX_INTERVAL_MS)
        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
        .setPersisted(true)
        .build()
    runCatching { scheduler.schedule(jobInfo) }
  }
}

class UpdateCheckJobService : JobService() {
  private var serviceScope: CoroutineScope? = null
  private var checkJob: Job? = null

  override fun onStartJob(params: JobParameters?): Boolean {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    serviceScope = scope
    checkJob =
      scope.launch {
        try {
          val installedVersion = OneStreamDefaults.getAppVersionName(this@UpdateCheckJobService)
          when (val result = GitHubUpdater.checkLatestRelease(installedVersion)) {
            is UpdateCheckOutcome.UpdateAvailable -> {
              UpdateNotifier.showUpdateNotification(
                context = this@UpdateCheckJobService,
                info = result.info,
                installedVersion = installedVersion,
              )
            }
            is UpdateCheckOutcome.UpToDate -> {
              UpdateNotifier.cancelUpdateNotification(this@UpdateCheckJobService)
            }
            is UpdateCheckOutcome.Error -> Unit
          }
        } finally {
          jobFinished(params, false)
        }
      }
    return true
  }

  override fun onStopJob(params: JobParameters?): Boolean {
    checkJob?.cancel()
    serviceScope?.cancel()
    serviceScope = null
    return true
  }
}

class UpdateRescheduleReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    if (action == Intent.ACTION_MY_PACKAGE_REPLACED || action == Intent.ACTION_BOOT_COMPLETED) {
      UpdateNotifier.createChannel(context)
      UpdateNotifier.schedulePeriodicUpdateCheck(context)
    }
  }
}
