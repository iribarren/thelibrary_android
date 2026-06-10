package com.biblioteca.android.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.android.data.GameStateHolder
import com.biblioteca.android.data.repository.AuthRepository
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.GameSummary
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

data class HomeUiState(
    val isBusy: Boolean = false,
    val sessions: List<GameSummary> = emptyList(),
    val sessionsLoaded: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    private val gameStateHolder: GameStateHolder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _navTarget = MutableSharedFlow<GamePhase>(extraBufferCapacity = 1)
    val navTarget: SharedFlow<GamePhase> = _navTarget.asSharedFlow()

    fun newGame() {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            gameRepository.createGame()
                .onSuccess { game ->
                    gameStateHolder.setGame(game)
                    _uiState.update { it.copy(isBusy = false) }
                    _navTarget.tryEmit(game.currentPhase)
                }
                .onFailure { e -> _uiState.update { it.copy(isBusy = false, error = e.message) } }
        }
    }

    fun loadSessions() {
        _uiState.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            gameRepository.playerSessions()
                .onSuccess { list -> _uiState.update { it.copy(isBusy = false, sessions = list, sessionsLoaded = true) } }
                .onFailure { e -> _uiState.update { it.copy(isBusy = false, error = e.message) } }
        }
    }

    fun resume(summary: GameSummary) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            gameRepository.getGame(summary.id)
                .onSuccess { game ->
                    gameStateHolder.setGame(game)
                    _uiState.update { it.copy(isBusy = false) }
                    _navTarget.tryEmit(game.currentPhase)
                }
                .onFailure { e -> _uiState.update { it.copy(isBusy = false, error = e.message) } }
        }
    }

    fun logout() {
        gameStateHolder.clear()
        gameRepository.clearCurrentGame()
        authRepository.logout()
    }
}
