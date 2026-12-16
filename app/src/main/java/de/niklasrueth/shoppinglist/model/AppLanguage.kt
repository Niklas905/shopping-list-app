package de.niklasrueth.shoppinglist.model

/**
 * Sprachen, in die die App übersetzt ist. Jede heißt so wie in ihr selbst, damit man sie immer wiederfindet.
 *
 * @param tag Sprachcode, oder null für die Sprache des Geräts. Ist die nicht dabei, erscheint Englisch.
 */
enum class AppLanguage(val tag: String?, val label: String?) {
    SYSTEM(null, null),
    ENGLISH("en", "English"),
    GERMAN("de", "Deutsch"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    NORWEGIAN("nb", "Norsk"),
    POLISH("pl", "Polski"),
}
