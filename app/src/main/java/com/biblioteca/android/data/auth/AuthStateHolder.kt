package com.biblioteca.android.data.auth

import com.biblioteca.android.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthState {
    /** Startup: we have not yet decided whether a stored session is valid. */
    data object Unknown : AuthState
    data class Authenticated(val user: User?) : AuthState
    data object Unauthenticated : AuthState
}

/**
 * App-wide authentication state. Has no dependencies, so both [AuthRepository]
 * and [TokenAuthenticator] can update it without creating a DI cycle (the
 * authenticator flips it to Unauthenticated when a refresh fails, which the UI
 * observes to route back to login).
 */
class AuthStateHolder {
    private val _state = MutableStateFlow<AuthState>(AuthState.Unknown)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun setAuthenticated(user: User?) {
        _state.value = AuthState.Authenticated(user)
    }

    fun setUnauthenticated() {
        _state.value = AuthState.Unauthenticated
    }
}
