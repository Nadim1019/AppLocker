package com.example

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.example.data.apps.InstalledAppsRepository
import com.example.data.apps.VaultRepository
import com.example.data.local.AppLockerDatabase
import com.example.data.security.DetectionEngine
import com.example.data.security.SecurityPreferencesRepository
import com.example.engine.LockCoordinator
import com.example.engine.UsageMonitorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AppLockerApp : Application() {

  lateinit var database: AppLockerDatabase
    private set

  lateinit var preferencesRepository: SecurityPreferencesRepository
    private set

  lateinit var installedAppsRepository: InstalledAppsRepository
    private set

  lateinit var vaultRepository: VaultRepository
    private set

  lateinit var lockCoordinator: LockCoordinator
    private set

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  private val screenOffReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_SCREEN_OFF) {
          lockCoordinator.onScreenOff()
        }
      }
    }

  override fun onCreate() {
    super.onCreate()
    database = AppLockerDatabase.getInstance(this)
    preferencesRepository = SecurityPreferencesRepository(this)
    installedAppsRepository = InstalledAppsRepository(this)
    vaultRepository =
      VaultRepository(
        lockedAppDao = database.lockedAppDao(),
        intruderEventDao = database.intruderEventDao(),
      )
    lockCoordinator =
      LockCoordinator(
        context = this,
        vaultRepository = vaultRepository,
        preferencesRepository = preferencesRepository,
      )

    ContextCompat.registerReceiver(
      this,
      screenOffReceiver,
      IntentFilter(Intent.ACTION_SCREEN_OFF),
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )

    appScope.launch {
      preferencesRepository.settingsFlow.collectLatest { settings ->
        val shouldRunUsageService =
          settings.isSetupComplete &&
            settings.isVaultEnabled &&
            settings.detectionEngine == DetectionEngine.USAGE_STATS
        UsageMonitorService.syncServiceState(this@AppLockerApp, shouldRunUsageService)
      }
    }
  }
}
