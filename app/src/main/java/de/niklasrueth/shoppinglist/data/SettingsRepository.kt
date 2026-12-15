package de.niklasrueth.shoppinglist.data

import android.content.Context
import androidx.core.content.edit
import de.niklasrueth.shoppinglist.model.ThemeMode

class SettingsRepository(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() {
            val saved = preferences.getString(KEY_THEME_MODE, null)
            return ThemeMode.entries.find { it.name == saved } ?: ThemeMode.DARK
        }
        set(value) = preferences.edit { putString(KEY_THEME_MODE, value.name) }

    /** Ob beim ersten Start schon nach den Geschäften gefragt wurde. */
    var isStoreSetupDone: Boolean
        get() = preferences.getBoolean(KEY_STORE_SETUP_DONE, false)
        set(value) = preferences.edit { putBoolean(KEY_STORE_SETUP_DONE, value) }

    private companion object {
        const val KEY_STORE_SETUP_DONE = "store_setup_done"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
