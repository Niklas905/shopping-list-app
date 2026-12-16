package de.niklasrueth.shoppinglist.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale
import java.util.UUID

/** So stehen Datumsangaben in gespeicherten Namen, egal welche Schreibweise angezeigt wird. */
private val StoredDateFormatter =
    DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT)

/** Datum, bei mehreren Listen am selben Tag mit Nummer dahinter: "16.12.2026 (2)". */
private val DateNameRegex = Regex("""(\d{2}\.\d{2}\.\d{4})( \(\d+\))?""")

data class ShoppingList(
    val id: String = UUID.randomUUID().toString(),
    val name: String = LocalDate.now().format(StoredDateFormatter),
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
) {
    /** Der Name zum Anzeigen. Ist er ein Datum, erscheint es in der Schreibweise von [dateFormatter]. */
    fun title(dateFormatter: DateTimeFormatter): String {
        val (date, number) = DateNameRegex.matchEntire(name)?.destructured ?: return name
        return try {
            LocalDate.parse(date, StoredDateFormatter).format(dateFormatter) + number
        } catch (_: DateTimeParseException) {
            name
        }
    }
}

/** Neue Liste mit dem heutigen Datum als Namen, bei Bedarf durchnummeriert: "16.12.2026 (2)". */
fun List<ShoppingList>.nextList(): ShoppingList {
    val list = ShoppingList()
    val names = generateSequence(1) { it + 1 }.map { if (it == 1) list.name else "${list.name} ($it)" }
    return list.copy(name = names.first { name -> none { it.name.equals(name, ignoreCase = true) } })
}
