package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.ui.components.DeleteButton
import de.niklasrueth.shoppinglist.ui.components.InputBox
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.PageTitle
import de.niklasrueth.shoppinglist.ui.components.RemoveStoreConfirmation
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.StoreForm
import de.niklasrueth.shoppinglist.ui.components.StoreRow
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

    PageSurface {
        ListPage(
            header = { PageTitle(text = stringResource(R.string.stores), onBack = onBack) },
            itemCount = stores.size,
            emptyText = stringResource(R.string.stores_empty),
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
                                modifier = Modifier.clickable(onClickLabel = stringResource(R.string.edit)) { setMode(store, RowMode.EDIT) },
                            ) {
                                DeleteButton(
                                    contentDescription = stringResource(R.string.delete_named, store.name),
                                    onClick = { setMode(store, RowMode.CONFIRM_DELETE) },
                                )
                            }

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
