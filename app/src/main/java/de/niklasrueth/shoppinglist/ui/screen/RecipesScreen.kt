package de.niklasrueth.shoppinglist.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.RecipeIngredient
import de.niklasrueth.shoppinglist.ui.components.AddButton
import de.niklasrueth.shoppinglist.ui.components.BackButton
import de.niklasrueth.shoppinglist.ui.components.DeleteButton
import de.niklasrueth.shoppinglist.ui.components.DeleteConfirmation
import de.niklasrueth.shoppinglist.ui.components.EditableListTitle
import de.niklasrueth.shoppinglist.ui.components.InputBox
import de.niklasrueth.shoppinglist.ui.components.InputRow
import de.niklasrueth.shoppinglist.ui.components.ListPage
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.components.PageTitle
import de.niklasrueth.shoppinglist.ui.components.QuantityStepper
import de.niklasrueth.shoppinglist.ui.components.RowDivider
import de.niklasrueth.shoppinglist.ui.components.ingredientCountText
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

private const val PAGE_ANIMATION_MILLIS = 280

/** Übersicht aller Zutatenlisten und, nach dem Antippen, die einzelne Liste mit ihren Zutaten. */
@Composable
fun RecipesScreen(
    recipes: List<Recipe>,
    onSave: (Recipe) -> Unit,
    onDelete: (Recipe) -> Unit,
    onBack: () -> Unit,
) {
    var openRecipeId by rememberSaveable { mutableStateOf<String?>(null) }
    // Eine gerade angelegte Zutatenliste soll sofort Zutaten annehmen
    var newRecipeId by remember { mutableStateOf<String?>(null) }

    PageSurface {
        AnimatedContent(
            targetState = recipes.find { it.id == openRecipeId },
            contentKey = { it?.id },
            transitionSpec = {
                val direction = if (targetState == null) -1 else 1
                val enter = slideInHorizontally(tween(PAGE_ANIMATION_MILLIS)) { direction * it / 5 } +
                    fadeIn(tween(PAGE_ANIMATION_MILLIS * 2 / 3, delayMillis = PAGE_ANIMATION_MILLIS / 3))
                val exit = slideOutHorizontally(tween(PAGE_ANIMATION_MILLIS)) { -direction * it / 5 } +
                    fadeOut(tween(PAGE_ANIMATION_MILLIS / 3))
                enter togetherWith exit
            },
            label = "recipePage",
            modifier = Modifier.safeDrawingPadding(),
        ) { recipe ->
            if (recipe == null) {
                RecipeOverview(
                    recipes = recipes,
                    onOpen = { openRecipeId = it.id },
                    onCreate = { name ->
                        // Gibt es den Namen schon, wird die vorhandene Zutatenliste geöffnet
                        val existing = recipes.find { it.name.equals(name, ignoreCase = true) }
                        val target = existing ?: Recipe(name = name).also(onSave)
                        newRecipeId = target.id
                        openRecipeId = target.id
                    },
                    onBack = onBack,
                )
            } else {
                RecipeEditor(
                    recipe = recipe,
                    focusIngredientField = recipe.id == newRecipeId,
                    onSave = onSave,
                    onDelete = {
                        openRecipeId = null
                        onDelete(recipe)
                    },
                    onBack = {
                        newRecipeId = null
                        openRecipeId = null
                    },
                )
            }
        }
    }
}

@Composable
private fun RecipeOverview(
    recipes: List<Recipe>,
    onOpen: (Recipe) -> Unit,
    onCreate: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    RecipePage(
        header = { PageTitle(text = stringResource(R.string.ingredient_lists), onBack = onBack) },
        itemCount = recipes.size,
        emptyText = stringResource(R.string.ingredient_lists_empty),
        inputPlaceholder = stringResource(R.string.ingredient_list_new),
        onSubmit = onCreate,
    ) {
        recipes.forEachIndexed { index, recipe ->
            if (index > 0) RowDivider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = stringResource(R.string.ingredient_list_open)) { onOpen(recipe) }
                    .heightIn(min = 54.dp)
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = ingredientCountText(recipe.ingredients.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RecipeEditor(
    recipe: Recipe,
    focusIngredientField: Boolean,
    onSave: (Recipe) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var isRenaming by remember { mutableStateOf(false) }
    var isConfirmingDelete by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    RecipePage(
        header = {
            BackButton(
                onClick = {
                    // Ein offenes Namensfeld speichert, wenn es den Fokus verliert
                    focusManager.clearFocus()
                    onBack()
                },
            )
            if (isConfirmingDelete) {
                DeleteConfirmation(
                    confirmDescription = stringResource(R.string.ingredient_list_delete),
                    onCancel = { isConfirmingDelete = false },
                    onConfirm = onDelete,
                )
            } else {
                EditableListTitle(
                    name = recipe.name,
                    isEditing = isRenaming,
                    onStartEditing = { isRenaming = true },
                    onFinishEditing = { newName ->
                        isRenaming = false
                        if (newName != null && newName != recipe.name) onSave(recipe.copy(name = newName))
                    },
                    modifier = Modifier.weight(1f),
                    fieldDescription = stringResource(R.string.ingredient_list_name),
                )
                if (!isRenaming) {
                    DeleteButton(
                        contentDescription = stringResource(R.string.ingredient_list_delete),
                        onClick = {
                            focusManager.clearFocus()
                            isConfirmingDelete = true
                        },
                    )
                }
            }
        },
        itemCount = recipe.ingredients.size,
        emptyText = stringResource(R.string.ingredients_empty),
        inputPlaceholder = stringResource(R.string.ingredient_new),
        focusInput = focusIngredientField,
        onSubmit = { name ->
            onSave(recipe.copy(ingredients = recipe.ingredients + RecipeIngredient(name = name)))
        },
    ) {
        recipe.ingredients.forEachIndexed { index, ingredient ->
            if (index > 0) RowDivider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .padding(start = 16.dp, end = 6.dp),
            ) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp),
                )
                QuantityStepper(
                    quantity = ingredient.quantity,
                    onQuantityChange = { newQuantity ->
                        // Wie in der Einkaufsliste: bei null verschwindet die Zeile
                        val ingredients = if (newQuantity <= 0) {
                            recipe.ingredients.filter { it.id != ingredient.id }
                        } else {
                            recipe.ingredients.map {
                                if (it.id == ingredient.id) it.copy(quantity = newQuantity) else it
                            }
                        }
                        onSave(recipe.copy(ingredients = ingredients))
                    },
                )
            }
        }
    }
}

/** Seite mit einem einfachen Textfeld zum Hinzufügen. */
@Composable
private fun RecipePage(
    header: @Composable RowScope.() -> Unit,
    itemCount: Int,
    emptyText: String,
    inputPlaceholder: String,
    onSubmit: (String) -> Unit,
    focusInput: Boolean = false,
    rows: @Composable ColumnScope.() -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var text by rememberSaveable { mutableStateOf("") }
    var submitCount by remember { mutableIntStateOf(0) }

    fun submit() {
        val value = text.trim()
        if (value.isEmpty()) return
        text = ""
        submitCount++
        onSubmit(value)
    }

    LaunchedEffect(focusInput) { if (focusInput) focusRequester.requestFocus() }

    ListPage(
        header = header,
        itemCount = itemCount,
        emptyText = emptyText,
        addedCount = submitCount,
        input = {
            InputBox {
                InputRow(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = inputPlaceholder,
                    onDone = { submit() },
                    fieldModifier = Modifier.focusRequester(focusRequester),
                    capitalization = KeyboardCapitalization.Sentences,
                ) {
                    AddButton(enabled = text.isNotBlank(), onClick = { submit() })
                }
            }
        },
        rows = rows,
    )
}

@Preview
@Composable
private fun RecipesScreenPreview() {
    EinkaufslisteTheme {
        RecipesScreen(
            recipes = listOf(Recipe(name = "Lasagne", ingredients = listOf(RecipeIngredient(name = "Hackfleisch")))),
            onSave = {},
            onDelete = {},
            onBack = {},
        )
    }
}
