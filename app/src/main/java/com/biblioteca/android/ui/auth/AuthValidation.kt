package com.biblioteca.android.ui.auth

/**
 * Client-side auth validation, mirroring the rules the backend enforces
 * (authentication.feature): a syntactically valid email and a password of at
 * least 8 characters; registration also requires matching confirmation.
 */
object AuthValidation {
    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    const val MIN_PASSWORD_LENGTH = 8

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    fun passwordsMatch(password: String, confirmation: String): Boolean =
        password == confirmation
}
