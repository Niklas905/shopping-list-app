package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.model.Recipe

/** Messer und Gabel, das Zeichen für Zutatenlisten. */
internal val RecipeIcon: ImageVector = ImageVector.Builder(
    name = "Recipe",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = addPathNodes(
        "M11 9H9V2H7v7H5V2H3v7c0 2.12 1.66 3.84 3.75 3.97V22h2.5v-9.03C11.34 12.84 13 11.12 13 9V2h-2v7z" +
            "M16 6v8h2.5v8H21V2c-2.76 0-5 2.24-5 4z",
    ),
    fill = SolidColor(Color.Black),
).build()

@Composable
internal fun ingredientCountText(count: Int): String =
    if (count == 0) {
        stringResource(R.string.ingredients_none)
    } else {
        pluralStringResource(R.plurals.ingredient_count, count, count)
    }

/** Passende Zutatenlisten zum eingetippten Text. Antippen legt alle Zutaten in die Einkaufsliste. */
@Composable
internal fun RecipeSuggestions(
    recipes: List<Recipe>,
    onSelect: (Recipe) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        recipes.forEach { recipe ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = stringResource(R.string.ingredients_add)) { onSelect(recipe) }
                    .heightIn(min = 50.dp)
                    .padding(horizontal = 24.dp),
            ) {
                Icon(
                    imageVector = RecipeIcon,
                    contentDescription = stringResource(R.string.ingredient_list),
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = ingredientCountText(recipe.ingredients.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(
            thickness = 0.5.dp,
            color = colors.onSurface.copy(alpha = 0.12f),
            modifier = Modifier.padding(horizontal = 24.dp),
        )
    }
}
