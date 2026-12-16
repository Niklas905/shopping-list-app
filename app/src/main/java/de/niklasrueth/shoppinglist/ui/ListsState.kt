package de.niklasrueth.shoppinglist.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.RecipeIngredient
import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.mergeItems
import de.niklasrueth.shoppinglist.model.nextList

/** Alle Einkaufslisten und die Einträge der geöffneten Liste. */
@Stable
class ListsState(
    private val repository: ShoppingRepository,
    private val queue: WriteQueue,
) {
    private val allLists = mutableStateListOf<ShoppingList>()
    private val currentItems = mutableStateListOf<ShoppingItem>()
    private var currentId by mutableStateOf<String?>(null)

    val activeLists: List<ShoppingList> get() = allLists.filter { !it.isArchived }
    val archivedLists: List<ShoppingList> get() = allLists.filter { it.isArchived }

    /** Die geöffnete Liste, oder null, solange noch geladen wird. */
    val current: ShoppingList? get() = allLists.find { it.id == currentId }
    val items: List<ShoppingItem> get() = currentItems

    suspend fun load() {
        val loaded = repository.getLists()
        allLists.clear()
        allLists.addAll(loaded)
        show(activeLists.firstOrNull() ?: loaded.first())
    }

    /** Liest die Einträge neu ein, nachdem sie in der Datenbank das Geschäft gewechselt haben. */
    suspend fun reloadItems() {
        current?.let { show(it) }
    }

    fun open(list: ShoppingList) = queue.add { show(list) }

    fun create() = queue.add { createAndShow() }

    fun rename(list: ShoppingList, newName: String) {
        val index = allLists.indexOfFirst { it.id == list.id }
        if (index == -1 || allLists[index].name == newName) return
        val renamed = allLists[index].copy(name = newName)
        allLists[index] = renamed
        queue.add { repository.updateList(renamed) }
    }

    /** Archiviert die geöffnete Liste und öffnet eine andere aktive. Gibt es keine mehr, entsteht eine neue. */
    fun archiveCurrent() {
        val list = current ?: return
        queue.add {
            val archived = list.copy(isArchived = true)
            repository.updateList(archived)
            val next = activeLists.find { it.id != list.id }
            if (next != null) show(next) else createAndShow()
            allLists[allLists.indexOfFirst { it.id == list.id }] = archived
        }
    }

    fun deleteCurrent() {
        val list = current ?: return
        queue.add {
            repository.deleteList(list.id)
            val next = activeLists.find { it.id != list.id } ?: allLists.find { it.id != list.id }
            if (next != null) show(next) else createAndShow()
            allLists.removeIf { it.id == list.id }
        }
    }

    /** Fügt Einträge hinzu. Was beim selben Geschäft schon offen steht, bekommt nur eine höhere Menge. */
    fun addItems(newItems: List<RecipeIngredient>, storeName: String) {
        val list = current ?: return
        val merge = currentItems.mergeItems(newItems, list.id, storeName)
        merge.updated.forEach { updateItem(it) }
        currentItems.addAll(merge.added)
        queue.add { merge.added.forEach { repository.addItem(it) } }
    }

    fun updateItem(item: ShoppingItem) {
        val index = currentItems.indexOfFirst { it.id == item.id }
        if (index == -1) return
        currentItems[index] = item
        queue.add { repository.updateItem(item) }
    }

    fun deleteItem(item: ShoppingItem) {
        currentItems.removeIf { it.id == item.id }
        queue.add { repository.deleteItem(item.id) }
    }

    private suspend fun createAndShow() {
        val list = allLists.nextList()
        repository.addList(list)
        allLists.add(0, list)
        show(list)
    }

    /** Wechselt Titel und Einträge gemeinsam, damit nie die Einträge einer anderen Liste zu sehen sind. */
    private suspend fun show(list: ShoppingList) {
        val loaded = repository.getItemsForList(list.id)
        currentId = list.id
        currentItems.clear()
        currentItems.addAll(loaded)
    }
}
