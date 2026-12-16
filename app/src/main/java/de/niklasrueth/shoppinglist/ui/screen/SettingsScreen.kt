package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.SeasonalDesigns
import de.niklasrueth.shoppinglist.model.ThemeMode
import de.niklasrueth.shoppinglist.ui.components.ListCard
import de.niklasrueth.shoppinglist.ui.components.NavigationRow
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.PageTitle
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.SwitchRow
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    seasonalDesigns: SeasonalDesigns,
    onSeasonalDesignsChange: (SeasonalDesigns) -> Unit,
    storeCount: Int,
    onOpenStores: () -> Unit,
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
                PageTitle(text = "Einstellungen", onBack = onBack)
            }

            SectionTitle("Einkaufsliste")
            ListCard {
                NavigationRow(
                    title = "Geschäfte",
                    value = if (storeCount == 0) "Keine" else storeCount.toString(),
                    onClick = onOpenStores,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle("Darstellung")
            ListCard(modifier = Modifier.selectableGroup()) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    if (index > 0) RowDivider()
                    ThemeModeRow(
                        mode = mode,
                        isSelected = mode == themeMode,
                        onClick = { onThemeModeChange(mode) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle("Saisonale Designs")
            ListCard {
                SwitchRow(
                    title = "Aktivieren",
                    description = "Einkaufsliste passend zur Jahreszeit",
                    isChecked = seasonalDesigns.isEnabled,
                    onCheckedChange = { onSeasonalDesignsChange(seasonalDesigns.copy(isEnabled = it)) },
                )
                AnimatedVisibility(visible = seasonalDesigns.isEnabled) {
                    Column {
                        RowDivider()
                        NavigationRow(
                            title = "Designs",
                            value = if (seasonalDesigns.seasons.isEmpty()) "Keine" else seasonalDesigns.seasons.size.toString(),
                            onClick = onOpenSeasons,
                        )
                    }
                }
            }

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

@Composable
private fun ThemeModeRow(
    mode: ThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = mode.label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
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
            onOpenStores = {},
            onOpenSeasons = {},
            onBack = {},
        )
    }
}
