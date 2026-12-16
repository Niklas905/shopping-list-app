package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.model.Season
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.PageTitle
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.SwitchRow
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

/** Die einzelnen saisonalen Designs ein- und ausschalten. */
@Composable
fun SeasonsScreen(
    seasons: Set<Season>,
    onSeasonsChange: (Set<Season>) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    PageSurface {
        ListPage(
            header = { PageTitle(text = stringResource(R.string.seasonal_designs), onBack = onBack) },
            itemCount = Season.entries.size,
            modifier = Modifier.safeDrawingPadding(),
        ) {
            Season.entries.forEachIndexed { index, season ->
                if (index > 0) RowDivider()
                SwitchRow(
                    title = stringResource(season.label),
                    description = stringResource(season.description),
                    isChecked = season in seasons,
                    onCheckedChange = { isOn -> onSeasonsChange(if (isOn) seasons + season else seasons - season) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun SeasonsScreenPreview() {
    EinkaufslisteTheme {
        SeasonsScreen(seasons = setOf(Season.WINTER), onSeasonsChange = {}, onBack = {})
    }
}
