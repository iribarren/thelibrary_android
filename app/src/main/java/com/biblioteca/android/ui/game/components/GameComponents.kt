package com.biblioteca.android.ui.game.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.biblioteca.android.R
import com.biblioteca.android.domain.model.AttributeType
import com.biblioteca.android.domain.model.Book
import com.biblioteca.android.domain.model.RollOutcome
import com.biblioteca.android.domain.model.RollResult
import com.biblioteca.android.ui.TestTags

@Composable
fun AttributeSelector(
    selected: AttributeType?,
    usedAttributes: Set<AttributeType>,
    onSelect: (AttributeType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AttributeType.entries.forEach { attr ->
            val used = attr in usedAttributes
            FilterChip(
                selected = selected == attr,
                enabled = !used,
                onClick = { onSelect(attr) },
                label = { Text(stringResource(attr.labelRes())) },
                modifier = Modifier
                    .weight(1f)
                    .testTag(attr.testTag()),
            )
        }
    }
}

private fun AttributeType.labelRes(): Int = when (this) {
    AttributeType.BODY -> R.string.attr_body
    AttributeType.MIND -> R.string.attr_mind
    AttributeType.SOCIAL -> R.string.attr_social
}

private fun AttributeType.testTag(): String = when (this) {
    AttributeType.BODY -> TestTags.ATTR_BODY
    AttributeType.MIND -> TestTags.ATTR_MIND
    AttributeType.SOCIAL -> TestTags.ATTR_SOCIAL
}

@Composable
fun JournalField(
    value: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit = {},
    enabled: Boolean = true,
    showSaveButton: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            label = { Text(stringResource(R.string.journal_hint)) },
            minLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.JOURNAL_FIELD),
        )
        Text(
            text = stringResource(R.string.char_count, value.length),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (showSaveButton) {
            Button(
                onClick = onSave,
                enabled = enabled && value.isNotBlank(),
                modifier = Modifier
                    .wrapContentWidth()
                    .testTag(TestTags.JOURNAL_SAVE),
            ) { Text(stringResource(R.string.journal_save)) }
        }
    }
}

@Composable
fun BookCard(book: Book, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BookLine("Color", book.color, book.colorHint)
            BookLine("Binding", book.binding, book.bindingHint)
            BookLine("Smell", book.smell, book.smellHint)
            book.interior?.let { Text("Interior: $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun BookLine(label: String, value: String, hint: String?) {
    Text(
        text = buildString {
            append("$label: $value")
            if (!hint.isNullOrBlank()) append("  ($hint)")
        },
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
fun RollResultView(roll: RollResult, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag(TestTags.ROLL_RESULT),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = roll.outcome.displayLabel(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Action die ${roll.actionDie} + modifier ${roll.modifier} = ${roll.actionScore}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Challenge: ${roll.challengeDie1} / ${roll.challengeDie2}",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Start,
            )
        }
    }
}

private fun RollOutcome.displayLabel(): String = when (this) {
    RollOutcome.HIT -> "Hit"
    RollOutcome.WEAK_HIT -> "Weak hit"
    RollOutcome.MISS -> "Miss"
}
