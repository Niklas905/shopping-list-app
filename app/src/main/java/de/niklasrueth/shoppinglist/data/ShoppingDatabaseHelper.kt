package de.niklasrueth.shoppinglist.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.RecipeIngredient
import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ShoppingDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION,
) {

    companion object {
        private const val DATABASE_NAME = "shopping_list.db"
        private const val DATABASE_VERSION = 7

        private const val TABLE_LISTS = "shopping_lists"
        private const val COLUMN_LIST_ID = "id"
        private const val COLUMN_LIST_NAME = "name"
        private const val COLUMN_LIST_CREATED_AT = "created_at"
        private const val COLUMN_LIST_IS_ARCHIVED = "is_archived"

        private const val TABLE_ITEMS = "items"
        private const val COLUMN_ID = "id"
        private const val COLUMN_ITEM_LIST_ID = "list_id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_QUANTITY = "quantity"
        private const val COLUMN_STORE = "store"
        private const val COLUMN_IS_CHECKED = "is_checked"

        private const val TABLE_STORES = "stores"
        private const val COLUMN_STORE_NAME = "name"
        private const val COLUMN_STORE_COLOR = "color"

        private const val TABLE_RECIPES = "recipes"
        private const val COLUMN_RECIPE_ID = "id"
        private const val COLUMN_RECIPE_NAME = "name"

        private const val TABLE_INGREDIENTS = "recipe_ingredients"
        private const val COLUMN_INGREDIENT_ID = "id"
        private const val COLUMN_INGREDIENT_RECIPE_ID = "recipe_id"
        private const val COLUMN_INGREDIENT_NAME = "name"
        private const val COLUMN_INGREDIENT_QUANTITY = "quantity"
        private const val COLUMN_INGREDIENT_POSITION = "position"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createListsTable = """
            CREATE TABLE $TABLE_LISTS (
                $COLUMN_LIST_ID TEXT PRIMARY KEY,
                $COLUMN_LIST_NAME TEXT NOT NULL,
                $COLUMN_LIST_CREATED_AT INTEGER NOT NULL,
                $COLUMN_LIST_IS_ARCHIVED INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createListsTable)

        val createItemsTable = """
            CREATE TABLE $TABLE_ITEMS (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_ITEM_LIST_ID TEXT NOT NULL,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_QUANTITY INTEGER NOT NULL DEFAULT 1,
                $COLUMN_STORE TEXT NOT NULL DEFAULT '${StoreConfig.DEFAULT_STORE}',
                $COLUMN_IS_CHECKED INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createItemsTable)

        val createStoresTable = """
            CREATE TABLE $TABLE_STORES (
                $COLUMN_STORE_NAME TEXT PRIMARY KEY,
                $COLUMN_STORE_COLOR TEXT NOT NULL DEFAULT '#009688'
            )
        """.trimIndent()
        db.execSQL(createStoresTable)

        // Standard-Geschäfte mit ihren Markenfarben initial einfügen
        StoreConfig.INITIAL_STORES.forEach { store ->
            val values = ContentValues().apply {
                put(COLUMN_STORE_NAME, store.name)
                put(COLUMN_STORE_COLOR, store.colorHex)
            }
            db.insertWithOnConflict(TABLE_STORES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        }

        // Erste aktive Liste anlegen
        val defaultList = ShoppingList()
        val listValues = ContentValues().apply {
            put(COLUMN_LIST_ID, defaultList.id)
            put(COLUMN_LIST_NAME, defaultList.name)
            put(COLUMN_LIST_CREATED_AT, defaultList.createdAt)
            put(COLUMN_LIST_IS_ARCHIVED, 0)
        }
        db.insert(TABLE_LISTS, null, listValues)

        createRecipeTables(db)
    }

    private fun createRecipeTables(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_RECIPES (
                $COLUMN_RECIPE_ID TEXT PRIMARY KEY,
                $COLUMN_RECIPE_NAME TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_INGREDIENTS (
                $COLUMN_INGREDIENT_ID TEXT PRIMARY KEY,
                $COLUMN_INGREDIENT_RECIPE_ID TEXT NOT NULL,
                $COLUMN_INGREDIENT_NAME TEXT NOT NULL,
                $COLUMN_INGREDIENT_QUANTITY INTEGER NOT NULL DEFAULT 1,
                $COLUMN_INGREDIENT_POSITION INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE $TABLE_ITEMS ADD COLUMN $COLUMN_STORE TEXT NOT NULL DEFAULT '${StoreConfig.DEFAULT_STORE}'")
        }
        if (oldVersion < 3) {
            val createStoresTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_STORES (
                    $COLUMN_STORE_NAME TEXT PRIMARY KEY,
                    $COLUMN_STORE_COLOR TEXT NOT NULL DEFAULT '#009688'
                )
            """.trimIndent()
            db.execSQL(createStoresTable)

            StoreConfig.INITIAL_STORES.forEach { store ->
                val values = ContentValues().apply {
                    put(COLUMN_STORE_NAME, store.name)
                    put(COLUMN_STORE_COLOR, store.colorHex)
                }
                db.insertWithOnConflict(TABLE_STORES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
            }
        }
        if (oldVersion < 4) {
            val createListsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_LISTS (
                    $COLUMN_LIST_ID TEXT PRIMARY KEY,
                    $COLUMN_LIST_NAME TEXT NOT NULL,
                    $COLUMN_LIST_CREATED_AT INTEGER NOT NULL,
                    $COLUMN_LIST_IS_ARCHIVED INTEGER NOT NULL
                )
            """.trimIndent()
            db.execSQL(createListsTable)

            try {
                db.execSQL("ALTER TABLE $TABLE_ITEMS ADD COLUMN $COLUMN_ITEM_LIST_ID TEXT NOT NULL DEFAULT ''")
            } catch (e: Exception) {
                // Spalte existiert bereits
            }

            val cursor = db.query(TABLE_LISTS, arrayOf(COLUMN_LIST_ID), null, null, null, null, null)
            val hasLists = cursor.use { it.moveToFirst() }
            if (!hasLists) {
                val defaultList = ShoppingList()
                val listValues = ContentValues().apply {
                    put(COLUMN_LIST_ID, defaultList.id)
                    put(COLUMN_LIST_NAME, defaultList.name)
                    put(COLUMN_LIST_CREATED_AT, defaultList.createdAt)
                    put(COLUMN_LIST_IS_ARCHIVED, 0)
                }
                db.insert(TABLE_LISTS, null, listValues)

                val itemValues = ContentValues().apply {
                    put(COLUMN_ITEM_LIST_ID, defaultList.id)
                }
                db.update(TABLE_ITEMS, itemValues, "$COLUMN_ITEM_LIST_ID = ''", null)
            }
        }
        if (oldVersion < 5) {
            try {
                db.execSQL("ALTER TABLE $TABLE_ITEMS ADD COLUMN $COLUMN_QUANTITY INTEGER NOT NULL DEFAULT 1")
            } catch (e: Exception) {
                // Spalte existiert bereits
            }
        }
        if (oldVersion < 6) {
            try {
                db.execSQL("ALTER TABLE $TABLE_STORES ADD COLUMN $COLUMN_STORE_COLOR TEXT NOT NULL DEFAULT '#009688'")
            } catch (e: Exception) {
                // Spalte existiert bereits
            }

            StoreConfig.INITIAL_STORES.forEach { store ->
                val values = ContentValues().apply {
                    put(COLUMN_STORE_NAME, store.name)
                    put(COLUMN_STORE_COLOR, store.colorHex)
                }
                db.insertWithOnConflict(TABLE_STORES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
        }
        if (oldVersion < 7) {
            createRecipeTables(db)
        }
    }

    suspend fun getAllLists(): List<ShoppingList> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ShoppingList>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_LISTS,
            arrayOf(COLUMN_LIST_ID, COLUMN_LIST_NAME, COLUMN_LIST_CREATED_AT, COLUMN_LIST_IS_ARCHIVED),
            null,
            null,
            null,
            null,
            "$COLUMN_LIST_CREATED_AT DESC",
        )

        cursor.use { c ->
            val idIndex = c.getColumnIndexOrThrow(COLUMN_LIST_ID)
            val nameIndex = c.getColumnIndexOrThrow(COLUMN_LIST_NAME)
            val createdAtIndex = c.getColumnIndexOrThrow(COLUMN_LIST_CREATED_AT)
            val isArchivedIndex = c.getColumnIndexOrThrow(COLUMN_LIST_IS_ARCHIVED)

            while (c.moveToNext()) {
                val id = c.getString(idIndex)
                val name = c.getString(nameIndex)
                val createdAt = c.getLong(createdAtIndex)
                val isArchived = c.getInt(isArchivedIndex) == 1
                list.add(ShoppingList(id = id, name = name, createdAt = createdAt, isArchived = isArchived))
            }
        }
        list
    }

    suspend fun insertList(shoppingList: ShoppingList) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LIST_ID, shoppingList.id)
            put(COLUMN_LIST_NAME, shoppingList.name)
            put(COLUMN_LIST_CREATED_AT, shoppingList.createdAt)
            put(COLUMN_LIST_IS_ARCHIVED, if (shoppingList.isArchived) 1 else 0)
        }
        db.insert(TABLE_LISTS, null, values)
    }

    suspend fun updateList(shoppingList: ShoppingList) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LIST_NAME, shoppingList.name)
            put(COLUMN_LIST_CREATED_AT, shoppingList.createdAt)
            put(COLUMN_LIST_IS_ARCHIVED, if (shoppingList.isArchived) 1 else 0)
        }
        db.update(
            TABLE_LISTS,
            values,
            "$COLUMN_LIST_ID = ?",
            arrayOf(shoppingList.id),
        )
    }

    suspend fun deleteList(listId: String) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.delete(
            TABLE_LISTS,
            "$COLUMN_LIST_ID = ?",
            arrayOf(listId),
        )
        db.delete(
            TABLE_ITEMS,
            "$COLUMN_ITEM_LIST_ID = ?",
            arrayOf(listId),
        )
    }

    suspend fun getItemsForList(listId: String): List<ShoppingItem> = withContext(Dispatchers.IO) {
        val itemList = mutableListOf<ShoppingItem>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_ITEMS,
            arrayOf(COLUMN_ID, COLUMN_ITEM_LIST_ID, COLUMN_NAME, COLUMN_QUANTITY, COLUMN_STORE, COLUMN_IS_CHECKED),
            "$COLUMN_ITEM_LIST_ID = ?",
            arrayOf(listId),
            null,
            null,
            null,
        )

        cursor.use { c ->
            val idIndex = c.getColumnIndexOrThrow(COLUMN_ID)
            val listIdIndex = c.getColumnIndexOrThrow(COLUMN_ITEM_LIST_ID)
            val nameIndex = c.getColumnIndexOrThrow(COLUMN_NAME)
            val quantityIndex = c.getColumnIndexOrThrow(COLUMN_QUANTITY)
            val storeIndex = c.getColumnIndexOrThrow(COLUMN_STORE)
            val isCheckedIndex = c.getColumnIndexOrThrow(COLUMN_IS_CHECKED)

            while (c.moveToNext()) {
                val id = c.getString(idIndex)
                val itemListId = c.getString(listIdIndex)
                val name = c.getString(nameIndex)
                val quantity = c.getInt(quantityIndex)
                val store = c.getString(storeIndex)
                val isChecked = c.getInt(isCheckedIndex) == 1
                itemList.add(
                    ShoppingItem(
                        id = id,
                        listId = itemListId,
                        name = name,
                        quantity = quantity,
                        store = store,
                        isChecked = isChecked,
                    )
                )
            }
        }
        itemList
    }

    suspend fun insertItem(item: ShoppingItem) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, item.id)
            put(COLUMN_ITEM_LIST_ID, item.listId)
            put(COLUMN_NAME, item.name)
            put(COLUMN_QUANTITY, item.quantity)
            put(COLUMN_STORE, item.store)
            put(COLUMN_IS_CHECKED, if (item.isChecked) 1 else 0)
        }
        db.insert(TABLE_ITEMS, null, values)
    }

    suspend fun updateItem(item: ShoppingItem) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, item.name)
            put(COLUMN_QUANTITY, item.quantity)
            put(COLUMN_STORE, item.store)
            put(COLUMN_IS_CHECKED, if (item.isChecked) 1 else 0)
        }
        db.update(
            TABLE_ITEMS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(item.id),
        )
    }

    suspend fun deleteItem(id: String) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.delete(
            TABLE_ITEMS,
            "$COLUMN_ID = ?",
            arrayOf(id),
        )
    }

    suspend fun getAllStores(): List<Store> = withContext(Dispatchers.IO) {
        val storeList = mutableListOf<Store>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_STORES,
            arrayOf(COLUMN_STORE_NAME, COLUMN_STORE_COLOR),
            null,
            null,
            null,
            null,
            null,
        )

        cursor.use { c ->
            val nameIndex = c.getColumnIndexOrThrow(COLUMN_STORE_NAME)
            val colorIndex = c.getColumnIndexOrThrow(COLUMN_STORE_COLOR)
            while (c.moveToNext()) {
                val name = c.getString(nameIndex)
                val color = c.getString(colorIndex)
                storeList.add(Store(name = name, colorHex = color))
            }
        }

        if (storeList.isEmpty()) {
            StoreConfig.INITIAL_STORES
        } else {
            storeList
        }
    }

    suspend fun insertStore(store: Store) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STORE_NAME, store.name)
            put(COLUMN_STORE_COLOR, store.colorHex)
        }
        db.insertWithOnConflict(TABLE_STORES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun deleteStore(storeName: String) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.delete(
            TABLE_STORES,
            "$COLUMN_STORE_NAME = ?",
            arrayOf(storeName),
        )
    }

    suspend fun getAllRecipes(): List<Recipe> = withContext(Dispatchers.IO) {
        val db = readableDatabase
        val ingredients = mutableMapOf<String, MutableList<RecipeIngredient>>()
        db.query(
            TABLE_INGREDIENTS,
            arrayOf(
                COLUMN_INGREDIENT_ID,
                COLUMN_INGREDIENT_RECIPE_ID,
                COLUMN_INGREDIENT_NAME,
                COLUMN_INGREDIENT_QUANTITY,
            ),
            null,
            null,
            null,
            null,
            COLUMN_INGREDIENT_POSITION,
        ).use { c ->
            while (c.moveToNext()) {
                ingredients.getOrPut(c.getString(1)) { mutableListOf() } +=
                    RecipeIngredient(id = c.getString(0), name = c.getString(2), quantity = c.getInt(3))
            }
        }

        val recipes = mutableListOf<Recipe>()
        db.query(
            TABLE_RECIPES,
            arrayOf(COLUMN_RECIPE_ID, COLUMN_RECIPE_NAME),
            null,
            null,
            null,
            null,
            null,
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0)
                recipes += Recipe(id = id, name = c.getString(1), ingredients = ingredients[id].orEmpty())
            }
        }
        recipes
    }

    /** Speichert das Rezept mit allen Zutaten und ersetzt dabei den vorherigen Stand. */
    suspend fun saveRecipe(recipe: Recipe) = withContext(Dispatchers.IO) {
        writableDatabase.transaction {
            val recipeValues = ContentValues().apply {
                put(COLUMN_RECIPE_ID, recipe.id)
                put(COLUMN_RECIPE_NAME, recipe.name)
            }
            insertWithOnConflict(TABLE_RECIPES, null, recipeValues, SQLiteDatabase.CONFLICT_REPLACE)

            delete(TABLE_INGREDIENTS, "$COLUMN_INGREDIENT_RECIPE_ID = ?", arrayOf(recipe.id))
            recipe.ingredients.forEachIndexed { position, ingredient ->
                val values = ContentValues().apply {
                    put(COLUMN_INGREDIENT_ID, ingredient.id)
                    put(COLUMN_INGREDIENT_RECIPE_ID, recipe.id)
                    put(COLUMN_INGREDIENT_NAME, ingredient.name)
                    put(COLUMN_INGREDIENT_QUANTITY, ingredient.quantity)
                    put(COLUMN_INGREDIENT_POSITION, position)
                }
                insertOrThrow(TABLE_INGREDIENTS, null, values)
            }
        }
    }

    suspend fun deleteRecipe(recipeId: String) = withContext(Dispatchers.IO) {
        writableDatabase.transaction {
            delete(TABLE_INGREDIENTS, "$COLUMN_INGREDIENT_RECIPE_ID = ?", arrayOf(recipeId))
            delete(TABLE_RECIPES, "$COLUMN_RECIPE_ID = ?", arrayOf(recipeId))
        }
    }
}
