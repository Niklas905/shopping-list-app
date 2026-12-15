package de.niklasrueth.shoppinglist.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Alle Geschäfte, gemeinsam genutzt von Einkaufsliste, Einstellungen und Startauswahl. */
@Stable
class StoresState(
    private val repository: ShoppingRepository,
    private val scope: CoroutineScope,
) {
    private val items = mutableStateListOf<Store>()
    val stores: List<Store> get() = items

    /** Geschäft für neue Einträge, oder null für Einträge ohne Geschäft. */
    var selected by mutableStateOf<Store?>(null)
        private set

    /** Zählt hoch, wenn Einträge in der Datenbank ihr Geschäft gewechselt haben. */
    var itemsVersion by mutableIntStateOf(0)
        private set

    // Hält schnelle Änderungen hintereinander in der richtigen Reihenfolge
    private val writeLock = Mutex()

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
        write { repository.addStore(store) }
    }

    fun update(old: Store, new: Store) {
        val index = items.indexOf(old)
        if (index == -1 || old == new) return
        items[index] = new
        if (selected == old) selected = new
        write {
            repository.updateStore(old.name, new)
            itemsVersion++
        }
    }

    fun delete(store: Store) {
        items.remove(store)
        if (selected == store) selected = items.firstOrNull()
        write {
            repository.deleteStore(store.name)
            itemsVersion++
        }
    }

    private fun write(action: suspend () -> Unit) {
        scope.launch { writeLock.withLock { action() } }
    }
}
