package com.example.gjcookbook.data.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun hashMatchesAndRejectsWrongPassword() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("secret", salt)
        assertTrue(PasswordHasher.matches("secret", salt, hash))
        assertFalse(PasswordHasher.matches("other", salt, hash))
    }
}
