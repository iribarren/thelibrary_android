package com.biblioteca.android.testutil

/**
 * Compact builders for backend-shaped JSON, used by progression tests that walk
 * the whole game and would be unwieldy with one fixture file per step. Shapes
 * match the GameController serializers.
 */
object TestJson {
    private const val GAME_ID = "11111111-1111-1111-1111-111111111111"

    fun game(
        phase: String,
        overcomeScore: Int = 0,
        supportUsed: Boolean = false,
    ): String = """
        {
          "id": "$GAME_ID",
          "character_name": "Aria",
          "character_description": "A wandering scholar.",
          "genre": "Fantasy",
          "epoch": "Medieval",
          "current_phase": "$phase",
          "game_mode": "aventura_rapida",
          "overcome_score": $overcomeScore,
          "support_used": $supportUsed,
          "created_at": "2026-06-10T10:00:00+00:00",
          "updated_at": "2026-06-10T10:00:00+00:00",
          "attributes": [
            { "id": 1, "type": "body", "base_value": 1, "background": 0, "background_title": null, "support": 0, "support_title": null },
            { "id": 2, "type": "mind", "base_value": 1, "background": 0, "background_title": null, "support": 0, "support_title": null },
            { "id": 3, "type": "social", "base_value": 1, "background": 0, "background_title": null, "support": 0, "support_title": null }
          ],
          "books": [],
          "journal_entries": [],
          "roll_results": []
        }
    """.trimIndent()

    fun book(phase: String): String = """
        {
          "id": 1, "phase": "$phase",
          "color": "Crimson", "color_hint": "danger",
          "binding": "Leather", "binding_hint": "old",
          "smell": "Earth", "smell_hint": "secrets",
          "interior": "A pressed flower."
        }
    """.trimIndent()

    fun rollResponse(
        phase: String,
        outcome: String,
        attribute: String,
        gamePhase: String = phase,
        overcomeScore: Int = 0,
        supportUsed: Boolean = false,
    ): String = """
        {
          "roll_result": {
            "id": 9, "phase": "$phase", "action_number": null,
            "action_die": 4, "challenge_die_1": 3, "challenge_die_2": 8,
            "modifier": 1, "action_score": 5,
            "outcome": "$outcome", "attribute_type": "$attribute"
          },
          "game": ${game(gamePhase, overcomeScore, supportUsed)}
        }
    """.trimIndent()
}
