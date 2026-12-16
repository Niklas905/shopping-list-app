package de.niklasrueth.shoppinglist.data

import android.content.Context
import androidx.core.content.edit
import de.niklasrueth.shoppinglist.model.DateStyle
import de.niklasrueth.shoppinglist.model.Season
import de.niklasrueth.shoppinglist.model.SeasonalDesigns
import de.niklasrueth.shoppinglist.model.ThemeMode

class SettingsRepository(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() {
            val saved = preferences.getString(KEY_THEME_MODE, null)
            return ThemeMode.entries.find { it.name == saved } ?: ThemeMode.DARK
        }
        set(value) = preferences.edit { putString(KEY_THEME_MODE, value.name) }

    var dateStyle: DateStyle
        get() {
            val saved = preferences.getString(KEY_DATE_STYLE, null)
            return DateStyle.entries.find { it.name == saved } ?: DateStyle.SYSTEM
        }
        set(value) = preferences.edit { putString(KEY_DATE_STYLE, value.name) }

    /** Ob beim ersten Start schon nach den Geschäften gefragt wurde. */
    var isStoreSetupDone: Boolean
        get() = preferences.getBoolean(KEY_STORE_SETUP_DONE, false)
        set(value) = preferences.edit { putBoolean(KEY_STORE_SETUP_DONE, value) }

    /** Alles ist an, bis es abgeschaltet wird. Das gilt auch für Saisons, die erst später dazukommen. */
    var seasonalDesigns: SeasonalDesigns
        get() = SeasonalDesigns(
            isEnabled = preferences.getBoolean(KEY_SEASONAL_DESIGNS, true),
            seasons = Season.entries.filter { preferences.getBoolean(it.key, true) }.toSet(),
        )
        set(value) = preferences.edit {
            putBoolean(KEY_SEASONAL_DESIGNS, value.isEnabled)
            Season.entries.forEach { putBoolean(it.key, it in value.seasons) }
        }

    private val Season.key get() = "season_${name.lowercase()}"

    private companion object {
        const val KEY_DATE_STYLE = "date_style"
        const val KEY_SEASONAL_DESIGNS = "seasonal_designs"
        const val KEY_STORE_SETUP_DONE = "store_setup_done"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
