package de.niklasrueth.shoppinglist.ui.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.ui.components.CheckMark
import de.niklasrueth.shoppinglist.ui.components.InputBox
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.StoreForm
import de.niklasrueth.shoppinglist.ui.components.StoreRow
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

/** Fragt beim ersten Start nach den Geschäften. Es muss keines ausgewählt werden. */
@Composable
fun StoreSetupScreen(onFinish: (List<Store>) -> Unit) {
    var selectedNames by rememberSaveable { mutableStateOf(setOf<String>()) }
    // Selbst angelegte Geschäfte: Name und Farbe
    var ownStores by rememberSaveable { mutableStateOf(mapOf<String, String>()) }
    val choices = StoreConfig.SUGGESTED_STORES + ownStores.map { (name, colorHex) -> Store(name, colorHex) }
    val selectedStores = choices.filter { it.name in selectedNames }

    PageSurface {
        ListPage(
            header = {
                Text(
                    text = stringResource(R.string.setup_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 16.dp),
                )
            },
            intro = stringResource(R.string.setup_intro),
            itemCount = choices.size,
            addedCount = ownStores.size,
            input = {
                InputBox {
                    StoreForm(
                        store = null,
                        stores = choices,
                        onConfirm = { store ->
                            ownStores = ownStores + (store.name to store.colorHex)
                            selectedNames = selectedNames + store.name
                        },
                    )
                }
                Button(
                    onClick = { onFinish(selectedStores) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                        .heightIn(min = 52.dp),
                ) {
                    Text(
                        text = if (selectedStores.isEmpty()) {
                            stringResource(R.string.setup_start_without)
                        } else {
                            pluralStringResource(R.plurals.setup_start_with, selectedStores.size, selectedStores.size)
                        },
                    )
                }
            },
            modifier = Modifier.safeDrawingPadding(),
        ) {
            choices.forEachIndexed { index, store ->
                if (index > 0) RowDivider()
                val isSelected = store.name in selectedNames
                StoreRow(
                    store = store,
                    modifier = Modifier.toggleable(
                        value = isSelected,
                        role = Role.Checkbox,
                        onValueChange = {
                            selectedNames = if (it) selectedNames + store.name else selectedNames - store.name
                        },
                    ),
                    endPadding = 16.dp,
                ) {
                    CheckMark(isChecked = isSelected)
                }
            }
        }
    }
}

@Preview
@Composable
private fun StoreSetupScreenPreview() {
    EinkaufslisteTheme {
        StoreSetupScreen(onFinish = {})
    }
}
