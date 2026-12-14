package com.example.data.security

enum class FallbackType(val label: String, val description: String) {
  PIN_4("4-Digit PIN", "Fast numeric keypad"),
  PIN_6("6-Digit PIN", "Extended numeric keypad"),
  PATTERN("3×3 Pattern", "Connect at least 4 nodes"),
  PASSWORD("Password", "Letters, numbers & symbols"),
}

enum class DetectionEngine(val label: String, val summary: String) {
  ACCESSIBILITY(
    label = "Accessibility Engine",
    summary = "Zero-polling, event-driven. Best battery efficiency.",
  ),
  USAGE_STATS(
    label = "Usage Stats Engine",
    summary = "Lightweight screen-on fallback. Pauses when screen is off.",
  ),
}

enum class RelockPolicy(val label: String, val graceMillis: Long) {
  IMMEDIATE("Immediately on exit", 0L),
  ONE_MINUTE("After 1 minute", 60_000L),
  SCREEN_OFF("Until screen turns off", Long.MAX_VALUE),
}

enum class DarkModePreference(val label: String) {
  SYSTEM("System"),
  DARK("Dark"),
  LIGHT("Light"),
}

data class SecuritySettings(
  val isSetupComplete: Boolean = false,
  val isVaultEnabled: Boolean = true,
  val lockMainAppOnOpen: Boolean = true,
  val fallbackType: FallbackType = FallbackType.PIN_4,
  val credentialSalt: String = "",
  val credentialHash: String = "",
  val biometricEnabled: Boolean = true,
  val autoPromptBiometric: Boolean = true,
  val detectionEngine: DetectionEngine = DetectionEngine.ACCESSIBILITY,
  val relockPolicy: RelockPolicy = RelockPolicy.IMMEDIATE,
  val intruderCaptureEnabled: Boolean = true,
  val intruderThreshold: Int = 3,
  val selectedLockThemeId: String = "sleek_vault",
  val darkModePreference: DarkModePreference = DarkModePreference.DARK,
)
