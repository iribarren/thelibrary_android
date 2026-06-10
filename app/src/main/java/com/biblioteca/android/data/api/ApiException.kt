package com.biblioteca.android.data.api

/**
 * Mirrors the web frontend's `ApiError` (api/index.js): carries the HTTP status
 * and the server-provided message so the UI can surface the same errors.
 *
 * status == 0 signals a network/connectivity failure (no response received).
 */
class ApiException(
    val status: Int,
    override val message: String,
    val errorBody: String? = null,
) : Exception(message)
