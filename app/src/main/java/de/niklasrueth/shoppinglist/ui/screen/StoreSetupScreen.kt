package de.niklasrueth.shoppinglist.ui.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.ui.components.CheckMark
import de.niklasrueth.shoppinglist.ui.components.InputBox
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.StoreColorDot
import de.niklasrueth.shoppinglist.ui.components.StoreForm
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

/** Fragt beim ersten Start nach den Geschäften. Es muss keines ausgewählt werden. */
@Composable
fun StoreSetupScreen(onFinish: (List<Store>) -> Unit) {
    var selectedNames by rememberSaveable { mutableStateOf(setOf<String>()) }
    // Selbst angelegte Geschäfte: Name und Farbe
    var ownStores by rememberSaveable { mutableStateOf(mapOf<String, String>()) }
    val choices = StoreConfig.SUGGESTED_STORES + ownStores.map { (name, colorHex) -> Store(name, colorHex) }
    val selectedStores = choices.filter { it.name in selectedNames }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        ListPage(
            header = {
                Text(
                    text = "Wo kaufst du ein?",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 16.dp),
                )
            },
            intro = "Wähle deine Geschäfte aus oder starte ohne. In den Einstellungen kannst du sie jederzeit ändern.",
            itemCount = choices.size,
            emptyText = "",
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
                        text = when (selectedStores.size) {
                            0 -> "Ohne Geschäfte starten"
                            1 -> "Mit 1 Geschäft starten"
                            else -> "Mit ${selectedStores.size} Geschäften starten"
                        },
                    )
                }
            },
            modifier = Modifier.safeDrawingPadding(),
        ) {
            choices.forEachIndexed { index, store ->
                if (index > 0) RowDivider()
                val isSelected = store.name in selectedNames
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = isSelected,
                            role = Role.Checkbox,
                            onValueChange = {
                                selectedNames = if (it) selectedNames + store.name else selectedNames - store.name
                            },
                        )
                        .heightIn(min = 54.dp)
                        .padding(horizontal = 16.dp),
                ) {
                    StoreColorDot(color = store.color, size = 12.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = store.name,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 12.dp),
                    )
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
