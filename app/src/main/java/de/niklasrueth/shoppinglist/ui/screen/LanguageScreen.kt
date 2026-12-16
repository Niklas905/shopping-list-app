package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.model.AppLanguage
import de.niklasrueth.shoppinglist.ui.components.ChoiceRow
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.PageTitle
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

/** Sprache der App wählen. */
@Composable
fun LanguageScreen(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    PageSurface {
        ListPage(
            header = { PageTitle(text = stringResource(R.string.language), onBack = onBack) },
            itemCount = AppLanguage.entries.size,
            modifier = Modifier
                .safeDrawingPadding()
                .selectableGroup(),
        ) {
            AppLanguage.entries.forEachIndexed { index, language ->
                if (index > 0) RowDivider()
                ChoiceRow(
                    title = language.label ?: stringResource(R.string.language_system),
                    isSelected = language == selected,
                    onClick = { onSelect(language) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun LanguageScreenPreview() {
    EinkaufslisteTheme {
        LanguageScreen(selected = AppLanguage.SYSTEM, onSelect = {}, onBack = {})
    }
}
