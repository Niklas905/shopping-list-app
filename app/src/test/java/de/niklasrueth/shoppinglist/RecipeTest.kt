package de.niklasrueth.shoppinglist

import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.RecipeIngredient
import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.mergeItems
import de.niklasrueth.shoppinglist.model.suggestionsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeTest {
    private fun recipe(name: String, vararg ingredients: Pair<String, Int>) =
        Recipe(name = name, ingredients = ingredients.map { RecipeIngredient(name = it.first, quantity = it.second) })

    private val recipes = listOf(
        recipe("Gemüselasagne", "Zucchini" to 2),
        recipe("Lasagne", "Hackfleisch" to 1),
        recipe("Lasagne ohne Zutaten"),
        recipe("Pfannkuchen", "Eier" to 3),
    )

    @Test
    fun suggestionsStartAtThreeCharacters() {
        assertTrue(recipes.suggestionsFor("la").isEmpty())
        assertTrue(recipes.suggestionsFor(" la ").isEmpty())
        assertEquals(listOf("Lasagne", "Gemüselasagne"), recipes.suggestionsFor("LAS").map { it.name })
        assertTrue(recipes.suggestionsFor("Milch").isEmpty())
    }

    @Test
    fun ingredientsAreAddedWithTheirQuantity() {
        val merge = emptyList<ShoppingItem>().mergeItems(recipe("R", "Mehl" to 1, "Eier" to 3).ingredients, "liste", "Rewe")

        assertTrue(merge.updated.isEmpty())
        assertEquals(listOf("Mehl" to 1, "Eier" to 3), merge.added.map { it.name to it.quantity })
        assertTrue(merge.added.all { it.listId == "liste" && it.store == "Rewe" && !it.isChecked })
    }

    @Test
    fun openItemsOfTheSameStoreAreIncreased() {
        val items = listOf(
            ShoppingItem(name = "eier", quantity = 2, store = "Rewe"),
            ShoppingItem(name = "Milch", store = "Aldi"),
            ShoppingItem(name = "Mehl", store = "Rewe", isChecked = true),
        )
        val merge = items.mergeItems(recipe("R", "Eier" to 3, "Milch" to 1, "Mehl" to 1).ingredients, "liste", "Rewe")

        assertEquals(listOf(items[0].copy(quantity = 5)), merge.updated)
        assertEquals(listOf("Milch", "Mehl"), merge.added.map { it.name })
    }

    @Test
    fun repeatedIngredientsAreCombined() {
        val merge = emptyList<ShoppingItem>().mergeItems(recipe("R", "Butter" to 1, "butter" to 2).ingredients, "liste", "Rewe")

        assertEquals(listOf("Butter" to 3), merge.added.map { it.name to it.quantity })
    }
}
