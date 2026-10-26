package de.niklasrueth.shoppinglist.model

import androidx.compose.ui.graphics.Color

data class Store(
    val name: String,
    val colorHex: String = "#009688",
) {
    val color: Color
        get() = try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (e: Exception) {
            Color(0xFF009688)
        }
}
