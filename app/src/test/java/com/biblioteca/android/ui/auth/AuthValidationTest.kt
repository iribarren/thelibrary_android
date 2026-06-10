package com.biblioteca.android.ui.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `accepts a well-formed email`() {
        assertTrue(AuthValidation.isValidEmail("player@example.com"))
    }

    @Test
    fun `rejects malformed emails`() {
        assertFalse(AuthValidation.isValidEmail("not-an-email"))
        assertFalse(AuthValidation.isValidEmail("missing@domain"))
        assertFalse(AuthValidation.isValidEmail("@example.com"))
        assertFalse(AuthValidation.isValidEmail(""))
    }

    @Test
    fun `password must be at least 8 characters (matches backend)`() {
        assertFalse(AuthValidation.isValidPassword("short"))
        assertFalse(AuthValidation.isValidPassword("1234567"))
        assertTrue(AuthValidation.isValidPassword("12345678"))
    }

    @Test
    fun `confirmation must match`() {
        assertTrue(AuthValidation.passwordsMatch("password123", "password123"))
        assertFalse(AuthValidation.passwordsMatch("password123", "different"))
    }
}
