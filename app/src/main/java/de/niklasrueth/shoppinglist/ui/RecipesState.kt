package de.niklasrueth.shoppinglist.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.Recipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Alle Rezepte, gemeinsam genutzt von der Rezeptseite und den Vorschlägen in der Einkaufsliste. */
@Stable
class RecipesState(
    private val repository: ShoppingRepository,
    private val scope: CoroutineScope,
) {
    private val items = mutableStateListOf<Recipe>()
    val recipes: List<Recipe> get() = items

    // Hält schnelle Änderungen hintereinander in der richtigen Reihenfolge
    private val writeLock = Mutex()

    suspend fun load() {
        val loaded = repository.getRecipes().sortedBy { it.name.lowercase() }
        items.clear()
        items.addAll(loaded)
    }

    fun save(recipe: Recipe) {
        items.removeIf { it.id == recipe.id }
        items.add(recipe)
        items.sortBy { it.name.lowercase() }
        scope.launch { writeLock.withLock { repository.saveRecipe(recipe) } }
    }

    fun delete(recipe: Recipe) {
        items.removeIf { it.id == recipe.id }
        scope.launch { writeLock.withLock { repository.deleteRecipe(recipe.id) } }
    }
}
