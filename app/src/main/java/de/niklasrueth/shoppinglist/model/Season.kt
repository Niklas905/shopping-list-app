package de.niklasrueth.shoppinglist.model

import androidx.annotation.StringRes
import de.niklasrueth.shoppinglist.R
import java.time.LocalDate

/** Jahreszeitliche Gestaltung der Einkaufsliste, in der Reihenfolge des Jahres. Überschneiden sich Saisons, gelten beide. */
enum class Season(
    @param:StringRes val label: Int,
    @param:StringRes val description: Int,
    private val daysIn: (year: Int) -> ClosedRange<LocalDate>,
) {
    NEW_YEAR(
        label = R.string.season_new_year,
        description = R.string.season_new_year_description,
        daysIn = { LocalDate.of(it, 1, 1)..LocalDate.of(it, 1, 1) },
    ),
    SPRING(
        label = R.string.season_spring,
        description = R.string.season_spring_description,
        daysIn = { LocalDate.of(it, 3, 20)..LocalDate.of(it, 3, 31) },
    ),
    EASTER(
        label = R.string.season_easter,
        description = R.string.season_easter_description,
        daysIn = { easterSunday(it).let { sunday -> sunday.minusDays(2)..sunday.plusDays(1) } },
    ),
    PRIDE(
        label = R.string.season_pride,
        description = R.string.season_pride_description,
        daysIn = { LocalDate.of(it, 6, 1)..LocalDate.of(it, 6, 30) },
    ),
    HALLOWEEN(
        label = R.string.season_halloween,
        description = R.string.season_halloween_description,
        daysIn = { LocalDate.of(it, 10, 25)..LocalDate.of(it, 10, 31) },
    ),
    WINTER(
        label = R.string.season_winter,
        description = R.string.season_winter_description,
        daysIn = { LocalDate.of(it, 12, 1)..LocalDate.of(it, 12, 31) },
    ),
    CHRISTMAS(
        label = R.string.season_christmas,
        description = R.string.season_christmas_description,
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
