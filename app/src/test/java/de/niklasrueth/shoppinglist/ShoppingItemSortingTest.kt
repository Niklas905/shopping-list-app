package de.niklasrueth.shoppinglist

import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.groupByStoreOpenFirst
import de.niklasrueth.shoppinglist.model.checkedQuantity
import de.niklasrueth.shoppinglist.model.totalQuantity
import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingItemSortingTest {
    private fun item(name: String, store: String, checked: Boolean = false) =
        ShoppingItem(name = name, store = store, isChecked = checked)

    @Test
    fun checkedItemsMoveBelowOpenItemsAndKeepTheirOrder() {
        val grouped = listOf(
            item("Milch", "A", checked = true),
            item("Brot", "A"),
            item("Eier", "A", checked = true),
            item("Käse", "A"),
        ).groupByStoreOpenFirst()

        assertEquals(listOf("Brot", "Käse", "Milch", "Eier"), grouped.getValue("A").map { it.name })
    }

    @Test
    fun onlyCompletedStoresMoveToTheEnd() {
        val grouped = listOf(
            item("Milch", "A", checked = true),
            item("Seife", "B", checked = true),
            item("Creme", "B"),
            item("Schrauben", "C"),
        ).groupByStoreOpenFirst()

        assertEquals(listOf("B", "C", "A"), grouped.keys.toList())
    }

    @Test
    fun quantitiesAreSummedInsteadOfCountingRows() {
        val items = listOf(
            ShoppingItem(name = "Milch", quantity = 1),
            ShoppingItem(name = "Eier", quantity = 3),
            ShoppingItem(name = "Brot", quantity = 2, isChecked = true),
        )

        assertEquals(2, items.checkedQuantity())
        assertEquals(6, items.totalQuantity())
    }
}
