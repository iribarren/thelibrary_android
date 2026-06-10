package com.biblioteca.android.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remembers the in-progress game id across process death so a cold start can
 * resume mid-game (US-2.2 / session-resume.feature parity). Mirrors the web
 * frontend's `biblioteca_game_id` in localStorage. Not secret, so plain prefs.
 */
@Singleton
class CurrentGameStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("biblioteca_game", Context.MODE_PRIVATE)

    fun currentGameId(): String? = prefs.getString(KEY_GAME_ID, null)

    fun setCurrentGameId(id: String?) {
        prefs.edit().apply {
            if (id == null) remove(KEY_GAME_ID) else putString(KEY_GAME_ID, id)
            apply()
        }
    }

    fun clear() = setCurrentGameId(null)

    private companion object {
        const val KEY_GAME_ID = "biblioteca_game_id"
    }
}
