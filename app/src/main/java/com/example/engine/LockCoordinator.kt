package com.example.engine

import android.content.Context
import android.content.Intent
import com.example.data.apps.VaultRepository
import com.example.data.security.RelockPolicy
import com.example.data.security.SecurityPreferencesRepository
import com.example.data.security.SecuritySettings
import com.example.lock.LockOverlayActivity
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class LockCoordinator(
  private val context: Context,
  private val vaultRepository: VaultRepository,
  private val preferencesRepository: SecurityPreferencesRepository,
) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  @Volatile private var lockedPackages: Set<String> = emptySet()
  @Volatile private var currentSettings: SecuritySettings = SecuritySettings()
  @Volatile private var lastLaunchedPackage: String? = null
  @Volatile private var lastLaunchTimestamp: Long = 0L
  @Volatile private var activeUnlockedPackage: String? = null

  private val unlockedPackages = ConcurrentHashMap<String, Long>()

  init {
    scope.launch {
      vaultRepository.lockedPackageNames.collectLatest { names ->
        lockedPackages = names.toHashSet()
      }
    }
    scope.launch {
      preferencesRepository.settingsFlow.collectLatest { settings ->
        currentSettings = settings
      }
    }
  }

  fun onForegroundPackageChanged(packageName: String) {
    if (packageName.isBlank()) return
    if (packageName in IGNORED_SYSTEM_PACKAGES) return
    if (packageName == context.packageName) return

    val settings = currentSettings
    if (!settings.isSetupComplete || !settings.isVaultEnabled) return

    if (settings.relockPolicy == RelockPolicy.IMMEDIATE && packageName != activeUnlockedPackage) {
      unlockedPackages.clear()
      activeUnlockedPackage = null
    }

    if (!shouldInterceptPackage(packageName)) return

    val now = System.currentTimeMillis()
    if (packageName == lastLaunchedPackage && (now - lastLaunchTimestamp) < LAUNCH_DEBOUNCE_MS) {
      return
    }
    lastLaunchedPackage = packageName
    lastLaunchTimestamp = now

    val intent =
      Intent(context, LockOverlayActivity::class.java).apply {
        addFlags(
          Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
            Intent.FLAG_ACTIVITY_NO_ANIMATION
        )
        putExtra(LockOverlayActivity.EXTRA_TARGET_PACKAGE, packageName)
      }
    runCatching { context.startActivity(intent) }
  }

  fun shouldInterceptPackage(packageName: String): Boolean {
    val settings = currentSettings
    if (!settings.isSetupComplete || !settings.isVaultEnabled) return false
    if (packageName !in lockedPackages) return false

    val unlockedAt = unlockedPackages[packageName] ?: return true
    val now = System.currentTimeMillis()
    val valid =
      when (settings.relockPolicy) {
        RelockPolicy.IMMEDIATE -> packageName == activeUnlockedPackage
        RelockPolicy.ONE_MINUTE -> (now - unlockedAt) < settings.relockPolicy.graceMillis
        RelockPolicy.SCREEN_OFF -> true
      }

    if (!valid) {
      unlockedPackages.remove(packageName)
    }
    return !valid
  }

  fun markUnlocked(packageName: String) {
    unlockedPackages[packageName] = System.currentTimeMillis()
    activeUnlockedPackage = packageName
    lastLaunchedPackage = null
  }

  fun onScreenOff() {
    unlockedPackages.clear()
    activeUnlockedPackage = null
    lastLaunchedPackage = null
  }

  companion object {
    private const val LAUNCH_DEBOUNCE_MS = 450L
    private val IGNORED_SYSTEM_PACKAGES =
      setOf(
        "com.android.systemui",
        "com.google.android.inputmethod.latin",
        "com.android.inputmethod.latin",
      )
  }
}
