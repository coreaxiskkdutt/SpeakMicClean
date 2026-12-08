package com.example.speakmicclean.cleaning

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.speakmicclean.MainActivity
import com.example.speakmicclean.R
import com.example.speakmicclean.SpeakMicApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Foreground service that keeps a cleaning session alive while the app is in the background. */
class CleaningService : Service() {

    private val controller by lazy { (application as SpeakMicApplication).container.cleaningController }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observer: Job? = null
    private var sawRunning = false
    private var lastShownSeconds = -1L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startCycle(intent)
            ACTION_STOP -> {
                controller.stop()
                if (observer == null) stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startCycle(intent: Intent) {
        val requested = CleaningProfile.create(intent.readMode(), intent.readCustomCleaning())
        controller.start(requested)
        val profile = (controller.state.value as? CleaningState.Running)?.profile ?: requested
        ensureChannel()
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(profile, profile.durationMs),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
        )
        observeState()
    }

    private fun observeState() {
        if (observer != null) return
        observer = scope.launch {
            controller.state.collect { state ->
                if (state is CleaningState.Running) {
                    sawRunning = true
                    notifyProgress(state)
                } else if (sawRunning) {
                    finishCycle()
                }
            }
        }
    }

    private fun notifyProgress(state: CleaningState.Running) {
        val seconds = (state.remainingMs + 999L) / 1_000L
        if (seconds == lastShownSeconds) return
        lastShownSeconds = seconds
        NotificationManagerCompat.from(this)
            .notify(NOTIFICATION_ID, buildNotification(state.profile, state.remainingMs))
    }

    private fun finishCycle() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(profile: CleaningProfile, remainingMs: Long): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            REQUEST_OPEN_APP,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stop = PendingIntent.getService(
            this,
            REQUEST_STOP,
            Intent(this, CleaningService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(profile.mode.iconRes)
            .setContentTitle(getString(R.string.notification_title, getString(profile.mode.titleRes)))
            .setContentText(getString(R.string.notification_text, formatDuration(remainingMs)))
            .setContentIntent(openApp)
            .addAction(0, getString(R.string.action_stop), stop)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .build()
    }

    private fun Intent.readMode(): CleaningMode {
        val name = getStringExtra(EXTRA_MODE)
        return CleaningMode.entries.firstOrNull { it.name == name } ?: CleaningMode.WATER_EJECT
    }

    private fun Intent.readCustomCleaning(): CustomCleaning {
        val defaults = CustomCleaning()
        return CustomCleaning(
            frequencyHz = getFloatExtra(EXTRA_FREQUENCY_HZ, defaults.frequencyHz),
            durationSeconds = getIntExtra(EXTRA_DURATION_SECONDS, defaults.durationSeconds),
            intensityPercent = getIntExtra(EXTRA_INTENSITY_PERCENT, defaults.intensityPercent),
        )
    }

    companion object {
        private const val ACTION_START = "com.example.speakmicclean.action.START_CLEANING"
        private const val ACTION_STOP = "com.example.speakmicclean.action.STOP_CLEANING"
        private const val EXTRA_MODE = "mode"
        private const val EXTRA_FREQUENCY_HZ = "frequency_hz"
        private const val EXTRA_DURATION_SECONDS = "duration_seconds"
        private const val EXTRA_INTENSITY_PERCENT = "intensity_percent"
        private const val CHANNEL_ID = "cleaning_progress"
        private const val NOTIFICATION_ID = 1001
        private const val REQUEST_OPEN_APP = 0
        private const val REQUEST_STOP = 1

        fun start(context: Context, mode: CleaningMode, custom: CustomCleaning) {
            val intent = Intent(context, CleaningService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_MODE, mode.name)
                .putExtra(EXTRA_FREQUENCY_HZ, custom.frequencyHz)
                .putExtra(EXTRA_DURATION_SECONDS, custom.durationSeconds)
                .putExtra(EXTRA_INTENSITY_PERCENT, custom.intensityPercent)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
