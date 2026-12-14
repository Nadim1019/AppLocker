package com.example.engine

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.example.AppLockerApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VaultAccessibilityService : AccessibilityService() {

  override fun onServiceConnected() {
    super.onServiceConnected()
    _isServiceConnected.value = true
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event == null) return
    if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
    val pkg = event.packageName?.toString() ?: return
    val app = application as? AppLockerApp ?: return
    app.lockCoordinator.onForegroundPackageChanged(pkg)
  }

  override fun onInterrupt() {
    // No ongoing state to clean up; service stays stateless and lightweight.
  }

  override fun onDestroy() {
    _isServiceConnected.value = false
    super.onDestroy()
  }

  companion object {
    private val _isServiceConnected = MutableStateFlow(false)
    val isServiceConnected: StateFlow<Boolean> = _isServiceConnected.asStateFlow()
  }
}
