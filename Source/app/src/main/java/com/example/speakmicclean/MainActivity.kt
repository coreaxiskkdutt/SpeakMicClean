package com.example.speakmicclean

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.speakmicclean.cleaning.CleaningMode
import com.example.speakmicclean.cleaning.CleaningService
import com.example.speakmicclean.cleaning.CustomCleaning
import com.example.speakmicclean.ui.SpeakMicCleanApp

class MainActivity : AppCompatActivity() {

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            SpeakMicCleanApp()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val launch = intent ?: return
        if (launch.action != ACTION_START_MODE) return
        val mode = launch.getStringExtra(EXTRA_MODE)
            ?.let { name -> CleaningMode.entries.firstOrNull { it.name == name } }
            ?: return
        CleaningService.start(this, mode, CustomCleaning())
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    companion object {
        const val ACTION_START_MODE = "com.example.speakmicclean.action.START_MODE"
        const val EXTRA_MODE = "com.example.speakmicclean.extra.MODE"
    }
}
