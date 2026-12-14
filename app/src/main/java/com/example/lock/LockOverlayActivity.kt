package com.example.lock

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.AppLockerApp
import com.example.data.security.CredentialHasher
import com.example.data.security.SecuritySettings
import com.example.engine.PermissionHelper
import com.example.ui.components.LockGateContent
import com.example.ui.theme.AppLockerTheme
import kotlinx.coroutines.launch

class LockOverlayActivity : FragmentActivity() {

  private var biometricPromptedOnce = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val app = application as AppLockerApp
    val targetPackage = intent.getStringExtra(EXTRA_TARGET_PACKAGE).orEmpty()
    if (targetPackage.isBlank()) {
      finish()
      return
    }

    val targetAppName = app.installedAppsRepository.getAppName(targetPackage)
    val targetAppIcon = app.installedAppsRepository.getAppIcon(targetPackage)
    val biometricHardwareReady = PermissionHelper.canUseBiometrics(this)

    setContent {
      val settings by
        app.preferencesRepository.settingsFlow.collectAsStateWithLifecycle(
          initialValue = SecuritySettings()
        )
      val lockTheme = LockScreenThemes.findById(settings.selectedLockThemeId)
      var failedAttempts by remember { mutableIntStateOf(0) }
      var errorText by remember { mutableStateOf<String?>(null) }
      var errorTrigger by remember { mutableIntStateOf(0) }
      var intruderCapturedForSession by remember { mutableStateOf(false) }

      fun triggerFailedAttempt(reason: String) {
        failedAttempts += 1
        errorTrigger += 1
        errorText = reason

        if (
          settings.intruderCaptureEnabled &&
            !intruderCapturedForSession &&
            failedAttempts >= settings.intruderThreshold
        ) {
          intruderCapturedForSession = true
          IntruderCameraCapture.captureSilentSelfie(
            context = this@LockOverlayActivity,
            lifecycleOwner = this@LockOverlayActivity,
            onCaptured = { path ->
              lifecycleScope.launch {
                app.vaultRepository.recordIntruderEvent(
                  targetPackageName = targetPackage,
                  targetAppName = targetAppName,
                  imagePath = path,
                  failedAttempts = failedAttempts,
                )
              }
            },
          )
        }
      }

      fun unlockAndClose() {
        app.lockCoordinator.markUnlocked(targetPackage)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
      }

      fun launchBiometric() {
        if (!biometricHardwareReady || !settings.biometricEnabled) return
        BiometricAuthHelper.authenticate(
          activity = this@LockOverlayActivity,
          title = "Unlock $targetAppName",
          subtitle = "Confirm your fingerprint to open",
          negativeButtonText = "Use ${settings.fallbackType.label}",
          onSuccess = { unlockAndClose() },
          onFallbackRequested = {},
          onFailedAttempt = {
            triggerFailedAttempt("Fingerprint not recognized ($failedAttempts)")
          },
        )
      }

      LaunchedEffect(settings.isSetupComplete, settings.biometricEnabled, settings.autoPromptBiometric) {
        if (
          settings.isSetupComplete &&
            settings.biometricEnabled &&
            settings.autoPromptBiometric &&
            biometricHardwareReady &&
            !biometricPromptedOnce
        ) {
          biometricPromptedOnce = true
          launchBiometric()
        }
      }

      BackHandler {
        val homeIntent =
          Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
          }
        startActivity(homeIntent)
        finish()
      }

      AppLockerTheme(darkModePreference = settings.darkModePreference) {
        LockGateContent(
          appName = targetAppName,
          appIcon = targetAppIcon,
          fallbackType = settings.fallbackType,
          theme = lockTheme,
          biometricAvailable = biometricHardwareReady && settings.biometricEnabled,
          errorText = errorText,
          errorTrigger = errorTrigger,
          onCredentialEntered = { secret ->
            val valid =
              CredentialHasher.verifyCredential(
                rawSecret = secret,
                salt = settings.credentialSalt,
                expectedHash = settings.credentialHash,
              )
            if (valid) {
              unlockAndClose()
            } else {
              triggerFailedAttempt("Incorrect ${settings.fallbackType.label} — try again")
            }
          },
          onFingerprintClick = { launchBiometric() },
        )
      }
    }
  }

  companion object {
    const val EXTRA_TARGET_PACKAGE = "extra_target_package"
  }
}
