package de.niklasrueth.shoppinglist.model

import java.time.LocalDate

/** Jahreszeitliche Gestaltung der Einkaufsliste, in der Reihenfolge des Jahres. Überschneiden sich Saisons, gelten beide. */
enum class Season(
    val label: String,
    val description: String,
    private val daysIn: (year: Int) -> ClosedRange<LocalDate>,
) {
    NEW_YEAR(
        label = "Neujahr",
        description = "Feuerwerk, 1. Januar",
        daysIn = { LocalDate.of(it, 1, 1)..LocalDate.of(it, 1, 1) },
    ),
    SPRING(
        label = "Frühlingsbeginn",
        description = "Blühende Blumen, 20. bis 31. März",
        daysIn = { LocalDate.of(it, 3, 20)..LocalDate.of(it, 3, 31) },
    ),
    EASTER(
        label = "Ostern",
        description = "Ostereier, Karfreitag bis Ostermontag",
        daysIn = { easterSunday(it).let { sunday -> sunday.minusDays(2)..sunday.plusDays(1) } },
    ),
    PRIDE(
        label = "Pride Month",
        description = "Bunte Herzen, 1. bis 30. Juni",
        daysIn = { LocalDate.of(it, 6, 1)..LocalDate.of(it, 6, 30) },
    ),
    HALLOWEEN(
        label = "Halloween",
        description = "Kürbisse, 25. bis 31. Oktober",
        daysIn = { LocalDate.of(it, 10, 25)..LocalDate.of(it, 10, 31) },
    ),
    WINTER(
        label = "Winter",
        description = "Schneefall, 1. bis 31. Dezember",
        daysIn = { LocalDate.of(it, 12, 1)..LocalDate.of(it, 12, 31) },
    ),
    CHRISTMAS(
        label = "Weihnachten",
        description = "Schlitten, 24. und 25. Dezember",
        daysIn = { LocalDate.of(it, 12, 24)..LocalDate.of(it, 12, 25) },
    ),
    ;

    fun includes(date: LocalDate): Boolean = date in daysIn(date.year)
}

/** Was in den Einstellungen gewählt ist: der Hauptschalter und die einzelnen Saisons. */
data class SeasonalDesigns(
    val isEnabled: Boolean = true,
    val seasons: Set<Season> = Season.entries.toSet(),
) {
    fun seasonsOn(date: LocalDate): List<Season> =
        if (isEnabled) Season.entries.filter { it in seasons && it.includes(date) } else emptyList()
}

/** Ostersonntag nach dem gregorianischen Kalender (Verfahren von Meeus, Jones und Butcher). */
internal fun easterSunday(year: Int): LocalDate {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = (19 * a + b - b / 4 - (b - (b + 8) / 25 + 1) / 3 + 15) % 30
    val e = (32 + 2 * (b % 4) + 2 * (c / 4) - d - c % 4) % 7
    val f = d + e - 7 * ((a + 11 * d + 22 * e) / 451) + 114
    return LocalDate.of(year, f / 31, f % 31 + 1)
}
