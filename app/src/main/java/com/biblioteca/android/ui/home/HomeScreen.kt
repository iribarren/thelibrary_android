package com.biblioteca.android.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.android.R
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.GameSummary
import com.biblioteca.android.ui.TestTags

@Composable
fun HomeScreen(
    onNavigateToPhase: (GamePhase) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.navTarget.collect { onNavigateToPhase(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag(TestTags.AUTHENTICATED_HEADER),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            TextButton(
                onClick = viewModel::logout,
                modifier = Modifier.testTag(TestTags.LOGOUT_BUTTON),
            ) { Text(stringResource(R.string.logout_action)) }
        }

        Button(
            onClick = viewModel::newGame,
            enabled = !state.isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.NEW_GAME_BUTTON),
        ) { Text(stringResource(R.string.new_game)) }

        OutlinedButton(
            onClick = viewModel::loadSessions,
            enabled = !state.isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.MY_SESSIONS_BUTTON),
        ) { Text(stringResource(R.string.my_sessions)) }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        if (state.sessionsLoaded && state.sessions.isEmpty()) {
            Text(stringResource(R.string.no_sessions), style = MaterialTheme.typography.bodyMedium)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.sessions, key = { it.id }) { session ->
                SessionCard(session = session, onClick = { viewModel.resume(session) })
            }
        }
    }
}

@Composable
private fun SessionCard(session: GameSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TestTags.SESSION_CARD),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = session.characterName ?: stringResource(R.string.prologue_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (session.isCompleted) {
                    stringResource(R.string.completed_badge)
                } else {
                    session.phaseLabel
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onClick) {
                Text(
                    stringResource(if (session.isCompleted) R.string.view_summary else R.string.resume),
                )
            }
        }
    }
}
