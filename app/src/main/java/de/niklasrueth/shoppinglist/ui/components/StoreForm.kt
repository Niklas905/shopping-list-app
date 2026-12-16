package de.niklasrueth.shoppinglist.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.ui.theme.muted

/**
 * Farbe und Name eines Geschäfts.
 *
 * @param store das bearbeitete Geschäft, oder null zum Hinzufügen
 * @param stores alle vorhandenen Geschäfte, damit kein Name doppelt vorkommt
 */
@Composable
internal fun StoreForm(
    store: Store?,
    stores: List<Store>,
    onConfirm: (Store) -> Unit,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit = {},
    startPadding: Dp = 24.dp,
) {
    var name by remember { mutableStateOf(store?.name.orEmpty()) }
    var chosenColorHex by remember { mutableStateOf(store?.colorHex) }
    // Neue Geschäfte bekommen von selbst eine Farbe, die noch frei ist
    val colorHex = chosenColorHex
        ?: StoreConfig.PRESET_COLORS.find { preset -> stores.none { it.colorHex == preset } }
        ?: StoreConfig.PRESET_COLORS.first()
    val trimmedName = name.trim()
    val isValid = trimmedName.isNotEmpty() &&
        !trimmedName.equals(StoreConfig.NO_STORE, ignoreCase = true) &&
        stores.none { it != store && it.name.equals(trimmedName, ignoreCase = true) }

    fun confirm() {
        if (!isValid) return
        onConfirm(Store(name = trimmedName, colorHex = colorHex))
        if (store == null) {
            name = ""
            chosenColorHex = null
        }
    }

    if (store != null) BackHandler(onBack = onCancel)

    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(start = startPadding - 10.dp, end = 14.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            itemsIndexed(StoreConfig.PRESET_COLORS) { index, hex ->
                ColorSwatch(
                    color = Store(name = "", colorHex = hex).color,
                    description = stringResource(R.string.store_color, index + 1),
                    isSelected = hex.equals(colorHex, ignoreCase = true),
                    onClick = { chosenColorHex = hex },
                )
            }
        }

        InputRow(
            value = name,
            onValueChange = { name = it },
            placeholder = if (store == null) stringResource(R.string.store_new) else stringResource(R.string.store_name),
            onDone = { confirm() },
            capitalization = KeyboardCapitalization.Words,
            isBelowChips = true,
            startPadding = startPadding,
            endPadding = if (store == null) 10.dp else 6.dp,
        ) {
            if (store == null) {
                AddButton(
                    contentDescription = stringResource(R.string.store_add),
                    enabled = isValid,
                    onClick = { confirm() },
                )
            } else {
                ConfirmActions(
                    cancelDescription = stringResource(R.string.store_edit_cancel),
                    confirmDescription = stringResource(R.string.store_save),
                    onCancel = onCancel,
                    onConfirm = { confirm() },
                    isConfirmEnabled = isValid,
                )
            }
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
