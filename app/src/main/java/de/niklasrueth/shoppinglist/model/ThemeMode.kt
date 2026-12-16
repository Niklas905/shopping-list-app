package de.niklasrueth.shoppinglist.model

import androidx.annotation.StringRes
import de.niklasrueth.shoppinglist.R

enum class ThemeMode(@param:StringRes val label: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark),
}
