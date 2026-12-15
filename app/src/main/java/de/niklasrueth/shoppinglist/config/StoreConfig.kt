package de.niklasrueth.shoppinglist.config

import de.niklasrueth.shoppinglist.model.Store

object StoreConfig {
    /** Interner Wert für Einträge, die zu keinem Geschäft gehören. */
    const val NO_STORE = "nobusiness"
    const val NO_STORE_LABEL = "Ohne Geschäft"

    /** Nur noch für die Umstellung sehr alter Datenbanken. Neue Installationen starten ohne Geschäfte. */
    val INITIAL_STORES = listOf(
        Store("Rewe", "#E30613"),
        Store("Netto", "#F57F17"),
        Store("Aldi", "#1976D2"),
    )

    /** Vorschläge beim ersten Start. */
    val SUGGESTED_STORES = listOf(
        Store("Rewe", "#E30613"),
        Store("Edeka", "#FBC02D"),
        Store("Aldi", "#1976D2"),
        Store("Lidl", "#1565C0"),
        Store("Netto", "#F57F17"),
        Store("Kaufland", "#C62828"),
        Store("dm", "#8E24AA"),
    )

    val PRESET_COLORS = listOf(
        "#E30613", // Rewe Red
        "#F57F17", // Netto Orange
        "#1976D2", // Aldi Blue
        "#1565C0", // Lidl Dark Blue
        "#FBC02D", // Edeka Yellow
        "#8E24AA", // DM Purple
        "#C62828", // Kaufland Red
        "#388E3C", // Green
        "#009688", // Teal
        "#E91E63", // Pink
        "#795548", // Brown
        "#607D8B", // Blue Gray
    )
}
