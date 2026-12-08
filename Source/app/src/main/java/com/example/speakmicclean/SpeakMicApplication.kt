package com.example.speakmicclean

import android.app.Application

class SpeakMicApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }
}
