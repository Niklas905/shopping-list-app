package de.niklasrueth.shoppinglist.data

import android.content.Context
import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.Store

class ShoppingRepository(context: Context) {
    private val dbHelper = ShoppingDatabaseHelper(context)

    suspend fun getLists(): List<ShoppingList> {
        val lists = dbHelper.getAllLists()
        return if (lists.isEmpty()) {
            val defaultList = ShoppingList()
            dbHelper.insertList(defaultList)
            listOf(defaultList)
        } else {
            lists
        }
    }

    suspend fun createActiveList(name: String): ShoppingList {
        val newList = ShoppingList(name = name, isArchived = false)
        dbHelper.insertList(newList)
        return newList
    }

    suspend fun updateList(shoppingList: ShoppingList) {
        dbHelper.updateList(shoppingList)
    }

    suspend fun deleteList(listId: String) {
        dbHelper.deleteList(listId)
    }

    suspend fun getItemsForList(listId: String): List<ShoppingItem> {
        return dbHelper.getItemsForList(listId)
    }

    suspend fun addItem(item: ShoppingItem) {
        dbHelper.insertItem(item)
    }

    suspend fun updateItem(item: ShoppingItem) {
        dbHelper.updateItem(item)
    }

    suspend fun deleteItem(id: String) {
        dbHelper.deleteItem(id)
    }

    suspend fun getStores(): List<Store> {
        return dbHelper.getAllStores()
    }

    suspend fun addStore(store: Store) {
        dbHelper.insertStore(store)
    }

    suspend fun updateStore(oldName: String, store: Store) {
        dbHelper.updateStore(oldName, store)
    }

    suspend fun deleteStore(storeName: String) {
        dbHelper.deleteStore(storeName)
    }

    suspend fun getRecipes(): List<Recipe> {
        return dbHelper.getAllRecipes()
    }

    suspend fun saveRecipe(recipe: Recipe) {
        dbHelper.saveRecipe(recipe)
    }

    suspend fun deleteRecipe(recipeId: String) {
        dbHelper.deleteRecipe(recipeId)
    }
}
