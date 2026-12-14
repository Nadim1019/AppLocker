package com.example.data.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.securityDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "vault_security_prefs")

class SecurityPreferencesRepository(private val context: Context) {

  private object Keys {
    val IS_SETUP_COMPLETE = booleanPreferencesKey("is_setup_complete")
    val IS_VAULT_ENABLED = booleanPreferencesKey("is_vault_enabled")
    val LOCK_MAIN_APP_ON_OPEN = booleanPreferencesKey("lock_main_app_on_open")
    val FALLBACK_TYPE = stringPreferencesKey("fallback_type")
    val CREDENTIAL_SALT = stringPreferencesKey("credential_salt")
    val CREDENTIAL_HASH = stringPreferencesKey("credential_hash")
    val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    val AUTO_PROMPT_BIOMETRIC = booleanPreferencesKey("auto_prompt_biometric")
    val DETECTION_ENGINE = stringPreferencesKey("detection_engine")
    val RELOCK_POLICY = stringPreferencesKey("relock_policy")
    val INTRUDER_CAPTURE_ENABLED = booleanPreferencesKey("intruder_capture_enabled")
    val INTRUDER_THRESHOLD = intPreferencesKey("intruder_threshold")
    val SELECTED_LOCK_THEME_ID = stringPreferencesKey("selected_lock_theme_id")
    val DARK_MODE_PREFERENCE = stringPreferencesKey("dark_mode_preference")
  }

  val settingsFlow: Flow<SecuritySettings> =
    context.securityDataStore.data.map { prefs ->
      SecuritySettings(
        isSetupComplete = prefs[Keys.IS_SETUP_COMPLETE] ?: false,
        isVaultEnabled = prefs[Keys.IS_VAULT_ENABLED] ?: true,
        lockMainAppOnOpen = prefs[Keys.LOCK_MAIN_APP_ON_OPEN] ?: true,
        fallbackType =
          enumValueOrDefault(prefs[Keys.FALLBACK_TYPE], FallbackType.PIN_4),
        credentialSalt = prefs[Keys.CREDENTIAL_SALT] ?: "",
        credentialHash = prefs[Keys.CREDENTIAL_HASH] ?: "",
        biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
        autoPromptBiometric = prefs[Keys.AUTO_PROMPT_BIOMETRIC] ?: true,
        detectionEngine =
          enumValueOrDefault(prefs[Keys.DETECTION_ENGINE], DetectionEngine.ACCESSIBILITY),
        relockPolicy =
          enumValueOrDefault(prefs[Keys.RELOCK_POLICY], RelockPolicy.IMMEDIATE),
        intruderCaptureEnabled = prefs[Keys.INTRUDER_CAPTURE_ENABLED] ?: true,
        intruderThreshold = (prefs[Keys.INTRUDER_THRESHOLD] ?: 3).coerceIn(1, 3),
        selectedLockThemeId = prefs[Keys.SELECTED_LOCK_THEME_ID] ?: "sleek_vault",
        darkModePreference =
          enumValueOrDefault(prefs[Keys.DARK_MODE_PREFERENCE], DarkModePreference.DARK),
      )
    }

  suspend fun saveInitialCredential(
    fallbackType: FallbackType,
    rawSecret: String,
    biometricEnabled: Boolean,
  ) {
    val salt = CredentialHasher.generateSalt()
    val hash = CredentialHasher.hashCredential(rawSecret, salt)
    context.securityDataStore.edit { prefs ->
      prefs[Keys.FALLBACK_TYPE] = fallbackType.name
      prefs[Keys.CREDENTIAL_SALT] = salt
      prefs[Keys.CREDENTIAL_HASH] = hash
      prefs[Keys.BIOMETRIC_ENABLED] = biometricEnabled
      prefs[Keys.IS_SETUP_COMPLETE] = true
      prefs[Keys.IS_VAULT_ENABLED] = true
    }
  }

  suspend fun updateCredential(fallbackType: FallbackType, rawSecret: String) {
    val salt = CredentialHasher.generateSalt()
    val hash = CredentialHasher.hashCredential(rawSecret, salt)
    context.securityDataStore.edit { prefs ->
      prefs[Keys.FALLBACK_TYPE] = fallbackType.name
      prefs[Keys.CREDENTIAL_SALT] = salt
      prefs[Keys.CREDENTIAL_HASH] = hash
    }
  }

  suspend fun setVaultEnabled(enabled: Boolean) {
    context.securityDataStore.edit { it[Keys.IS_VAULT_ENABLED] = enabled }
  }

  suspend fun setLockMainAppOnOpen(enabled: Boolean) {
    context.securityDataStore.edit { it[Keys.LOCK_MAIN_APP_ON_OPEN] = enabled }
  }

  suspend fun setBiometricEnabled(enabled: Boolean) {
    context.securityDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
  }

  suspend fun setAutoPromptBiometric(enabled: Boolean) {
    context.securityDataStore.edit { it[Keys.AUTO_PROMPT_BIOMETRIC] = enabled }
  }

  suspend fun setDetectionEngine(engine: DetectionEngine) {
    context.securityDataStore.edit { it[Keys.DETECTION_ENGINE] = engine.name }
  }

  suspend fun setRelockPolicy(policy: RelockPolicy) {
    context.securityDataStore.edit { it[Keys.RELOCK_POLICY] = policy.name }
  }

  suspend fun setIntruderCaptureEnabled(enabled: Boolean) {
    context.securityDataStore.edit { it[Keys.INTRUDER_CAPTURE_ENABLED] = enabled }
  }

  suspend fun setIntruderThreshold(threshold: Int) {
    context.securityDataStore.edit { it[Keys.INTRUDER_THRESHOLD] = threshold.coerceIn(1, 3) }
  }

  suspend fun setSelectedLockThemeId(themeId: String) {
    context.securityDataStore.edit { it[Keys.SELECTED_LOCK_THEME_ID] = themeId }
  }

  suspend fun setDarkModePreference(preference: DarkModePreference) {
    context.securityDataStore.edit { it[Keys.DARK_MODE_PREFERENCE] = preference.name }
  }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(
    name: String?,
    default: T,
  ): T {
    if (name.isNullOrBlank()) return default
    return enumValues<T>().firstOrNull { it.name == name } ?: default
  }
}
