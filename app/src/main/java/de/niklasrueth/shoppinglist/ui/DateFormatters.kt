package de.niklasrueth.shoppinglist.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import de.niklasrueth.shoppinglist.data.LanguageRepository
import de.niklasrueth.shoppinglist.model.DateStyle
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formatiert in der gewählten Schreibweise und folgt bei [DateStyle.SYSTEM] der Region des Geräts, auch wenn die App eine andere Sprache hat. */
@Composable
internal fun rememberDateFormatter(style: DateStyle): DateTimeFormatter {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = remember(configuration) { LanguageRepository(context).deviceLocale }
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
