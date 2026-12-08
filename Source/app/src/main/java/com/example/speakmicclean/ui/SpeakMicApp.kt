package com.example.speakmicclean.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.speakmicclean.ui.home.HomeRoute
import com.example.speakmicclean.ui.settings.SettingsRoute
import com.example.speakmicclean.ui.settings.SettingsViewModel
import com.example.speakmicclean.ui.theme.SpeakMicCleanTheme

private enum class Screen { HOME, SETTINGS }

@Composable
fun SpeakMicCleanApp(settingsViewModel: SettingsViewModel = viewModel()) {
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    SpeakMicCleanTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            AppNavigation()
        }
    }
}

@Composable
private fun AppNavigation() {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
    when (screen) {
        Screen.HOME -> HomeRoute(onOpenSettings = { screen = Screen.SETTINGS })
        Screen.SETTINGS -> SettingsRoute(onBack = { screen = Screen.HOME })
    }
}
