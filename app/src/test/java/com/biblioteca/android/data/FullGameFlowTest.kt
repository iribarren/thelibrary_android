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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Layer 1/2 bridge — mirrors `thelibrary/e2e/full-game-flow.spec.js` at the
 * repository level: a full play-through must walk the exact phase sequence
 * prologue → chapter 1/2/3 → epilogue book → action 1/2/3 → final → completed.
 * Like the Playwright spec, it asserts phase progression, not roll values.
 */
@RunWith(RobolectricTestRunner::class)
class FullGameFlowTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: GameRepository
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }
    private val id = "11111111-1111-1111-1111-111111111111"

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

    private fun enqueue(body: String, code: Int = 200) {
        server.enqueue(
            MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body),
        )
    }

    @Test
    fun `a full play-through walks every phase from prologue to completed`() = runTest {
        // Enqueue responses in the exact order the repository calls them.
        enqueue(TestJson.game("prologue"), code = 201)            // createGame
        enqueue(TestJson.game("chapter_1"))                       // submitPrologue

        // Chapter 1
        enqueue(TestJson.book("chapter_1"))
        enqueue(TestJson.rollResponse("chapter_1", "hit", "body"))
        enqueue(TestJson.game("chapter_2"))                       // advance
        // Chapter 2
        enqueue(TestJson.book("chapter_2"))
        enqueue(TestJson.rollResponse("chapter_2", "hit", "mind"))
        enqueue(TestJson.game("chapter_3"))
        // Chapter 3
        enqueue(TestJson.book("chapter_3"))
        enqueue(TestJson.rollResponse("chapter_3", "hit", "social"))
        enqueue(TestJson.game("epilogue_book"))

        // Epilogue book
        enqueue(TestJson.book("epilogue_book"))
        enqueue(TestJson.game("epilogue_action_1"))               // advance
        // Action 1
        enqueue(TestJson.rollResponse("epilogue_action_1", "hit", "body"))
        enqueue(TestJson.game("epilogue_action_2"))
        // Action 2
        enqueue(TestJson.rollResponse("epilogue_action_2", "hit", "mind"))
        enqueue(TestJson.game("epilogue_action_3"))
        // Action 3
        enqueue(TestJson.rollResponse("epilogue_action_3", "hit", "social"))
        enqueue(TestJson.game("epilogue_final"))
        // Final
        enqueue(TestJson.rollResponse("epilogue_final", "hit", "social", gamePhase = "completed", overcomeScore = 9))

        // ── Walk the flow ──
        assertEquals(GamePhase.PROLOGUE, repository.createGame().getOrThrow().currentPhase)
        assertEquals(
            GamePhase.CHAPTER_1,
            repository.submitPrologue(id, "Aria", "A scholar.", "Fantasy", "Medieval").getOrThrow().currentPhase,
        )

        // Chapters
        repository.generateChapterBook(id).getOrThrow()
        assertEquals(GamePhase.CHAPTER_1, repository.rollChapter(id, AttributeType.BODY).getOrThrow().game.currentPhase)
        assertEquals(GamePhase.CHAPTER_2, repository.advanceChapter(id).getOrThrow().currentPhase)

        repository.generateChapterBook(id).getOrThrow()
        repository.rollChapter(id, AttributeType.MIND).getOrThrow()
        assertEquals(GamePhase.CHAPTER_3, repository.advanceChapter(id).getOrThrow().currentPhase)

        repository.generateChapterBook(id).getOrThrow()
        repository.rollChapter(id, AttributeType.SOCIAL).getOrThrow()
        assertEquals(GamePhase.EPILOGUE_BOOK, repository.advanceChapter(id).getOrThrow().currentPhase)

        // Epilogue
        repository.generateEpilogueBook(id).getOrThrow()
        assertEquals(GamePhase.EPILOGUE_ACTION_1, repository.advanceEpilogue(id).getOrThrow().currentPhase)

        repository.rollEpilogueAction(id, AttributeType.BODY, null).getOrThrow()
        assertEquals(GamePhase.EPILOGUE_ACTION_2, repository.advanceEpilogue(id).getOrThrow().currentPhase)

        repository.rollEpilogueAction(id, AttributeType.MIND, null).getOrThrow()
        assertEquals(GamePhase.EPILOGUE_ACTION_3, repository.advanceEpilogue(id).getOrThrow().currentPhase)

        repository.rollEpilogueAction(id, AttributeType.SOCIAL, null).getOrThrow()
        assertEquals(GamePhase.EPILOGUE_FINAL, repository.advanceEpilogue(id).getOrThrow().currentPhase)

        // Final roll completes the game
        assertEquals(GamePhase.COMPLETED, repository.rollEpilogueFinal(id).getOrThrow().game.currentPhase)
    }
}
