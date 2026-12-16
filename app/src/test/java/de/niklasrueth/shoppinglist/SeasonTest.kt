package de.niklasrueth.shoppinglist

import de.niklasrueth.shoppinglist.model.Season
import de.niklasrueth.shoppinglist.model.Season.CHRISTMAS
import de.niklasrueth.shoppinglist.model.Season.EASTER
import de.niklasrueth.shoppinglist.model.Season.HALLOWEEN
import de.niklasrueth.shoppinglist.model.Season.NEW_YEAR
import de.niklasrueth.shoppinglist.model.Season.PRIDE
import de.niklasrueth.shoppinglist.model.Season.SPRING
import de.niklasrueth.shoppinglist.model.Season.WINTER
import de.niklasrueth.shoppinglist.model.SeasonalDesigns
import de.niklasrueth.shoppinglist.model.easterSunday
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class SeasonTest {
    private fun assertSeasons(date: String, vararg expected: Season) =
        assertEquals(date, expected.toList(), SeasonalDesigns().seasonsOn(LocalDate.parse(date)))

    @Test
    fun seasonsStartAndEndOnTheRightDay() {
        assertSeasons("2027-05-31")
        assertSeasons("2027-06-01", PRIDE)
        assertSeasons("2027-06-30", PRIDE)
        assertSeasons("2027-07-01")
        assertSeasons("2027-10-24")
        assertSeasons("2027-10-25", HALLOWEEN)
        assertSeasons("2027-10-31", HALLOWEEN)
        assertSeasons("2027-11-01")
        assertSeasons("2026-11-30")
        assertSeasons("2026-12-01", WINTER)
        assertSeasons("2026-12-23", WINTER)
        assertSeasons("2026-12-24", WINTER, CHRISTMAS)
        assertSeasons("2026-12-25", WINTER, CHRISTMAS)
        assertSeasons("2026-12-26", WINTER)
        assertSeasons("2026-12-31", WINTER)
        assertSeasons("2027-01-01", NEW_YEAR)
        assertSeasons("2027-01-02")
        assertSeasons("2028-03-19")
        assertSeasons("2028-03-20", SPRING)
    }

    @Test
    fun easterMovesEveryYearAndCanMeetSpring() {
        assertEquals(LocalDate.of(2026, 4, 5), easterSunday(2026))
        assertEquals(LocalDate.of(2027, 3, 28), easterSunday(2027))
        assertEquals(LocalDate.of(2028, 4, 16), easterSunday(2028))
        assertEquals(LocalDate.of(2038, 4, 25), easterSunday(2038))

        assertSeasons("2027-03-25", SPRING)
        assertSeasons("2027-03-26", SPRING, EASTER)
        assertSeasons("2027-03-29", SPRING, EASTER)
        assertSeasons("2028-04-13")
        assertSeasons("2028-04-14", EASTER)
        assertSeasons("2028-04-18")
    }

    @Test
    fun bothSwitchesTurnSeasonsOff() {
        val date = LocalDate.of(2026, 12, 24)

        assertEquals(emptyList<Season>(), SeasonalDesigns(isEnabled = false).seasonsOn(date))
        assertEquals(listOf(CHRISTMAS), SeasonalDesigns(seasons = setOf(CHRISTMAS)).seasonsOn(date))
    }
}
