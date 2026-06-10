package com.biblioteca.android.data.api

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

/**
 * Executes a Retrofit suspend call and normalizes failures into [ApiException],
 * matching the web frontend's error handling (api/index.js): prefer the body's
 * `message`, then `error`, then a generic status message; network failures map
 * to status 0.
 */
suspend fun <T> apiCall(block: suspend () -> T): T {
    try {
        return block()
    } catch (e: HttpException) {
        val raw = e.response()?.errorBody()?.string()
        throw ApiException(
            status = e.code(),
            message = extractMessage(raw, e.code()),
            errorBody = raw,
        )
    } catch (e: IOException) {
        throw ApiException(
            status = 0,
            message = "Could not reach the server. Check that the backend is running.",
            errorBody = null,
        )
    }
}

private val lenientJson = Json { ignoreUnknownKeys = true; isLenient = true }

private fun extractMessage(raw: String?, status: Int): String {
    if (raw.isNullOrBlank()) return "Server error ($status)"
    return try {
        val obj = lenientJson.parseToJsonElement(raw).jsonObject
        val message = obj["message"]?.jsonPrimitive?.contentOrNull
        val error = obj["error"]?.jsonPrimitive?.contentOrNull
        message ?: error ?: "Server error ($status)"
    } catch (_: Exception) {
        "Server error ($status)"
    }
}
