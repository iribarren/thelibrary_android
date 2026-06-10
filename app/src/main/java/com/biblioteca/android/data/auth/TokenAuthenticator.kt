package com.biblioteca.android.data.auth

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Handles 401 by refreshing the JWT once and retrying the original request
 * (US-1.4). Single-flight: a lock guarantees only one refresh is in flight; any
 * request that blocked while another thread refreshed simply retries with the
 * already-updated token instead of refreshing again. If refresh fails, tokens
 * are cleared (logout) and the request is not retried.
 */
class TokenAuthenticator(
    private val tokenStorage: TokenStorage,
    private val refresher: TokenRefresher,
    private val onLogout: () -> Unit,
) : Authenticator {

    private val lock = ReentrantLock()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Give up after one retry to avoid an infinite 401 loop.
        if (responseCount(response) >= 2) return null

        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

        lock.withLock {
            val currentAccess = tokenStorage.accessToken()
            // Another thread already refreshed while we waited on the lock.
            if (!currentAccess.isNullOrBlank() && currentAccess != failedToken) {
                return retryWith(response.request, currentAccess)
            }

            val refreshToken = tokenStorage.refreshToken()
            if (refreshToken.isNullOrBlank()) {
                onLogout()
                return null
            }

            val refreshed = refresher.refresh(refreshToken)
            if (refreshed?.token == null) {
                tokenStorage.clear()
                onLogout()
                return null
            }

            tokenStorage.save(refreshed.token, refreshed.refreshToken)
            return retryWith(response.request, refreshed.token)
        }
    }

    private fun retryWith(request: Request, accessToken: String): Request =
        request.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
