package com.biblioteca.android.ui.game.prologue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.android.data.GameStateHolder
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.data.repository.OracleRepository
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.OracleOption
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

data class PrologueUiState(
    val genreOptions: List<OracleOption> = emptyList(),
    val epochOptions: List<OracleOption> = emptyList(),
    val genre: String = "",
    val epoch: String = "",
    val characterName: String = "",
    val characterDescription: String = "",
    val journalOpening: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
) {
    val canSubmit: Boolean
        get() = characterName.isNotBlank() && characterDescription.isNotBlank() &&
            genre.isNotBlank() && epoch.isNotBlank() && !isSubmitting
}

@HiltViewModel
class PrologueViewModel @Inject constructor(
    private val oracleRepository: OracleRepository,
    private val gameRepository: GameRepository,
    private val gameStateHolder: GameStateHolder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrologueUiState())
    val uiState: StateFlow<PrologueUiState> = _uiState.asStateFlow()

    private val _navTarget = MutableSharedFlow<GamePhase>(extraBufferCapacity = 1)
    val navTarget: SharedFlow<GamePhase> = _navTarget.asSharedFlow()

    init {
        loadTables()
    }

    private fun loadTables() {
        viewModelScope.launch {
            oracleRepository.tables().onSuccess { tables ->
                _uiState.update { it.copy(genreOptions = tables.genre, epochOptions = tables.epoch) }
            }
        }
    }

    fun onGenreChange(value: String) = _uiState.update { it.copy(genre = value, error = null) }
    fun onEpochChange(value: String) = _uiState.update { it.copy(epoch = value, error = null) }
    fun onNameChange(value: String) = _uiState.update { it.copy(characterName = value, error = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(characterDescription = value, error = null) }
    fun onJournalChange(value: String) = _uiState.update { it.copy(journalOpening = value) }

    fun randomSetting() {
        viewModelScope.launch {
            oracleRepository.randomSetting().onSuccess { setting ->
                _uiState.update { it.copy(genre = setting.genre, epoch = setting.epoch, error = null) }
            }
        }
    }

    /**
     * Mirrors the web PrologueView: save the opening journal entry first (while
     * still in the prologue phase, so it is tagged correctly), then submit the
     * prologue, which advances the game to chapter_1.
     */
    fun submit() {
        val state = _uiState.value
        if (!state.canSubmit) return
        val gameId = gameStateHolder.game.value?.id ?: return

        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            if (state.journalOpening.isNotBlank()) {
                val journalResult = gameRepository.saveJournalEntry(gameId, state.journalOpening, null)
                if (journalResult.isFailure) {
                    _uiState.update { it.copy(isSubmitting = false, error = journalResult.exceptionOrNull()?.message) }
                    return@launch
                }
            }
            gameRepository.submitPrologue(
                id = gameId,
                characterName = state.characterName.trim(),
                characterDescription = state.characterDescription.trim(),
                genre = state.genre,
                epoch = state.epoch,
            ).onSuccess { game ->
                gameStateHolder.setGame(game)
                _uiState.update { it.copy(isSubmitting = false) }
                _navTarget.tryEmit(game.currentPhase)
            }.onFailure { e ->
                _uiState.update { it.copy(isSubmitting = false, error = e.message) }
            }
        }
    }
}
