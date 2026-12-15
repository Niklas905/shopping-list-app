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

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}
