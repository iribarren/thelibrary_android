package com.biblioteca.android.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ── Responses ────────────────────────────────────────────────────────────────

@Serializable
data class GameSessionDto(
    val id: String,
    @SerialName("character_name") val characterName: String? = null,
    @SerialName("character_description") val characterDescription: String? = null,
    val genre: String? = null,
    val epoch: String? = null,
    @SerialName("current_phase") val currentPhase: String,
    @SerialName("game_mode") val gameMode: String = "aventura_rapida",
    @SerialName("overcome_score") val overcomeScore: Int = 0,
    @SerialName("support_used") val supportUsed: Boolean = false,
    val attributes: List<AttributeDto> = emptyList(),
    val books: List<BookDto> = emptyList(),
    @SerialName("journal_entries") val journalEntries: List<JournalEntryDto> = emptyList(),
    @SerialName("roll_results") val rollResults: List<RollResultDto> = emptyList(),
)

@Serializable
data class AttributeDto(
    val id: Int? = null,
    val type: String,
    @SerialName("base_value") val baseValue: Int = 0,
    val background: Int = 0,
    @SerialName("background_title") val backgroundTitle: String? = null,
    val support: Int = 0,
    @SerialName("support_title") val supportTitle: String? = null,
)

@Serializable
data class BookDto(
    val id: Int,
    val phase: String,
    val color: String,
    @SerialName("color_hint") val colorHint: String? = null,
    val binding: String,
    @SerialName("binding_hint") val bindingHint: String? = null,
    val smell: String,
    @SerialName("smell_hint") val smellHint: String? = null,
    val interior: String? = null,
)

@Serializable
data class JournalEntryDto(
    val id: Int,
    val phase: String,
    val content: String,
    @SerialName("book_id") val bookId: Int? = null,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class RollResultDto(
    val id: Int? = null,
    val phase: String,
    @SerialName("action_number") val actionNumber: Int? = null,
    @SerialName("action_die") val actionDie: Int = 0,
    @SerialName("challenge_die_1") val challengeDie1: Int = 0,
    @SerialName("challenge_die_2") val challengeDie2: Int = 0,
    val modifier: Int = 0,
    @SerialName("action_score") val actionScore: Int = 0,
    val outcome: String,
    @SerialName("attribute_type") val attributeType: String? = null,
)

/** Wrapper returned by roll endpoints: `{ roll_result, game }`. */
@Serializable
data class RollResponseDto(
    @SerialName("roll_result") val rollResult: RollResultDto,
    val game: GameSessionDto,
)

@Serializable
data class GameSummaryDto(
    val id: String,
    @SerialName("character_name") val characterName: String? = null,
    val genre: String? = null,
    val epoch: String? = null,
    @SerialName("current_phase") val currentPhase: String,
    @SerialName("phase_label") val phaseLabel: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)

@Serializable
data class OracleOptionDto(
    val value: String,
    val hint: String? = null,
)

@Serializable
data class OracleTablesDto(
    val genre: List<OracleOptionDto> = emptyList(),
    val epoch: List<OracleOptionDto> = emptyList(),
)

@Serializable
data class RandomSettingDto(
    val genre: OracleOptionDto,
    val epoch: OracleOptionDto,
)

// ── Request bodies ───────────────────────────────────────────────────────────

@Serializable
data class CreateGameRequest(
    @SerialName("game_mode") val gameMode: String = "aventura_rapida",
)

@Serializable
data class PrologueRequest(
    @SerialName("character_name") val characterName: String,
    @SerialName("character_description") val characterDescription: String,
    val genre: String,
    val epoch: String,
)

@Serializable
data class AttributeRollRequest(
    val attribute: String,
)

@Serializable
data class SupportTitleRequest(
    val attribute: String,
    @SerialName("support_title") val supportTitle: String,
)

@Serializable
data class EpilogueActionRequest(
    val attribute: String,
    @SerialName("support_attribute") val supportAttribute: String? = null,
)

@Serializable
data class JournalRequest(
    val content: String,
    @SerialName("book_id") val bookId: Int? = null,
)
