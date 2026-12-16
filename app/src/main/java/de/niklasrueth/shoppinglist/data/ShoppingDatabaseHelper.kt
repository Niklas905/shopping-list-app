package de.niklasrueth.shoppinglist.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.SQLException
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
        createListsTable(db)
        db.execSQL(
            """
            CREATE TABLE $TABLE_ITEMS (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_ITEM_LIST_ID TEXT NOT NULL,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_QUANTITY INTEGER NOT NULL DEFAULT 1,
                $COLUMN_STORE TEXT NOT NULL DEFAULT '${StoreConfig.NO_STORE}',
                $COLUMN_IS_CHECKED INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        createStoresTable(db)
        createRecipeTables(db)
    }

    private fun createListsTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_LISTS (
                $COLUMN_LIST_ID TEXT PRIMARY KEY,
                $COLUMN_LIST_NAME TEXT NOT NULL,
                $COLUMN_LIST_CREATED_AT INTEGER NOT NULL,
                $COLUMN_LIST_IS_ARCHIVED INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    private fun createStoresTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_STORES (
                $COLUMN_STORE_NAME TEXT PRIMARY KEY,
                $COLUMN_STORE_COLOR TEXT NOT NULL DEFAULT '#009688'
            )
            """.trimIndent(),
        )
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
            addColumn(db, TABLE_ITEMS, "$COLUMN_STORE TEXT NOT NULL DEFAULT '${StoreConfig.NO_STORE}'")
        }
        if (oldVersion < 3) {
            createStoresTable(db)
        }
        if (oldVersion < 4) {
            createListsTable(db)
            addColumn(db, TABLE_ITEMS, "$COLUMN_ITEM_LIST_ID TEXT NOT NULL DEFAULT ''")

            val hasLists = db.query(TABLE_LISTS, arrayOf(COLUMN_LIST_ID), null, null, null, null, null)
                .use { it.moveToFirst() }
            if (!hasLists) {
                val defaultList = ShoppingList()
                db.insert(TABLE_LISTS, null, defaultList.toValues())
                val itemValues = ContentValues().apply { put(COLUMN_ITEM_LIST_ID, defaultList.id) }
                db.update(TABLE_ITEMS, itemValues, "$COLUMN_ITEM_LIST_ID = ''", null)
            }
        }
        if (oldVersion < 5) {
            addColumn(db, TABLE_ITEMS, "$COLUMN_QUANTITY INTEGER NOT NULL DEFAULT 1")
        }
        if (oldVersion < 6) {
            addColumn(db, TABLE_STORES, "$COLUMN_STORE_COLOR TEXT NOT NULL DEFAULT '#009688'")
            StoreConfig.INITIAL_STORES.forEach { store ->
                db.insertWithOnConflict(TABLE_STORES, null, store.toValues(), SQLiteDatabase.CONFLICT_REPLACE)
            }
        }
        if (oldVersion < 7) {
            createRecipeTables(db)
        }
    }

    private fun addColumn(db: SQLiteDatabase, table: String, definition: String) {
        try {
            db.execSQL("ALTER TABLE $table ADD COLUMN $definition")
        } catch (_: SQLException) {
            // Spalte existiert bereits
        }
    }

    suspend fun getAllLists(): List<ShoppingList> = withContext(Dispatchers.IO) {
        readableDatabase.readAll(
            table = TABLE_LISTS,
            columns = arrayOf(COLUMN_LIST_ID, COLUMN_LIST_NAME, COLUMN_LIST_CREATED_AT, COLUMN_LIST_IS_ARCHIVED),
            orderBy = "$COLUMN_LIST_CREATED_AT DESC",
        ) {
            ShoppingList(
                id = it.getString(0),
                name = it.getString(1),
                createdAt = it.getLong(2),
                isArchived = it.getInt(3) == 1,
            )
        }
    }

    suspend fun insertList(shoppingList: ShoppingList) = withContext(Dispatchers.IO) {
        writableDatabase.insert(TABLE_LISTS, null, shoppingList.toValues())
    }

    suspend fun updateList(shoppingList: ShoppingList) = withContext(Dispatchers.IO) {
        writableDatabase.update(
            TABLE_LISTS,
            shoppingList.toValues(),
            "$COLUMN_LIST_ID = ?",
            arrayOf(shoppingList.id),
        )
    }

    suspend fun deleteList(listId: String) = withContext(Dispatchers.IO) {
        writableDatabase.transaction {
            delete(TABLE_LISTS, "$COLUMN_LIST_ID = ?", arrayOf(listId))
            delete(TABLE_ITEMS, "$COLUMN_ITEM_LIST_ID = ?", arrayOf(listId))
        }
    }

    suspend fun getItemsForList(listId: String): List<ShoppingItem> = withContext(Dispatchers.IO) {
        readableDatabase.readAll(
            table = TABLE_ITEMS,
            columns = arrayOf(COLUMN_ID, COLUMN_NAME, COLUMN_QUANTITY, COLUMN_STORE, COLUMN_IS_CHECKED),
            selection = "$COLUMN_ITEM_LIST_ID = ?",
            selectionArgs = arrayOf(listId),
        ) {
            ShoppingItem(
                id = it.getString(0),
                listId = listId,
                name = it.getString(1),
                quantity = it.getInt(2),
                store = it.getString(3),
                isChecked = it.getInt(4) == 1,
            )
        }
    }

    suspend fun insertItem(item: ShoppingItem) = withContext(Dispatchers.IO) {
        writableDatabase.insert(TABLE_ITEMS, null, item.toValues())
    }

    suspend fun updateItem(item: ShoppingItem) = withContext(Dispatchers.IO) {
        writableDatabase.update(TABLE_ITEMS, item.toValues(), "$COLUMN_ID = ?", arrayOf(item.id))
    }

    suspend fun deleteItem(id: String) = withContext(Dispatchers.IO) {
        writableDatabase.delete(TABLE_ITEMS, "$COLUMN_ID = ?", arrayOf(id))
    }

    suspend fun getAllStores(): List<Store> = withContext(Dispatchers.IO) {
        readableDatabase.readAll(
            table = TABLE_STORES,
            columns = arrayOf(COLUMN_STORE_NAME, COLUMN_STORE_COLOR),
            orderBy = "rowid",
        ) { Store(name = it.getString(0), colorHex = it.getString(1)) }
    }

    suspend fun insertStore(store: Store) = withContext(Dispatchers.IO) {
        writableDatabase.insertWithOnConflict(TABLE_STORES, null, store.toValues(), SQLiteDatabase.CONFLICT_REPLACE)
    }

    /** Ändert Name und Farbe. Die Einträge des Geschäfts ziehen in allen Listen mit um. */
    suspend fun updateStore(oldName: String, store: Store) = withContext(Dispatchers.IO) {
        writableDatabase.transaction {
            update(TABLE_STORES, store.toValues(), "$COLUMN_STORE_NAME = ?", arrayOf(oldName))
            moveItems(this, from = oldName, to = store.name)
        }
    }

    /** Löscht das Geschäft. Seine Einträge bleiben ohne Geschäft erhalten. */
    suspend fun deleteStore(storeName: String) = withContext(Dispatchers.IO) {
        writableDatabase.transaction {
            delete(TABLE_STORES, "$COLUMN_STORE_NAME = ?", arrayOf(storeName))
            moveItems(this, from = storeName, to = StoreConfig.NO_STORE)
        }
    }

    private fun moveItems(db: SQLiteDatabase, from: String, to: String) {
        val values = ContentValues().apply { put(COLUMN_STORE, to) }
        db.update(TABLE_ITEMS, values, "$COLUMN_STORE = ?", arrayOf(from))
    }

    suspend fun getAllRecipes(): List<Recipe> = withContext(Dispatchers.IO) {
        val db = readableDatabase
        val ingredients = db.readAll(
            table = TABLE_INGREDIENTS,
            columns = arrayOf(
                COLUMN_INGREDIENT_RECIPE_ID,
                COLUMN_INGREDIENT_ID,
                COLUMN_INGREDIENT_NAME,
                COLUMN_INGREDIENT_QUANTITY,
            ),
            orderBy = COLUMN_INGREDIENT_POSITION,
        ) {
            it.getString(0) to RecipeIngredient(id = it.getString(1), name = it.getString(2), quantity = it.getInt(3))
        }.groupBy({ it.first }, { it.second })

        db.readAll(table = TABLE_RECIPES, columns = arrayOf(COLUMN_RECIPE_ID, COLUMN_RECIPE_NAME)) {
            val id = it.getString(0)
            Recipe(id = id, name = it.getString(1), ingredients = ingredients[id].orEmpty())
        }
    }

    /** Speichert die Zutatenliste mit allen Zutaten und ersetzt dabei den vorherigen Stand. */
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

    private fun <T> SQLiteDatabase.readAll(
        table: String,
        columns: Array<String>,
        selection: String? = null,
        selectionArgs: Array<String>? = null,
        orderBy: String? = null,
        map: (Cursor) -> T,
    ): List<T> = query(table, columns, selection, selectionArgs, null, null, orderBy).use { cursor ->
        buildList { while (cursor.moveToNext()) add(map(cursor)) }
    }

    private fun ShoppingList.toValues() = ContentValues().apply {
        put(COLUMN_LIST_ID, id)
        put(COLUMN_LIST_NAME, name)
        put(COLUMN_LIST_CREATED_AT, createdAt)
        put(COLUMN_LIST_IS_ARCHIVED, if (isArchived) 1 else 0)
    }

    private fun ShoppingItem.toValues() = ContentValues().apply {
        put(COLUMN_ID, id)
        put(COLUMN_ITEM_LIST_ID, listId)
        put(COLUMN_NAME, name)
        put(COLUMN_QUANTITY, quantity)
        put(COLUMN_STORE, store)
        put(COLUMN_IS_CHECKED, if (isChecked) 1 else 0)
    }

    private fun Store.toValues() = ContentValues().apply {
        put(COLUMN_STORE_NAME, name)
        put(COLUMN_STORE_COLOR, colorHex)
    }
}
