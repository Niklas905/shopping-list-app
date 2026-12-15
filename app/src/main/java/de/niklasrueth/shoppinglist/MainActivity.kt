package de.niklasrueth.shoppinglist

import android.app.UiModeManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import de.niklasrueth.shoppinglist.ui.screen.HomeScreen
import de.niklasrueth.shoppinglist.ui.screen.RecipesScreen
import de.niklasrueth.shoppinglist.ui.screen.SettingsScreen
import de.niklasrueth.shoppinglist.ui.theme.EinkaufslisteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = SettingsRepository(this)
        // Eine gemeinsame Datenbankverbindung für Einkaufsliste und Rezepte
        val repository = ShoppingRepository(this)
        val recipesState = RecipesState(repository, lifecycleScope)

        setContent {
            var themeMode by remember { mutableStateOf(settings.themeMode) }
            var showSettings by rememberSaveable { mutableStateOf(false) }
            var showRecipes by rememberSaveable { mutableStateOf(false) }
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(Unit) { recipesState.load() }
            LaunchedEffect(themeMode) { applyNightMode(themeMode) }
            LaunchedEffect(isDark) { applySystemBarStyle(isDark) }

            EinkaufslisteTheme(darkTheme = isDark) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // HomeScreen bleibt darunter bestehen, damit sein Zustand nicht verloren geht
                    HomeScreen(
                        repository = repository,
                        recipes = recipesState.recipes,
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
                            onBack = { showSettings = false },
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
