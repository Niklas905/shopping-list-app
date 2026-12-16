package de.niklasrueth.shoppinglist.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.R
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.DateStyle
import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.RecipeIngredient
import de.niklasrueth.shoppinglist.model.Season
import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.model.groupByStoreOpenFirst
import de.niklasrueth.shoppinglist.model.suggestionsFor
import de.niklasrueth.shoppinglist.ui.ListsState
import de.niklasrueth.shoppinglist.ui.WriteQueue
import de.niklasrueth.shoppinglist.ui.components.AddItemSection
import de.niklasrueth.shoppinglist.ui.components.DeleteButton
import de.niklasrueth.shoppinglist.ui.components.DeleteConfirmation
import de.niklasrueth.shoppinglist.ui.components.EditableListTitle
import de.niklasrueth.shoppinglist.ui.components.InputBox
import de.niklasrueth.shoppinglist.ui.components.InputBoxTopPadding
import de.niklasrueth.shoppinglist.ui.components.RecipeIcon
import de.niklasrueth.shoppinglist.ui.components.StoreCategoryCard
import de.niklasrueth.shoppinglist.ui.rememberDateFormatter
import de.niklasrueth.shoppinglist.ui.seasons.PrideMenuIcon
import de.niklasrueth.shoppinglist.ui.seasons.SeasonalBackground
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

/** Was die Leiste oben gerade zeigt. */
private enum class TitleMode { SHOW, RENAME, CONFIRM_DELETE }

private const val TITLE_ANIMATION_MILLIS = 280

private val ArchiveIconVector: ImageVector
    get() = ImageVector.Builder(
        name = "Archive",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20.54f, 5.23f)
            lineTo(19.15f, 3.55f)
            curveTo(18.88f, 3.21f, 18.47f, 3f, 18f, 3f)
            horizontalLineTo(6f)
            curveTo(5.53f, 3f, 5.12f, 3.21f, 4.84f, 3.55f)
            lineTo(3.46f, 5.23f)
            curveTo(3.17f, 5.58f, 3f, 6.02f, 3f, 6.5f)
            verticalLineTo(19f)
            curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
            horizontalLineTo(19f)
            curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
            verticalLineTo(6.5f)
            curveTo(21f, 6.02f, 20.83f, 5.58f, 20.54f, 5.23f)
            close()
            moveTo(5.12f, 5f)
            horizontalLineTo(18.87f)
            lineTo(19.5f, 5.76f)
            verticalLineTo(6f)
            horizontalLineTo(4.5f)
            verticalLineTo(5.76f)
            lineTo(5.12f, 5f)
            close()
            moveTo(12f, 17.5f)
            lineTo(7.5f, 13f)
            horizontalLineTo(10.5f)
            verticalLineTo(9f)
            horizontalLineTo(13.5f)
            verticalLineTo(13f)
            horizontalLineTo(16.5f)
            lineTo(12f, 17.5f)
            close()
        }
    }.build()

@Composable
fun HomeScreen(
    lists: ListsState,
    dateFormatter: DateTimeFormatter,
    recipes: List<Recipe> = emptyList(),
    stores: List<Store> = emptyList(),
    selectedStore: Store? = null,
    onSelectStore: (Store?) -> Unit = {},
    seasons: List<Season> = emptyList(),
    isCovered: Boolean = false,
    onOpenRecipes: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val currentList = lists.current
    val currentTitle = currentList?.title(dateFormatter)
    val shoppingItems = lists.items
    var newItemText by remember { mutableStateOf("") }
    var titleMode by remember { mutableStateOf(TitleMode.SHOW) }
    // Zugeklappte Geschäfte, getrennt je Liste (Schlüssel: Listen-ID und Geschäft)
    var collapsedStores by rememberSaveable { mutableStateOf(setOf<String>()) }

    fun handleSelectList(list: ShoppingList) {
        lists.open(list)
        coroutineScope.launch { drawerState.close() }
    }

    fun addToList(newItems: List<RecipeIngredient>) {
        val list = currentList ?: return
        val storeName = selectedStore?.name ?: StoreConfig.NO_STORE
        lists.addItems(newItems, storeName)
        // Neue Einträge sollen sichtbar sein, auch wenn das Geschäft zugeklappt war
        collapsedStores = collapsedStores - "${list.id}|$storeName"
        newItemText = ""
    }

    fun handleAddItem() {
        if (newItemText.isNotBlank()) addToList(listOf(RecipeIngredient(name = newItemText.trim())))
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = titleMode == TitleMode.SHOW,
        drawerContent = {
            // Mit drawerState schließt Zurück erst das Menü, statt die App zu verlassen
            ModalDrawerSheet(
                drawerState = drawerState,
                drawerContainerColor = MaterialTheme.colorScheme.surface,
            ) {
                Text(
                    text = stringResource(R.string.shopping_lists),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 24.dp, bottom = 12.dp),
                )

                LazyColumn(modifier = Modifier.weight(1f)) {
                    item { DrawerSectionTitle(stringResource(R.string.lists_active)) }
                    if (lists.activeLists.isEmpty()) {
                        item { DrawerHint(stringResource(R.string.lists_active_empty)) }
                    }
                    items(items = lists.activeLists, key = { list -> list.id }) { list ->
                        DrawerItem(
                            label = list.title(dateFormatter),
                            icon = Icons.Default.ShoppingCart,
                            isSelected = list.id == currentList?.id,
                            onClick = { handleSelectList(list) },
                        )
                    }

                    item { DrawerSectionTitle(stringResource(R.string.lists_archived)) }
                    if (lists.archivedLists.isEmpty()) {
                        item { DrawerHint(stringResource(R.string.lists_archived_empty)) }
                    }
                    items(items = lists.archivedLists, key = { list -> list.id }) { list ->
                        DrawerItem(
                            label = list.title(dateFormatter),
                            icon = ArchiveIconVector,
                            isSelected = list.id == currentList?.id,
                            onClick = { handleSelectList(list) },
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                DrawerItem(
                    label = stringResource(R.string.ingredient_lists),
                    icon = RecipeIcon,
                    isSelected = false,
                    onClick = {
                        onOpenRecipes()
                        coroutineScope.launch { drawerState.close() }
                    },
                )
                DrawerItem(
                    label = stringResource(R.string.settings),
                    icon = Icons.Default.Settings,
                    isSelected = false,
                    onClick = {
                        onOpenSettings()
                        coroutineScope.launch { drawerState.close() }
                    },
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        },
    ) {
        val listState = rememberLazyListState()
        val background = MaterialTheme.colorScheme.background
        val focusManager = LocalFocusManager.current
        val isTitleExpanded = titleMode != TitleMode.SHOW

        // Umbenennen speichert beim Fokusverlust, die Löschrückfrage wird nur geschlossen
        fun leaveTitleMode() {
            focusManager.clearFocus()
            titleMode = TitleMode.SHOW
        }

        val density = LocalDensity.current
        var topBarHeight by remember { mutableStateOf(0.dp) }
        var bottomBarHeight by remember { mutableStateOf(0.dp) }
        val isArchived = currentList?.isArchived == true

        // Ohne Scaffold/Surface muss die helle Symbolfarbe selbst gesetzt werden
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background),
            ) {
                // Liegt hinter allem, auch hinter Titel und Eingabe
                if (seasons.isNotEmpty()) {
                    SeasonalBackground(
                        seasons = seasons,
                        isMoving = !isCovered,
                        isGroundFree = shoppingItems.isEmpty() || !listState.canScrollForward,
                        // Bis an die Oberkante der Eingabebox, bei archivierten Listen bis an die Navigationsleiste
                        groundHeight = {
                            if (isArchived) bottomBarHeight else bottomBarHeight - InputFadeHeight - InputBoxTopPadding
                        },
                    )
                }

                if (shoppingItems.isEmpty()) {
                    Text(
                        text = if (isArchived) {
                            stringResource(R.string.list_archived_no_items)
                        } else {
                            stringResource(R.string.list_empty)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = topBarHeight, bottom = bottomBarHeight)
                            .padding(horizontal = 32.dp),
                    )
                } else {
                    val groupedItems = shoppingItems.groupByStoreOpenFirst()

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .fadeBehindBars(
                                topBar = { topBarHeight + 8.dp },
                                bottomBar = { if (isArchived) 0.dp else bottomBarHeight },
                            ),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = topBarHeight + 8.dp,
                            bottom = bottomBarHeight + 8.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = groupedItems.keys.toList(),
                            key = { storeName -> storeName },
                        ) { storeName ->
                            val itemsInStore = groupedItems[storeName] ?: emptyList()
                            val matchedStore = stores.find { it.name.equals(storeName, ignoreCase = true) }
                            val collapseKey = "${currentList?.id}|$storeName"
                            val isExpanded = collapseKey !in collapsedStores

                            StoreCategoryCard(
                                storeName = storeName.takeIf { it != StoreConfig.NO_STORE },
                                storeColor = matchedStore?.color,
                                items = itemsInStore,
                                isReadOnly = isArchived,
                                isExpanded = isExpanded,
                                onToggleExpanded = {
                                    collapsedStores = if (isExpanded) collapsedStores + collapseKey else collapsedStores - collapseKey
                                },
                                onToggleChecked = { item ->
                                    // Scrollposition halten, statt einer verschobenen Geschäftskarte zu folgen
                                    listState.requestScrollToItem(
                                        listState.firstVisibleItemIndex,
                                        listState.firstVisibleItemScrollOffset,
                                    )
                                    lists.updateItem(item.copy(isChecked = !item.isChecked))
                                },
                                onQuantityChange = { item, newQuantity ->
                                    if (newQuantity <= 0) {
                                        lists.deleteItem(item)
                                    } else {
                                        lists.updateItem(item.copy(quantity = newQuantity))
                                    }
                                },
                            )
                        }
                    }
                }

                // Tippen neben die Leiste beendet Umbenennen und Löschrückfrage
                if (isTitleExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) { detectTapGestures { leaveTitleMode() } },
                    )
                }

                // Gleicher Aufbau wie die Kopfzeile von Zutatenlisten und Einstellungen
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { topBarHeight = with(density) { it.height.toDp() } }
                        // Verdeckte Einträge hinter der Leiste sollen nicht auf Tippen reagieren
                        .pointerInput(Unit) { detectTapGestures { leaveTitleMode() } }
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
                        .height(48.dp),
                ) {
                    IconButton(
                        onClick = {
                            leaveTitleMode()
                            coroutineScope.launch { drawerState.open() }
                        },
                    ) {
                        if (Season.PRIDE in seasons) {
                            PrideMenuIcon(contentDescription = stringResource(R.string.menu_open), isMoving = !isCovered)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(R.string.menu_open),
                            )
                        }
                    }
                    if (titleMode == TitleMode.CONFIRM_DELETE) {
                        DeleteConfirmation(
                            confirmDescription = stringResource(R.string.list_delete),
                            onCancel = { titleMode = TitleMode.SHOW },
                            onConfirm = {
                                titleMode = TitleMode.SHOW
                                lists.deleteCurrent()
                            },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        EditableListTitle(
                            name = currentTitle ?: stringResource(R.string.shopping_list),
                            isEditing = titleMode == TitleMode.RENAME && currentList != null,
                            onStartEditing = { if (currentList != null) titleMode = TitleMode.RENAME },
                            onFinishEditing = { newName ->
                                titleMode = TitleMode.SHOW
                                if (currentList != null && newName != null && newName != currentTitle) {
                                    lists.rename(currentList, newName)
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Macht beim Umbenennen und Löschen Platz, der Titel wächst in die Lücke
                    AnimatedVisibility(
                        visible = !isTitleExpanded,
                        enter = expandHorizontally(tween(TITLE_ANIMATION_MILLIS)) +
                            fadeIn(tween(TITLE_ANIMATION_MILLIS)),
                        exit = shrinkHorizontally(tween(TITLE_ANIMATION_MILLIS)) +
                            fadeOut(tween(TITLE_ANIMATION_MILLIS / 2)),
                    ) {
                        Row {
                            // Archivierte Listen lassen sich endgültig löschen, aktive archivieren
                            if (isArchived) {
                                DeleteButton(
                                    contentDescription = stringResource(R.string.list_delete_permanently),
                                    onClick = { titleMode = TitleMode.CONFIRM_DELETE },
                                )
                            } else {
                                IconButton(onClick = { lists.archiveCurrent() }) {
                                    Icon(
                                        imageVector = ArchiveIconVector,
                                        contentDescription = stringResource(R.string.list_archive),
                                    )
                                }
                                IconButton(onClick = { lists.create() }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = stringResource(R.string.list_create),
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .onSizeChanged { bottomBarHeight = with(density) { it.height.toDp() } }
                        .then(if (isArchived) Modifier else Modifier.inputArea())
                        .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
                ) {
                    // Eingabebereich nur anzeigen, wenn die Liste aktiv ist
                    if (currentList?.isArchived == false) {
                        InputBox {
                            AddItemSection(
                                newItemText = newItemText,
                                onNewItemTextChange = { newItemText = it },
                                stores = stores,
                                selectedStore = selectedStore,
                                onStoreChange = onSelectStore,
                                onAddItem = { handleAddItem() },
                                recipeSuggestions = recipes.suggestionsFor(newItemText),
                                onAddRecipe = { addToList(it.ingredients) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private val InputFadeHeight = 16.dp

/** Platz zum Auslaufen der Liste über der Eingabe. Fängt auch Tippen auf verdeckte Einträge ab. */
private fun Modifier.inputArea(): Modifier = this
    .pointerInput(Unit) { detectTapGestures {} }
    .padding(top = InputFadeHeight)

/**
 * Lässt die Liste unter den Leisten oben und unten weich verschwinden, damit Titel und Uhrzeit lesbar bleiben.
 * Blendet die Liste selbst aus, statt sie zu übermalen, damit der Hintergrund sichtbar bleibt.
 */
private fun Modifier.fadeBehindBars(topBar: () -> Dp, bottomBar: () -> Dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val top = topBar().toPx()
        drawRect(
            brush = Brush.verticalGradient(0.88f to Color.Transparent, 1f to Color.Black, endY = top),
            blendMode = BlendMode.DstIn,
        )
        val bottom = bottomBar().toPx()
        if (bottom > 0f) {
            val start = size.height - bottom
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Black, Color.Transparent),
                    startY = start,
                    endY = start + InputFadeHeight.toPx(),
                ),
                blendMode = BlendMode.DstIn,
            )
        }
    }

@Composable
private fun DrawerSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun DrawerHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.outline,
        modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
    )
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = { Text(label) },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val repository = ShoppingRepository(LocalContext.current)
    val scope = rememberCoroutineScope()
    EinkaufslisteTheme {
        HomeScreen(
            lists = remember { ListsState(repository, WriteQueue(scope)) },
            dateFormatter = rememberDateFormatter(DateStyle.SYSTEM),
        )
    }
}
