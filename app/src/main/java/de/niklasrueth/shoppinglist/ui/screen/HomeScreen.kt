package de.niklasrueth.shoppinglist.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.Recipe
import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.model.groupByStoreOpenFirst
import de.niklasrueth.shoppinglist.model.mergeRecipe
import de.niklasrueth.shoppinglist.model.suggestionsFor
import de.niklasrueth.shoppinglist.ui.components.AddItemSection
import de.niklasrueth.shoppinglist.ui.components.DeleteConfirmation
import de.niklasrueth.shoppinglist.ui.components.EditableListTitle
import de.niklasrueth.shoppinglist.ui.components.expandingWidth
import de.niklasrueth.shoppinglist.ui.components.RecipeIcon
import de.niklasrueth.shoppinglist.ui.components.StoreCategoryCard
import de.niklasrueth.shoppinglist.ui.glass.glassBackdrop
import de.niklasrueth.shoppinglist.ui.glass.liquidGlass
import de.niklasrueth.shoppinglist.ui.glass.rememberGlassBackdrop
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

/** Was die Leiste oben gerade zeigt. */
private enum class TitleMode { SHOW, RENAME, CONFIRM_DELETE }

private const val TITLE_ANIMATION_MILLIS = 280

/** Breite der Glasfläche rechts oben: Archivieren und Plus, bei archivierten Listen nur Löschen. */
private val ActiveListActionsWidth = 104.dp
private val ArchivedListActionsWidth = 52.dp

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
    repository: ShoppingRepository? = null,
    recipes: List<Recipe> = emptyList(),
    onOpenRecipes: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val isPreview = LocalInspectionMode.current
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val allLists = remember { mutableStateListOf<ShoppingList>() }
    var activeListId by remember { mutableStateOf<String?>(null) }

    val shoppingItems = remember { mutableStateListOf<ShoppingItem>() }
    val storesList = remember { mutableStateListOf<Store>() }
    var newItemText by remember { mutableStateOf("") }
    var selectedStore by remember { mutableStateOf(StoreConfig.DEFAULT_STORE) }
    var titleMode by remember { mutableStateOf(TitleMode.SHOW) }
    // Zugeklappte Geschäfte, getrennt je Liste (Schlüssel: Listen-ID und Geschäft)
    var collapsedStores by rememberSaveable { mutableStateOf(setOf<String>()) }

    val currentList = allLists.find { it.id == activeListId }

    // Laden der Einkaufslisten & Geschäfte beim Start
    LaunchedEffect(Unit) {
        if (!isPreview && repository != null) {
            val lists = repository.getLists()
            allLists.clear()
            allLists.addAll(lists)

            val active = lists.find { !it.isArchived } ?: lists.firstOrNull()
            activeListId = active?.id

            if (active != null) {
                val items = repository.getItemsForList(active.id)
                shoppingItems.clear()
                shoppingItems.addAll(items)
            }

            val storesFromDb = repository.getStores()
            storesList.clear()
            storesList.addAll(storesFromDb)
        } else {
            val mockList = ShoppingList()
            allLists.clear()
            allLists.add(mockList)
            activeListId = mockList.id
            storesList.clear()
            storesList.addAll(StoreConfig.INITIAL_STORES)
        }
    }

    fun handleSelectList(targetList: ShoppingList) {
        activeListId = targetList.id
        coroutineScope.launch {
            drawerState.close()
            if (!isPreview && repository != null) {
                val items = repository.getItemsForList(targetList.id)
                shoppingItems.clear()
                shoppingItems.addAll(items)
            }
        }
    }

    // Erstellt eine weitere aktive Liste
    fun handleCreateNewActiveList() {
        coroutineScope.launch {
            val baseName = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
            var finalName = baseName
            var counter = 1
            while (allLists.any { it.name.equals(finalName, ignoreCase = true) }) {
                counter++
                finalName = "$baseName ($counter)"
            }

            if (!isPreview && repository != null) {
                val newList = repository.createActiveList(finalName)
                val updatedLists = repository.getLists()
                allLists.clear()
                allLists.addAll(updatedLists)
                activeListId = newList.id

                val items = repository.getItemsForList(newList.id)
                shoppingItems.clear()
                shoppingItems.addAll(items)
            } else {
                val newList = ShoppingList(name = finalName, isArchived = false)
                allLists.add(0, newList)
                activeListId = newList.id
                shoppingItems.clear()
            }
        }
    }

    // Archiviert die aktuelle Liste. Erstellt nur dann eine neue leere Liste, wenn keine aktive mehr existiert.
    fun handleArchiveList() {
        val targetList = currentList ?: return
        if (targetList.isArchived) return

        coroutineScope.launch {
            if (!isPreview && repository != null) {
                // Aktuelle Liste archivieren
                val archivedList = targetList.copy(isArchived = true)
                repository.updateList(archivedList)

                val updatedLists = repository.getLists()
                allLists.clear()
                allLists.addAll(updatedLists)

                val existingActiveList = allLists.find { !it.isArchived }

                if (existingActiveList != null) {
                    activeListId = existingActiveList.id
                    val items = repository.getItemsForList(existingActiveList.id)
                    shoppingItems.clear()
                    shoppingItems.addAll(items)
                } else {
                    val baseName = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                    var finalName = baseName
                    var counter = 1
                    while (allLists.any { it.name.equals(finalName, ignoreCase = true) }) {
                        counter++
                        finalName = "$baseName ($counter)"
                    }

                    val newList = repository.createActiveList(finalName)
                    val reloadedLists = repository.getLists()
                    allLists.clear()
                    allLists.addAll(reloadedLists)
                    activeListId = newList.id

                    val items = repository.getItemsForList(newList.id)
                    shoppingItems.clear()
                    shoppingItems.addAll(items)
                }
            } else {
                val index = allLists.indexOfFirst { it.id == targetList.id }
                if (index != -1) {
                    allLists[index] = targetList.copy(isArchived = true)
                }

                val existingActiveList = allLists.find { !it.isArchived }
                if (existingActiveList != null) {
                    activeListId = existingActiveList.id
                    shoppingItems.clear()
                } else {
                    val baseName = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                    val newList = ShoppingList(name = baseName, isArchived = false)
                    allLists.add(0, newList)
                    activeListId = newList.id
                    shoppingItems.clear()
                }
            }
        }
    }

    fun handleDeleteList() {
        val targetList = currentList ?: return
        coroutineScope.launch {
            if (!isPreview && repository != null) {
                repository.deleteList(targetList.id)
                val updatedLists = repository.getLists()
                allLists.clear()
                allLists.addAll(updatedLists)

                val nextList = allLists.find { !it.isArchived } ?: allLists.firstOrNull()
                if (nextList != null) {
                    activeListId = nextList.id
                    val items = repository.getItemsForList(nextList.id)
                    shoppingItems.clear()
                    shoppingItems.addAll(items)
                } else {
                    handleCreateNewActiveList()
                }
            } else {
                allLists.removeIf { it.id == targetList.id }
                val nextList = allLists.find { !it.isArchived } ?: allLists.firstOrNull()
                if (nextList != null) {
                    activeListId = nextList.id
                    shoppingItems.clear()
                } else {
                    handleCreateNewActiveList()
                }
            }
        }
    }

    fun handleRenameList(targetList: ShoppingList, newName: String) {
        val index = allLists.indexOfFirst { it.id == targetList.id }
        if (index == -1 || allLists[index].name == newName) return
        val updated = allLists[index].copy(name = newName)
        allLists[index] = updated
        coroutineScope.launch {
            repository?.updateList(updated)
        }
    }

    fun handleAddItem() {
        val targetListId = activeListId ?: return
        if (newItemText.isNotBlank() && currentList?.isArchived == false) {
            val storeName = selectedStore.ifBlank { StoreConfig.DEFAULT_STORE }.trim()
            val newItem = ShoppingItem(
                listId = targetListId,
                name = newItemText.trim(),
                store = storeName,
            )
            shoppingItems.add(newItem)
            // Neuer Eintrag soll sichtbar sein, auch wenn das Geschäft zugeklappt war
            collapsedStores = collapsedStores - "$targetListId|$storeName"
            newItemText = ""
            coroutineScope.launch {
                repository?.addItem(newItem)
            }
        }
    }

    /** Legt alle Zutaten des Rezepts beim gewählten Geschäft in die Liste. */
    fun handleAddRecipe(recipe: Recipe) {
        val targetListId = activeListId ?: return
        if (currentList?.isArchived != false) return
        val storeName = selectedStore.ifBlank { StoreConfig.DEFAULT_STORE }.trim()
        val merge = shoppingItems.mergeRecipe(recipe, targetListId, storeName)
        merge.updated.forEach { item ->
            shoppingItems[shoppingItems.indexOfFirst { it.id == item.id }] = item
        }
        shoppingItems.addAll(merge.added)
        collapsedStores = collapsedStores - "$targetListId|$storeName"
        newItemText = ""
        coroutineScope.launch {
            merge.updated.forEach { repository?.updateItem(it) }
            merge.added.forEach { repository?.addItem(it) }
        }
    }

    fun handleAddStore(newStoreName: String, colorHex: String) {
        val trimmed = newStoreName.trim()
        if (trimmed.isNotBlank() && storesList.none { it.name.equals(trimmed, ignoreCase = true) }) {
            val newStore = Store(name = trimmed, colorHex = colorHex)
            storesList.add(newStore)
            selectedStore = trimmed
            coroutineScope.launch {
                repository?.addStore(newStore)
            }
        } else if (trimmed.isNotBlank()) {
            selectedStore = trimmed
        }
    }

    fun handleDeleteStore(storeName: String) {
        storesList.removeIf { it.name.equals(storeName, ignoreCase = true) }
        if (selectedStore.equals(storeName, ignoreCase = true)) {
            selectedStore = storesList.firstOrNull()?.name ?: StoreConfig.DEFAULT_STORE
        }
        coroutineScope.launch {
            repository?.deleteStore(storeName)
        }
    }

    val activeLists = allLists.filter { !it.isArchived }.sortedByDescending { it.createdAt }
    val archivedLists = allLists.filter { it.isArchived }.sortedByDescending { it.createdAt }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = titleMode == TitleMode.SHOW,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
                Text(
                    text = "Einkaufslisten",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 24.dp, bottom = 12.dp),
                )

                LazyColumn(modifier = Modifier.weight(1f)) {
                    item { DrawerSectionTitle("Aktiv") }
                    if (activeLists.isEmpty()) {
                        item { DrawerHint("Keine aktiven Listen") }
                    }
                    items(items = activeLists, key = { list -> list.id }) { list ->
                        DrawerItem(
                            label = list.name,
                            icon = Icons.Default.ShoppingCart,
                            isSelected = list.id == activeListId,
                            onClick = { handleSelectList(list) },
                        )
                    }

                    item { DrawerSectionTitle("Archiv") }
                    if (archivedLists.isEmpty()) {
                        item { DrawerHint("Keine archivierten Listen") }
                    }
                    items(items = archivedLists, key = { list -> list.id }) { list ->
                        DrawerItem(
                            label = list.name,
                            icon = ArchiveIconVector,
                            isSelected = list.id == activeListId,
                            onClick = { handleSelectList(list) },
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                DrawerItem(
                    label = "Rezepte",
                    icon = RecipeIcon,
                    isSelected = false,
                    onClick = {
                        onOpenRecipes()
                        coroutineScope.launch { drawerState.close() }
                    },
                )
                DrawerItem(
                    label = "Einstellungen",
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
        val backdrop = rememberGlassBackdrop { listState.layoutInfo }
        val background = MaterialTheme.colorScheme.background
        val focusManager = LocalFocusManager.current
        val isTitleExpanded = titleMode != TitleMode.SHOW

        // Umbenennen speichert beim Fokusverlust, die Löschrückfrage wird nur geschlossen
        fun leaveTitleMode() {
            focusManager.clearFocus()
            titleMode = TitleMode.SHOW
        }

        val titleExpansion by animateFloatAsState(
            targetValue = if (isTitleExpanded) 1f else 0f,
            animationSpec = tween(TITLE_ANIMATION_MILLIS),
            label = "titleExpansion",
        )
        val density = LocalDensity.current
        var topBarHeight by remember { mutableStateOf(0.dp) }
        var bottomBarHeight by remember { mutableStateOf(0.dp) }
        val isArchived = currentList?.isArchived == true
        val listActionsWidth = if (isArchived) ArchivedListActionsWidth else ActiveListActionsWidth

        // Ohne Scaffold/Surface muss die helle Symbolfarbe selbst gesetzt werden
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Alles in dieser Box ist durch das Glas zu sehen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdrop(backdrop)
                        .background(background),
                ) {
                    if (shoppingItems.isEmpty()) {
                        Text(
                            text = if (isArchived) {
                                "Diese archivierte Einkaufsliste enthält keine Einträge."
                            } else {
                                "Noch nichts auf der Liste."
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
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = topBarHeight + 8.dp,
                                bottom = bottomBarHeight + 16.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                items = groupedItems.keys.toList(),
                                key = { storeName -> storeName },
                            ) { storeName ->
                                val itemsInStore = groupedItems[storeName] ?: emptyList()
                                val matchedStore = storesList.find { it.name.equals(storeName, ignoreCase = true) }
                                val storeColor = matchedStore?.color ?: Color(0xFF009688)
                                val collapseKey = "$activeListId|$storeName"
                                val isExpanded = collapseKey !in collapsedStores

                                StoreCategoryCard(
                                    storeName = storeName,
                                    storeColor = storeColor,
                                    items = itemsInStore,
                                    isReadOnly = isArchived,
                                    isExpanded = isExpanded,
                                    onToggleExpanded = {
                                        collapsedStores = if (isExpanded) collapsedStores + collapseKey else collapsedStores - collapseKey
                                    },
                                    onToggleChecked = { item ->
                                        val index = shoppingItems.indexOfFirst { it.id == item.id }
                                        if (index != -1) {
                                            val updatedItem = item.copy(isChecked = !item.isChecked)
                                            // Scrollposition halten, statt einer verschobenen Geschäftskarte zu folgen
                                            listState.requestScrollToItem(
                                                listState.firstVisibleItemIndex,
                                                listState.firstVisibleItemScrollOffset,
                                            )
                                            shoppingItems[index] = updatedItem
                                            coroutineScope.launch {
                                                repository?.updateItem(updatedItem)
                                            }
                                        }
                                    },
                                    onQuantityChange = { item, newQuantity ->
                                        if (newQuantity <= 0) {
                                            shoppingItems.removeIf { it.id == item.id }
                                            coroutineScope.launch {
                                                repository?.deleteItem(item.id)
                                            }
                                        } else {
                                            val index = shoppingItems.indexOfFirst { it.id == item.id }
                                            if (index != -1) {
                                                val updatedItem = item.copy(quantity = newQuantity)
                                                shoppingItems[index] = updatedItem
                                                coroutineScope.launch {
                                                    repository?.updateItem(updatedItem)
                                                }
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }

                    // Hält Uhrzeit und Statussymbole lesbar, wenn die Liste darunter scrollt
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    0f to background,
                                    0.6f to background.copy(alpha = 0.92f),
                                    1f to background.copy(alpha = 0f),
                                ),
                            )
                            .statusBarsPadding()
                            .height(20.dp),
                    )
                }

                // Tippen neben die Leiste beendet Umbenennen und Löschrückfrage
                if (isTitleExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) { detectTapGestures { leaveTitleMode() } },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { topBarHeight = with(density) { it.height.toDp() } }
                        .statusBarsPadding()
                        .padding(start = 12.dp, end = 12.dp, top = 8.dp),
                ) {
                    AnimatedVisibility(
                        visible = !isTitleExpanded,
                        enter = fadeIn(tween(TITLE_ANIMATION_MILLIS)),
                        exit = fadeOut(tween(TITLE_ANIMATION_MILLIS / 2)),
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .liquidGlass(backdrop, cornerRadius = 26.dp)
                                .size(width = listActionsWidth, height = 52.dp),
                        ) {
                            // Archivierte Listen lassen sich endgültig löschen, aktive archivieren
                            if (isArchived) {
                                IconButton(onClick = { titleMode = TitleMode.CONFIRM_DELETE }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Einkaufsliste endgültig löschen",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                            } else {
                                IconButton(onClick = { handleArchiveList() }) {
                                    Icon(
                                        imageVector = ArchiveIconVector,
                                        contentDescription = "Liste archivieren",
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                                IconButton(onClick = { handleCreateNewActiveList() }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Weitere aktive Einkaufsliste erstellen",
                                    )
                                }
                            }
                        }
                    }

                    // Liegt über den Aktionen und wächst beim Umbenennen über die ganze Breite
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .liquidGlass(backdrop, cornerRadius = 26.dp)
                            .expandingWidth(
                                isExpanded = isTitleExpanded,
                                progress = { titleExpansion },
                                reservedEnd = listActionsWidth + 8.dp,
                            )
                            .height(52.dp)
                            .padding(start = 4.dp, end = if (isTitleExpanded) 4.dp else 0.dp),
                    ) {
                        IconButton(
                            onClick = {
                                leaveTitleMode()
                                coroutineScope.launch { drawerState.open() }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menü öffnen",
                            )
                        }
                        if (titleMode == TitleMode.CONFIRM_DELETE) {
                            DeleteConfirmation(
                                confirmDescription = "Einkaufsliste löschen",
                                onCancel = { titleMode = TitleMode.SHOW },
                                onConfirm = {
                                    titleMode = TitleMode.SHOW
                                    handleDeleteList()
                                },
                            )
                        } else {
                            EditableListTitle(
                                name = currentList?.name ?: "Einkaufsliste",
                                isEditing = titleMode == TitleMode.RENAME && currentList != null,
                                onStartEditing = { if (currentList != null) titleMode = TitleMode.RENAME },
                                onFinishEditing = { newName ->
                                    titleMode = TitleMode.SHOW
                                    if (currentList != null && newName != null) {
                                        handleRenameList(currentList, newName)
                                    }
                                },
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .onSizeChanged { bottomBarHeight = with(density) { it.height.toDp() } }
                        .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
                ) {
                    // Eingabebereich nur anzeigen, wenn die Liste aktiv ist
                    if (currentList?.isArchived == false) {
                        AddItemSection(
                            newItemText = newItemText,
                            onNewItemTextChange = { newItemText = it },
                            selectedStore = selectedStore,
                            onStoreChange = { selectedStore = it },
                            onRemoveStore = { handleDeleteStore(it) },
                            stores = storesList,
                            onAddStore = { name, colorHex -> handleAddStore(name, colorHex) },
                            onAddItem = { handleAddItem() },
                            recipeSuggestions = recipes.suggestionsFor(newItemText),
                            onAddRecipe = { handleAddRecipe(it) },
                            modifier = Modifier
                                .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                                .liquidGlass(backdrop, cornerRadius = 32.dp),
                        )
                    }
                }
            }
        }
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
    EinkaufslisteTheme {
        HomeScreen()
    }
}
