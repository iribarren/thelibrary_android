package com.biblioteca.android.ui.game.epilogue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.android.data.GameStateHolder
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.AttributeType
import com.biblioteca.android.domain.model.Book
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.GameSession
import com.biblioteca.android.domain.model.RollResult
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

data class EpilogueUiState(
    val game: GameSession? = null,
    val book: Book? = null,
    val preJournal: String = "",
    val preJournalSaved: Boolean = false,
    val selectedAttribute: AttributeType? = null,
    val useSupport: Boolean = false,
    val roll: RollResult? = null,
    val postJournal: String = "",
    val isBusy: Boolean = false,
    val error: String? = null,
) {
    val phase: GamePhase? get() = game?.currentPhase
    val isBookPhase: Boolean get() = phase == GamePhase.EPILOGUE_BOOK
    val isActionPhase: Boolean get() = phase?.isEpilogueAction == true
    val isFinalPhase: Boolean get() = phase == GamePhase.EPILOGUE_FINAL
    val actionNumber: Int? get() = phase?.epilogueActionNumber
    val usedAttributes: Set<AttributeType> get() = game?.usedEpilogueAttributes ?: emptySet()
    /** The one-time support bonus can still be spent (epilogue.feature). */
    val supportAvailable: Boolean get() = game?.supportUsed == false
    val hasRolled: Boolean get() = roll != null
}

@HiltViewModel
class EpilogueViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val gameStateHolder: GameStateHolder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EpilogueUiState())
    val uiState: StateFlow<EpilogueUiState> = _uiState.asStateFlow()

    private val _navTarget = MutableSharedFlow<GamePhase>(extraBufferCapacity = 1)
    val navTarget: SharedFlow<GamePhase> = _navTarget.asSharedFlow()

    private var currentPhase: GamePhase? = null

    init {
        viewModelScope.launch {
            gameStateHolder.game.collect { game ->
                if (game == null) return@collect
                // Reset per-step state when moving between epilogue phases (book →
                // action 1 → … ). Do NOT reset on the move to COMPLETED — we keep
                // the final roll on screen until the player taps "View summary".
                if (game.currentPhase != currentPhase && game.currentPhase != GamePhase.COMPLETED) {
                    currentPhase = game.currentPhase
                    _uiState.value = EpilogueUiState(game = game)
                } else {
                    currentPhase = game.currentPhase
                    _uiState.update { it.copy(game = game) }
                }
            }
        }
    }

    private fun gameId(): String? = _uiState.value.game?.id

    // ── Book phase ──
    fun revealBook() {
        val id = gameId() ?: return
        if (_uiState.value.book != null) return
        runBusy {
            gameRepository.generateEpilogueBook(id)
                .onSuccess { book -> _uiState.update { it.copy(book = book, isBusy = false) } }
                .onFailureUpdate()
        }
    }

    fun onPreJournalChange(value: String) = _uiState.update { it.copy(preJournal = value) }

    fun savePreJournal() {
        val id = gameId() ?: return
        val content = _uiState.value.preJournal
        if (content.isBlank()) return
        runBusy {
            gameRepository.saveJournalEntry(id, content, _uiState.value.book?.id)
                .onSuccess { _uiState.update { s -> s.copy(preJournalSaved = true, isBusy = false) } }
                .onFailureUpdate()
        }
    }

    // ── Action phase ──
    fun selectAttribute(attr: AttributeType) {
        if (attr in _uiState.value.usedAttributes) return
        _uiState.update { it.copy(selectedAttribute = attr) }
    }

    fun toggleSupport(value: Boolean) = _uiState.update { it.copy(useSupport = value) }

    fun rollAction() {
        val id = gameId() ?: return
        val attr = _uiState.value.selectedAttribute ?: return
        if (_uiState.value.hasRolled) return
        val support = if (_uiState.value.useSupport && _uiState.value.supportAvailable) attr else null
        runBusy {
            gameRepository.rollEpilogueAction(id, attr, support)
                .onSuccess { result ->
                    gameStateHolder.setGame(result.game)
                    _uiState.update { it.copy(roll = result.roll, isBusy = false) }
                }
                .onFailureUpdate()
        }
    }

    fun onPostJournalChange(value: String) = _uiState.update { it.copy(postJournal = value) }

    /**
     * Advance one epilogue step. From the book phase this just moves to action 1;
     * from an action phase it first saves the post-roll journal (and requires a
     * roll). The API decides the next phase.
     */
    fun advance() {
        val id = gameId() ?: return
        if (_uiState.value.isActionPhase && !_uiState.value.hasRolled) return
        runBusy {
            if (!saveJournalIfPresent(id)) return@runBusy
            gameRepository.advanceEpilogue(id)
                .onSuccess { game ->
                    gameStateHolder.setGame(game)
                    _uiState.update { it.copy(isBusy = false) }
                }
                .onFailureUpdate()
        }
    }

    // ── Final phase ──
    fun rollFinal() {
        val id = gameId() ?: return
        if (_uiState.value.hasRolled) return
        runBusy {
            gameRepository.rollEpilogueFinal(id)
                .onSuccess { result ->
                    gameStateHolder.setGame(result.game)
                    _uiState.update { it.copy(roll = result.roll, isBusy = false) }
                }
                .onFailureUpdate()
        }
    }

    /** Save the closing journal (if any) then move to the completed summary. */
    fun finish() {
        val id = gameId() ?: return
        runBusy {
            if (!saveJournalIfPresent(id)) return@runBusy
            _uiState.update { it.copy(isBusy = false) }
            _navTarget.tryEmit(GamePhase.COMPLETED)
        }
    }

    private suspend fun saveJournalIfPresent(id: String): Boolean {
        val post = _uiState.value.postJournal
        if (post.isBlank()) return true
        val result = gameRepository.saveJournalEntry(id, post, _uiState.value.book?.id)
        if (result.isFailure) {
            _uiState.update { it.copy(isBusy = false, error = result.exceptionOrNull()?.message) }
            return false
        }
        return true
    }

    private inline fun runBusy(crossinline block: suspend () -> Unit) {
        _uiState.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch { block() }
    }

    private fun <T> Result<T>.onFailureUpdate() = onFailure { e ->
        _uiState.update { it.copy(isBusy = false, error = e.message) }
    }
}
