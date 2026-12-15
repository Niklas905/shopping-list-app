package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.Store

private const val FORM_ANIMATION_MILLIS = 300

/** Was der Eingabebereich gerade zeigt. */
private sealed interface InputMode {
    data object AddItem : InputMode
    data object AddStore : InputMode
    data class RemoveStore(val store: Store) : InputMode
}

/**
 * Inhalt des Eingabebereichs: Geschäfte und Eintragsfeld, das Formular für ein neues Geschäft
 * oder die Rückfrage vor dem Entfernen.
 * Die Glasfläche dahinter kommt über [modifier].
 */
@Composable
fun AddItemSection(
    newItemText: String,
    onNewItemTextChange: (String) -> Unit,
    selectedStore: String,
    onStoreChange: (String) -> Unit,
    onRemoveStore: (String) -> Unit,
    stores: List<Store>,
    onAddStore: (name: String, colorHex: String) -> Unit,
    onAddItem: () -> Unit,
    recipeSuggestions: List<Recipe>,
    onAddRecipe: (Recipe) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf<InputMode>(InputMode.AddItem) }
    var wasStoreAdded by remember { mutableStateOf(false) }
    val storeListState = rememberLazyListState()
    val itemFocusRequester = remember { FocusRequester() }
    // Bleiben beim Zuklappen stehen, damit die Zeilen nicht schon vor der Animation verschwinden
    var shownSuggestions by remember { mutableStateOf(recipeSuggestions) }
    if (recipeSuggestions.isNotEmpty()) shownSuggestions = recipeSuggestions

    AnimatedContent(
        targetState = mode,
        transitionSpec = {
            // Das Formular kommt von rechts, wo der Plus-Knopf sitzt, und verschwindet dorthin
            // Erst ausblenden, dann einblenden, damit sich die Texte nicht überlagern
            val direction = if (targetState == InputMode.AddItem) -1 else 1
            val enter = slideInHorizontally(tween(FORM_ANIMATION_MILLIS)) { direction * it / 5 } +
                fadeIn(tween(FORM_ANIMATION_MILLIS * 2 / 3, delayMillis = FORM_ANIMATION_MILLIS / 3))
            val exit = slideOutHorizontally(tween(FORM_ANIMATION_MILLIS)) { -direction * it / 5 } +
                fadeOut(tween(FORM_ANIMATION_MILLIS / 3))
            enter togetherWith exit using SizeTransform(clip = false)
        },
        label = "inputMode",
        modifier = modifier.fillMaxWidth(),
    ) { currentMode ->
        when (currentMode) {
            InputMode.AddStore -> AddStoreForm(
                onCancel = { mode = InputMode.AddItem },
                onConfirm = { name, colorHex ->
                    onAddStore(name, colorHex)
                    wasStoreAdded = true
                    mode = InputMode.AddItem
                },
            )

            is InputMode.RemoveStore -> RemoveStoreConfirmation(
                store = currentMode.store,
                onCancel = { mode = InputMode.AddItem },
                onConfirm = {
                    onRemoveStore(currentMode.store.name)
                    mode = InputMode.AddItem
                },
            )

            InputMode.AddItem -> {
                // Nach dem Anlegen das neue Geschäft zeigen und direkt weitertippen lassen
                LaunchedEffect(wasStoreAdded) {
                    if (wasStoreAdded) {
                        itemFocusRequester.requestFocus()
                        val index = stores.indexOfFirst { it.name.equals(selectedStore, ignoreCase = true) }
                        if (index >= 0) storeListState.scrollToItem(index)
                        wasStoreAdded = false
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedVisibility(visible = recipeSuggestions.isNotEmpty()) {
                        RecipeSuggestions(
                            recipes = shownSuggestions,
                            onSelect = onAddRecipe,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    LazyRow(
                        state = storeListState,
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(stores) { store ->
                            StoreChip(
                                store = store,
                                isSelected = selectedStore.equals(store.name, ignoreCase = true),
                                onClick = { onStoreChange(store.name) },
                                onLongClick = { mode = InputMode.RemoveStore(store) },
                            )
                        }
                        item {
                            IconButton(
                                onClick = { mode = InputMode.AddStore },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Geschäft hinzufügen",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 10.dp, top = 2.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlassTextField(
                            value = newItemText,
                            onValueChange = onNewItemTextChange,
                            placeholder = "Neuer Eintrag",
                            onDone = onAddItem,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(itemFocusRequester),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        GlassActionButton(
                            icon = Icons.Default.Add,
                            contentDescription = "Hinzufügen",
                            enabled = newItemText.isNotBlank(),
                            onClick = onAddItem,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreChip(
    store: Store,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) colors.onSurface.copy(alpha = 0.12f) else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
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
