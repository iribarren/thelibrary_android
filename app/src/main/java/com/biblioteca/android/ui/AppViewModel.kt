package com.biblioteca.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.android.data.GameStateHolder
import com.biblioteca.android.data.auth.AuthState
import com.biblioteca.android.data.repository.AuthRepository
import com.biblioteca.android.data.repository.GameRepository
import com.biblioteca.android.domain.model.GamePhase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Top-level app state: are we still deciding, do we need login, or are we in? */
sealed interface Startup {
    data object Loading : Startup
    data object NeedsAuth : Startup

    /** Authenticated. [resumePhase] non-null means a cold-start resume into a mid-game phase. */
    data class Ready(val resumePhase: GamePhase?) : Startup
}

private sealed interface ResumeState {
    data object Pending : ResumeState
    data class Done(val phase: GamePhase?) : ResumeState
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gameRepository: GameRepository,
    private val gameStateHolder: GameStateHolder,
) : ViewModel() {

    private val resume = MutableStateFlow<ResumeState>(ResumeState.Pending)

    val startup: StateFlow<Startup> =
        combine(authRepository.authState, resume) { auth, resumeState ->
            when (auth) {
                AuthState.Unknown -> Startup.Loading
                AuthState.Unauthenticated -> Startup.NeedsAuth
                is AuthState.Authenticated -> when (resumeState) {
                    ResumeState.Pending -> Startup.Loading
                    is ResumeState.Done -> Startup.Ready(resumeState.phase)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Startup.Loading)

    init {
        viewModelScope.launch { authRepository.restoreSession() }
        observeAuthForResume()
    }

    private fun observeAuthForResume() {
        viewModelScope.launch {
            authRepository.authState.collect { state ->
                when (state) {
                    is AuthState.Authenticated ->
                        if (resume.value == ResumeState.Pending) attemptResume()
                    AuthState.Unauthenticated -> {
                        gameStateHolder.clear()
                        resume.value = ResumeState.Pending
                    }
                    AuthState.Unknown -> Unit
                }
            }
        }
    }

    private suspend fun attemptResume() {
        val gameId = gameRepository.currentGameId()
        if (gameId == null) {
            resume.value = ResumeState.Done(null)
            return
        }
        gameRepository.getGame(gameId)
            .onSuccess { game ->
                gameStateHolder.setGame(game)
                resume.value = ResumeState.Done(game.currentPhase)
            }
            .onFailure {
                gameRepository.clearCurrentGame()
                resume.value = ResumeState.Done(null)
            }
    }
}
