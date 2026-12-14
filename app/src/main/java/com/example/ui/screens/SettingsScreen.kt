package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.security.DarkModePreference
import com.example.data.security.DetectionEngine
import com.example.data.security.FallbackType
import com.example.data.security.RelockPolicy
import com.example.engine.PermissionHelper
import com.example.lock.LockScreenThemes
import com.example.ui.VaultUiState
import com.example.ui.components.PatternGridInput
import com.example.ui.components.PinPadInput

@Composable
fun SettingsScreen(
  uiState: VaultUiState,
  onSetDetectionEngine: (DetectionEngine) -> Unit,
  onSetRelockPolicy: (RelockPolicy) -> Unit,
  onSetBiometricEnabled: (Boolean) -> Unit,
  onSetAutoPromptBiometric: (Boolean) -> Unit,
  onSetLockMainAppOnOpen: (Boolean) -> Unit,
  onSetIntruderCaptureEnabled: (Boolean) -> Unit,
  onSetIntruderThreshold: (Int) -> Unit,
  onSetDarkModePreference: (DarkModePreference) -> Unit,
  onUpdateCredential: (FallbackType, String) -> Unit,
  onRefreshHealth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val settings = uiState.settings
  val health = uiState.engineHealth
  var showChangeCredentialDialog by remember { mutableStateOf(false) }

  val cameraLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      onSetIntruderCaptureEnabled(granted)
      onRefreshHealth()
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "settings_title") {
        Text("Security & Engine", style = MaterialTheme.typography.headlineMedium)
      }

      // Protection Engine & Battery
      item(key = "detection_engine") {
        SettingsSectionCard(title = "Battery-Efficient Detection", icon = Icons.Filled.BatterySaver) {
          DetectionEngine.entries.forEach { engine ->
            val selected = settings.detectionEngine == engine
            Surface(
              onClick = { onSetDetectionEngine(engine) },
              shape = RoundedCornerShape(14.dp),
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              border =
                BorderStroke(
                  1.dp,
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline,
                ),
              modifier = Modifier.fillMaxWidth().testTag("engine_option_${engine.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(engine.label, style = MaterialTheme.typography.titleMedium)
                  Text(
                    engine.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (selected) {
                  Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Active engine",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))
          PermissionActionRow(
            label = "Accessibility Service",
            granted = health.isAccessibilityEnabled,
            actionLabel = "Configure",
            testTag = "settings_accessibility_btn",
            onClick = { context.startActivity(PermissionHelper.accessibilitySettingsIntent()) },
          )
          PermissionActionRow(
            label = "Usage Stats Access",
            granted = health.isUsageStatsGranted,
            actionLabel = "Configure",
            testTag = "settings_usage_btn",
            onClick = { context.startActivity(PermissionHelper.usageAccessSettingsIntent()) },
          )
          PermissionActionRow(
            label = "Display Over Other Apps",
            granted = health.isOverlayGranted,
            actionLabel = "Configure",
            testTag = "settings_overlay_btn",
            onClick = { context.startActivity(PermissionHelper.overlaySettingsIntent(context)) },
          )
        }
      }

      // Re-Lock Timing
      item(key = "relock_policy") {
        SettingsSectionCard(title = "Re-Lock Policy", icon = Icons.Filled.LockClock) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RelockPolicy.entries.forEach { policy ->
              FilterChip(
                selected = settings.relockPolicy == policy,
                onClick = { onSetRelockPolicy(policy) },
                label = { Text(policy.label) },
                modifier = Modifier.fillMaxWidth().testTag("relock_${policy.name.lowercase()}"),
              )
            }
          }
        }
      }

      // Biometrics & Fallback Credential
      item(key = "auth_controls") {
        SettingsSectionCard(title = "Authentication & Vault Lock", icon = Icons.Filled.Fingerprint) {
          SettingsToggleRow(
            title = "Fingerprint Unlock",
            subtitle =
              if (health.isBiometricAvailable) "Use registered device fingerprints"
              else "No biometric sensor/fingerprint enrolled",
            checked = settings.biometricEnabled,
            enabled = health.isBiometricAvailable,
            testTag = "settings_biometric_switch",
            onCheckedChange = onSetBiometricEnabled,
          )
          SettingsToggleRow(
            title = "Auto-Prompt Fingerprint",
            subtitle = "Show biometric prompt immediately when a locked app opens",
            checked = settings.autoPromptBiometric,
            enabled = settings.biometricEnabled && health.isBiometricAvailable,
            testTag = "settings_autoprompt_switch",
            onCheckedChange = onSetAutoPromptBiometric,
          )
          SettingsToggleRow(
            title = "Protect AppLocker Itself",
            subtitle = "Require unlock when opening AppLocker",
            checked = settings.lockMainAppOnOpen,
            testTag = "settings_selflock_switch",
            onCheckedChange = onSetLockMainAppOnOpen,
          )
          OutlinedButton(
            onClick = { showChangeCredentialDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("change_credential_button"),
          ) {
            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Change Fallback (${settings.fallbackType.label})")
          }
        }
      }

      // Intruder Selfie
      item(key = "intruder_settings") {
        SettingsSectionCard(title = "Intruder Selfie Capture", icon = Icons.Filled.CameraAlt) {
          SettingsToggleRow(
            title = "Capture Intruder Photo",
            subtitle = "Silently capture front camera photo on failed unlocks",
            checked = settings.intruderCaptureEnabled,
            testTag = "settings_intruder_switch",
            onCheckedChange = { enable ->
              if (enable && !health.isCameraGranted) {
                cameraLauncher.launch(Manifest.permission.CAMERA)
              } else {
                onSetIntruderCaptureEnabled(enable)
              }
            },
          )

          Text(
            text = "Capture after failed attempts",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(1, 2, 3).forEachIndexed { index, count ->
              SegmentedButton(
                selected = settings.intruderThreshold == count,
                onClick = { onSetIntruderThreshold(count) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = 3),
                modifier = Modifier.testTag("intruder_threshold_$count"),
              ) {
                Text("$count ${if (count == 1) "try" else "tries"}")
              }
            }
          }
        }
      }

      // Appearance & Dark Mode
      item(key = "appearance") {
        SettingsSectionCard(title = "Appearance & Dark Mode", icon = Icons.Filled.DarkMode) {
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val entries = DarkModePreference.entries
            entries.forEachIndexed { index, pref ->
              SegmentedButton(
                selected = settings.darkModePreference == pref,
                onClick = { onSetDarkModePreference(pref) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = entries.size),
                modifier = Modifier.testTag("dark_mode_${pref.name.lowercase()}"),
              ) {
                Text(pref.label)
              }
            }
          }
        }
      }
    }
  }

  if (showChangeCredentialDialog) {
    ChangeCredentialDialog(
      currentType = settings.fallbackType,
      onDismiss = { showChangeCredentialDialog = false },
      onSave = { newType, newSecret ->
        onUpdateCredential(newType, newSecret)
        showChangeCredentialDialog = false
      },
    )
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
      }
      content()
    }
  }
}

@Composable
private fun SettingsToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  enabled: Boolean = true,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.bodyLarge)
      Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.width(10.dp))
    Switch(
      checked = checked,
      enabled = enabled,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun PermissionActionRow(
  label: String,
  granted: Boolean,
  actionLabel: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.Layers,
        contentDescription = null,
        tint =
          if (granted) MaterialTheme.colorScheme.secondary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(label, style = MaterialTheme.typography.bodyLarge)
    }
    OutlinedButton(
      onClick = onClick,
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier.testTag(testTag),
    ) {
      Text(if (granted) "Active" else actionLabel)
    }
  }
}

@Composable
private fun ChangeCredentialDialog(
  currentType: FallbackType,
  onDismiss: () -> Unit,
  onSave: (FallbackType, String) -> Unit,
) {
  var selectedType by remember { mutableStateOf(currentType) }
  var password by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }
  val previewTheme = LockScreenThemes.findById("sleek_vault")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Update Fallback Lock") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          FallbackType.entries.forEach { type ->
            FilterChip(
              selected = selectedType == type,
              onClick = {
                selectedType = type
                error = null
              },
              label = { Text(type.label.substringBefore(" ")) },
              modifier = Modifier.weight(1f),
            )
          }
        }

        if (error != null) {
          Text(
            text = error.orEmpty(),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
          )
        }

        when (selectedType) {
          FallbackType.PIN_4, FallbackType.PIN_6 -> {
            val len = if (selectedType == FallbackType.PIN_4) 4 else 6
            PinPadInput(
              pinLength = len,
              theme = previewTheme,
              biometricAvailable = false,
              errorTrigger = 0,
              onPinComplete = { onSave(selectedType, it) },
              onFingerprintClick = {},
            )
          }
          FallbackType.PATTERN -> {
            PatternGridInput(
              theme = previewTheme,
              onPatternComplete = { pattern ->
                if (pattern.split("-").size < 4) {
                  error = "Connect at least 4 dots"
                } else {
                  onSave(FallbackType.PATTERN, pattern)
                }
              },
            )
          }
          FallbackType.PASSWORD -> {
            OutlinedTextField(
              value = password,
              onValueChange = { password = it },
              label = { Text("New Password (min 4 chars)") },
              visualTransformation = PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            Button(
              onClick = {
                if (password.length < 4) {
                  error = "Password must be at least 4 characters"
                } else {
                  onSave(FallbackType.PASSWORD, password)
                }
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text("Save Password")
            }
          }
        }
      }
    },
    confirmButton = {},
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
