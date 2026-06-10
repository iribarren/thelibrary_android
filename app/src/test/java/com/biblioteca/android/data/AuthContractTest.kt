package com.biblioteca.android.data

import com.biblioteca.android.data.api.ApiException
import com.biblioteca.android.data.api.AuthApi
import com.biblioteca.android.data.auth.AuthInterceptor
import com.biblioteca.android.data.auth.AuthState
import com.biblioteca.android.data.auth.AuthStateHolder
import com.biblioteca.android.data.auth.TokenAuthenticator
import com.biblioteca.android.data.auth.TokenRefresher
import com.biblioteca.android.data.repository.AuthRepository
import com.biblioteca.android.testutil.FakeTokenStorage
import com.biblioteca.android.testutil.fixture
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Layer 1 — API contract tests mirroring `oracles-api/features/authentication.feature`
 * and the frontend's silent-refresh behavior (api/index.js). Exercises the real
 * OkHttp interceptor + single-flight authenticator against MockWebServer.
 */
class AuthContractTest {

    private lateinit var server: MockWebServer
    private lateinit var storage: FakeTokenStorage
    private lateinit var stateHolder: AuthStateHolder
    private lateinit var repository: AuthRepository

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        storage = FakeTokenStorage()
        stateHolder = AuthStateHolder()
        repository = buildRepository()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun baseUrl(): String = server.url("/").toString()

    private fun buildRepository(): AuthRepository {
        val refresher = TokenRefresher(baseUrl = baseUrl(), json = json)
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(storage))
            .authenticator(
                TokenAuthenticator(
                    tokenStorage = storage,
                    refresher = refresher,
                    onLogout = { stateHolder.setUnauthenticated() },
                ),
            )
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl())
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        val authApi = retrofit.create(AuthApi::class.java)
        return AuthRepository(authApi, storage, stateHolder)
    }

    private fun jsonResponse(code: Int, body: String) =
        MockResponse().setResponseCode(code)
            .setHeader("Content-Type", "application/json")
            .setBody(body)

    @Test
    fun `login persists tokens and marks session authenticated`() = runTest {
        server.enqueue(jsonResponse(200, fixture("auth/login_success.json")))

        val result = repository.login("player@example.com", "password123")

        assertTrue(result.isSuccess)
        assertEquals("access-token-1", storage.accessToken())
        assertEquals("refresh-token-1", storage.refreshToken())
        assertTrue(stateHolder.state.value is AuthState.Authenticated)
    }

    @Test
    fun `register without a token is treated as failure (anti-enumeration)`() = runTest {
        // Backend returns 201 with no token when the email already exists.
        server.enqueue(jsonResponse(201, "{}"))

        val result = repository.register("taken@example.com", "password123", "password123")

        assertTrue(result.isFailure)
        assertEquals(null, storage.accessToken())
    }

    @Test
    fun `401 triggers a single refresh and retries the original request`() = runTest {
        storage.save("stale-access", "refresh-token-1")
        server.enqueue(jsonResponse(401, """{"error":"Expired JWT Token"}"""))   // me() rejected
        server.enqueue(jsonResponse(200, fixture("auth/refresh_success.json")))  // refresh
        server.enqueue(jsonResponse(200, fixture("auth/me.json")))               // me() retried

        repository.restoreSession()

        assertEquals(AuthState.Authenticated::class, stateHolder.state.value::class)
        assertEquals("access-token-2", storage.accessToken())
        assertEquals("refresh-token-2", storage.refreshToken())
        assertEquals(3, server.requestCount)
    }

    @Test
    fun `failed refresh clears tokens and logs out`() = runTest {
        storage.save("stale-access", "bad-refresh")
        server.enqueue(jsonResponse(401, """{"error":"Expired JWT Token"}"""))   // me() rejected
        server.enqueue(jsonResponse(401, """{"error":"Invalid refresh token"}""")) // refresh fails

        repository.restoreSession()

        assertEquals(AuthState.Unauthenticated, stateHolder.state.value)
        assertEquals(null, storage.refreshToken())
        assertTrue(storage.clearCount >= 1)
    }

    @Test
    fun `restoreSession without stored token is unauthenticated and makes no request`() = runTest {
        repository.restoreSession()

        assertEquals(AuthState.Unauthenticated, stateHolder.state.value)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `server error message is surfaced on the ApiException`() = runTest {
        server.enqueue(jsonResponse(401, """{"message":"Invalid credentials."}"""))

        val result = repository.login("player@example.com", "wrong")

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertTrue(error is ApiException)
        assertEquals("Invalid credentials.", (error as ApiException).message)
    }
}
