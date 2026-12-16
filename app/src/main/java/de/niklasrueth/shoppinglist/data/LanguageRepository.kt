package de.niklasrueth.shoppinglist.data

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import de.niklasrueth.shoppinglist.model.AppLanguage
import java.util.Locale

/**
 * Sprache der App. Ab Android 13 verwaltet sie das System, dort steht sie auch in den Android-Einstellungen.
 * Auf älteren Geräten merkt die App sie sich selbst.
 */
class LanguageRepository(private val context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    val language: AppLanguage
        get() {
            val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
                if (locales.isEmpty) null else locales[0].language
            } else {
                preferences.getString(KEY_LANGUAGE, null)
            }
            return AppLanguage.entries.find { it.tag == tag } ?: AppLanguage.SYSTEM
        }

    fun setLanguage(language: AppLanguage, activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                language.tag?.let { LocaleList.forLanguageTags(it) } ?: LocaleList.getEmptyLocaleList()
        } else {
            preferences.edit { putString(KEY_LANGUAGE, language.tag) }
            activity.recreate()
        }
    }

    /** Gewählte Sprache für Geräte vor Android 13, oder null, wenn nichts zu ändern ist. */
    fun overrideConfiguration(): Configuration? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return null
        val tag = language.tag ?: return null
        return Configuration().apply { setLocale(Locale.forLanguageTag(tag)) }
    }

    /** Sprache und Region des Geräts, unabhängig von der Sprache der App. */
    val deviceLocale: Locale
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).systemLocales[0]
        } else {
            Resources.getSystem().configuration.locales[0]
        }

    private companion object {
        const val KEY_LANGUAGE = "language"
    }
}
