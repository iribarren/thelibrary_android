package com.biblioteca.android.data.repository

import com.biblioteca.android.data.api.AuthApi
import com.biblioteca.android.data.api.apiCall
import com.biblioteca.android.data.api.dto.AuthResponse
import com.biblioteca.android.data.api.dto.LoginRequest
import com.biblioteca.android.data.api.dto.RegisterRequest
import com.biblioteca.android.data.api.dto.UserDto
import com.biblioteca.android.data.auth.AuthStateHolder
import com.biblioteca.android.data.auth.TokenStorage
import com.biblioteca.android.domain.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
    private val authStateHolder: AuthStateHolder,
) {
    val authState = authStateHolder.state

    /**
     * Registers and authenticates. The backend returns 201 with a token for a
     * new account, or 201 WITHOUT a token if the email already exists
     * (anti-enumeration, per authentication.feature). A tokenless response is
     * therefore surfaced as a failure so the UI can prompt the user to log in.
     */
    suspend fun register(email: String, password: String, passwordConfirmation: String): Result<User?> =
        runCatching {
            val response = apiCall {
                authApi.register(RegisterRequest(email, password, passwordConfirmation))
            }
            persistAndResolve(response)
        }

    suspend fun login(email: String, password: String): Result<User?> =
        runCatching {
            val response = apiCall { authApi.login(LoginRequest(email, password)) }
            persistAndResolve(response)
        }

    /**
     * Cold-start session restore (US-1.3). With a stored refresh token, call
     * `/api/auth/me`; the interceptor attaches the access token and the
     * authenticator transparently refreshes a 401. Success → Authenticated,
     * any failure → Unauthenticated.
     */
    suspend fun restoreSession() {
        if (!tokenStorage.hasSession()) {
            authStateHolder.setUnauthenticated()
            return
        }
        runCatching { apiCall { authApi.me() } }
            .onSuccess { authStateHolder.setAuthenticated(it.toUser()) }
            .onFailure { authStateHolder.setUnauthenticated() }
    }

    fun logout() {
        tokenStorage.clear()
        authStateHolder.setUnauthenticated()
    }

    private fun persistAndResolve(response: AuthResponse): User? {
        if (response.token == null) {
            throw com.biblioteca.android.data.api.ApiException(
                status = 409,
                message = "This email is already registered. Try logging in instead.",
            )
        }
        tokenStorage.save(response.token, response.refreshToken)
        val user = response.user?.toUser()
        authStateHolder.setAuthenticated(user)
        return user
    }
}

private fun UserDto.toUser(): User = User(id = id, email = email, roles = roles)
