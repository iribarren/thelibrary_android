package com.biblioteca.android.data.auth

import com.biblioteca.android.data.api.dto.AuthResponse
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Performs the token refresh with a dedicated, bare OkHttp client so it does NOT
 * recurse through [AuthInterceptor]/[TokenAuthenticator] (which would create a
 * client → authenticator → client cycle). Synchronous by design: it is invoked
 * from [TokenAuthenticator.authenticate], which already runs off the main thread.
 */
class TokenRefresher(
    private val baseUrl: String,
    private val json: Json,
    private val client: OkHttpClient = OkHttpClient(),
) {
    /** Returns the new tokens, or null if refresh failed (caller should log out). */
    fun refresh(refreshToken: String): AuthResponse? {
        val payload = json.encodeToString(
            mapOf("refresh_token" to refreshToken),
        )
        val request = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/api/auth/refresh")
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string()
                if (!response.isSuccessful || body.isNullOrBlank()) {
                    null
                } else {
                    json.decodeFromString<AuthResponse>(body).takeIf { it.token != null }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
