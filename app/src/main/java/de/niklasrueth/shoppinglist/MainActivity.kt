package de.niklasrueth.shoppinglist

import android.app.UiModeManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import de.niklasrueth.shoppinglist.data.SettingsRepository
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.ThemeMode
import de.niklasrueth.shoppinglist.ui.RecipesState
import de.niklasrueth.shoppinglist.ui.StoresState
import de.niklasrueth.shoppinglist.ui.screen.HomeScreen
import de.niklasrueth.shoppinglist.ui.screen.RecipesScreen
import de.niklasrueth.shoppinglist.ui.screen.SettingsScreen
import de.niklasrueth.shoppinglist.ui.screen.StoreSetupScreen
import de.niklasrueth.shoppinglist.ui.screen.StoresScreen
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

/** Stand der Frage nach den Geschäften beim ersten Start. */
private enum class StoreSetup { CHECKING, ASKING, DONE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = SettingsRepository(this)
        // Eine gemeinsame Datenbankverbindung für Einkaufsliste und Rezepte
        val repository = ShoppingRepository(this)
        val recipesState = RecipesState(repository, lifecycleScope)
        val storesState = StoresState(repository, lifecycleScope)

        setContent {
            var themeMode by remember { mutableStateOf(settings.themeMode) }
            var showSettings by rememberSaveable { mutableStateOf(false) }
            var showRecipes by rememberSaveable { mutableStateOf(false) }
            var showStores by rememberSaveable { mutableStateOf(false) }
            var storeSetup by remember {
                mutableStateOf(if (settings.isStoreSetupDone) StoreSetup.DONE else StoreSetup.CHECKING)
            }
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(Unit) { recipesState.load() }
            LaunchedEffect(Unit) {
                storesState.load()
                if (storeSetup == StoreSetup.CHECKING) {
                    // Wer schon Geschäfte hat, kennt die App und wird nicht mehr gefragt
                    val isFirstStart = storesState.stores.isEmpty()
                    if (!isFirstStart) settings.isStoreSetupDone = true
                    storeSetup = if (isFirstStart) StoreSetup.ASKING else StoreSetup.DONE
                }
            }
            LaunchedEffect(themeMode) { applyNightMode(themeMode) }
            LaunchedEffect(isDark) { applySystemBarStyle(isDark) }

            EinkaufslisteTheme(darkTheme = isDark) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // HomeScreen bleibt darunter bestehen, damit sein Zustand nicht verloren geht
                    HomeScreen(
                        repository = repository,
                        recipes = recipesState.recipes,
                        stores = storesState.stores,
                        selectedStore = storesState.selected,
                        onSelectStore = { storesState.select(it) },
                        itemsVersion = storesState.itemsVersion,
                        onOpenRecipes = { showRecipes = true },
                        onOpenSettings = { showSettings = true },
                    )
                    AnimatedVisibility(
                        visible = showRecipes,
                        enter = slideInHorizontally { it / 4 } + fadeIn(),
                        exit = slideOutHorizontally { it / 4 } + fadeOut(),
                    ) {
                        RecipesScreen(
                            recipes = recipesState.recipes,
                            onSave = { recipesState.save(it) },
                            onDelete = { recipesState.delete(it) },
                            onBack = { showRecipes = false },
                        )
                    }
                    AnimatedVisibility(
                        visible = showSettings,
                        enter = slideInHorizontally { it / 4 } + fadeIn(),
                        exit = slideOutHorizontally { it / 4 } + fadeOut(),
                    ) {
                        SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = {
                                themeMode = it
                                settings.themeMode = it
                            },
                            storeCount = storesState.stores.size,
                            onOpenStores = { showStores = true },
                            onBack = { showSettings = false },
                        )
                    }
                    AnimatedVisibility(
                        visible = showStores,
                        enter = slideInHorizontally { it / 4 } + fadeIn(),
                        exit = slideOutHorizontally { it / 4 } + fadeOut(),
                    ) {
                        StoresScreen(
                            stores = storesState.stores,
                            onAdd = { storesState.add(it) },
                            onUpdate = { old, new -> storesState.update(old, new) },
                            onDelete = { storesState.delete(it) },
                            onBack = { showStores = false },
                        )
                    }

                    // Verdeckt die Einkaufsliste, bis klar ist, ob gefragt werden muss
                    if (storeSetup == StoreSetup.CHECKING) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                        ) {}
                    }
                    AnimatedVisibility(
                        visible = storeSetup == StoreSetup.ASKING,
                        enter = EnterTransition.None,
                        exit = fadeOut(),
                    ) {
                        StoreSetupScreen(
                            onFinish = { chosen ->
                                chosen.forEach { storesState.add(it) }
                                settings.isStoreSetupDone = true
                                storeSetup = StoreSetup.DONE
                            },
                        )
                    }
                }
            }
        }
    }

    /** Teilt Android den Modus mit, damit schon das Startfenster die richtige Farbe hat. */
    private fun applyNightMode(themeMode: ThemeMode) {
        getSystemService(UiModeManager::class.java).setApplicationNightMode(
            when (themeMode) {
                ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
            },
        )
    }

    private fun applySystemBarStyle(isDark: Boolean) {
        val style = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
