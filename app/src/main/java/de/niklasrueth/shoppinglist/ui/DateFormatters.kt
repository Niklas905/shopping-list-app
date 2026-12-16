package de.niklasrueth.shoppinglist.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import de.niklasrueth.shoppinglist.model.DateStyle
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formatiert in der gewählten Schreibweise und folgt bei [DateStyle.SYSTEM] Sprache und Region des Geräts. */
@Composable
internal fun rememberDateFormatter(style: DateStyle): DateTimeFormatter {
    val locale = LocalConfiguration.current.locales[0]
    return remember(style, locale) {
        DateTimeFormatter.ofPattern(style.pattern ?: numericDatePattern(locale), locale)
    }
}

/** Reihenfolge und Trennzeichen der Region, immer mit zwei Stellen für Tag und Monat und vollem Jahr. */
private fun numericDatePattern(locale: Locale): String {
    // Manche Regionen zählen Jahre anders, die App rechnet überall gregorianisch
    val gregorian = Locale.Builder().setLocale(locale).setUnicodeLocaleKeyword("ca", "gregory").build()
    return DateFormat.getBestDateTimePattern(gregorian, "yyyyMMdd")
}
