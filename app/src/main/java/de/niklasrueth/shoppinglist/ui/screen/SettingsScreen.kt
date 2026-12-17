package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.model.AppLanguage
import de.niklasrueth.shoppinglist.model.SeasonalDesigns
import de.niklasrueth.shoppinglist.model.ThemeMode
import de.niklasrueth.shoppinglist.ui.components.ChoiceRow
import de.niklasrueth.shoppinglist.ui.components.LinkRow
import de.niklasrueth.shoppinglist.ui.components.ListCard
import de.niklasrueth.shoppinglist.ui.components.NavigationRow
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.PageTitle
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.SwitchRow
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

private const val SOURCE_CODE_URL = "https://github.com/Niklas905/shopping-list-app"
private const val WEBSITE_URL = "https://niklasrueth.com"

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    seasonalDesigns: SeasonalDesigns,
    onSeasonalDesignsChange: (SeasonalDesigns) -> Unit,
    storeCount: Int,
    language: AppLanguage,
    dateExample: String,
    onOpenStores: () -> Unit,
    onOpenLanguages: () -> Unit,
    onOpenDateStyles: () -> Unit,
    onOpenSeasons: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    PageSurface {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 10.dp, bottom = 16.dp),
            ) {
                PageTitle(text = stringResource(R.string.settings), onBack = onBack)
            }

            SectionTitle(stringResource(R.string.shopping_list))
            ListCard {
                NavigationRow(
                    title = stringResource(R.string.stores),
                    value = if (storeCount == 0) stringResource(R.string.stores_count_none) else storeCount.toString(),
                    onClick = onOpenStores,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.language_and_region))
            ListCard {
                NavigationRow(
                    title = stringResource(R.string.language),
                    value = language.label ?: stringResource(R.string.language_system),
                    onClick = onOpenLanguages,
                )
                RowDivider()
                NavigationRow(
                    title = stringResource(R.string.date_format),
                    value = dateExample,
                    onClick = onOpenDateStyles,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.appearance))
            ListCard(modifier = Modifier.selectableGroup()) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    if (index > 0) RowDivider()
                    ChoiceRow(
                        title = stringResource(mode.label),
                        isSelected = mode == themeMode,
                        onClick = { onThemeModeChange(mode) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.seasonal_designs))
            ListCard {
                SwitchRow(
                    title = stringResource(R.string.seasonal_designs_enable),
                    description = stringResource(R.string.seasonal_designs_description),
                    isChecked = seasonalDesigns.isEnabled,
                    onCheckedChange = { onSeasonalDesignsChange(seasonalDesigns.copy(isEnabled = it)) },
                )
                AnimatedVisibility(visible = seasonalDesigns.isEnabled) {
                    Column {
                        RowDivider()
                        NavigationRow(
                            title = stringResource(R.string.designs),
                            value = if (seasonalDesigns.seasons.isEmpty()) {
                                stringResource(R.string.designs_count_none)
                            } else {
                                seasonalDesigns.seasons.size.toString()
                            },
                            onClick = onOpenSeasons,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.info))
            ListCard {
                LinkRow(title = stringResource(R.string.source_code), url = SOURCE_CODE_URL)
                RowDivider()
                LinkRow(title = stringResource(R.string.website), url = WEBSITE_URL)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
    )
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    EinkaufslisteTheme {
        SettingsScreen(
            themeMode = ThemeMode.SYSTEM,
            onThemeModeChange = {},
            seasonalDesigns = SeasonalDesigns(),
            onSeasonalDesignsChange = {},
            storeCount = 3,
            language = AppLanguage.SYSTEM,
            dateExample = "16.12.2026",
            onOpenStores = {},
            onOpenLanguages = {},
            onOpenDateStyles = {},
            onOpenSeasons = {},
            onBack = {},
        )
    }
}
