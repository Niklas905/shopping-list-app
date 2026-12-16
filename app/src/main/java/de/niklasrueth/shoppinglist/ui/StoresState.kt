package de.niklasrueth.shoppinglist.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.Store

/**
 * Alle Geschäfte, gemeinsam genutzt von Einkaufsliste, Einstellungen und Startauswahl.
 *
 * @param onItemsMoved wird aufgerufen, wenn Einträge in der Datenbank ihr Geschäft gewechselt haben
 */
@Stable
class StoresState(
    private val repository: ShoppingRepository,
    private val queue: WriteQueue,
    private val onItemsMoved: suspend () -> Unit,
) {
    private val items = mutableStateListOf<Store>()
    val stores: List<Store> get() = items

    /** Geschäft für neue Einträge, oder null für Einträge ohne Geschäft. */
    var selected by mutableStateOf<Store?>(null)
        private set

    suspend fun load() {
        val loaded = repository.getStores()
        items.clear()
        items.addAll(loaded)
        selected = loaded.firstOrNull()
    }

    fun select(store: Store?) {
        selected = store
    }

    fun add(store: Store) {
        if (items.isEmpty()) selected = store
        items.add(store)
        queue.add { repository.addStore(store) }
    }

    fun update(old: Store, new: Store) {
        val index = items.indexOf(old)
        if (index == -1 || old == new) return
        items[index] = new
        if (selected == old) selected = new
        queue.add {
            repository.updateStore(old.name, new)
            onItemsMoved()
        }
    }

    fun delete(store: Store) {
        items.remove(store)
        if (selected == store) selected = items.firstOrNull()
        queue.add {
            repository.deleteStore(store.name)
            onItemsMoved()
        }
    }
}
