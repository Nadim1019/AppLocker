package com.example.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.AppLockerApp
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class UsageMonitorService : Service() {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var pollingJob: Job? = null
  private var lastEventTimestamp = System.currentTimeMillis() - 2_000L

  private val screenReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
          Intent.ACTION_SCREEN_ON -> startPollingIfInteractive()
          Intent.ACTION_SCREEN_OFF -> {
            stopPolling()
            (application as? AppLockerApp)?.lockCoordinator?.onScreenOff()
          }
        }
      }
    }

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
    startForeground(NOTIFICATION_ID, buildNotification())

    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_SCREEN_ON)
        addAction(Intent.ACTION_SCREEN_OFF)
      }
    ContextCompat.registerReceiver(
      this,
      screenReceiver,
      filter,
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    startPollingIfInteractive()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    startPollingIfInteractive()
    return START_STICKY
  }

  override fun onDestroy() {
    stopPolling()
    runCatching { unregisterReceiver(screenReceiver) }
    scope.cancel()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  private fun startPollingIfInteractive() {
    val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
    if (!powerManager.isInteractive) return
    if (pollingJob?.isActive == true) return

    val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val app = application as? AppLockerApp ?: return

    pollingJob =
      scope.launch {
        while (isActive) {
          val now = System.currentTimeMillis()
          val events = usageStatsManager.queryEvents(lastEventTimestamp, now)
          val event = UsageEvents.Event()
          var latestPkg: String? = null
          var latestTime = lastEventTimestamp

          while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val isForegroundEvent =
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
              } else {
                @Suppress("DEPRECATION")
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
              }
            if (isForegroundEvent && event.timeStamp >= latestTime) {
              latestTime = event.timeStamp
              latestPkg = event.packageName
            }
          }

          lastEventTimestamp = (now - 300L).coerceAtLeast(latestTime)
          if (!latestPkg.isNullOrBlank()) {
            app.lockCoordinator.onForegroundPackageChanged(latestPkg)
          }
          delay(POLL_INTERVAL_MS)
        }
      }
  }

  private fun stopPolling() {
    pollingJob?.cancel()
    pollingJob = null
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            getString(R.string.usage_monitor_channel_name),
            NotificationManager.IMPORTANCE_MIN,
          )
          .apply {
            description = getString(R.string.usage_monitor_channel_description)
            setShowBadge(false)
          }
      manager.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(): Notification {
    val openAppIntent =
      PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.ic_lock_lock)
      .setContentTitle(getString(R.string.usage_monitor_notification_title))
      .setContentText(getString(R.string.usage_monitor_notification_text))
      .setContentIntent(openAppIntent)
      .setOngoing(true)
      .setSilent(true)
      .setPriority(NotificationCompat.PRIORITY_MIN)
      .build()
  }

  companion object {
    private const val CHANNEL_ID = "applocker_usage_monitor"
    private const val NOTIFICATION_ID = 4091
    private const val POLL_INTERVAL_MS = 750L

    fun syncServiceState(context: Context, shouldRun: Boolean) {
      val intent = Intent(context, UsageMonitorService::class.java)
      if (shouldRun && PermissionHelper.isUsageStatsPermissionGranted(context)) {
        ContextCompat.startForegroundService(context, intent)
      } else {
        context.stopService(intent)
      }
    }
  }
}
