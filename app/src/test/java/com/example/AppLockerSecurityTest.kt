package com.example

import com.example.data.security.CredentialHasher
import com.example.lock.LockScreenThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockerSecurityTest {

  @Test
  fun `credential hashing verifies matching secret and rejects wrong secret`() {
    val salt = CredentialHasher.generateSalt()
    val hash = CredentialHasher.hashCredential("2580", salt)

    assertTrue(CredentialHasher.verifyCredential("2580", salt, hash))
    assertFalse(CredentialHasher.verifyCredential("2581", salt, hash))
    assertFalse(CredentialHasher.verifyCredential("", salt, hash))
  }

  @Test
  fun `different salts produce different hashes for identical secrets`() {
    val saltA = CredentialHasher.generateSalt()
    val saltB = CredentialHasher.generateSalt()
    assertNotEquals(
      CredentialHasher.hashCredential("0-1-2-5-8", saltA),
      CredentialHasher.hashCredential("0-1-2-5-8", saltB),
    )
  }

  @Test
  fun `lock screen themes resolve cleanly with fallback`() {
    assertEquals("sleek_vault", LockScreenThemes.findById("sleek_vault").id)
    assertEquals("midnight_obsidian", LockScreenThemes.findById("midnight_obsidian").id)
    assertEquals("sleek_vault", LockScreenThemes.findById("unknown_id").id)
  }
}
