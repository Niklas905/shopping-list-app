package de.niklasrueth.shoppinglist.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R

/**
 * Name einer Einkaufsliste oder Zutatenliste, der sich durch Antippen direkt an Ort und Stelle bearbeiten lässt.
 *
 * @param onFinishEditing bekommt den neuen Namen, oder null, wenn abgebrochen wurde
 */
@Composable
fun EditableListTitle(
    name: String,
    isEditing: Boolean,
    onStartEditing: () -> Unit,
    onFinishEditing: (String?) -> Unit,
    modifier: Modifier = Modifier,
    fieldDescription: String = stringResource(R.string.list_name),
) {
    if (isEditing) {
        ListTitleField(
            name = name,
            fieldDescription = fieldDescription,
            onFinish = onFinishEditing,
            modifier = modifier,
        )
    } else {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = modifier
                .fillMaxHeight()
                .clickable(onClickLabel = stringResource(R.string.rename), onClick = onStartEditing)
                .padding(start = 4.dp, end = 20.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ListTitleField(
    name: String,
    fieldDescription: String,
    onFinish: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.onSurface
    val focusRequester = remember { FocusRequester() }
    var value by remember { mutableStateOf(TextFieldValue(name, TextRange(0, name.length))) }
    var hadFocus by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }

    // Das Feld verliert beim Schließen den Fokus, deshalb darf nur das erste Ereignis zählen
    fun finish(newName: String?) {
        if (isFinished) return
        isFinished = true
        onFinish(newName?.trim()?.takeIf { it.isNotEmpty() })
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    BackHandler { finish(null) }

    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        BasicTextField(
            value = value,
            onValueChange = { value = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(color = color),
            cursorBrush = SolidColor(color),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { finish(value.text) }),
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp)
                .focusRequester(focusRequester)
                .onFocusChanged {
                    if (it.isFocused) hadFocus = true else if (hadFocus) finish(value.text)
                }
                .semantics { contentDescription = fieldDescription },
        )
        ConfirmActions(
            cancelDescription = stringResource(R.string.rename_cancel),
            confirmDescription = stringResource(R.string.rename_save),
            onCancel = { finish(null) },
            onConfirm = { finish(value.text) },
            isConfirmEnabled = value.text.isNotBlank(),
        )
    }
}
