package com.biblioteca.android.ui.game.prologue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.android.R
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.domain.model.OracleOption
import com.biblioteca.android.ui.TestTags

@Composable
fun PrologueScreen(
    onNavigateToPhase: (GamePhase) -> Unit,
    viewModel: PrologueViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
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
            text = stringResource(R.string.prologue_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        OracleDropdown(
            label = stringResource(R.string.genre_label),
            options = state.genreOptions,
            selected = state.genre,
            onSelect = viewModel::onGenreChange,
            testTag = TestTags.GENRE_SELECTOR,
        )

        OracleDropdown(
            label = stringResource(R.string.epoch_label),
            options = state.epochOptions,
            selected = state.epoch,
            onSelect = viewModel::onEpochChange,
            testTag = TestTags.EPOCH_SELECTOR,
        )

        OutlinedButton(
            onClick = viewModel::randomSetting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.RANDOM_SETTING),
        ) { Text(stringResource(R.string.random_setting)) }

        OutlinedTextField(
            value = state.characterName,
            onValueChange = viewModel::onNameChange,
            label = { Text(stringResource(R.string.character_name_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.CHARACTER_NAME),
        )

        OutlinedTextField(
            value = state.characterDescription,
            onValueChange = viewModel::onDescriptionChange,
            label = { Text(stringResource(R.string.character_description_label)) },
            minLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.CHARACTER_DESCRIPTION),
        )

        OutlinedTextField(
            value = state.journalOpening,
            onValueChange = viewModel::onJournalChange,
            label = { Text(stringResource(R.string.journal_hint)) },
            minLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.JOURNAL_FIELD),
        )

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = viewModel::submit,
            enabled = state.canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.START_ADVENTURE),
        ) { Text(stringResource(R.string.start_adventure)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OracleDropdown(
    label: String,
    options: List<OracleOption>,
    selected: String,
    onSelect: (String) -> Unit,
    testTag: String,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(testTag),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.value) },
                    onClick = {
                        onSelect(option.value)
                        expanded = false
                    },
                )
            }
        }
    }
}
