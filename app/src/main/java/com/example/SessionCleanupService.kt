package com.example

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Process
import kotlin.system.exitProcess

/**
 * Lightweight task-removal listener that wipes all WebView cookies, session storage,
 * caches, and connection preferences as soon as the user swipes OneStream away from Recents.
 */
class SessionCleanupService : Service() {
  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    return START_NOT_STICKY
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    val ctx = applicationContext
    runCatching { OneStreamDefaults.resetConnectionPreferences(ctx) }
    runCatching { OneStreamWebConfig.clearAllSessionData(ctx, emptyList()) }
    Handler(Looper.getMainLooper()).postDelayed({
      stopSelf()
      Process.killProcess(Process.myPid())
      exitProcess(0)
    }, 150L)
    super.onTaskRemoved(rootIntent)
  }
}
