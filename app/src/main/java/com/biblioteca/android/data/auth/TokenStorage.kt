package com.biblioteca.android.data.auth

/**
 * Persists JWT credentials. The web frontend keeps the access token in memory
 * and the refresh token in localStorage; on Android both live in encrypted
 * storage so a cold start can restore the session (US-1.3).
 */
interface TokenStorage {
    fun accessToken(): String?
    fun refreshToken(): String?
    fun save(accessToken: String?, refreshToken: String?)
    fun clear()
    fun hasSession(): Boolean = refreshToken() != null
}
