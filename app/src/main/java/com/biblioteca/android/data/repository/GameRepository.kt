package com.biblioteca.android.data.repository

import com.biblioteca.android.data.CurrentGameStore
import com.biblioteca.android.data.api.GameApi
import com.biblioteca.android.data.api.apiCall
import com.biblioteca.android.data.api.dto.AttributeRollRequest
import com.biblioteca.android.data.api.dto.CreateGameRequest
import com.biblioteca.android.data.api.dto.EpilogueActionRequest
import com.biblioteca.android.data.api.dto.JournalRequest
import com.biblioteca.android.data.api.dto.PrologueRequest
import com.biblioteca.android.data.api.dto.SupportTitleRequest
import com.biblioteca.android.data.api.dto.toDomain
import com.biblioteca.android.domain.model.AttributeType
import com.biblioteca.android.domain.model.Book
import com.biblioteca.android.domain.model.GameSession
import com.biblioteca.android.domain.model.GameSummary
import com.biblioteca.android.domain.model.JournalEntry
import com.biblioteca.android.domain.model.RollResult
import javax.inject.Inject
import javax.inject.Singleton

/** A roll plus the refreshed game state, mapping the `{ roll_result, game }` envelope. */
data class RollOutcomeResult(val roll: RollResult, val game: GameSession)

@Singleton
class GameRepository @Inject constructor(
    private val gameApi: GameApi,
    private val currentGameStore: CurrentGameStore,
) {
    suspend fun createGame(): Result<GameSession> = runCatching {
        val game = apiCall { gameApi.createGame(CreateGameRequest()) }.toDomain()
        currentGameStore.setCurrentGameId(game.id)
        game
    }

    suspend fun getGame(id: String): Result<GameSession> = runCatching {
        apiCall { gameApi.getGame(id) }.toDomain().also { currentGameStore.setCurrentGameId(it.id) }
    }

    suspend fun playerSessions(): Result<List<GameSummary>> = runCatching {
        apiCall { gameApi.playerSessions() }.map { it.toDomain() }
    }

    suspend fun submitPrologue(
        id: String,
        characterName: String,
        characterDescription: String,
        genre: String,
        epoch: String,
    ): Result<GameSession> = runCatching {
        apiCall {
            gameApi.prologue(id, PrologueRequest(characterName, characterDescription, genre, epoch))
        }.toDomain()
    }

    // ── Chapter ──
    suspend fun generateChapterBook(id: String): Result<Book> = runCatching {
        apiCall { gameApi.chapterBook(id) }.toDomain()
    }

    suspend fun rollChapter(id: String, attribute: AttributeType): Result<RollOutcomeResult> = runCatching {
        val dto = apiCall { gameApi.chapterRoll(id, AttributeRollRequest(attribute.value)) }
        RollOutcomeResult(dto.rollResult.toDomain(), dto.game.toDomain())
    }

    suspend fun saveSupportTitle(id: String, attribute: AttributeType, supportTitle: String): Result<GameSession> =
        runCatching {
            apiCall { gameApi.chapterSupportTitle(id, SupportTitleRequest(attribute.value, supportTitle)) }.toDomain()
        }

    suspend fun advanceChapter(id: String): Result<GameSession> = runCatching {
        apiCall { gameApi.chapterAdvance(id) }.toDomain()
    }

    // ── Epilogue ──
    suspend fun generateEpilogueBook(id: String): Result<Book> = runCatching {
        apiCall { gameApi.epilogueBook(id) }.toDomain()
    }

    suspend fun advanceEpilogue(id: String): Result<GameSession> = runCatching {
        apiCall { gameApi.epilogueAdvance(id) }.toDomain()
    }

    suspend fun rollEpilogueAction(
        id: String,
        attribute: AttributeType,
        supportAttribute: AttributeType?,
    ): Result<RollOutcomeResult> = runCatching {
        val dto = apiCall {
            gameApi.epilogueAction(id, EpilogueActionRequest(attribute.value, supportAttribute?.value))
        }
        RollOutcomeResult(dto.rollResult.toDomain(), dto.game.toDomain())
    }

    suspend fun rollEpilogueFinal(id: String): Result<RollOutcomeResult> = runCatching {
        val dto = apiCall { gameApi.epilogueFinal(id) }
        RollOutcomeResult(dto.rollResult.toDomain(), dto.game.toDomain())
    }

    // ── Journal ──
    suspend fun saveJournalEntry(id: String, content: String, bookId: Int?): Result<JournalEntry> = runCatching {
        apiCall { gameApi.createJournalEntry(id, JournalRequest(content, bookId)) }.toDomain()
    }

    suspend fun listJournalEntries(id: String): Result<List<JournalEntry>> = runCatching {
        apiCall { gameApi.listJournalEntries(id) }.map { it.toDomain() }
    }

    fun currentGameId(): String? = currentGameStore.currentGameId()

    fun clearCurrentGame() = currentGameStore.clear()
}
