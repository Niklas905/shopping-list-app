package de.niklasrueth.shoppinglist

import de.niklasrueth.shoppinglist.model.DateStyle
import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.nextList
import java.time.format.DateTimeFormatter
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

    @Test
    fun dateNamesFollowTheChosenStyle() {
        fun title(name: String, style: DateStyle) =
            ShoppingList(name = name).title(DateTimeFormatter.ofPattern(style.pattern))

        assertEquals("12/16/2026", title("16.12.2026", DateStyle.MONTH_FIRST))
        assertEquals("2026-12-16 (2)", title("16.12.2026 (2)", DateStyle.YEAR_FIRST_DASHES))
        assertEquals("16.12.2026 (12)", title("16.12.2026 (12)", DateStyle.DAY_FIRST_DOTS))
    }

    @Test
    fun ownNamesStayUntouched() {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        for (name in listOf("Grillen", "Grillen 16.12.2026", "16.12.2026 Party", "31.02.2026", "16.12.26")) {
            assertEquals(name, ShoppingList(name = name).title(formatter))
        }
    }
}
