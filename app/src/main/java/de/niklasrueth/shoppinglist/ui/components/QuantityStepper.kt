package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R

private val MinusIcon: ImageVector = ImageVector.Builder(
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

/** Minus, Anzahl und Plus: gemeinsam für Einträge der Einkaufsliste und Zutaten einer Zutatenliste. */
@Composable
internal fun QuantityStepper(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val colors = MaterialTheme.colorScheme
    IconButton(onClick = { onQuantityChange(quantity - 1) }) {
        Icon(
            imageVector = MinusIcon,
            contentDescription = stringResource(R.string.decrease),
            tint = colors.outline,
            modifier = Modifier.size(18.dp),
        )
    }
    Text(
        text = quantity.toString(),
        modifier = Modifier.widthIn(min = 18.dp),
        style = MaterialTheme.typography.labelLarge,
        color = textColor,
        textAlign = TextAlign.Center,
    )
    IconButton(onClick = { onQuantityChange(quantity + 1) }) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.increase),
            tint = colors.outline,
            modifier = Modifier.size(18.dp),
        )
    }
}
