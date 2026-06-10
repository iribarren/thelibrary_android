package com.biblioteca.android.data.api.dto

import com.biblioteca.android.domain.model.Attribute
import com.biblioteca.android.domain.model.AttributeType
import com.biblioteca.android.domain.model.Book
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.GameSession
import com.biblioteca.android.domain.model.GameSummary
import com.biblioteca.android.domain.model.JournalEntry
import com.biblioteca.android.domain.model.OracleOption
import com.biblioteca.android.domain.model.OracleTables
import com.biblioteca.android.domain.model.RandomSetting
import com.biblioteca.android.domain.model.RollOutcome
import com.biblioteca.android.domain.model.RollResult

fun GameSessionDto.toDomain(): GameSession = GameSession(
    id = id,
    characterName = characterName,
    characterDescription = characterDescription,
    genre = genre,
    epoch = epoch,
    currentPhase = GamePhase.fromValue(currentPhase),
    gameMode = gameMode,
    overcomeScore = overcomeScore,
    supportUsed = supportUsed,
    attributes = attributes.mapNotNull { it.toDomain() },
    books = books.map { it.toDomain() },
    journalEntries = journalEntries.map { it.toDomain() },
    rollResults = rollResults.map { it.toDomain() },
)

fun AttributeDto.toDomain(): Attribute? {
    val attrType = AttributeType.fromValue(type) ?: return null
    return Attribute(
        id = id,
        type = attrType,
        baseValue = baseValue,
        background = background,
        backgroundTitle = backgroundTitle,
        support = support,
        supportTitle = supportTitle,
    )
}

fun BookDto.toDomain(): Book = Book(
    id = id,
    phase = GamePhase.fromValue(phase),
    color = color,
    colorHint = colorHint,
    binding = binding,
    bindingHint = bindingHint,
    smell = smell,
    smellHint = smellHint,
    interior = interior,
)

fun JournalEntryDto.toDomain(): JournalEntry = JournalEntry(
    id = id,
    phaseValue = phase,
    content = content,
    bookId = bookId,
    createdAt = createdAt,
)

fun RollResultDto.toDomain(): RollResult = RollResult(
    id = id,
    phaseValue = phase,
    actionNumber = actionNumber,
    actionDie = actionDie,
    challengeDie1 = challengeDie1,
    challengeDie2 = challengeDie2,
    modifier = modifier,
    actionScore = actionScore,
    outcome = RollOutcome.fromValue(outcome) ?: RollOutcome.MISS,
    attributeType = AttributeType.fromValue(attributeType),
)

fun GameSummaryDto.toDomain(): GameSummary = GameSummary(
    id = id,
    characterName = characterName,
    genre = genre,
    epoch = epoch,
    currentPhase = GamePhase.fromValue(currentPhase),
    phaseLabel = phaseLabel,
    updatedAt = updatedAt,
)

fun OracleOptionDto.toDomain(): OracleOption = OracleOption(value = value, hint = hint)

fun OracleTablesDto.toDomain(): OracleTables = OracleTables(
    genre = genre.map { it.toDomain() },
    epoch = epoch.map { it.toDomain() },
)

fun RandomSettingDto.toDomain(): RandomSetting = RandomSetting(
    genre = genre.value,
    epoch = epoch.value,
)
