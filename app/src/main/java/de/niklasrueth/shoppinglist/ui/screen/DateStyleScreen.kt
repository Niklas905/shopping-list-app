package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.model.DateStyle
import de.niklasrueth.shoppinglist.ui.components.ChoiceRow
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.PageTitle
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.rememberDateFormatter
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme
import java.time.LocalDate

/** Schreibweise für Datumsangaben wählen, jede mit dem heutigen Tag als Beispiel. */
@Composable
fun DateStyleScreen(
    selected: DateStyle,
    today: LocalDate,
    onSelect: (DateStyle) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    PageSurface {
        ListPage(
            header = { PageTitle(text = stringResource(R.string.date_format), onBack = onBack) },
            itemCount = DateStyle.entries.size,
            modifier = Modifier
                .safeDrawingPadding()
                .selectableGroup(),
        ) {
            DateStyle.entries.forEachIndexed { index, style ->
                if (index > 0) RowDivider()
                ChoiceRow(
                    title = today.format(rememberDateFormatter(style)),
                    description = stringResource(style.description),
                    isSelected = style == selected,
                    onClick = { onSelect(style) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun DateStyleScreenPreview() {
    EinkaufslisteTheme {
        DateStyleScreen(selected = DateStyle.SYSTEM, today = LocalDate.of(2026, 12, 16), onSelect = {}, onBack = {})
    }
}
