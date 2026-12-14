package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.apps.InstalledAppInfo
import com.example.data.security.DetectionEngine
import com.example.engine.PermissionHelper
import com.example.ui.AppFilter
import com.example.ui.VaultUiState
import com.example.ui.components.AppIconBadge

@Composable
fun AppsScreen(
  uiState: VaultUiState,
  onToggleVault: (Boolean) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onFilterChange: (AppFilter) -> Unit,
  onToggleAppLock: (InstalledAppInfo) -> Unit,
  onOpenSettingsTab: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val filtered = uiState.filteredApps

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Vault Status Card
      item(key = "hero_status") {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .background(MaterialTheme.colorScheme.surface)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_vault_hero_1797273766083),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .background(
                  Brush.horizontalGradient(
                    listOf(
                      Color(0xFF0B111E).copy(alpha = 0.92f),
                      Color(0xFF0B111E).copy(alpha = 0.72f),
                    )
                  )
                )
                .padding(18.dp)
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Box(
                    modifier =
                      Modifier.size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                          if (uiState.settings.isVaultEnabled) Color(0xFF22D3EE).copy(alpha = 0.18f)
                          else Color(0xFF94A3B8).copy(alpha = 0.18f)
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Shield,
                      contentDescription = "Vault shield",
                      tint =
                        if (uiState.settings.isVaultEnabled) Color(0xFF22D3EE)
                        else Color(0xFF94A3B8),
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text =
                        if (uiState.settings.isVaultEnabled) "Vault Shield Armed"
                        else "Vault Paused",
                      style = MaterialTheme.typography.titleLarge,
                      color = Color(0xFFF1F5F9),
                    )
                    Text(
                      text = "${uiState.lockedCount} protected apps • ${uiState.settings.fallbackType.label}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color(0xFF94A3B8),
                    )
                  }
                }
                Switch(
                  checked = uiState.settings.isVaultEnabled,
                  onCheckedChange = onToggleVault,
                  modifier = Modifier.testTag("master_vault_switch"),
                )
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = Color(0xFF10B981).copy(alpha = 0.16f),
                  shape = RoundedCornerShape(50),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.BatteryChargingFull,
                      contentDescription = null,
                      tint = Color(0xFF34D399),
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                      text =
                        if (uiState.settings.detectionEngine == DetectionEngine.ACCESSIBILITY)
                          "Zero-Polling Engine"
                        else "Screen-ON Usage Engine",
                      style = MaterialTheme.typography.labelMedium,
                      color = Color(0xFF6EE7B7),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Engine Permission Health Banner
      item(key = "health_banner") {
        AnimatedVisibility(visible = !uiState.isProtectionEngineReady) {
          Card(
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
              ),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = "Setup required",
                tint = MaterialTheme.colorScheme.tertiary,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text =
                    if (uiState.settings.detectionEngine == DetectionEngine.ACCESSIBILITY)
                      "Enable Accessibility Engine"
                    else "Grant Usage Access",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "Required so AppLocker can detect when a locked app opens.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  val intent =
                    if (uiState.settings.detectionEngine == DetectionEngine.ACCESSIBILITY)
                      PermissionHelper.accessibilitySettingsIntent()
                    else PermissionHelper.usageAccessSettingsIntent()
                  context.startActivity(intent)
                },
                colors =
                  ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("enable_engine_banner_button"),
              ) {
                Text("Enable")
              }
            }
          }
        }
      }

      // Search & Filter Controls
      item(key = "search_filters") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search installed apps...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
              if (uiState.searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                  Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("apps_search_input"),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AppFilter.entries) { filter ->
              FilterChip(
                selected = uiState.selectedFilter == filter,
                onClick = { onFilterChange(filter) },
                label = {
                  val suffix = if (filter == AppFilter.LOCKED) " (${uiState.lockedCount})" else ""
                  Text("${filter.label}$suffix")
                },
                modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
              )
            }
          }
        }
      }

      // App List
      if (uiState.isLoadingApps) {
        item(key = "loading") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator()
          }
        }
      } else if (filtered.isEmpty()) {
        item(key = "empty_apps") {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.LockOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text =
                  if (uiState.selectedFilter == AppFilter.LOCKED) "No locked apps yet"
                  else "No matching apps found",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text =
                  if (uiState.selectedFilter == AppFilter.LOCKED)
                    "Toggle the switch beside any app to protect it with fingerprint & ${uiState.settings.fallbackType.label}."
                  else "Try clearing your search query or switching filters.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(items = filtered, key = { it.packageName }) { appInfo ->
          AppLockRow(
            appInfo = appInfo,
            onToggle = { onToggleAppLock(appInfo) },
          )
        }
      }
    }
  }
}

@Composable
private fun AppLockRow(
  appInfo: InstalledAppInfo,
  onToggle: () -> Unit,
) {
  Surface(
    onClick = onToggle,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (appInfo.isLocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.outline,
      ),
    modifier = Modifier.fillMaxWidth().testTag("app_row_${appInfo.packageName}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AppIconBadge(
        drawable = appInfo.icon,
        contentDescription = "${appInfo.appName} icon",
        modifier = Modifier.size(46.dp),
      )

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = appInfo.appName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (appInfo.isSystemApp) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = "SYS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Text(
          text = appInfo.packageName,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      if (appInfo.isLocked) {
        Icon(
          imageVector = Icons.Filled.Lock,
          contentDescription = "Locked",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
      }

      Switch(
        checked = appInfo.isLocked,
        onCheckedChange = { onToggle() },
        modifier = Modifier.testTag("lock_switch_${appInfo.packageName}"),
      )
    }
  }
}
