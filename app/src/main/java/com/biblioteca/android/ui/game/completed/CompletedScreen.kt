package com.biblioteca.android.ui.game.completed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.android.R
import com.biblioteca.android.domain.model.JournalEntry
import com.biblioteca.android.ui.TestTags

@Composable
fun CompletedScreen(
    onNavigateHome: () -> Unit,
    viewModel: CompletedViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navHome.collect { onNavigateHome() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag(TestTags.COMPLETED_SCREEN),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.completed_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        val game = state.game
        if (game != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(game.characterName ?: "—", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = listOfNotNull(game.genre, game.epoch).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Overcome score: ${game.overcomeScore}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            HorizontalDivider()
            Text(stringResource(R.string.journal_history), style = MaterialTheme.typography.titleMedium)
            state.journalEntries.forEach { JournalEntryItem(it) }
        }

        Button(
            onClick = viewModel::startNewGame,
            modifier = Modifier.fillMaxWidth().testTag(TestTags.START_NEW_GAME),
        ) { Text(stringResource(R.string.start_new_game)) }
    }
}

@Composable
private fun JournalEntryItem(entry: JournalEntry) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = entry.phase.value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = entry.content, style = MaterialTheme.typography.bodyLarge)
    }
}
