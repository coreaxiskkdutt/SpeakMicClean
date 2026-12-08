package com.example.speakmicclean.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.speakmicclean.SpeakMicApplication
import com.example.speakmicclean.cleaning.CleaningMode
import com.example.speakmicclean.cleaning.CleaningProfile
import com.example.speakmicclean.cleaning.CleaningService
import com.example.speakmicclean.cleaning.CleaningState
import com.example.speakmicclean.cleaning.CustomCleaning
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val selectedMode: CleaningMode = CleaningMode.WATER_EJECT,
    val custom: CustomCleaning = CustomCleaning(),
    val cleaning: CleaningState = CleaningState.Idle,
) {
    val selectedProfile: CleaningProfile
        get() = CleaningProfile.create(selectedMode, custom)
}

class HomeViewModel(
    application: Application,
    private val savedState: SavedStateHandle,
) : AndroidViewModel(application) {

    private val container = (application as SpeakMicApplication).container

    val uiState: StateFlow<HomeUiState> = combine(
        savedState.getStateFlow(KEY_SELECTED_MODE, CleaningMode.WATER_EJECT),
        container.settingsRepository.customCleaning,
        container.cleaningController.state,
    ) { mode, custom, cleaning ->
        HomeUiState(selectedMode = mode, custom = custom, cleaning = cleaning)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HomeUiState())

    fun selectMode(mode: CleaningMode) {
        savedState[KEY_SELECTED_MODE] = mode
    }

    fun startCleaning() {
        val state = uiState.value
        CleaningService.start(getApplication(), state.selectedMode, state.custom)
    }

    fun stopCleaning() {
        container.cleaningController.stop()
    }

    fun updateFrequency(hz: Float) = updateCustom { copy(frequencyHz = hz) }

    fun updateDuration(seconds: Int) = updateCustom { copy(durationSeconds = seconds) }

    fun updateIntensity(percent: Int) = updateCustom { copy(intensityPercent = percent) }

    private fun updateCustom(transform: CustomCleaning.() -> CustomCleaning) {
        viewModelScope.launch {
            container.settingsRepository.updateCustomCleaning { it.transform() }
        }
    }

    private companion object {
        const val KEY_SELECTED_MODE = "selected_mode"
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
