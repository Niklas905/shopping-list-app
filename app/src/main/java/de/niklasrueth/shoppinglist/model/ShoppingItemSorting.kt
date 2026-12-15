package de.niklasrueth.shoppinglist.model

/**
 * Gruppiert die Einträge nach Geschäft. Innerhalb eines Geschäfts stehen offene Einträge
 * vor abgehakten, und vollständig abgehakte Geschäfte stehen am Ende.
 * Ansonsten bleibt die ursprüngliche Reihenfolge erhalten.
 */
fun List<ShoppingItem>.groupByStoreOpenFirst(): Map<String, List<ShoppingItem>> =
    groupBy { it.store }
        .mapValues { (_, items) -> items.sortedBy { it.isChecked } }
        .toList()
        .sortedBy { (_, items) -> items.all { it.isChecked } }
        .toMap()

/** Menge der abgehakten Einträge: 1 Milch und 3 Eier ergeben 4. */
fun List<ShoppingItem>.checkedQuantity(): Int = filter { it.isChecked }.sumOf { it.quantity }

fun List<ShoppingItem>.totalQuantity(): Int = sumOf { it.quantity }
