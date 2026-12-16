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

/** Neue Liste mit dem heutigen Datum als Namen, bei Bedarf durchnummeriert: "16.12.2026 (2)". */
fun List<ShoppingList>.nextList(): ShoppingList {
    val list = ShoppingList()
    val names = generateSequence(1) { it + 1 }.map { if (it == 1) list.name else "${list.name} ($it)" }
    return list.copy(name = names.first { name -> none { it.name.equals(name, ignoreCase = true) } })
}
