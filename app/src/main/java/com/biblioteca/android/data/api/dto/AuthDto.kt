package com.biblioteca.android.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    // Backend DTO property is camelCase (App\Dto\RegistrationRequest), not snake_case.
    val passwordConfirmation: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class AuthResponse(
    val token: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    val user: UserDto? = null,
)

@Serializable
data class UserDto(
    val id: Int,
    val email: String,
    val roles: List<String> = emptyList(),
)
