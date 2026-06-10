package com.biblioteca.android.data.api

import com.biblioteca.android.data.api.dto.AttributeRollRequest
import com.biblioteca.android.data.api.dto.BookDto
import com.biblioteca.android.data.api.dto.CreateGameRequest
import com.biblioteca.android.data.api.dto.EpilogueActionRequest
import com.biblioteca.android.data.api.dto.GameSessionDto
import com.biblioteca.android.data.api.dto.GameSummaryDto
import com.biblioteca.android.data.api.dto.JournalEntryDto
import com.biblioteca.android.data.api.dto.JournalRequest
import com.biblioteca.android.data.api.dto.PrologueRequest
import com.biblioteca.android.data.api.dto.RollResponseDto
import com.biblioteca.android.data.api.dto.SupportTitleRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface GameApi {
    @POST("api/game")
    suspend fun createGame(@Body body: CreateGameRequest): GameSessionDto

    @GET("api/game/{id}")
    suspend fun getGame(@Path("id") id: String): GameSessionDto

    @GET("api/player/sessions")
    suspend fun playerSessions(): List<GameSummaryDto>

    // ── Prologue ──
    @POST("api/game/{id}/prologue")
    suspend fun prologue(@Path("id") id: String, @Body body: PrologueRequest): GameSessionDto

    // ── Chapter ──
    @POST("api/game/{id}/chapter/book")
    suspend fun chapterBook(@Path("id") id: String): BookDto

    @POST("api/game/{id}/chapter/roll")
    suspend fun chapterRoll(@Path("id") id: String, @Body body: AttributeRollRequest): RollResponseDto

    @POST("api/game/{id}/chapter/support-title")
    suspend fun chapterSupportTitle(@Path("id") id: String, @Body body: SupportTitleRequest): GameSessionDto

    @POST("api/game/{id}/chapter/advance")
    suspend fun chapterAdvance(@Path("id") id: String): GameSessionDto

    // ── Epilogue ──
    @POST("api/game/{id}/epilogue/book")
    suspend fun epilogueBook(@Path("id") id: String): BookDto

    @POST("api/game/{id}/epilogue/advance")
    suspend fun epilogueAdvance(@Path("id") id: String): GameSessionDto

    @POST("api/game/{id}/epilogue/action")
    suspend fun epilogueAction(@Path("id") id: String, @Body body: EpilogueActionRequest): RollResponseDto

    @POST("api/game/{id}/epilogue/final")
    suspend fun epilogueFinal(@Path("id") id: String): RollResponseDto

    // ── Journal ──
    @POST("api/game/{id}/journal")
    suspend fun createJournalEntry(@Path("id") id: String, @Body body: JournalRequest): JournalEntryDto

    @GET("api/game/{id}/journal")
    suspend fun listJournalEntries(@Path("id") id: String): List<JournalEntryDto>
}
