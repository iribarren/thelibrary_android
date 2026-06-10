package com.biblioteca.android.ui.game.chapter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.android.data.GameStateHolder
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.AttributeType
import com.biblioteca.android.domain.model.Book
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.GameSession
import com.biblioteca.android.domain.model.RollOutcome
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

data class ChapterUiState(
    val game: GameSession? = null,
    val book: Book? = null,
    val preJournal: String = "",
    val preJournalSaved: Boolean = false,
    val selectedAttribute: AttributeType? = null,
    val roll: RollResult? = null,
    val supportTitle: String = "",
    val supportSaved: Boolean = false,
    val postJournal: String = "",
    val isBusy: Boolean = false,
    val error: String? = null,
) {
    val chapterNumber: Int? get() = game?.currentPhase?.chapterNumber
    val usedAttributes: Set<AttributeType> get() = game?.usedChapterAttributes ?: emptySet()
    val hasRolled: Boolean get() = roll != null
    /** Chapters award a support title only on a weak hit (chapters.feature). */
    val needsSupport: Boolean get() = roll?.outcome == RollOutcome.WEAK_HIT && !supportSaved
}

@HiltViewModel
class ChapterViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val gameStateHolder: GameStateHolder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChapterUiState())
    val uiState: StateFlow<ChapterUiState> = _uiState.asStateFlow()

    private val _navTarget = MutableSharedFlow<GamePhase>(extraBufferCapacity = 1)
    val navTarget: SharedFlow<GamePhase> = _navTarget.asSharedFlow()

    private var currentPhase: GamePhase? = null

    init {
        viewModelScope.launch {
            gameStateHolder.game.collect { game ->
                if (game == null) return@collect
                // A new chapter (or first load): reset the per-chapter step state.
                if (game.currentPhase != currentPhase) {
                    currentPhase = game.currentPhase
                    _uiState.value = ChapterUiState(game = game)
                } else {
                    _uiState.update { it.copy(game = game) }
                }
            }
        }
    }

    private fun gameId(): String? = _uiState.value.game?.id

    fun revealBook() {
        val id = gameId() ?: return
        if (_uiState.value.book != null) return
        runBusy {
            gameRepository.generateChapterBook(id)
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

    fun selectAttribute(attr: AttributeType) {
        if (attr in _uiState.value.usedAttributes) return
        _uiState.update { it.copy(selectedAttribute = attr) }
    }

    fun roll() {
        val id = gameId() ?: return
        val attr = _uiState.value.selectedAttribute ?: return
        if (_uiState.value.hasRolled) return
        runBusy {
            gameRepository.rollChapter(id, attr)
                .onSuccess { result ->
                    gameStateHolder.setGame(result.game)
                    _uiState.update { it.copy(roll = result.roll, isBusy = false) }
                }
                .onFailureUpdate()
        }
    }

    fun onSupportTitleChange(value: String) = _uiState.update { it.copy(supportTitle = value) }

    fun saveSupportTitle() {
        val id = gameId() ?: return
        val attr = _uiState.value.selectedAttribute ?: return
        val title = _uiState.value.supportTitle
        if (title.isBlank()) return
        runBusy {
            gameRepository.saveSupportTitle(id, attr, title)
                .onSuccess { game ->
                    gameStateHolder.setGame(game)
                    _uiState.update { it.copy(supportSaved = true, isBusy = false) }
                }
                .onFailureUpdate()
        }
    }

    fun onPostJournalChange(value: String) = _uiState.update { it.copy(postJournal = value) }

    /** Saves the post-roll journal (if any) then advances; the API decides the next phase. */
    fun advance() {
        val id = gameId() ?: return
        if (!_uiState.value.hasRolled) return
        runBusy {
            val post = _uiState.value.postJournal
            if (post.isNotBlank()) {
                val journal = gameRepository.saveJournalEntry(id, post, _uiState.value.book?.id)
                if (journal.isFailure) {
                    _uiState.update { it.copy(isBusy = false, error = journal.exceptionOrNull()?.message) }
                    return@runBusy
                }
            }
            gameRepository.advanceChapter(id)
                .onSuccess { game ->
                    gameStateHolder.setGame(game)
                    _uiState.update { it.copy(isBusy = false) }
                    _navTarget.tryEmit(game.currentPhase)
                }
                .onFailureUpdate()
        }
    }

    private inline fun runBusy(crossinline block: suspend () -> Unit) {
        _uiState.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch { block() }
    }

    private fun <T> Result<T>.onFailureUpdate() = onFailure { e ->
        _uiState.update { it.copy(isBusy = false, error = e.message) }
    }
}
