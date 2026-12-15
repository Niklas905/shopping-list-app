package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.checkedQuantity
import de.niklasrueth.shoppinglist.model.totalQuantity

@Composable
fun StoreCategoryCard(
    storeName: String?,
    modifier: Modifier = Modifier,
    storeColor: Color? = null,
    items: List<ShoppingItem>,
    isReadOnly: Boolean,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onToggleChecked: (ShoppingItem) -> Unit,
    onQuantityChange: (ShoppingItem, Int) -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StoreCategoryHeader(
            storeName = storeName,
            storeColor = storeColor,
            checkedQuantity = items.checkedQuantity(),
            totalQuantity = items.totalQuantity(),
            isExpanded = isExpanded,
            onClick = onToggleExpanded,
        )

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    items.forEachIndexed { index, item ->
                        key(item.id) {
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = if (isReadOnly) 16.dp else 52.dp),
                                    thickness = 0.5.dp,
                                )
                            }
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
        }
    }
}

@Composable
private fun StoreCategoryHeader(
    storeName: String?,
    storeColor: Color?,
    checkedQuantity: Int,
    totalQuantity: Int,
    isExpanded: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val arrowRotation by animateFloatAsState(if (isExpanded) 0f else -90f, label = "arrowRotation")

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                onClickLabel = if (isExpanded) "Zuklappen" else "Aufklappen",
                onClick = onClick,
            )
            .semantics { stateDescription = if (isExpanded) "Aufgeklappt" else "Zugeklappt" }
            .heightIn(min = 48.dp)
            .padding(start = 16.dp, end = 12.dp),
    ) {
        if (storeColor != null) {
            StoreColorDot(color = storeColor)
            Spacer(modifier = Modifier.width(10.dp))
        }
        if (storeName != null) {
            Text(
                text = storeName,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        } else {
            // Bleibt sichtbar leer, nur Vorleseprogramme nennen die Gruppe
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = StoreConfig.NO_STORE_LABEL },
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "$checkedQuantity / $totalQuantity",
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
            modifier = Modifier.semantics {
                contentDescription = "$checkedQuantity erledigt, $totalQuantity gesamt"
            },
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = colors.outline,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = arrowRotation },
        )
    }
}
