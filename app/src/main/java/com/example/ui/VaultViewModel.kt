package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AppLockerApp
import com.example.data.apps.InstalledAppInfo
import com.example.data.apps.InstalledAppsRepository
import com.example.data.local.IntruderEventEntity
import com.example.data.security.CredentialHasher
import com.example.data.security.DarkModePreference
import com.example.data.security.DetectionEngine
import com.example.data.security.FallbackType
import com.example.data.security.RelockPolicy
import com.example.data.security.SecuritySettings
import com.example.engine.EngineHealthStatus
import com.example.engine.PermissionHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppFilter(val label: String) {
  ALL("All"),
  LOCKED("Locked"),
  USER("User"),
  SYSTEM("System"),
}

data class VaultUiState(
  val settings: SecuritySettings = SecuritySettings(),
  val apps: List<InstalledAppInfo> = emptyList(),
  val isLoadingApps: Boolean = true,
  val searchQuery: String = "",
  val selectedFilter: AppFilter = AppFilter.ALL,
  val intruderEvents: List<IntruderEventEntity> = emptyList(),
  val engineHealth: EngineHealthStatus =
    EngineHealthStatus(
      isAccessibilityEnabled = false,
      isUsageStatsGranted = false,
      isOverlayGranted = false,
      isCameraGranted = false,
      isBiometricAvailable = false,
    ),
) {
  val lockedCount: Int
    get() = apps.count { it.isLocked }

  val filteredApps: List<InstalledAppInfo>
    get() =
      apps.filter { app ->
        val matchesQuery =
          searchQuery.isBlank() ||
            app.appName.contains(searchQuery, ignoreCase = true) ||
            app.packageName.contains(searchQuery, ignoreCase = true)
        val matchesFilter =
          when (selectedFilter) {
            AppFilter.ALL -> true
            AppFilter.LOCKED -> app.isLocked
            AppFilter.USER -> !app.isSystemApp
            AppFilter.SYSTEM -> app.isSystemApp
          }
        matchesQuery && matchesFilter
      }

  val isProtectionEngineReady: Boolean
    get() =
      when (settings.detectionEngine) {
        DetectionEngine.ACCESSIBILITY -> engineHealth.isAccessibilityEnabled
        DetectionEngine.USAGE_STATS -> engineHealth.isUsageStatsGranted
      }
}

class VaultViewModel(application: Application) : AndroidViewModel(application) {
  private val app = application as AppLockerApp
  private val prefsRepo = app.preferencesRepository
  private val vaultRepo = app.vaultRepository
  private val installedRepo = app.installedAppsRepository

  private val rawApps = MutableStateFlow<List<InstalledAppsRepository.RawAppEntry>>(emptyList())
  private val isLoadingApps = MutableStateFlow(true)
  private val searchQuery = MutableStateFlow("")
  private val selectedFilter = MutableStateFlow(AppFilter.ALL)
  private val engineHealth = MutableStateFlow(PermissionHelper.inspectHealth(application))

  private val filterControlsFlow =
    combine(rawApps, isLoadingApps, searchQuery, selectedFilter) { raw, loading, query, filter ->
      FilterSnapshot(raw, loading, query, filter)
    }

  val uiState: StateFlow<VaultUiState> =
    combine(
        prefsRepo.settingsFlow,
        vaultRepo.lockedPackageNames,
        vaultRepo.intruderEvents,
        filterControlsFlow,
        engineHealth,
      ) { settings, lockedNames, intruders, filterSnap, health ->
        val lockedSet = lockedNames.toHashSet()
        val mergedApps =
          filterSnap.rawApps.map { entry ->
            InstalledAppInfo(
              packageName = entry.packageName,
              appName = entry.appName,
              isSystemApp = entry.isSystemApp,
              isLocked = entry.packageName in lockedSet,
              icon = installedRepo.getAppIcon(entry.packageName),
            )
          }
        VaultUiState(
          settings = settings,
          apps = mergedApps,
          isLoadingApps = filterSnap.isLoading,
          searchQuery = filterSnap.query,
          selectedFilter = filterSnap.filter,
          intruderEvents = intruders,
          engineHealth = health,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VaultUiState(),
      )

  init {
    refreshInstalledApps()
    refreshHealthStatus()
  }

  fun refreshInstalledApps() {
    viewModelScope.launch {
      isLoadingApps.value = true
      rawApps.value = installedRepo.loadLaunchableApps()
      isLoadingApps.value = false
    }
  }

  fun refreshHealthStatus() {
    engineHealth.value = PermissionHelper.inspectHealth(app)
  }

  fun updateSearchQuery(query: String) {
    searchQuery.value = query
  }

  fun updateFilter(filter: AppFilter) {
    selectedFilter.value = filter
  }

  fun toggleAppLock(appInfo: InstalledAppInfo) {
    viewModelScope.launch {
      vaultRepo.setAppLocked(
        packageName = appInfo.packageName,
        appName = appInfo.appName,
        isSystemApp = appInfo.isSystemApp,
        locked = !appInfo.isLocked,
      )
    }
  }

  fun completeSetup(
    fallbackType: FallbackType,
    rawSecret: String,
    biometricEnabled: Boolean,
    intruderCaptureEnabled: Boolean,
  ) {
    viewModelScope.launch {
      prefsRepo.saveInitialCredential(fallbackType, rawSecret, biometricEnabled)
      prefsRepo.setIntruderCaptureEnabled(intruderCaptureEnabled)
    }
  }

  fun updateCredential(fallbackType: FallbackType, rawSecret: String) {
    viewModelScope.launch { prefsRepo.updateCredential(fallbackType, rawSecret) }
  }

  fun verifySecret(rawSecret: String): Boolean {
    val current = uiState.value.settings
    return CredentialHasher.verifyCredential(
      rawSecret = rawSecret,
      salt = current.credentialSalt,
      expectedHash = current.credentialHash,
    )
  }

  fun setVaultEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setVaultEnabled(enabled) }
  }

  fun setLockMainAppOnOpen(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setLockMainAppOnOpen(enabled) }
  }

  fun setBiometricEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setBiometricEnabled(enabled) }
  }

  fun setAutoPromptBiometric(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAutoPromptBiometric(enabled) }
  }

  fun setDetectionEngine(engine: DetectionEngine) {
    viewModelScope.launch { prefsRepo.setDetectionEngine(engine) }
  }

  fun setRelockPolicy(policy: RelockPolicy) {
    viewModelScope.launch { prefsRepo.setRelockPolicy(policy) }
  }

  fun setIntruderCaptureEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setIntruderCaptureEnabled(enabled) }
  }

  fun setIntruderThreshold(threshold: Int) {
    viewModelScope.launch { prefsRepo.setIntruderThreshold(threshold) }
  }

  fun setSelectedLockTheme(themeId: String) {
    viewModelScope.launch { prefsRepo.setSelectedLockThemeId(themeId) }
  }

  fun setDarkModePreference(pref: DarkModePreference) {
    viewModelScope.launch { prefsRepo.setDarkModePreference(pref) }
  }

  fun deleteIntruderEvent(event: IntruderEventEntity) {
    viewModelScope.launch { vaultRepo.deleteIntruderEvent(event) }
  }

  fun clearAllIntruderEvents() {
    val events = uiState.value.intruderEvents
    viewModelScope.launch { vaultRepo.clearAllIntruderEvents(events) }
  }

  private data class FilterSnapshot(
    val rawApps: List<InstalledAppsRepository.RawAppEntry>,
    val isLoading: Boolean,
    val query: String,
    val filter: AppFilter,
  )
}
