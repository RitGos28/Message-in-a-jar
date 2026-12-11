package com.ritwikg.messageinajar.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.ritwikg.messageinajar.ui.home.HomeScreen
import com.ritwikg.messageinajar.ui.settings.SettingsScreen
import com.ritwikg.messageinajar.ui.write.WriteScreen
import kotlinx.coroutines.launch

enum class Screen { Home, Write, Settings }

@Composable
fun AppRoot() {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

    when (screen) {
        Screen.Home -> HomeScreen(
            snackbar = snackbar,
            onWrite = { screen = Screen.Write },
            onSettings = { screen = Screen.Settings },
        )
        Screen.Write -> WriteScreen(
            snackbar = snackbar,
            onBack = { screen = Screen.Home },
            onSaved = {
                screen = Screen.Home
                scope.launch { snackbar.showSnackbar("Sealed.") }
            },
        )
        Screen.Settings -> SettingsScreen(
            snackbar = snackbar,
            onBack = { screen = Screen.Home },
        )
    }
}
