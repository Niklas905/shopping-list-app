package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.Store

/** Inhalt des Eingabebereichs: Rezeptvorschläge, Geschäfte (falls es welche gibt) und Eintragsfeld. */
@Composable
fun AddItemSection(
    newItemText: String,
    onNewItemTextChange: (String) -> Unit,
    stores: List<Store>,
    selectedStore: Store?,
    onStoreChange: (Store?) -> Unit,
    onAddItem: () -> Unit,
    recipeSuggestions: List<Recipe>,
    onAddRecipe: (Recipe) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Bleiben beim Zuklappen stehen, damit die Zeilen nicht schon vor der Animation verschwinden
    var shownSuggestions by remember { mutableStateOf(recipeSuggestions) }
    if (recipeSuggestions.isNotEmpty()) shownSuggestions = recipeSuggestions

    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(visible = recipeSuggestions.isNotEmpty()) {
            RecipeSuggestions(
                recipes = shownSuggestions,
                onSelect = onAddRecipe,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        if (stores.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(stores) { store ->
                    StoreChip(
                        store = store,
                        isSelected = store == selectedStore,
                        // Nochmal antippen wählt ab: der Eintrag gehört dann zu keinem Geschäft
                        onClick = { onStoreChange(if (store == selectedStore) null else store) },
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    end = 10.dp,
                    top = if (stores.isEmpty()) 8.dp else 2.dp,
                    bottom = if (stores.isEmpty()) 8.dp else 10.dp,
                ),
        ) {
            InputTextField(
                value = newItemText,
                onValueChange = onNewItemTextChange,
                placeholder = "Neuer Eintrag",
                onDone = onAddItem,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            InputActionButton(
                icon = Icons.Default.Add,
                contentDescription = "Hinzufügen",
                enabled = newItemText.isNotBlank(),
                onClick = onAddItem,
            )
        }
    }
}

@Composable
private fun StoreChip(
    store: Store,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) colors.onSurface.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .semantics { selected = isSelected }
            .heightIn(min = 40.dp)
            .padding(horizontal = 14.dp),
    ) {
        StoreColorDot(color = store.color)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = store.name,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
        )
    }
}
