package de.niklasrueth.shoppinglist.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.ui.theme.muted

/** Formular für ein neues Geschäft, das im Eingabebereich an die Stelle des Eintragsfelds tritt. */
@Composable
fun AddStoreForm(
    onCancel: () -> Unit,
    onConfirm: (name: String, colorHex: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf(StoreConfig.PRESET_COLORS.first()) }
    val focusRequester = remember { FocusRequester() }

    fun confirm() {
        if (name.isNotBlank()) onConfirm(name.trim(), selectedColorHex)
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    BackHandler(onBack = onCancel)

    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            itemsIndexed(StoreConfig.PRESET_COLORS) { index, hex ->
                ColorSwatch(
                    color = Store(name = "", colorHex = hex).color,
                    description = "Farbe ${index + 1}",
                    isSelected = hex == selectedColorHex,
                    onClick = { selectedColorHex = hex },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 10.dp, top = 2.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Neues Geschäft",
                onDone = { confirm() },
                capitalization = KeyboardCapitalization.Words,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
            )
            ConfirmActions(
                cancelDescription = "Geschäft hinzufügen abbrechen",
                confirmDescription = "Geschäft speichern",
                onCancel = onCancel,
                onConfirm = { confirm() },
                isConfirmEnabled = name.isNotBlank(),
            )
        }
    }
}

@Composable
private fun ColorSwatch(
    color: Color,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val ring = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .border(2.dp, ring, CircleShape)
                .padding(5.dp)
                .background(color.muted(), CircleShape),
        )
    }
}
