package de.niklasrueth.shoppinglist.model

import androidx.annotation.StringRes
import de.niklasrueth.shoppinglist.R
import java.time.format.DateTimeFormatter

/**
 * Schreibweise für Datumsangaben.
 *
 * @param pattern Muster für [DateTimeFormatter], oder null für die Schreibweise des Geräts
 */
enum class DateStyle(val pattern: String?, @param:StringRes val description: Int) {
    SYSTEM(null, R.string.date_format_system),
    DAY_FIRST_DOTS("dd.MM.yyyy", R.string.date_format_day_first_dots),
    DAY_FIRST_SLASHES("dd/MM/yyyy", R.string.date_format_day_first_slashes),
    DAY_FIRST_DASHES("dd-MM-yyyy", R.string.date_format_day_first_dashes),
    MONTH_FIRST("MM/dd/yyyy", R.string.date_format_month_first),
    YEAR_FIRST_DASHES("yyyy-MM-dd", R.string.date_format_year_first_dashes),
    YEAR_FIRST_SLASHES("yyyy/MM/dd", R.string.date_format_year_first_slashes),
}
