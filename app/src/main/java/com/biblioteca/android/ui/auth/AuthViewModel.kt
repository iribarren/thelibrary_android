package com.biblioteca.android.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.android.data.api.ApiException
import com.biblioteca.android.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthMode { LOGIN, REGISTER }

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val email: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isSubmitting: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmationError: String? = null,
    val formError: String? = null,
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.isNotBlank() &&
            (mode == AuthMode.LOGIN || passwordConfirmation.isNotBlank())
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun setMode(mode: AuthMode) = _uiState.update {
        it.copy(mode = mode, emailError = null, passwordError = null, confirmationError = null, formError = null)
    }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, emailError = null, formError = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, passwordError = null, formError = null) }
    fun onConfirmationChange(value: String) = _uiState.update { it.copy(passwordConfirmation = value, confirmationError = null, formError = null) }

    fun submit() {
        val state = _uiState.value
        if (!validate(state)) return

        _uiState.update { it.copy(isSubmitting = true, formError = null) }
        viewModelScope.launch {
            val result = when (state.mode) {
                AuthMode.LOGIN -> authRepository.login(state.email.trim(), state.password)
                AuthMode.REGISTER -> authRepository.register(
                    state.email.trim(), state.password, state.passwordConfirmation,
                )
            }
            // Success flips AuthStateHolder, which the app observes to navigate;
            // we only need to clear the spinner and surface any error here.
            result.onFailure { error ->
                val message = (error as? ApiException)?.message ?: error.message ?: "Something went wrong."
                _uiState.update { it.copy(isSubmitting = false, formError = message) }
            }
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    private fun validate(state: AuthUiState): Boolean {
        val emailError = if (AuthValidation.isValidEmail(state.email)) null else EMAIL_ERROR
        val passwordError = if (AuthValidation.isValidPassword(state.password)) null else PASSWORD_ERROR
        val confirmationError = if (state.mode == AuthMode.REGISTER &&
            !AuthValidation.passwordsMatch(state.password, state.passwordConfirmation)
        ) MISMATCH_ERROR else null

        _uiState.update {
            it.copy(emailError = emailError, passwordError = passwordError, confirmationError = confirmationError)
        }
        return emailError == null && passwordError == null && confirmationError == null
    }

    companion object {
        const val EMAIL_ERROR = "Enter a valid email address."
        const val PASSWORD_ERROR = "Password must be at least 8 characters."
        const val MISMATCH_ERROR = "Passwords do not match."
    }
}
