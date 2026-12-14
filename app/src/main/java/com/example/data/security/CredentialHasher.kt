package com.example.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object CredentialHasher {
  private const val SALT_BYTES = 16
  private const val ITERATIONS = 12_000
  private const val KEY_LENGTH_BITS = 256

  fun generateSalt(): String {
    val bytes = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(bytes)
    return bytes.toHexString()
  }

  fun hashCredential(rawSecret: String, salt: String): String {
    val saltBytes = salt.hexToByteArray()
    val hashBytes =
      try {
        val spec = PBEKeySpec(rawSecret.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        factory.generateSecret(spec).encoded
      } catch (_: Exception) {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBytes)
        digest.digest(rawSecret.toByteArray(Charsets.UTF_8))
      }
    return hashBytes.toHexString()
  }

  fun verifyCredential(rawSecret: String, salt: String, expectedHash: String): Boolean {
    if (rawSecret.isBlank() || salt.isBlank() || expectedHash.isBlank()) return false
    val candidate = hashCredential(rawSecret, salt)
    return MessageDigest.isEqual(
      candidate.toByteArray(Charsets.UTF_8),
      expectedHash.toByteArray(Charsets.UTF_8),
    )
  }

  private fun ByteArray.toHexString(): String {
    val hexChars = "0123456789abcdef"
    val out = StringBuilder(size * 2)
    for (b in this) {
      val i = b.toInt() and 0xFF
      out.append(hexChars[i ushr 4])
      out.append(hexChars[i and 0x0F])
    }
    return out.toString()
  }

  private fun String.hexToByteArray(): ByteArray {
    if (length % 2 != 0) return ByteArray(0)
    return ByteArray(length / 2) { index ->
      val hi = Character.digit(this[index * 2], 16)
      val lo = Character.digit(this[index * 2 + 1], 16)
      if (hi == -1 || lo == -1) return ByteArray(0)
      ((hi shl 4) or lo).toByte()
    }
  }
}
