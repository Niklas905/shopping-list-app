package de.niklasrueth.shoppinglist.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.Recipe

/** Alle Zutatenlisten, gemeinsam genutzt von ihrer eigenen Seite und den Vorschlägen in der Einkaufsliste. */
@Stable
class RecipesState(
    private val repository: ShoppingRepository,
    private val queue: WriteQueue,
) {
    private val items = mutableStateListOf<Recipe>()
    val recipes: List<Recipe> get() = items

    suspend fun load() {
        val loaded = repository.getRecipes().sortedBy { it.name.lowercase() }
        items.clear()
        items.addAll(loaded)
    }

    fun save(recipe: Recipe) {
        items.removeIf { it.id == recipe.id }
        items.add(recipe)
        items.sortBy { it.name.lowercase() }
        queue.add { repository.saveRecipe(recipe) }
    }

    fun delete(recipe: Recipe) {
        items.removeIf { it.id == recipe.id }
        queue.add { repository.deleteRecipe(recipe.id) }
    }
}
