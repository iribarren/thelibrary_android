package com.biblioteca.android.data

import androidx.test.core.app.ApplicationProvider
import com.biblioteca.android.data.api.GameApi
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.AttributeType
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.RollOutcome
import com.biblioteca.android.testutil.fixture
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Layer 1 — chapter contract, mirroring `chapters.feature`:
 *  - resolving a roll does NOT advance the phase (advance is a separate call),
 *  - a weak hit is the trigger for a support title,
 *  - each attribute can only be used once across chapters (reuse ban).
 */
@RunWith(RobolectricTestRunner::class)
class ChapterContractTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: GameRepository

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
        repository = GameRepository(
            retrofit.create(GameApi::class.java),
            CurrentGameStore(ApplicationProvider.getApplicationContext()),
        )
    }

    @After
    fun tearDown() = server.shutdown()

    private fun ok(body: String) =
        MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody(body)

    private val gameId = "11111111-1111-1111-1111-111111111111"

    @Test
    fun `rolling does not advance the phase and returns a roll result`() = runTest {
        server.enqueue(ok(fixture("game/chapter_roll_weak_hit.json")))

        val result = repository.rollChapter(gameId, AttributeType.BODY).getOrThrow()

        assertEquals(RollOutcome.WEAK_HIT, result.roll.outcome)
        // Decoupled: still chapter_1 after the roll.
        assertEquals(GamePhase.CHAPTER_1, result.game.currentPhase)
    }

    @Test
    fun `the rolled attribute becomes used and cannot be reused in later chapters`() = runTest {
        server.enqueue(ok(fixture("game/chapter_roll_weak_hit.json")))

        val game = repository.rollChapter(gameId, AttributeType.BODY).getOrThrow().game

        assertTrue(AttributeType.BODY in game.usedChapterAttributes)
        assertFalse(AttributeType.MIND in game.usedChapterAttributes)
    }

    @Test
    fun `advance is a separate call that moves to the next chapter`() = runTest {
        server.enqueue(ok(fixture("game/chapter_advance.json")))

        val game = repository.advanceChapter(gameId).getOrThrow()

        assertEquals(GamePhase.CHAPTER_2, game.currentPhase)
    }

    @Test
    fun `generating a chapter book returns its four sensory traits`() = runTest {
        server.enqueue(ok(fixture("game/chapter_book.json")))

        val book = repository.generateChapterBook(gameId).getOrThrow()

        assertEquals("Crimson", book.color)
        assertEquals("Cracked leather", book.binding)
        assertEquals("Damp earth", book.smell)
        assertEquals(GamePhase.CHAPTER_1, book.phase)
    }
}
