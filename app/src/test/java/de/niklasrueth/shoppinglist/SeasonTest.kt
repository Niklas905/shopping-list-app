package de.niklasrueth.shoppinglist

import de.niklasrueth.shoppinglist.model.Season
import de.niklasrueth.shoppinglist.model.SeasonalDesigns
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SeasonTest {
    @Test
    fun snowFallsOnlyInDecember() {
        val designs = SeasonalDesigns()

        assertNull(designs.seasonOn(LocalDate.of(2026, 11, 30)))
        assertEquals(Season.WINTER, designs.seasonOn(LocalDate.of(2026, 12, 1)))
        assertEquals(Season.WINTER, designs.seasonOn(LocalDate.of(2027, 12, 31)))
        assertNull(designs.seasonOn(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun bothSwitchesTurnTheSeasonOff() {
        val date = LocalDate.of(2026, 12, 16)

        assertNull(SeasonalDesigns(isEnabled = false).seasonOn(date))
        assertNull(SeasonalDesigns(seasons = emptySet()).seasonOn(date))
    }
}
