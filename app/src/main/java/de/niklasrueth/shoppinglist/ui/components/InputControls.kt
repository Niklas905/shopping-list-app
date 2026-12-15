package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

/** Schlichte, runde Box für alle Eingaben, gemeinsam für Einkaufsliste und Rezepte. */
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
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
        content = content,
    )
}

/** Rahmenloses Textfeld für die [InputBox]. */
@Composable
internal fun InputTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Unspecified,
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

/** Runde Hauptaktion des Eingabebereichs. */
@Composable
internal fun InputActionButton(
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
