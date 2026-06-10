package com.biblioteca.android.ui.game.completed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.android.data.GameStateHolder
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.GameSession
import com.biblioteca.android.domain.model.JournalEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompletedUiState(
    val game: GameSession? = null,
    val journalEntries: List<JournalEntry> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class CompletedViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val gameStateHolder: GameStateHolder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompletedUiState())
    val uiState: StateFlow<CompletedUiState> = _uiState.asStateFlow()

    private val _navHome = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navHome: SharedFlow<Unit> = _navHome.asSharedFlow()

    init {
        val game = gameStateHolder.game.value
        _uiState.update { it.copy(game = game) }
        game?.let { loadJournal(it.id) }
    }

    private fun loadJournal(gameId: String) {
        viewModelScope.launch {
            gameRepository.listJournalEntries(gameId)
                .onSuccess { entries -> _uiState.update { it.copy(journalEntries = entries, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun startNewGame() {
        gameRepository.clearCurrentGame()
        gameStateHolder.clear()
        _navHome.tryEmit(Unit)
    }
}
