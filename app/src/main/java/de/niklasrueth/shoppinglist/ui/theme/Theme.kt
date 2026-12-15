package de.niklasrueth.shoppinglist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Chalk,
    onPrimary = Ink,
    primaryContainer = InkSelected,
    onPrimaryContainer = Chalk,
    secondary = ChalkMuted,
    onSecondary = Ink,
    secondaryContainer = InkSelected,
    onSecondaryContainer = Chalk,
    tertiary = ChalkMuted,
    onTertiary = Ink,
    background = Ink,
    onBackground = Chalk,
    surface = InkRaised,
    onSurface = Chalk,
    surfaceVariant = InkOverlay,
    onSurfaceVariant = ChalkMuted,
    surfaceTint = InkRaised,
    surfaceContainerLowest = Ink,
    surfaceContainerLow = InkRaised,
    surfaceContainer = InkRaised,
    surfaceContainerHigh = InkOverlay,
    surfaceContainerHighest = InkSelected,
    outline = ChalkFaint,
    outlineVariant = Hairline,
    error = Brick,
    onError = Ink,
)

private val LightColors = lightColorScheme(
    primary = Graphite,
    onPrimary = PaperRaised,
    primaryContainer = PaperSelected,
    onPrimaryContainer = Graphite,
    secondary = GraphiteMuted,
    onSecondary = PaperRaised,
    secondaryContainer = PaperSelected,
    onSecondaryContainer = Graphite,
    tertiary = GraphiteMuted,
    onTertiary = PaperRaised,
    background = Paper,
    onBackground = Graphite,
    surface = PaperRaised,
    onSurface = Graphite,
    surfaceVariant = PaperOverlay,
    onSurfaceVariant = GraphiteMuted,
    surfaceTint = PaperRaised,
    surfaceContainerLowest = PaperRaised,
    surfaceContainerLow = PaperRaised,
    surfaceContainer = PaperRaised,
    surfaceContainerHigh = PaperOverlay,
    surfaceContainerHighest = PaperSelected,
    outline = GraphiteFaint,
    outlineVariant = HairlineLight,
    error = BrickDark,
    onError = PaperRaised,
)

@Composable
fun EinkaufslisteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
