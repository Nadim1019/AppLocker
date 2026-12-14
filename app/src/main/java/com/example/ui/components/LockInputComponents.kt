package com.example.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.security.FallbackType
import com.example.lock.LockScreenThemeSpec
import com.example.ui.theme.DisplayFontFamily
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun AppIconBadge(
  drawable: Drawable?,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val bitmap =
    remember(drawable) {
      drawable?.let { runCatching { it.toBitmap(width = 128, height = 128).asImageBitmap() }.getOrNull() }
    }
  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = contentDescription,
      modifier = modifier.clip(RoundedCornerShape(14.dp)),
    )
  } else {
    Box(
      modifier = modifier.clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Lock,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }
  }
}

@Composable
fun LockGateContent(
  appName: String,
  appIcon: Drawable?,
  fallbackType: FallbackType,
  theme: LockScreenThemeSpec,
  biometricAvailable: Boolean,
  errorText: String?,
  errorTrigger: Int,
  subtitleOverride: String? = null,
  onCredentialEntered: (String) -> Unit,
  onFingerprintClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shakeOffset = remember { Animatable(0f) }

  LaunchedEffect(errorTrigger) {
    if (errorTrigger > 0) {
      val sequence = listOf(-18f, 18f, -12f, 12f, -6f, 0f)
      for (target in sequence) {
        shakeOffset.animateTo(target, animationSpec = tween(42))
      }
    }
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(theme.gradientStart, theme.gradientEnd)))
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 460.dp).fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(theme.keySurfaceColor)
              .border(1.5.dp, theme.accentColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
              .padding(10.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (appIcon != null) {
            AppIconBadge(
              drawable = appIcon,
              contentDescription = "$appName icon",
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = "Locked vault",
              tint = theme.accentColor,
              modifier = Modifier.size(34.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = appName,
          fontFamily = DisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 24.sp,
          color = theme.primaryTextColor,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = errorText ?: subtitleOverride ?: "Protected by AppLocker",
          style = MaterialTheme.typography.bodyMedium,
          color = if (errorText != null) theme.errorColor else theme.secondaryTextColor,
          textAlign = TextAlign.Center,
          modifier =
            Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
              .testTag("lock_status_text"),
        )
      }

      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        when (fallbackType) {
          FallbackType.PIN_4 ->
            PinPadInput(
              pinLength = 4,
              theme = theme,
              biometricAvailable = biometricAvailable,
              errorTrigger = errorTrigger,
              onPinComplete = onCredentialEntered,
              onFingerprintClick = onFingerprintClick,
            )
          FallbackType.PIN_6 ->
            PinPadInput(
              pinLength = 6,
              theme = theme,
              biometricAvailable = biometricAvailable,
              errorTrigger = errorTrigger,
              onPinComplete = onCredentialEntered,
              onFingerprintClick = onFingerprintClick,
            )
          FallbackType.PATTERN ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              PatternGridInput(
                theme = theme,
                isError = errorText != null,
                onPatternComplete = onCredentialEntered,
              )
              if (biometricAvailable) {
                Spacer(modifier = Modifier.height(16.dp))
                FingerprintActionChip(theme = theme, onClick = onFingerprintClick)
              }
            }
          FallbackType.PASSWORD ->
            PasswordInputCard(
              theme = theme,
              biometricAvailable = biometricAvailable,
              onSubmit = onCredentialEntered,
              onFingerprintClick = onFingerprintClick,
            )
        }
      }

      Text(
        text = "Unlock with fingerprint or ${fallbackType.label}",
        style = MaterialTheme.typography.labelMedium,
        color = theme.secondaryTextColor.copy(alpha = 0.75f),
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun PinPadInput(
  pinLength: Int,
  theme: LockScreenThemeSpec,
  biometricAvailable: Boolean,
  errorTrigger: Int,
  onPinComplete: (String) -> Unit,
  onFingerprintClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var enteredPin by remember { mutableStateOf("") }
  val haptic = LocalHapticFeedback.current

  LaunchedEffect(errorTrigger) {
    if (errorTrigger > 0) {
      enteredPin = ""
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(22.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(pinLength) { idx ->
        val filled = idx < enteredPin.length
        val dotColor by
          animateColorAsState(
            targetValue = if (filled) theme.accentColor else theme.keyBorderColor,
            animationSpec = spring(),
            label = "pinDot",
          )
        Box(
          modifier =
            Modifier.size(if (filled) 16.dp else 14.dp)
              .clip(CircleShape)
              .background(if (filled) dotColor else Color.Transparent)
              .border(2.dp, dotColor, CircleShape)
        )
      }
    }

    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      rows.forEach { row ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          row.forEach { digit ->
            PinDigitKey(
              label = digit,
              theme = theme,
              onClick = {
                if (enteredPin.length < pinLength) {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  val updated = enteredPin + digit
                  enteredPin = updated
                  if (updated.length == pinLength) {
                    onPinComplete(updated)
                  }
                }
              },
            )
          }
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (biometricAvailable) {
          PinActionKey(
            theme = theme,
            contentDescription = "Use fingerprint",
            testTag = "pin_fingerprint_button",
            onClick = onFingerprintClick,
          ) {
            Icon(
              imageVector = Icons.Filled.Fingerprint,
              contentDescription = "Fingerprint unlock",
              tint = theme.accentColor,
              modifier = Modifier.size(28.dp),
            )
          }
        } else {
          Spacer(modifier = Modifier.size(72.dp))
        }

        PinDigitKey(
          label = "0",
          theme = theme,
          onClick = {
            if (enteredPin.length < pinLength) {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              val updated = enteredPin + "0"
              enteredPin = updated
              if (updated.length == pinLength) {
                onPinComplete(updated)
              }
            }
          },
        )

        PinActionKey(
          theme = theme,
          contentDescription = "Delete digit",
          testTag = "pin_backspace_button",
          onClick = {
            if (enteredPin.isNotEmpty()) {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              enteredPin = enteredPin.dropLast(1)
            }
          },
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            tint = theme.primaryTextColor,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun PinDigitKey(
  label: String,
  theme: LockScreenThemeSpec,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = theme.keySurfaceColor,
    modifier =
      Modifier.size(72.dp)
        .border(1.dp, theme.keyBorderColor, CircleShape)
        .testTag("pin_key_$label"),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        fontFamily = DisplayFontFamily,
        fontSize = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = theme.primaryTextColor,
      )
    }
  }
}

@Composable
private fun PinActionKey(
  theme: LockScreenThemeSpec,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
  content: @Composable () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = theme.keySurfaceColor.copy(alpha = 0.6f),
    modifier =
      Modifier.size(72.dp)
        .border(1.dp, theme.keyBorderColor.copy(alpha = 0.6f), CircleShape)
        .testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center) { content() }
  }
}

@Composable
fun PatternGridInput(
  theme: LockScreenThemeSpec,
  isError: Boolean = false,
  onPatternComplete: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedNodes = remember { mutableStateListOf<Int>() }
  var dragPointer by remember { mutableStateOf<Offset?>(null) }
  val haptic = LocalHapticFeedback.current

  val activeColor = if (isError) theme.errorColor else theme.accentColor

  Box(
    modifier =
      modifier
        .size(264.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(theme.keySurfaceColor.copy(alpha = 0.45f))
        .border(1.dp, theme.keyBorderColor, RoundedCornerShape(24.dp))
        .padding(20.dp)
        .testTag("pattern_grid_canvas")
        .pointerInput(Unit) {
          fun nodeCenter(index: Int, width: Float, height: Float): Offset {
            val col = index % 3
            val row = index / 3
            val stepX = width / 3f
            val stepY = height / 3f
            return Offset(stepX * col + stepX / 2f, stepY * row + stepY / 2f)
          }

          fun hitNode(pos: Offset, width: Float, height: Float): Int? {
            val hitRadius = (width / 3f) * 0.36f
            for (i in 0 until 9) {
              val c = nodeCenter(i, width, height)
              if (hypot(pos.x - c.x, pos.y - c.y) <= hitRadius) return i
            }
            return null
          }

          detectDragGestures(
            onDragStart = { start ->
              selectedNodes.clear()
              dragPointer = start
              hitNode(start, size.width.toFloat(), size.height.toFloat())?.let { idx ->
                selectedNodes.add(idx)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              }
            },
            onDrag = { change, _ ->
              change.consume()
              val pos = change.position
              dragPointer = pos
              hitNode(pos, size.width.toFloat(), size.height.toFloat())?.let { idx ->
                if (idx !in selectedNodes) {
                  selectedNodes.add(idx)
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
              }
            },
            onDragEnd = {
              dragPointer = null
              if (selectedNodes.isNotEmpty()) {
                val patternString = selectedNodes.joinToString("-")
                selectedNodes.clear()
                onPatternComplete(patternString)
              }
            },
            onDragCancel = {
              dragPointer = null
              selectedNodes.clear()
            },
          )
        }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      fun centerFor(index: Int): Offset {
        val col = index % 3
        val row = index / 3
        val stepX = size.width / 3f
        val stepY = size.height / 3f
        return Offset(stepX * col + stepX / 2f, stepY * row + stepY / 2f)
      }

      if (selectedNodes.isNotEmpty()) {
        val path = Path()
        selectedNodes.forEachIndexed { i, nodeIndex ->
          val c = centerFor(nodeIndex)
          if (i == 0) path.moveTo(c.x, c.y) else path.lineTo(c.x, c.y)
        }
        dragPointer?.let { pointer -> path.lineTo(pointer.x, pointer.y) }
        drawPath(
          path = path,
          color = activeColor.copy(alpha = 0.78f),
          style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }

      for (i in 0 until 9) {
        val center = centerFor(i)
        val isSelected = i in selectedNodes
        if (isSelected) {
          drawCircle(
            color = activeColor.copy(alpha = 0.22f),
            radius = 24.dp.toPx(),
            center = center,
          )
        }
        drawCircle(
          color = if (isSelected) activeColor else theme.keyBorderColor,
          radius = if (isSelected) 10.dp.toPx() else 7.dp.toPx(),
          center = center,
        )
      }
    }
  }
}

@Composable
fun PasswordInputCard(
  theme: LockScreenThemeSpec,
  biometricAvailable: Boolean,
  onSubmit: (String) -> Unit,
  onFingerprintClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    OutlinedTextField(
      value = password,
      onValueChange = { password = it },
      label = { Text("Enter Vault Password") },
      singleLine = true,
      visualTransformation =
        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
      keyboardOptions =
        KeyboardOptions(
          keyboardType = KeyboardType.Password,
          imeAction = ImeAction.Done,
        ),
      keyboardActions =
        KeyboardActions(
          onDone = {
            if (password.isNotBlank()) {
              onSubmit(password)
              password = ""
            }
          }
        ),
      trailingIcon = {
        IconButton(onClick = { passwordVisible = !passwordVisible }) {
          Icon(
            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = if (passwordVisible) "Hide password" else "Show password",
            tint = theme.secondaryTextColor,
          )
        }
      },
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedTextColor = theme.primaryTextColor,
          unfocusedTextColor = theme.primaryTextColor,
          focusedBorderColor = theme.accentColor,
          unfocusedBorderColor = theme.keyBorderColor,
          focusedLabelColor = theme.accentColor,
          unfocusedLabelColor = theme.secondaryTextColor,
          cursorColor = theme.accentColor,
        ),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("password_unlock_field"),
    )

    Button(
      onClick = {
        if (password.isNotBlank()) {
          onSubmit(password)
          password = ""
        }
      },
      enabled = password.isNotBlank(),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = theme.accentColor,
          contentColor = if (theme.isLightTheme) Color.White else Color(0xFF04222B),
        ),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("password_unlock_button"),
    ) {
      Text("Unlock App", fontWeight = FontWeight.SemiBold)
    }

    if (biometricAvailable) {
      FingerprintActionChip(theme = theme, onClick = onFingerprintClick)
    }
  }
}

@Composable
fun FingerprintActionChip(
  theme: LockScreenThemeSpec,
  onClick: () -> Unit,
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    border = androidx.compose.foundation.BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.6f)),
    modifier = Modifier.height(48.dp).testTag("fingerprint_prompt_button"),
  ) {
    Icon(
      imageVector = Icons.Filled.Fingerprint,
      contentDescription = "Fingerprint",
      tint = theme.accentColor,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = "Use Fingerprint",
      color = theme.primaryTextColor,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}
