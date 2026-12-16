package de.niklasrueth.shoppinglist

import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.nextList
import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingListTest {
    @Test
    fun newListsOfTheSameDayAreNumbered() {
        val first = emptyList<ShoppingList>().nextList()
        val second = listOf(first).nextList()
        val third = listOf(first.copy(isArchived = true), second).nextList()

        assertEquals(ShoppingList().name, first.name)
        assertEquals("${first.name} (2)", second.name)
        assertEquals("${first.name} (3)", third.name)
    }
}
