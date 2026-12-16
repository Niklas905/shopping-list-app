package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R

internal val InputBoxTopPadding = 4.dp

/** Schlichte, runde Box für alle Eingaben, gemeinsam für Einkaufsliste und Zutatenlisten. */
@Composable
internal fun InputBox(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = colors.surface,
        contentColor = colors.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = InputBoxTopPadding, bottom = 8.dp),
        content = content,
    )
}

/** Rahmenloses Textfeld für die [InputBox]. */
@Composable
private fun InputTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onDone: () -> Unit,
    capitalization: KeyboardCapitalization,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.onSurface),
        keyboardOptions = KeyboardOptions(capitalization = capitalization, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = modifier.semantics { contentDescription = placeholder },
        decorationBox = { textField ->
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                    )
                }
                textField()
            }
        },
    )
}

/**
 * Zeile mit Textfeld und den Aktionen rechts daneben.
 *
 * @param isBelowChips ob darüber schon eine Reihe mit Geschäften oder Farben steht
 */
@Composable
internal fun InputRow(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onDone: () -> Unit,
    fieldModifier: Modifier = Modifier,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Unspecified,
    isBelowChips: Boolean = false,
    startPadding: Dp = 24.dp,
    endPadding: Dp = 10.dp,
    actions: @Composable RowScope.() -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(
            start = startPadding,
            end = endPadding,
            top = if (isBelowChips) 2.dp else 8.dp,
            bottom = if (isBelowChips) 10.dp else 8.dp,
        ),
    ) {
        InputTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            onDone = onDone,
            capitalization = capitalization,
            modifier = fieldModifier.weight(1f),
        )
        actions()
    }
}

/** Plus zum Hinzufügen des eingetippten Textes. */
@Composable
internal fun AddButton(
    enabled: Boolean,
    onClick: () -> Unit,
    contentDescription: String = stringResource(R.string.add),
) {
    Spacer(modifier = Modifier.width(8.dp))
    InputActionButton(
        icon = Icons.Default.Add,
        contentDescription = contentDescription,
        enabled = enabled,
        onClick = onClick,
    )
}

/** Runde Hauptaktion des Eingabebereichs. */
@Composable
private fun InputActionButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (isDestructive) colors.error else colors.primary,
            contentColor = if (isDestructive) colors.onError else colors.onPrimary,
            disabledContainerColor = colors.onSurface.copy(alpha = 0.08f),
            disabledContentColor = colors.outline,
        ),
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}

/** X und Haken: das gemeinsame Element überall, wo etwas direkt auf dem Bildschirm bestätigt wird. */
@Composable
internal fun ConfirmActions(
    cancelDescription: String,
    confirmDescription: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    isConfirmEnabled: Boolean = true,
    isDestructive: Boolean = false,
) {
    IconButton(onClick = onCancel) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = cancelDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    InputActionButton(
        icon = Icons.Default.Check,
        contentDescription = confirmDescription,
        enabled = isConfirmEnabled,
        onClick = onConfirm,
        isDestructive = isDestructive,
    )
}
