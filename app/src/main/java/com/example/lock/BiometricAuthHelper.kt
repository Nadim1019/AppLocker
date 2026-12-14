package com.example.lock

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

object BiometricAuthHelper {

  fun authenticate(
    activity: FragmentActivity,
    title: String,
    subtitle: String,
    negativeButtonText: String,
    onSuccess: () -> Unit,
    onFallbackRequested: () -> Unit,
    onFailedAttempt: () -> Unit = {},
  ) {
    val executor = ContextCompat.getMainExecutor(activity)
    val callback =
      object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          super.onAuthenticationSucceeded(result)
          onSuccess()
        }

        override fun onAuthenticationFailed() {
          super.onAuthenticationFailed()
          onFailedAttempt()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
          super.onAuthenticationError(errorCode, errString)
          if (
            errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
              errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
              errorCode == BiometricPrompt.ERROR_LOCKOUT ||
              errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT ||
              errorCode == BiometricPrompt.ERROR_NO_BIOMETRICS ||
              errorCode == BiometricPrompt.ERROR_HW_NOT_PRESENT
          ) {
            onFallbackRequested()
          }
        }
      }

    val prompt = BiometricPrompt(activity, executor, callback)
    val promptInfo =
      BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText(negativeButtonText)
        .setAllowedAuthenticators(
          BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        .setConfirmationRequired(false)
        .build()

    prompt.authenticate(promptInfo)
  }
}
