package com.biblioteca.android.data

import androidx.test.core.app.ApplicationProvider
import com.biblioteca.android.data.api.GameApi
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.AttributeType
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.testutil.TestJson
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Layer 1 — epilogue contract, mirroring `epilogue.feature`: action roll is
 * decoupled from advance, the support bonus is single-use (support_used), and
 * the final roll completes the game.
 */
@RunWith(RobolectricTestRunner::class)
class EpilogueContractTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: GameRepository
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }
    private val gameId = "11111111-1111-1111-1111-111111111111"

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        repository = GameRepository(
            retrofit.create(GameApi::class.java),
            CurrentGameStore(ApplicationProvider.getApplicationContext()),
        )
    }

    @After
    fun tearDown() = server.shutdown()

    private fun ok(body: String) =
        MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody(body)

    @Test
    fun `an epilogue action roll keeps the same phase (decoupled from advance)`() = runTest {
        server.enqueue(ok(TestJson.rollResponse("epilogue_action_1", "hit", "body")))

        val result = repository.rollEpilogueAction(gameId, AttributeType.BODY, supportAttribute = null).getOrThrow()

        assertEquals(GamePhase.EPILOGUE_ACTION_1, result.game.currentPhase)
    }

    @Test
    fun `spending the support bonus marks it used so it cannot be spent again`() = runTest {
        server.enqueue(
            ok(TestJson.rollResponse("epilogue_action_1", "hit", "body", supportUsed = true)),
        )

        val result = repository.rollEpilogueAction(gameId, AttributeType.BODY, supportAttribute = AttributeType.BODY)
            .getOrThrow()

        assertTrue(result.game.supportUsed)
    }

    @Test
    fun `advancing the epilogue moves from book to the first action`() = runTest {
        server.enqueue(ok(TestJson.game("epilogue_action_1")))

        val game = repository.advanceEpilogue(gameId).getOrThrow()

        assertEquals(GamePhase.EPILOGUE_ACTION_1, game.currentPhase)
    }

    @Test
    fun `the final roll completes the game`() = runTest {
        server.enqueue(ok(TestJson.rollResponse("epilogue_final", "hit", "social", gamePhase = "completed", overcomeScore = 7)))

        val result = repository.rollEpilogueFinal(gameId).getOrThrow()

        assertEquals(GamePhase.COMPLETED, result.game.currentPhase)
        assertEquals(7, result.game.overcomeScore)
    }
}
