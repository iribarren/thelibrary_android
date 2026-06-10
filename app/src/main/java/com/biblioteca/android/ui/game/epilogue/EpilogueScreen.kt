package com.biblioteca.android.ui.game.epilogue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.biblioteca.android.ui.TestTags
import com.biblioteca.android.ui.game.components.AttributeSelector
import com.biblioteca.android.ui.game.components.BookCard
import com.biblioteca.android.ui.game.components.JournalField
import com.biblioteca.android.ui.game.components.RollResultView

@Composable
fun EpilogueScreen(
    onNavigateToPhase: (GamePhase) -> Unit,
    viewModel: EpilogueViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navTarget.collect { onNavigateToPhase(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = epilogueTitle(state),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        when {
            state.isBookPhase -> BookSection(state, viewModel)
            state.isActionPhase -> ActionSection(state, viewModel)
            state.isFinalPhase || state.phase == GamePhase.COMPLETED -> FinalSection(state, viewModel)
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun epilogueTitle(state: EpilogueUiState): String = when {
    state.isBookPhase -> "Epilogue — The Book"
    state.isActionPhase -> "Epilogue — Action ${state.actionNumber}"
    else -> "Epilogue — Final"
}

@Composable
private fun BookSection(state: EpilogueUiState, viewModel: EpilogueViewModel) {
    val book = state.book
    if (book == null) {
        Button(
            onClick = viewModel::revealBook,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth().testTag(TestTags.REVEAL_BOOK),
        ) { Text(stringResource(R.string.reveal_book)) }
    } else {
        BookCard(book)
        JournalField(
            value = state.preJournal,
            onValueChange = viewModel::onPreJournalChange,
            onSave = viewModel::savePreJournal,
            enabled = !state.isBusy && !state.preJournalSaved,
        )
        Button(
            onClick = viewModel::advance,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth().testTag(TestTags.ADVANCE_BUTTON),
        ) { Text(stringResource(R.string.advance)) }
    }
}

@Composable
private fun ActionSection(state: EpilogueUiState, viewModel: EpilogueViewModel) {
    AttributeSelector(
        selected = state.selectedAttribute,
        usedAttributes = state.usedAttributes,
        onSelect = viewModel::selectAttribute,
    )

    if (state.supportAvailable) {
        Row(
            modifier = Modifier.fillMaxWidth().testTag(TestTags.SUPPORT_TOGGLE),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.use_support))
            Switch(checked = state.useSupport, onCheckedChange = viewModel::toggleSupport)
        }
    }

    Button(
        onClick = viewModel::rollAction,
        enabled = !state.isBusy && state.selectedAttribute != null && !state.hasRolled,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.ROLL_BUTTON),
    ) { Text(stringResource(R.string.roll_action)) }

    state.roll?.let { RollResultView(it) }

    if (state.hasRolled) {
        JournalField(
            value = state.postJournal,
            onValueChange = viewModel::onPostJournalChange,
            enabled = !state.isBusy,
            showSaveButton = false,
        )
        Button(
            onClick = viewModel::advance,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth().testTag(TestTags.ADVANCE_BUTTON),
        ) { Text(stringResource(R.string.advance)) }
    }
}

@Composable
private fun FinalSection(state: EpilogueUiState, viewModel: EpilogueViewModel) {
    Button(
        onClick = viewModel::rollFinal,
        enabled = !state.isBusy && !state.hasRolled,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.ROLL_BUTTON),
    ) { Text(stringResource(R.string.roll_final)) }

    state.roll?.let { RollResultView(it) }

    if (state.hasRolled) {
        JournalField(
            value = state.postJournal,
            onValueChange = viewModel::onPostJournalChange,
            enabled = !state.isBusy,
            showSaveButton = false,
        )
        Button(
            onClick = viewModel::finish,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth().testTag(TestTags.ADVANCE_BUTTON),
        ) { Text(stringResource(R.string.view_summary)) }
    }
}
