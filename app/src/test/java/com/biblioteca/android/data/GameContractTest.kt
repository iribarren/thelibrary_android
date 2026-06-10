package com.biblioteca.android.data

import androidx.test.core.app.ApplicationProvider
import com.biblioteca.android.data.api.GameApi
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.GamePhase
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Layer 1 — game lifecycle / session-resume contract, mirroring
 * `game-lifecycle.feature` and `session-resume.feature`. Robolectric provides a
 * real Context so CurrentGameStore (SharedPreferences) behaves as on device.
 */
@RunWith(RobolectricTestRunner::class)
class GameContractTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: GameRepository
    private lateinit var currentGameStore: CurrentGameStore

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        val gameApi = retrofit.create(GameApi::class.java)
        currentGameStore = CurrentGameStore(ApplicationProvider.getApplicationContext())
        currentGameStore.clear()
        repository = GameRepository(gameApi, currentGameStore)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun ok(body: String) =
        MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody(body)

    @Test
    fun `creating a game starts in prologue and persists the current game id`() = runTest {
        server.enqueue(MockResponse().setResponseCode(201).setHeader("Content-Type", "application/json").setBody(fixture("game/created.json")))

        val result = repository.createGame()

        assertTrue(result.isSuccess)
        val game = result.getOrThrow()
        assertEquals(GamePhase.PROLOGUE, game.currentPhase)
        // session-resume parity: the id is remembered for a cold start.
        assertEquals(game.id, currentGameStore.currentGameId())
    }

    @Test
    fun `player sessions are listed with their phase and completion status`() = runTest {
        server.enqueue(ok(fixture("game/sessions.json")))

        val result = repository.playerSessions()

        assertTrue(result.isSuccess)
        val sessions = result.getOrThrow()
        assertEquals(2, sessions.size)
        assertEquals("Aria", sessions[0].characterName)
        assertEquals(GamePhase.CHAPTER_2, sessions[0].currentPhase)
        assertTrue(sessions[1].isCompleted)
    }

    @Test
    fun `fetching a mid-game session resolves its current phase for resume`() = runTest {
        server.enqueue(ok(fixture("game/in_chapter.json")))

        val result = repository.getGame("11111111-1111-1111-1111-111111111111")

        assertTrue(result.isSuccess)
        assertEquals(GamePhase.CHAPTER_1, result.getOrThrow().currentPhase)
        assertEquals("11111111-1111-1111-1111-111111111111", currentGameStore.currentGameId())
    }
}
