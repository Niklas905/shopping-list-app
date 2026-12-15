package de.niklasrueth.shoppinglist.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.Store

/** Rückfrage in der Leiste oben, bevor die geöffnete Einkaufsliste oder das Rezept gelöscht wird. */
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
            text = "Endgültig löschen?",
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
        )
        ConfirmActions(
            cancelDescription = "Löschen abbrechen",
            confirmDescription = confirmDescription,
            onCancel = onCancel,
            onConfirm = onConfirm,
            isDestructive = true,
        )
    }
}

/** Rückfrage im Eingabebereich, bevor ein Geschäft aus der Auswahl verschwindet. */
@Composable
fun RemoveStoreConfirmation(
    store: Store,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    BackHandler(onBack = onCancel)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(start = 24.dp, end = 24.dp, top = 10.dp)
                .heightIn(min = 40.dp),
        ) {
            StoreColorDot(color = store.color)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = store.name,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 10.dp, top = 2.dp, bottom = 10.dp),
        ) {
            Text(
                text = "Geschäft entfernen?",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            ConfirmActions(
                cancelDescription = "Entfernen abbrechen",
                confirmDescription = "Geschäft entfernen",
                onCancel = onCancel,
                onConfirm = onConfirm,
                isDestructive = true,
            )
        }
    }
}
