package de.niklasrueth.shoppinglist

import android.app.UiModeManager
import android.content.Context
import android.graphics.Color
import android.os.Build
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.lifecycleScope
import de.niklasrueth.shoppinglist.data.LanguageRepository
import de.niklasrueth.shoppinglist.data.SettingsRepository
import de.niklasrueth.shoppinglist.data.ShoppingRepository
import de.niklasrueth.shoppinglist.model.SeasonalDesigns
import de.niklasrueth.shoppinglist.model.ThemeMode
import de.niklasrueth.shoppinglist.ui.ListsState
import de.niklasrueth.shoppinglist.ui.RecipesState
import de.niklasrueth.shoppinglist.ui.StoresState
import de.niklasrueth.shoppinglist.ui.WriteQueue
import de.niklasrueth.shoppinglist.ui.components.PageSurface
import de.niklasrueth.shoppinglist.ui.rememberDateFormatter
import de.niklasrueth.shoppinglist.ui.screen.DateStyleScreen
import de.niklasrueth.shoppinglist.ui.screen.HomeScreen
import de.niklasrueth.shoppinglist.ui.screen.LanguageScreen
import de.niklasrueth.shoppinglist.ui.screen.RecipesScreen
import de.niklasrueth.shoppinglist.ui.screen.SeasonsScreen
import de.niklasrueth.shoppinglist.ui.screen.SettingsScreen
import de.niklasrueth.shoppinglist.ui.screen.StoreSetupScreen
import de.niklasrueth.shoppinglist.ui.screen.StoresScreen
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme
import java.time.LocalDate

/** Stand der Frage nach den Geschäften beim ersten Start. */
private enum class StoreSetup { CHECKING, ASKING, DONE }

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        LanguageRepository(newBase).overrideConfiguration()?.let { applyOverrideConfiguration(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = SettingsRepository(this)
        val languages = LanguageRepository(this)
        // Eine Datenbankverbindung und eine Reihenfolge für alle Änderungen
        val repository = ShoppingRepository(this)
        val queue = WriteQueue(lifecycleScope)
        val listsState = ListsState(repository, queue)
        val recipesState = RecipesState(repository, queue)
        val storesState = StoresState(repository, queue, onItemsMoved = { listsState.reloadItems() })

        setContent {
            var themeMode by remember { mutableStateOf(settings.themeMode) }
            var dateStyle by remember { mutableStateOf(settings.dateStyle) }
            var seasonalDesigns by remember { mutableStateOf(settings.seasonalDesigns) }
            var today by remember { mutableStateOf(LocalDate.now()) }
            var showSettings by rememberSaveable { mutableStateOf(false) }
            var showRecipes by rememberSaveable { mutableStateOf(false) }
            var showStores by rememberSaveable { mutableStateOf(false) }
            var showSeasons by rememberSaveable { mutableStateOf(false) }
            var showLanguages by rememberSaveable { mutableStateOf(false) }
            var showDateStyles by rememberSaveable { mutableStateOf(false) }
            var storeSetup by remember {
                mutableStateOf(if (settings.isStoreSetupDone) StoreSetup.DONE else StoreSetup.CHECKING)
            }

            fun updateSeasonalDesigns(designs: SeasonalDesigns) {
                seasonalDesigns = designs
                settings.seasonalDesigns = designs
            }

            // Die Sprache kann sich auch in den Android-Einstellungen ändern
            val configuration = LocalConfiguration.current
            val language = remember(configuration) { languages.language }
            val dateFormatter = rememberDateFormatter(dateStyle)
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Die App kann über Nacht offen bleiben
            LifecycleResumeEffect(Unit) {
                today = LocalDate.now()
                onPauseOrDispose {}
            }
            LaunchedEffect(Unit) { listsState.load() }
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
                        lists = listsState,
                        dateFormatter = dateFormatter,
                        recipes = recipesState.recipes,
                        stores = storesState.stores,
                        selectedStore = storesState.selected,
                        onSelectStore = { storesState.select(it) },
                        seasons = seasonalDesigns.seasonsOn(today),
                        isCovered = showRecipes || showSettings || storeSetup != StoreSetup.DONE,
                        onOpenRecipes = { showRecipes = true },
                        onOpenSettings = { showSettings = true },
                    )
                    SlideInPage(visible = showRecipes) {
                        RecipesScreen(
                            recipes = recipesState.recipes,
                            onSave = { recipesState.save(it) },
                            onDelete = { recipesState.delete(it) },
                            onBack = { showRecipes = false },
                        )
                    }
                    SlideInPage(visible = showSettings) {
                        SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = {
                                themeMode = it
                                settings.themeMode = it
                            },
                            seasonalDesigns = seasonalDesigns,
                            onSeasonalDesignsChange = { updateSeasonalDesigns(it) },
                            storeCount = storesState.stores.size,
                            language = language,
                            dateExample = today.format(dateFormatter),
                            onOpenStores = { showStores = true },
                            onOpenLanguages = { showLanguages = true },
                            onOpenDateStyles = { showDateStyles = true },
                            onOpenSeasons = { showSeasons = true },
                            onBack = { showSettings = false },
                        )
                    }
                    SlideInPage(visible = showStores) {
                        StoresScreen(
                            stores = storesState.stores,
                            onAdd = { storesState.add(it) },
                            onUpdate = { old, new -> storesState.update(old, new) },
                            onDelete = { storesState.delete(it) },
                            onBack = { showStores = false },
                        )
                    }
                    SlideInPage(visible = showLanguages) {
                        LanguageScreen(
                            selected = language,
                            onSelect = { languages.setLanguage(it, this@MainActivity) },
                            onBack = { showLanguages = false },
                        )
                    }
                    SlideInPage(visible = showDateStyles) {
                        DateStyleScreen(
                            selected = dateStyle,
                            today = today,
                            onSelect = {
                                dateStyle = it
                                settings.dateStyle = it
                            },
                            onBack = { showDateStyles = false },
                        )
                    }
                    SlideInPage(visible = showSeasons) {
                        SeasonsScreen(
                            seasons = seasonalDesigns.seasons,
                            onSeasonsChange = { updateSeasonalDesigns(seasonalDesigns.copy(seasons = it)) },
                            onBack = { showSeasons = false },
                        )
                    }

                    // Verdeckt die Einkaufsliste, bis klar ist, ob gefragt werden muss
                    if (storeSetup == StoreSetup.CHECKING) {
                        PageSurface {}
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

    /** Teilt Android den Modus mit, damit schon das Startfenster die richtige Farbe hat. Möglich ab Android 12. */
    private fun applyNightMode(themeMode: ThemeMode) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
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

/** Seite, die sich von rechts über die Einkaufsliste schiebt. */
@Composable
private fun SlideInPage(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally { it / 4 } + fadeIn(),
        exit = slideOutHorizontally { it / 4 } + fadeOut(),
    ) { content() }
}
