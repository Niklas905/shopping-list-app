package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.ShoppingItem

@Composable
fun ShoppingItemRow(
    item: ShoppingItem,
    modifier: Modifier = Modifier,
    isReadOnly: Boolean = false,
    onToggleChecked: () -> Unit = {},
    onQuantityChange: (Int) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val textColor = if (item.isChecked) colors.outline else colors.onSurface
    val toggleModifier = if (isReadOnly) {
        Modifier
    } else {
        Modifier.toggleable(
            value = item.isChecked,
            role = Role.Checkbox,
            onValueChange = { onToggleChecked() },
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(toggleModifier)
            .heightIn(min = 54.dp)
            .padding(start = 16.dp, end = if (isReadOnly) 16.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!isReadOnly) {
            CheckMark(isChecked = item.isChecked)
            Spacer(modifier = Modifier.width(14.dp))
        }
        Text(
            text = item.name,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (isReadOnly) {
            if (item.quantity > 1) {
                Text(
                    text = "${item.quantity} ×",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
            }
        } else {
            QuantityStepper(
                quantity = item.quantity,
                onQuantityChange = onQuantityChange,
                textColor = textColor,
            )
        }
    }
}

@Composable
internal fun CheckMark(isChecked: Boolean) {
    val colors = MaterialTheme.colorScheme
    val fill = if (isChecked) {
        Modifier.background(colors.surfaceContainerHighest, CircleShape)
    } else {
        Modifier.border(1.5.dp, colors.outline, CircleShape)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(22.dp)
            .then(fill),
    ) {
        if (isChecked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
