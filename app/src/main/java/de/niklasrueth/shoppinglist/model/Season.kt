package de.niklasrueth.shoppinglist.model

import java.time.LocalDate
import java.time.MonthDay

/** Jahreszeitliche Gestaltung der Einkaufsliste. Beide Tage zählen mit. */
enum class Season(
    val label: String,
    val description: String,
    private val firstDay: MonthDay,
    private val lastDay: MonthDay,
) {
    WINTER("Winter", "Schneefall, 1. bis 31. Dezember", MonthDay.of(12, 1), MonthDay.of(12, 31)),
    ;

    fun includes(date: LocalDate): Boolean = MonthDay.from(date) in firstDay..lastDay
}

/** Was in den Einstellungen gewählt ist: der Hauptschalter und die einzelnen Saisons. */
data class SeasonalDesigns(
    val isEnabled: Boolean = true,
    val seasons: Set<Season> = Season.entries.toSet(),
) {
    fun seasonOn(date: LocalDate): Season? =
        if (isEnabled) Season.entries.find { it in seasons && it.includes(date) } else null
}
