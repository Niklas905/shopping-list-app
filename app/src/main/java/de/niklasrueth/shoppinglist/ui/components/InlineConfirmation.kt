package de.niklasrueth.shoppinglist.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.model.Store

/** Rückfrage in der Leiste oben, bevor die geöffnete Einkaufsliste oder Zutatenliste gelöscht wird. */
@Composable
fun DeleteConfirmation(
    confirmDescription: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f) }
    BackHandler(onBack = onCancel)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.graphicsLayer { this.alpha = alpha.value },
    ) {
        Text(
            text = stringResource(R.string.delete_question),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
        )
        ConfirmActions(
            cancelDescription = stringResource(R.string.delete_cancel),
            confirmDescription = confirmDescription,
            onCancel = onCancel,
            onConfirm = onConfirm,
            isDestructive = true,
        )
    }
}

/** Rückfrage in der Zeile des Geschäfts, bevor es gelöscht wird. Seine Einträge bleiben erhalten. */
@Composable
fun RemoveStoreConfirmation(
    store: Store,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    BackHandler(onBack = onCancel)

    StoreRow(store = store, text = stringResource(R.string.delete_named_question, store.name)) {
        ConfirmActions(
            cancelDescription = stringResource(R.string.delete_cancel),
            confirmDescription = stringResource(R.string.store_delete),
            onCancel = onCancel,
            onConfirm = onConfirm,
            isDestructive = true,
        )
    }
}
