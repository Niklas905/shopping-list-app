package de.niklasrueth.shoppinglist.model

import java.time.format.DateTimeFormatter

/**
 * Schreibweise für Datumsangaben.
 *
 * @param pattern Muster für [DateTimeFormatter], oder null für die Schreibweise des Geräts
 */
enum class DateStyle(val pattern: String?, val description: String) {
    SYSTEM(null, "Wie auf dem Gerät"),
    DAY_FIRST_DOTS("dd.MM.yyyy", "Tag.Monat.Jahr"),
    DAY_FIRST_SLASHES("dd/MM/yyyy", "Tag/Monat/Jahr"),
    DAY_FIRST_DASHES("dd-MM-yyyy", "Tag-Monat-Jahr"),
    MONTH_FIRST("MM/dd/yyyy", "Monat/Tag/Jahr"),
    YEAR_FIRST_DASHES("yyyy-MM-dd", "Jahr-Monat-Tag"),
    YEAR_FIRST_SLASHES("yyyy/MM/dd", "Jahr/Monat/Tag"),
}
