package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.ShoppingItem

private val MinusIcon: ImageVector
    get() = ImageVector.Builder(
        name = "Minus",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 13f)
            horizontalLineTo(5f)
            verticalLineTo(11f)
            horizontalLineTo(19f)
            close()
        }
    }.build()

@Composable
fun ShoppingItemRow(
    item: ShoppingItem,
    modifier: Modifier = Modifier,
    isReadOnly: Boolean = false,
    onToggleChecked: () -> Unit = {},
    onQuantityChange: (Int) -> Unit = {},
) {
    val textColor = if (item.isChecked) {
        Color(0xFF94A3B8)
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val textDecoration = if (item.isChecked) {
        TextDecoration.LineThrough
    } else {
        TextDecoration.None
    }

    val displayName = if (item.quantity > 1) {
        "${item.quantity} ${item.name}"
    } else {
        item.name
    }

    val surfaceModifier = if (!isReadOnly) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onToggleChecked() }
    } else {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
    }

    Surface(
        modifier = surfaceModifier,
        shape = RoundedCornerShape(14.dp),
        color = if (item.isChecked) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isReadOnly) {
                Checkbox(
                    checked = item.isChecked,
                    onCheckedChange = { onToggleChecked() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = MaterialTheme.colorScheme.outline,
                    ),
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = displayName,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = textColor,
                    textDecoration = textDecoration,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!isReadOnly) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onQuantityChange(item.quantity - 1) }) {
                        Icon(
                            imageVector = MinusIcon,
                            contentDescription = "Verringern",
                            tint = MaterialTheme.colorScheme.outline,
                        )
                    }
                    IconButton(onClick = { onQuantityChange(item.quantity + 1) }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Erhöhen",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
