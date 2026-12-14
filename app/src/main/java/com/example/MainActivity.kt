package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lock.BiometricAuthHelper
import com.example.lock.LockScreenThemes
import com.example.ui.VaultViewModel
import com.example.ui.components.LockGateContent
import com.example.ui.screens.AppsScreen
import com.example.ui.screens.IntrudersScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.AppLockerTheme
import kotlinx.serialization.Serializable

@Serializable data object AppsRoute

@Serializable data object ThemesRoute

@Serializable data object IntrudersRoute

@Serializable data object SettingsRoute

private data class NavDestinationItem(
  val route: Any,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : FragmentActivity() {
  private val viewModel: VaultViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val lifecycleOwner = LocalLifecycleOwner.current

      var selfUnlocked by rememberSaveable { mutableStateOf(false) }
      var selfErrorText by remember { mutableStateOf<String?>(null) }
      var selfErrorTrigger by remember { mutableIntStateOf(0) }
      var promptedSelfBiometric by remember { mutableStateOf(false) }

      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_RESUME) {
            viewModel.refreshHealthStatus()
            viewModel.refreshInstalledApps()
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      val needsSelfLock =
        uiState.settings.isSetupComplete &&
          uiState.settings.lockMainAppOnOpen &&
          !selfUnlocked

      fun triggerSelfBiometric() {
        if (!uiState.settings.biometricEnabled || !uiState.engineHealth.isBiometricAvailable) return
        BiometricAuthHelper.authenticate(
          activity = this@MainActivity,
          title = "Unlock AppLocker",
          subtitle = "Confirm your fingerprint to access vault settings",
          negativeButtonText = "Use ${uiState.settings.fallbackType.label}",
          onSuccess = { selfUnlocked = true },
          onFallbackRequested = {},
          onFailedAttempt = {
            selfErrorText = "Fingerprint not recognized"
            selfErrorTrigger += 1
          },
        )
      }

      LaunchedEffect(needsSelfLock, uiState.settings.autoPromptBiometric) {
        if (
          needsSelfLock &&
            uiState.settings.biometricEnabled &&
            uiState.settings.autoPromptBiometric &&
            uiState.engineHealth.isBiometricAvailable &&
            !promptedSelfBiometric
        ) {
          promptedSelfBiometric = true
          triggerSelfBiometric()
        }
      }

      AppLockerTheme(darkModePreference = uiState.settings.darkModePreference) {
        when {
          !uiState.settings.isSetupComplete -> {
            OnboardingScreen(
              healthStatus = uiState.engineHealth,
              onRefreshHealth = viewModel::refreshHealthStatus,
              onCompleteSetup = { type, secret, biometric, intruder ->
                selfUnlocked = true
                viewModel.completeSetup(type, secret, biometric, intruder)
              },
            )
          }

          needsSelfLock -> {
            val theme = LockScreenThemes.findById(uiState.settings.selectedLockThemeId)
            LockGateContent(
              appName = stringResource(R.string.app_name),
              appIcon = null,
              fallbackType = uiState.settings.fallbackType,
              theme = theme,
              biometricAvailable =
                uiState.settings.biometricEnabled && uiState.engineHealth.isBiometricAvailable,
              errorText = selfErrorText,
              errorTrigger = selfErrorTrigger,
              subtitleOverride = "Unlock Vault Dashboard",
              onCredentialEntered = { secret ->
                if (viewModel.verifySecret(secret)) {
                  selfUnlocked = true
                  selfErrorText = null
                } else {
                  selfErrorText = "Incorrect ${uiState.settings.fallbackType.label}"
                  selfErrorTrigger += 1
                }
              },
              onFingerprintClick = { triggerSelfBiometric() },
            )
          }

          else -> {
            VaultMainScaffold(viewModel = viewModel)
          }
        }
      }
    }
  }
}

@Composable
private fun VaultMainScaffold(viewModel: VaultViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination

  val items = remember {
    listOf(
      NavDestinationItem(
        route = AppsRoute,
        labelRes = R.string.nav_apps,
        selectedIcon = Icons.Filled.Apps,
        unselectedIcon = Icons.Outlined.Apps,
        testTag = "nav_apps",
      ),
      NavDestinationItem(
        route = ThemesRoute,
        labelRes = R.string.nav_themes,
        selectedIcon = Icons.Filled.Palette,
        unselectedIcon = Icons.Outlined.Palette,
        testTag = "nav_themes",
      ),
      NavDestinationItem(
        route = IntrudersRoute,
        labelRes = R.string.nav_intruders,
        selectedIcon = Icons.Filled.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt,
        testTag = "nav_intruders",
      ),
      NavDestinationItem(
        route = SettingsRoute,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
      ),
    )
  }

  fun navigateTo(route: Any) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      bottomBar = {
        if (!useRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            items.forEach { item ->
              val selected =
                when (item.route) {
                  is AppsRoute -> currentDestination?.hasRoute<AppsRoute>() == true
                  is ThemesRoute -> currentDestination?.hasRoute<ThemesRoute>() == true
                  is IntrudersRoute -> currentDestination?.hasRoute<IntrudersRoute>() == true
                  is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                  else -> false
                }
              val label = stringResource(item.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTo(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            items.forEach { item ->
              val selected =
                when (item.route) {
                  is AppsRoute -> currentDestination?.hasRoute<AppsRoute>() == true
                  is ThemesRoute -> currentDestination?.hasRoute<ThemesRoute>() == true
                  is IntrudersRoute -> currentDestination?.hasRoute<IntrudersRoute>() == true
                  is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                  else -> false
                }
              val label = stringResource(item.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTo(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = AppsRoute,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable<AppsRoute> {
            AppsScreen(
              uiState = uiState,
              onToggleVault = viewModel::setVaultEnabled,
              onSearchQueryChange = viewModel::updateSearchQuery,
              onFilterChange = viewModel::updateFilter,
              onToggleAppLock = viewModel::toggleAppLock,
              onOpenSettingsTab = { navigateTo(SettingsRoute) },
            )
          }
          composable<ThemesRoute> {
            ThemesScreen(
              uiState = uiState,
              onSelectTheme = viewModel::setSelectedLockTheme,
              onVerifySecret = viewModel::verifySecret,
            )
          }
          composable<IntrudersRoute> {
            IntrudersScreen(
              uiState = uiState,
              onRefreshHealth = viewModel::refreshHealthStatus,
              onDeleteEvent = viewModel::deleteIntruderEvent,
              onClearAll = viewModel::clearAllIntruderEvents,
            )
          }
          composable<SettingsRoute> {
            SettingsScreen(
              uiState = uiState,
              onSetDetectionEngine = viewModel::setDetectionEngine,
              onSetRelockPolicy = viewModel::setRelockPolicy,
              onSetBiometricEnabled = viewModel::setBiometricEnabled,
              onSetAutoPromptBiometric = viewModel::setAutoPromptBiometric,
              onSetLockMainAppOnOpen = viewModel::setLockMainAppOnOpen,
              onSetIntruderCaptureEnabled = viewModel::setIntruderCaptureEnabled,
              onSetIntruderThreshold = viewModel::setIntruderThreshold,
              onSetDarkModePreference = viewModel::setDarkModePreference,
              onUpdateCredential = viewModel::updateCredential,
              onRefreshHealth = viewModel::refreshHealthStatus,
            )
          }
        }
      }
    }
  }
}
