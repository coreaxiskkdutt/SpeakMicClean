package com.example.speakmicclean

import android.content.Context
import com.example.speakmicclean.audio.AudioEngine
import com.example.speakmicclean.audio.VibrationEngine
import com.example.speakmicclean.cleaning.CleaningController
import com.example.speakmicclean.data.SessionRepository
import com.example.speakmicclean.data.SettingsRepository

/** Manual dependency container shared by the activity, the service and the widget. */
class AppContainer(context: Context) {

    val settingsRepository = SettingsRepository(context)
    val sessionRepository = SessionRepository(context)
    val cleaningController = CleaningController(
        audio = AudioEngine(context),
        vibration = VibrationEngine(context),
        sessions = sessionRepository,
    )
}
