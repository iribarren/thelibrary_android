package com.biblioteca.android.data

import com.biblioteca.android.domain.model.GameSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Holds the active game in memory, shared across phase screens — the Android
 * equivalent of the frontend's Pinia game store. Every API call that returns a
 * fresh game state pushes it here so all screens observe one source of truth.
 */
@Singleton
class GameStateHolder @Inject constructor() {
    private val _game = MutableStateFlow<GameSession?>(null)
    val game: StateFlow<GameSession?> = _game.asStateFlow()

    fun setGame(game: GameSession) {
        _game.value = game
    }

    fun clear() {
        _game.value = null
    }
}
