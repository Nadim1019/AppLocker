package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.lock.LockScreenThemeSpec
import com.example.lock.LockScreenThemes
import com.example.ui.VaultUiState
import com.example.ui.components.LockGateContent
import com.example.ui.theme.DisplayFontFamily

@Composable
fun ThemesScreen(
  uiState: VaultUiState,
  onSelectTheme: (String) -> Unit,
  onVerifySecret: (String) -> Boolean,
  modifier: Modifier = Modifier,
) {
  val selectedTheme = LockScreenThemes.findById(uiState.settings.selectedLockThemeId)
  var showLiveTestDialog by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "theme_preview") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Lock Screen Studio", style = MaterialTheme.typography.headlineMedium)
          Text(
            text = "Customize how your protected apps look when locked.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          // Live Mini Lock Screen Card
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                  Brush.verticalGradient(listOf(selectedTheme.gradientStart, selectedTheme.gradientEnd))
                )
                .border(1.5.dp, selectedTheme.accentColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(18.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxSize(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = selectedTheme.keySurfaceColor,
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = selectedTheme.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = selectedTheme.accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Icon(
                  imageVector = Icons.Filled.Fingerprint,
                  contentDescription = null,
                  tint = selectedTheme.accentColor,
                  modifier = Modifier.size(24.dp),
                )
              }

              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                  modifier =
                    Modifier.size(48.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(selectedTheme.keySurfaceColor)
                      .border(1.dp, selectedTheme.keyBorderColor, RoundedCornerShape(14.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = selectedTheme.accentColor,
                  )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Sample Protected App",
                  fontFamily = DisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 18.sp,
                  color = selectedTheme.primaryTextColor,
                )
                Text(
                  text = "Active fallback: ${uiState.settings.fallbackType.label}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = selectedTheme.secondaryTextColor,
                )
              }

              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(4) { idx ->
                  Box(
                    modifier =
                      Modifier.size(12.dp)
                        .clip(CircleShape)
                        .background(
                          if (idx < 2) selectedTheme.accentColor else selectedTheme.keyBorderColor
                        )
                  )
                }
              }
            }
          }

          Button(
            onClick = { showLiveTestDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("test_lock_theme_button"),
          ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Test Live Lock Screen")
          }
        }
      }

      items(items = LockScreenThemes.all, key = { it.id }) { themeSpec ->
        ThemeChoiceCard(
          spec = themeSpec,
          selected = themeSpec.id == selectedTheme.id,
          onSelect = { onSelectTheme(themeSpec.id) },
        )
      }
    }
  }

  if (showLiveTestDialog) {
    var errorText by remember { mutableStateOf<String?>(null) }
    var errorTrigger by remember { mutableIntStateOf(0) }

    Dialog(
      onDismissRequest = { showLiveTestDialog = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        LockGateContent(
          appName = "Theme Preview",
          appIcon = null,
          fallbackType = uiState.settings.fallbackType,
          theme = selectedTheme,
          biometricAvailable = false,
          errorText = errorText,
          errorTrigger = errorTrigger,
          subtitleOverride = "Enter your ${uiState.settings.fallbackType.label} to close preview",
          onCredentialEntered = { secret ->
            if (onVerifySecret(secret)) {
              showLiveTestDialog = false
            } else {
              errorText = "Incorrect credential — tap X to exit preview"
              errorTrigger += 1
            }
          },
          onFingerprintClick = {},
        )
        IconButton(
          onClick = { showLiveTestDialog = false },
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(top = 40.dp, end = 16.dp)
              .testTag("close_theme_preview_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Close preview",
            tint = selectedTheme.primaryTextColor,
          )
        }
      }
    }
  }
}

@Composable
private fun ThemeChoiceCard(
  spec: LockScreenThemeSpec,
  selected: Boolean,
  onSelect: () -> Unit,
) {
  Surface(
    onClick = onSelect,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
      ),
    modifier = Modifier.fillMaxWidth().testTag("theme_card_${spec.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(spec.gradientStart, spec.gradientEnd)))
            .border(1.dp, spec.accentColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(spec.accentColor))
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(spec.name, style = MaterialTheme.typography.titleMedium)
        Text(
          spec.tagline,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (selected) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = "Selected theme",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
