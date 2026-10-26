package de.niklasrueth.shoppinglist.model

import de.niklasrueth.shoppinglist.config.StoreConfig
import java.util.UUID

data class ShoppingItem(
    val id: String = UUID.randomUUID().toString(),
    val listId: String = "",
    val name: String,
    val quantity: Int = 1,
    val store: String = StoreConfig.DEFAULT_STORE,
    val isChecked: Boolean = false,
)
