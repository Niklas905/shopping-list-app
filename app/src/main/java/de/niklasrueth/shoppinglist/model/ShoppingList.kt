package de.niklasrueth.shoppinglist.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ShoppingList(
    val id: String = UUID.randomUUID().toString(),
    val name: String = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()),
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
)
