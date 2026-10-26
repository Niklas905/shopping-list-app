package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.ShoppingItem

@Composable
fun StoreCategoryCard(
    storeName: String,
    modifier: Modifier = Modifier,
    storeColor: Color = Color(0xFF009688),
    items: List<ShoppingItem>,
    isReadOnly: Boolean,
    onToggleChecked: (ShoppingItem) -> Unit,
    onQuantityChange: (ShoppingItem, Int) -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = storeColor.copy(alpha = 0.15f),
        border = BorderStroke(1.5.dp, storeColor.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Geschäft Überschrift ("Große Bubble" Header mit Farbkreis)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                StoreColorDot(color = storeColor, size = 14.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = storeName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Einzelne Einträge ("Individuelle Bubbles")
            items.forEach { item ->
                ShoppingItemRow(
                    item = item,
                    isReadOnly = isReadOnly,
                    onToggleChecked = { onToggleChecked(item) },
                    onQuantityChange = { newQty -> onQuantityChange(item, newQty) },
                )
            }
        }
    }
}
