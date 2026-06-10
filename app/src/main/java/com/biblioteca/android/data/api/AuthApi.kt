package com.biblioteca.android.data.api

import com.biblioteca.android.data.api.dto.AuthResponse
import com.biblioteca.android.data.api.dto.LoginRequest
import com.biblioteca.android.data.api.dto.RefreshRequest
import com.biblioteca.android.data.api.dto.RegisterRequest
import com.biblioteca.android.data.api.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): AuthResponse

    @GET("api/auth/me")
    suspend fun me(): UserDto
}
