package com.biblioteca.android.domain.model

data class GameSession(
    val id: String,
    val characterName: String?,
    val characterDescription: String?,
    val genre: String?,
    val epoch: String?,
    val currentPhase: GamePhase,
    val gameMode: String,
    val overcomeScore: Int,
    val supportUsed: Boolean,
    val attributes: List<Attribute>,
    val books: List<Book>,
    val journalEntries: List<JournalEntry>,
    val rollResults: List<RollResult>,
) {
    /** Attributes already spent in a chapter roll — disabled for reuse (chapters.feature). */
    val usedChapterAttributes: Set<AttributeType>
        get() = rollResults
            .filter { GamePhase.fromValue(it.phaseValue).isChapter }
            .mapNotNull { it.attributeType }
            .toSet()

    /** Attributes already spent in an epilogue action — disabled for reuse (epilogue.feature). */
    val usedEpilogueAttributes: Set<AttributeType>
        get() = rollResults
            .filter { GamePhase.fromValue(it.phaseValue).isEpilogueAction }
            .mapNotNull { it.attributeType }
            .toSet()

    fun attribute(type: AttributeType): Attribute? = attributes.firstOrNull { it.type == type }

    /** The most recently generated book for the current phase, if any. */
    fun bookForPhase(phase: GamePhase): Book? = books.lastOrNull { it.phase == phase }
}

data class Attribute(
    val id: Int?,
    val type: AttributeType,
    val baseValue: Int,
    val background: Int,
    val backgroundTitle: String?,
    val support: Int,
    val supportTitle: String?,
) {
    val totalModifier: Int get() = baseValue + background + support
}

data class Book(
    val id: Int,
    val phase: GamePhase,
    val color: String,
    val colorHint: String?,
    val binding: String,
    val bindingHint: String?,
    val smell: String,
    val smellHint: String?,
    val interior: String?,
)

data class JournalEntry(
    val id: Int,
    val phaseValue: String,
    val content: String,
    val bookId: Int?,
    val createdAt: String,
) {
    val phase: GamePhase get() = GamePhase.fromValue(phaseValue)
}

data class RollResult(
    val id: Int?,
    val phaseValue: String,
    val actionNumber: Int?,
    val actionDie: Int,
    val challengeDie1: Int,
    val challengeDie2: Int,
    val modifier: Int,
    val actionScore: Int,
    val outcome: RollOutcome,
    val attributeType: AttributeType?,
)

/** A row in the player's session list (GameSummary from the backend). */
data class GameSummary(
    val id: String,
    val characterName: String?,
    val genre: String?,
    val epoch: String?,
    val currentPhase: GamePhase,
    val phaseLabel: String,
    val updatedAt: String,
) {
    val isCompleted: Boolean get() = currentPhase == GamePhase.COMPLETED
}

/** Oracle lookup tables (genre/epoch drive the prologue selectors). */
data class OracleOption(val value: String, val hint: String?)

data class OracleTables(
    val genre: List<OracleOption>,
    val epoch: List<OracleOption>,
)

data class RandomSetting(val genre: String, val epoch: String)
