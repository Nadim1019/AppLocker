package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.security.FallbackType
import com.example.engine.EngineHealthStatus
import com.example.engine.PermissionHelper
import com.example.lock.LockScreenThemes
import com.example.ui.components.PatternGridInput
import com.example.ui.components.PinPadInput

@Composable
fun OnboardingScreen(
  healthStatus: EngineHealthStatus,
  onRefreshHealth: () -> Unit,
  onCompleteSetup: (FallbackType, String, Boolean, Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var step by remember { mutableIntStateOf(0) }
  var selectedFallback by remember { mutableStateOf(FallbackType.PIN_4) }
  var firstSecret by remember { mutableStateOf("") }
  var confirmError by remember { mutableStateOf<String?>(null) }
  var isConfirming by remember { mutableStateOf(false) }

  var biometricEnabled by remember(healthStatus.isBiometricAvailable) {
    mutableStateOf(healthStatus.isBiometricAvailable)
  }
  var intruderEnabled by remember { mutableStateOf(true) }
  var passwordInput by remember { mutableStateOf("") }
  var confirmPasswordInput by remember { mutableStateOf("") }

  val cameraPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      intruderEnabled = granted
      onRefreshHealth()
    }

  val previewTheme = LockScreenThemes.findById("sleek_vault")

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .statusBarsPadding()
        .navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 560.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Banner
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_vault_hero_1797273766083),
          contentDescription = "AppLocker Vault Shield",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Black.copy(alpha = 0.25f), Color(0xFF0B111E).copy(alpha = 0.88f))
                )
              )
              .padding(20.dp),
          contentAlignment = Alignment.BottomStart,
        ) {
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = Color(0xFF22D3EE),
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "APPLOCKER VAULT SETUP",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF22D3EE),
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text =
                when (step) {
                  0 -> "Choose your fallback lock"
                  1 -> if (isConfirming) "Confirm your ${selectedFallback.label}" else "Create your ${selectedFallback.label}"
                  else -> "Biometric & Battery Engine"
                },
              style = MaterialTheme.typography.headlineMedium,
              color = Color(0xFFF1F5F9),
            )
          }
        }
      }

      // Progress Indicator
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        repeat(3) { index ->
          Box(
            modifier =
              Modifier.weight(1f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                  if (index <= step) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline
                )
          )
        }
      }

      AnimatedContent(targetState = step, label = "onboardingStep") { currentStep ->
        when (currentStep) {
          0 -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text =
                  "Fingerprint will be your primary fast unlock. Pick the backup security method used when biometrics aren't used.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              FallbackOptionCard(
                title = FallbackType.PIN_4.label,
                subtitle = "Quick 4-digit numeric keypad",
                icon = Icons.Filled.Pin,
                selected = selectedFallback == FallbackType.PIN_4,
                testTag = "setup_choice_pin4",
                onClick = { selectedFallback = FallbackType.PIN_4 },
              )
              FallbackOptionCard(
                title = FallbackType.PIN_6.label,
                subtitle = "High-entropy 6-digit numeric keypad",
                icon = Icons.Filled.Pin,
                selected = selectedFallback == FallbackType.PIN_6,
                testTag = "setup_choice_pin6",
                onClick = { selectedFallback = FallbackType.PIN_6 },
              )
              FallbackOptionCard(
                title = FallbackType.PATTERN.label,
                subtitle = "Draw a 3×3 gesture pattern (min 4 dots)",
                icon = Icons.Filled.GridOn,
                selected = selectedFallback == FallbackType.PATTERN,
                testTag = "setup_choice_pattern",
                onClick = { selectedFallback = FallbackType.PATTERN },
              )
              FallbackOptionCard(
                title = FallbackType.PASSWORD.label,
                subtitle = "Full alphanumeric password",
                icon = Icons.Filled.Password,
                selected = selectedFallback == FallbackType.PASSWORD,
                testTag = "setup_choice_password",
                onClick = { selectedFallback = FallbackType.PASSWORD },
              )

              Spacer(modifier = Modifier.height(6.dp))
              Button(
                onClick = {
                  firstSecret = ""
                  confirmError = null
                  isConfirming = false
                  passwordInput = ""
                  confirmPasswordInput = ""
                  step = 1
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_next_step1"),
              ) {
                Text("Continue")
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
              }
            }
          }

          1 -> {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              if (confirmError != null) {
                Text(
                  text = confirmError.orEmpty(),
                  color = MaterialTheme.colorScheme.error,
                  style = MaterialTheme.typography.bodyMedium,
                  textAlign = TextAlign.Center,
                )
              } else {
                Text(
                  text =
                    if (isConfirming) "Enter the exact same credential once more to confirm."
                    else "This credential protects your locked apps and AppLocker settings.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }

              when (selectedFallback) {
                FallbackType.PIN_4, FallbackType.PIN_6 -> {
                  val targetLen = if (selectedFallback == FallbackType.PIN_4) 4 else 6
                  PinPadInput(
                    pinLength = targetLen,
                    theme = previewTheme,
                    biometricAvailable = false,
                    errorTrigger = if (confirmError != null) 1 else 0,
                    onPinComplete = { pin ->
                      if (!isConfirming) {
                        firstSecret = pin
                        isConfirming = true
                        confirmError = null
                      } else if (pin == firstSecret) {
                        step = 2
                      } else {
                        confirmError = "PINs did not match. Please try again."
                        isConfirming = false
                        firstSecret = ""
                      }
                    },
                    onFingerprintClick = {},
                  )
                }

                FallbackType.PATTERN -> {
                  PatternGridInput(
                    theme = previewTheme,
                    isError = confirmError != null,
                    onPatternComplete = { pattern ->
                      val nodeCount = pattern.split("-").size
                      if (nodeCount < 4) {
                        confirmError = "Connect at least 4 dots for security."
                        return@PatternGridInput
                      }
                      if (!isConfirming) {
                        firstSecret = pattern
                        isConfirming = true
                        confirmError = null
                      } else if (pattern == firstSecret) {
                        step = 2
                      } else {
                        confirmError = "Patterns did not match. Draw your new pattern again."
                        isConfirming = false
                        firstSecret = ""
                      }
                    },
                  )
                }

                FallbackType.PASSWORD -> {
                  OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("New Password (min 4 characters)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("setup_password_input"),
                  )
                  OutlinedTextField(
                    value = confirmPasswordInput,
                    onValueChange = { confirmPasswordInput = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("setup_password_confirm"),
                  )
                  Button(
                    onClick = {
                      when {
                        passwordInput.length < 4 ->
                          confirmError = "Password must be at least 4 characters."
                        passwordInput != confirmPasswordInput ->
                          confirmError = "Passwords do not match."
                        else -> {
                          firstSecret = passwordInput
                          confirmError = null
                          step = 2
                        }
                      }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("setup_password_save"),
                  ) {
                    Text("Save Password")
                  }
                }
              }

              TextButton(
                onClick = {
                  step = 0
                  isConfirming = false
                  firstSecret = ""
                  confirmError = null
                }
              ) {
                Text("Change Lock Type")
              }
            }
          }

          else -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = "Fingerprint",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                  )
                  Spacer(modifier = Modifier.width(14.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Fingerprint Unlock", style = MaterialTheme.typography.titleMedium)
                    Text(
                      text =
                        if (healthStatus.isBiometricAvailable)
                          "Device fingerprint ready for instant unlock"
                        else "No fingerprint enrolled on this device yet",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Switch(
                    checked = biometricEnabled,
                    enabled = healthStatus.isBiometricAvailable,
                    onCheckedChange = { biometricEnabled = it },
                    modifier = Modifier.testTag("setup_biometric_switch"),
                  )
                }
              }

              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Filled.CameraAlt,
                      contentDescription = "Intruder Selfie",
                      tint = MaterialTheme.colorScheme.tertiary,
                      modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text("Intruder Selfie Capture", style = MaterialTheme.typography.titleMedium)
                      Text(
                        text = "Silently snaps a front photo after failed attempts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Switch(
                      checked = intruderEnabled,
                      onCheckedChange = { wantEnable ->
                        if (wantEnable && !healthStatus.isCameraGranted) {
                          cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        } else {
                          intruderEnabled = wantEnable
                        }
                      },
                      modifier = Modifier.testTag("setup_intruder_switch"),
                    )
                  }

                  if (intruderEnabled && !healthStatus.isCameraGranted) {
                    OutlinedButton(
                      onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.fillMaxWidth().testTag("setup_grant_camera_button"),
                    ) {
                      Text("Grant Camera Permission")
                    }
                  } else if (healthStatus.isCameraGranted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Camera ready for intruder detection",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                      )
                    }
                  }
                }
              }

              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Filled.Lock,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Zero-Polling Protection Engine", style = MaterialTheme.typography.titleMedium)
                  }
                  Text(
                    text =
                      "Enable AppLocker's Accessibility Engine for instant, battery-friendly detection, or use Usage Access in Settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                      onClick = { context.startActivity(PermissionHelper.accessibilitySettingsIntent()) },
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Text(
                        if (healthStatus.isAccessibilityEnabled) "Enabled ✓" else "Accessibility",
                        maxLines = 1,
                      )
                    }
                    OutlinedButton(
                      onClick = { context.startActivity(PermissionHelper.overlaySettingsIntent(context)) },
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Text(
                        if (healthStatus.isOverlayGranted) "Overlay ✓" else "Display Over",
                        maxLines = 1,
                      )
                    }
                  }
                }
              }

              Button(
                onClick = {
                  onCompleteSetup(
                    selectedFallback,
                    firstSecret,
                    biometricEnabled && healthStatus.isBiometricAvailable,
                    intruderEnabled,
                  )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_finish_button"),
              ) {
                Text("Enter AppLocker Vault", fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FallbackOptionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
      ),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surfaceVariant
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint =
            if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
          subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (selected) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = "Selected",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
