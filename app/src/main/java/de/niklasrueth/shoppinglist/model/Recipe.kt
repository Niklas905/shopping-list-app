package de.niklasrueth.shoppinglist.model

import java.util.UUID

/** In der App heißt das „Zutatenliste“, im Code und in der Datenbank Recipe. */
data class Recipe(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val ingredients: List<RecipeIngredient> = emptyList(),
)

data class RecipeIngredient(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: Int = 1,
)

private const val MIN_QUERY_LENGTH = 3
private const val MAX_SUGGESTIONS = 3

/**
 * Zutatenlisten, deren Name den eingetippten Text enthält, ab drei Zeichen.
 * Namen, die so beginnen, stehen vorn, Zutatenlisten ohne Zutaten werden übergangen.
 */
fun List<Recipe>.suggestionsFor(query: String): List<Recipe> {
    val text = query.trim()
    if (text.length < MIN_QUERY_LENGTH) return emptyList()
    return filter { it.ingredients.isNotEmpty() && it.name.contains(text, ignoreCase = true) }
        .sortedByDescending { it.name.startsWith(text, ignoreCase = true) }
        .take(MAX_SUGGESTIONS)
}

/** Was sich an der Einkaufsliste ändert, wenn Einträge dazukommen. */
data class ItemMerge(
    val updated: List<ShoppingItem>,
    val added: List<ShoppingItem>,
)

/**
 * Fügt Einträge zur Einkaufsliste hinzu. Steht einer dort beim selben Geschäft schon offen,
 * wird nur seine Menge erhöht, statt ihn doppelt aufzuführen.
 */
fun List<ShoppingItem>.mergeItems(newItems: List<RecipeIngredient>, listId: String, store: String): ItemMerge {
    val updated = linkedMapOf<String, ShoppingItem>()
    val added = mutableListOf<ShoppingItem>()

    newItems.forEach { ingredient ->
        val addedIndex = added.indexOfFirst { it.name.equals(ingredient.name, ignoreCase = true) }
        val existing = find {
            !it.isChecked &&
                it.store.equals(store, ignoreCase = true) &&
                it.name.equals(ingredient.name, ignoreCase = true)
        }?.let { updated[it.id] ?: it }

        when {
            existing != null ->
                updated[existing.id] = existing.copy(quantity = existing.quantity + ingredient.quantity)

            addedIndex >= 0 ->
                added[addedIndex] = added[addedIndex].let { it.copy(quantity = it.quantity + ingredient.quantity) }

            else -> added += ShoppingItem(
                listId = listId,
                name = ingredient.name,
                quantity = ingredient.quantity,
                store = store,
            )
        }
    }
    return ItemMerge(updated = updated.values.toList(), added = added)
}
