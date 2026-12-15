package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.ui.components.BackButton
import de.niklasrueth.shoppinglist.ui.components.InputBox
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.RemoveStoreConfirmation
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.StoreColorDot
import de.niklasrueth.shoppinglist.ui.components.StoreForm
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

private const val ROW_ANIMATION_MILLIS = 240

/** Was gerade in der Zeile eines Geschäfts passiert. */
private enum class RowMode { SHOW, EDIT, CONFIRM_DELETE }

/** Geschäfte hinzufügen, umbenennen, umfärben und löschen. */
@Composable
fun StoresScreen(
    stores: List<Store>,
    onAdd: (Store) -> Unit,
    onUpdate: (old: Store, new: Store) -> Unit,
    onDelete: (Store) -> Unit,
    onBack: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    // Höchstens eine Zeile ist gleichzeitig in Bearbeitung
    var activeStore by remember { mutableStateOf<Store?>(null) }
    var activeMode by remember { mutableStateOf(RowMode.SHOW) }
    var addedCount by remember { mutableIntStateOf(0) }

    fun setMode(store: Store, mode: RowMode) {
        focusManager.clearFocus()
        activeStore = store
        activeMode = mode
    }

    BackHandler(onBack = onBack)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        ListPage(
            header = {
                BackButton(onClick = onBack)
                Text(
                    text = "Geschäfte",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 4.dp),
                )
            },
            itemCount = stores.size,
            emptyText = "Noch keine Geschäfte.\nDie Einkaufsliste funktioniert auch ohne.",
            addedCount = addedCount,
            input = {
                // Beim Bearbeiten ausgeblendet, sonst stünden zwei Farbreihen übereinander
                AnimatedVisibility(visible = activeMode != RowMode.EDIT) {
                    InputBox {
                        StoreForm(
                            store = null,
                            stores = stores,
                            onConfirm = {
                                onAdd(it)
                                addedCount++
                            },
                        )
                    }
                }
            },
            modifier = Modifier.safeDrawingPadding(),
        ) {
            stores.forEachIndexed { index, store ->
                key(store.name) {
                    if (index > 0) RowDivider()
                    AnimatedContent(
                        targetState = if (store == activeStore) activeMode else RowMode.SHOW,
                        transitionSpec = {
                            // Erst ausblenden, dann einblenden, damit sich die Texte nicht überlagern
                            val enter = fadeIn(
                                tween(ROW_ANIMATION_MILLIS * 2 / 3, delayMillis = ROW_ANIMATION_MILLIS / 3),
                            )
                            enter togetherWith fadeOut(tween(ROW_ANIMATION_MILLIS / 3))
                        },
                        label = "storeRow",
                    ) { mode ->
                        when (mode) {
                            RowMode.SHOW -> StoreRow(
                                store = store,
                                onEdit = { setMode(store, RowMode.EDIT) },
                                onDelete = { setMode(store, RowMode.CONFIRM_DELETE) },
                            )

                            RowMode.EDIT -> StoreForm(
                                store = store,
                                stores = stores,
                                onConfirm = {
                                    setMode(store, RowMode.SHOW)
                                    onUpdate(store, it)
                                },
                                onCancel = { setMode(store, RowMode.SHOW) },
                                startPadding = 16.dp,
                            )

                            RowMode.CONFIRM_DELETE -> RemoveStoreConfirmation(
                                store = store,
                                onCancel = { setMode(store, RowMode.SHOW) },
                                onConfirm = {
                                    setMode(store, RowMode.SHOW)
                                    onDelete(store)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreRow(
    store: Store,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Bearbeiten", onClick = onEdit)
            .heightIn(min = 54.dp)
            .padding(start = 16.dp, end = 6.dp),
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
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "${store.name} löschen",
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Preview
@Composable
private fun StoresScreenPreview() {
    EinkaufslisteTheme {
        StoresScreen(
            stores = StoreConfig.SUGGESTED_STORES,
            onAdd = {},
            onUpdate = { _, _ -> },
            onDelete = {},
            onBack = {},
        )
    }
}
