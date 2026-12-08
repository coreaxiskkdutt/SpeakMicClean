package com.example.speakmicclean.ui.settings

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.speakmicclean.SpeakMicApplication
import com.example.speakmicclean.data.AppLanguage
import com.example.speakmicclean.data.SessionRecord
import com.example.speakmicclean.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as SpeakMicApplication).container

    val themeMode: StateFlow<ThemeMode> = container.settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val history: StateFlow<List<SessionRecord>> = container.sessionRepository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val mutableLanguage = MutableStateFlow(
        AppLanguage.fromTag(AppCompatDelegate.getApplicationLocales().toLanguageTags()),
    )
    val language: StateFlow<AppLanguage> = mutableLanguage.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { container.settingsRepository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        mutableLanguage.value = language
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }

    fun clearHistory() {
        viewModelScope.launch { container.sessionRepository.clear() }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
