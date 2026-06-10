package com.biblioteca.android.ui.game.chapter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.ui.TestTags
import com.biblioteca.android.ui.game.components.AttributeSelector
import com.biblioteca.android.ui.game.components.BookCard
import com.biblioteca.android.ui.game.components.JournalField
import com.biblioteca.android.ui.game.components.RollResultView

@Composable
fun ChapterScreen(
    onNavigateToPhase: (GamePhase) -> Unit,
    viewModel: ChapterViewModel = hiltViewModel(),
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
            text = state.chapterNumber?.let { "Chapter $it" } ?: stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        // 1. Book discovery
        val book = state.book
        if (book == null) {
            Button(
                onClick = viewModel::revealBook,
                enabled = !state.isBusy,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.REVEAL_BOOK),
            ) { Text(stringResource(R.string.reveal_book)) }
        } else {
            BookCard(book)

            // 2. Pre-roll journal
            JournalField(
                value = state.preJournal,
                onValueChange = viewModel::onPreJournalChange,
                onSave = viewModel::savePreJournal,
                enabled = !state.isBusy && !state.preJournalSaved,
            )

            // 3. Roll
            AttributeSelector(
                selected = state.selectedAttribute,
                usedAttributes = state.usedAttributes,
                onSelect = viewModel::selectAttribute,
            )
            Button(
                onClick = viewModel::roll,
                enabled = !state.isBusy && state.selectedAttribute != null && !state.hasRolled,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.ROLL_BUTTON),
            ) { Text(stringResource(R.string.roll_action)) }

            state.roll?.let { RollResultView(it) }

            // 4. Support title (only on weak hit)
            if (state.needsSupport) {
                OutlinedTextField(
                    value = state.supportTitle,
                    onValueChange = viewModel::onSupportTitleChange,
                    label = { Text(stringResource(R.string.support_title_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.SUPPORT_TITLE_FIELD),
                )
                Button(
                    onClick = viewModel::saveSupportTitle,
                    enabled = !state.isBusy && state.supportTitle.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.save)) }
            }

            // 5. Post-roll journal + advance
            if (state.hasRolled) {
                JournalField(
                    value = state.postJournal,
                    onValueChange = viewModel::onPostJournalChange,
                    enabled = !state.isBusy,
                    showSaveButton = false,
                )
                Button(
                    onClick = viewModel::advance,
                    enabled = !state.isBusy && !state.needsSupport,
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.ADVANCE_BUTTON),
                ) { Text(stringResource(R.string.advance_chapter)) }
            }
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
