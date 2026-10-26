package de.niklasrueth.shoppinglist.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.config.StoreConfig
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.ShoppingItem
import de.niklasrueth.shoppinglist.model.ShoppingList
import de.niklasrueth.shoppinglist.model.Store
import de.niklasrueth.shoppinglist.ui.components.AddItemSection
import de.niklasrueth.shoppinglist.ui.components.AddStoreDialog
import de.niklasrueth.shoppinglist.ui.components.DeleteListDialog
import de.niklasrueth.shoppinglist.ui.components.DeleteStoreDialog
import de.niklasrueth.shoppinglist.ui.components.RenameListDialog
import de.niklasrueth.shoppinglist.ui.components.StoreCategoryCard
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val repository = remember(context) { if (!isPreview) ShoppingRepository(context) else null }
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val allLists = remember { mutableStateListOf<ShoppingList>() }
    var activeListId by remember { mutableStateOf<String?>(null) }

    val shoppingItems = remember { mutableStateListOf<ShoppingItem>() }
    val storesList = remember { mutableStateListOf<Store>() }
    var newItemText by remember { mutableStateOf("") }
    var selectedStore by remember { mutableStateOf(StoreConfig.DEFAULT_STORE) }
    var showAddStoreDialog by remember { mutableStateOf(false) }
    var showRenameListDialog by remember { mutableStateOf(false) }
    var showDeleteListDialog by remember { mutableStateOf(false) }
    var storeToDelete by remember { mutableStateOf<String?>(null) }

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
            showDeleteListDialog = false
        }
    }

    fun handleRenameList(newName: String) {
        val targetList = currentList ?: return
        val updated = targetList.copy(name = newName.trim())
        val index = allLists.indexOfFirst { it.id == targetList.id }
        if (index != -1) {
            allLists[index] = updated
            coroutineScope.launch {
                repository?.updateList(updated)
            }
        }
        showRenameListDialog = false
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
            newItemText = ""
            coroutineScope.launch {
                repository?.addItem(newItem)
            }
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
        showAddStoreDialog = false
    }

    fun handleDeleteStore(storeName: String) {
        storesList.removeIf { it.name.equals(storeName, ignoreCase = true) }
        if (selectedStore.equals(storeName, ignoreCase = true)) {
            selectedStore = storesList.firstOrNull()?.name ?: StoreConfig.DEFAULT_STORE
        }
        storeToDelete = null
        coroutineScope.launch {
            repository?.deleteStore(storeName)
        }
    }

    if (showAddStoreDialog) {
        AddStoreDialog(
            onDismiss = { showAddStoreDialog = false },
            onConfirm = { name, colorHex -> handleAddStore(name, colorHex) },
        )
    }

    if (showRenameListDialog && currentList != null) {
        RenameListDialog(
            currentName = currentList.name,
            onDismiss = { showRenameListDialog = false },
            onConfirm = { handleRenameList(it) },
        )
    }

    if (showDeleteListDialog && currentList != null) {
        DeleteListDialog(
            listName = currentList.name,
            onDismiss = { showDeleteListDialog = false },
            onConfirm = { handleDeleteList() },
        )
    }

    storeToDelete?.let { targetStore ->
        DeleteStoreDialog(
            storeName = targetStore,
            onDismiss = { storeToDelete = null },
            onConfirm = { handleDeleteStore(targetStore) },
        )
    }

    val activeLists = allLists.filter { !it.isArchived }.sortedByDescending { it.createdAt }
    val archivedLists = allLists.filter { it.isArchived }.sortedByDescending { it.createdAt }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Einkaufslisten",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp),
                )
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn {
                    // Sektion 1: Aktive Einkaufslisten
                    item {
                        Text(
                            text = "AKTIVE EINKAUFSLISTEN",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }

                    if (activeLists.isEmpty()) {
                        item {
                            Text(
                                text = "Keine aktiven Listen",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                        }
                    } else {
                        items(
                            items = activeLists,
                            key = { list -> list.id },
                        ) { list ->
                            val isSelected = list.id == activeListId
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = list.name,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = null,
                                    )
                                },
                                selected = isSelected,
                                onClick = { handleSelectList(list) },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                            )
                        }
                    }

                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    }

                    // Sektion 2: Archivierte Einkaufslisten
                    item {
                        Text(
                            text = "ARCHIVIERTE EINKAUFSLISTEN",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.outline,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }

                    if (archivedLists.isEmpty()) {
                        item {
                            Text(
                                text = "Keine archivierten Listen",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                        }
                    } else {
                        items(
                            items = archivedLists,
                            key = { list -> list.id },
                        ) { list ->
                            val isSelected = list.id == activeListId
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = list.name,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                    )
                                },
                                selected = isSelected,
                                onClick = { handleSelectList(list) },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                            )
                        }
                    }
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(currentList?.name ?: "Einkaufsliste")
                    },
                    navigationIcon = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menü öffnen",
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showRenameListDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Einkaufsliste umbenennen",
                            )
                        }
                        // Wenn eine archivierte Liste offen ist -> Mülleimer zum endgültigen Löschen anzeigen
                        // Wenn eine aktive Liste offen ist -> Archiv-Knopf anzeigen
                        if (currentList?.isArchived == true) {
                            IconButton(onClick = { showDeleteListDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Einkaufsliste endgültig löschen",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        } else {
                            IconButton(onClick = { handleArchiveList() }) {
                                Icon(
                                    imageVector = ArchiveIconVector,
                                    contentDescription = "Liste archivieren",
                                )
                            }
                        }
                        // Plus-Knopf: Erstellt eine weitere aktive Liste
                        IconButton(onClick = { handleCreateNewActiveList() }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Weitere aktive Einkaufsliste erstellen",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            },
            modifier = Modifier.fillMaxSize(),
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
            ) {
                // Eingabebereich nur anzeigen, wenn die Liste aktiv ist
                if (currentList?.isArchived == false) {
                    AddItemSection(
                        newItemText = newItemText,
                        onNewItemTextChange = { newItemText = it },
                        selectedStore = selectedStore,
                        onStoreChange = { selectedStore = it },
                        onStoreLongClick = { storeToDelete = it },
                        stores = storesList,
                        onOpenAddStoreDialog = { showAddStoreDialog = true },
                        onAddItem = { handleAddItem() },
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Einkaufsliste nach Geschäften ("Große Bubbles") und Einträgen ("Individuelle Bubbles") gruppiert
                if (shoppingItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (currentList?.isArchived == true) {
                                "Diese archivierte Einkaufsliste enthält keine Einträge."
                            } else {
                                "Deine Einkaufsliste ist leer.\nFüge oben einen Eintrag hinzu!"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    val groupedItems = shoppingItems.groupBy { it.store }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = groupedItems.keys.toList(),
                            key = { storeName -> storeName },
                        ) { storeName ->
                            val itemsInStore = groupedItems[storeName] ?: emptyList()
                            val matchedStore = storesList.find { it.name.equals(storeName, ignoreCase = true) }
                            val storeColor = matchedStore?.color ?: Color(0xFF009688)

                            StoreCategoryCard(
                                storeName = storeName,
                                storeColor = storeColor,
                                items = itemsInStore,
                                isReadOnly = currentList?.isArchived == true,
                                onToggleChecked = { item ->
                                    val index = shoppingItems.indexOfFirst { it.id == item.id }
                                    if (index != -1) {
                                        val updatedItem = item.copy(isChecked = !item.isChecked)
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
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    EinkaufslisteTheme {
        HomeScreen()
    }
}
