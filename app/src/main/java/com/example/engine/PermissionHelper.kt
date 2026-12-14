package com.example.engine

import android.Manifest
import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.text.TextUtils
import androidx.biometric.BiometricManager
import androidx.core.content.ContextCompat

data class EngineHealthStatus(
  val isAccessibilityEnabled: Boolean,
  val isUsageStatsGranted: Boolean,
  val isOverlayGranted: Boolean,
  val isCameraGranted: Boolean,
  val isBiometricAvailable: Boolean,
)

object PermissionHelper {

  fun inspectHealth(context: Context): EngineHealthStatus {
    return EngineHealthStatus(
      isAccessibilityEnabled = isAccessibilityServiceEnabled(context),
      isUsageStatsGranted = isUsageStatsPermissionGranted(context),
      isOverlayGranted = Settings.canDrawOverlays(context),
      isCameraGranted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
          PackageManager.PERMISSION_GRANTED,
      isBiometricAvailable = canUseBiometrics(context),
    )
  }

  fun isAccessibilityServiceEnabled(context: Context): Boolean {
    if (VaultAccessibilityService.isServiceConnected.value) return true
    val expectedComponent = ComponentName(context, VaultAccessibilityService::class.java)
    val enabledServices =
      Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
      ) ?: return false

    val splitter = TextUtils.SimpleStringSplitter(':')
    splitter.setString(enabledServices)
    while (splitter.hasNext()) {
      val componentNameString = splitter.next()
      val enabledService = ComponentName.unflattenFromString(componentNameString)
      if (enabledService == expectedComponent) return true
    }
    return false
  }

  fun isUsageStatsPermissionGranted(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
          AppOpsManager.OPSTR_GET_USAGE_STATS,
          Process.myUid(),
          context.packageName,
        )
      } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(
          AppOpsManager.OPSTR_GET_USAGE_STATS,
          Process.myUid(),
          context.packageName,
        )
      }
    return mode == AppOpsManager.MODE_ALLOWED
  }

  fun canUseBiometrics(context: Context): Boolean {
    val manager = BiometricManager.from(context)
    val result =
      manager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
          BiometricManager.Authenticators.BIOMETRIC_WEAK
      )
    return result == BiometricManager.BIOMETRIC_SUCCESS
  }

  fun accessibilitySettingsIntent(): Intent =
    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

  fun usageAccessSettingsIntent(): Intent =
    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

  fun overlaySettingsIntent(context: Context): Intent =
    Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}"),
      )
      .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
}
