package com.biblioteca.android.domain.model

/**
 * The 10-phase state machine. Mirrors `oracles-api/src/Enum/GamePhase.php` —
 * this is the single source of truth for navigation. Phases are resolved from
 * the API's `current_phase` string; an unknown value falls back to PROLOGUE
 * rather than crashing, so a future backend phase degrades gracefully.
 */
enum class GamePhase(val value: String) {
    PROLOGUE("prologue"),
    CHAPTER_1("chapter_1"),
    CHAPTER_2("chapter_2"),
    CHAPTER_3("chapter_3"),
    EPILOGUE_BOOK("epilogue_book"),
    EPILOGUE_ACTION_1("epilogue_action_1"),
    EPILOGUE_ACTION_2("epilogue_action_2"),
    EPILOGUE_ACTION_3("epilogue_action_3"),
    EPILOGUE_FINAL("epilogue_final"),
    COMPLETED("completed");

    val isChapter: Boolean get() = this == CHAPTER_1 || this == CHAPTER_2 || this == CHAPTER_3
    val isEpilogueAction: Boolean
        get() = this == EPILOGUE_ACTION_1 || this == EPILOGUE_ACTION_2 || this == EPILOGUE_ACTION_3
    val isEpilogue: Boolean
        get() = isEpilogueAction || this == EPILOGUE_BOOK || this == EPILOGUE_FINAL

    /** 1, 2, or 3 for chapter phases; null otherwise. */
    val chapterNumber: Int?
        get() = when (this) {
            CHAPTER_1 -> 1
            CHAPTER_2 -> 2
            CHAPTER_3 -> 3
            else -> null
        }

    val epilogueActionNumber: Int?
        get() = when (this) {
            EPILOGUE_ACTION_1 -> 1
            EPILOGUE_ACTION_2 -> 2
            EPILOGUE_ACTION_3 -> 3
            else -> null
        }

    companion object {
        fun fromValue(value: String?): GamePhase =
            entries.firstOrNull { it.value == value } ?: PROLOGUE
    }
}

enum class AttributeType(val value: String) {
    BODY("body"),
    MIND("mind"),
    SOCIAL("social");

    companion object {
        fun fromValue(value: String?): AttributeType? = entries.firstOrNull { it.value == value }
    }
}

enum class RollOutcome(val value: String) {
    HIT("hit"),
    WEAK_HIT("weak_hit"),
    MISS("miss");

    companion object {
        fun fromValue(value: String?): RollOutcome? = entries.firstOrNull { it.value == value }
    }
}
