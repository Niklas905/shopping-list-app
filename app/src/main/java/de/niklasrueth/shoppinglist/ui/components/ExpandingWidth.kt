package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp

private class CollapsedWidth(var value: Int = 0)

/**
 * Lässt ein Element zwischen seiner natürlichen und der vollen Breite wachsen.
 *
 * Aufgeklappt wird der Inhalt sofort in voller Breite angeordnet und nur nach und nach aufgedeckt,
 * damit er während der Animation nicht gestaucht wird. Das Element außen herum muss ihn beschneiden.
 *
 * @param progress 0 = natürliche Breite, 1 = volle Breite
 * @param reservedEnd Platz, der zugeklappt rechts frei bleiben muss
 */
@Composable
fun Modifier.expandingWidth(
    isExpanded: Boolean,
    progress: () -> Float,
    reservedEnd: Dp,
): Modifier {
    val collapsedWidth = remember { CollapsedWidth() }
    return layout { measurable, constraints ->
        val fullWidth = constraints.maxWidth
        val placeable = if (isExpanded) {
            measurable.measure(constraints.copy(minWidth = fullWidth))
        } else {
            val maxWidth = (fullWidth - reservedEnd.roundToPx()).coerceAtLeast(0)
            measurable.measure(constraints.copy(minWidth = 0, maxWidth = maxWidth))
                .also { collapsedWidth.value = it.width }
        }
        layout(lerp(collapsedWidth.value, fullWidth, progress()), placeable.height) {
            placeable.place(0, 0)
        }
    }
}
