package com.romflasher.app.data.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.romflasher.app.R
import com.romflasher.app.data.models.FlashJob
import com.romflasher.app.data.models.FlashStatus
import com.romflasher.app.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import timber.log.Timber

/**
 * Foreground service that keeps flash operations running even when the app is backgrounded.
 * Displays a persistent notification with real-time progress.
 */
@AndroidEntryPoint
class FlashForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "flash_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.romflasher.app.START_FLASH"
        const val ACTION_CANCEL = "com.romflasher.app.CANCEL_FLASH"
        const val EXTRA_JOB_ID = "job_id"

        fun startFlash(context: Context, jobId: String) {
            val intent = Intent(context, FlashForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_JOB_ID, jobId)
            }
            context.startForegroundService(intent)
        }

        fun cancelFlash(context: Context) {
            val intent = Intent(context, FlashForegroundService::class.java).apply {
                action = ACTION_CANCEL
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var currentJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val jobId = intent.getStringExtra(EXTRA_JOB_ID) ?: return START_NOT_STICKY
                startForeground(NOTIFICATION_ID, buildNotification("Preparing flash…", 0))
                Timber.d("FlashForegroundService started for job: $jobId")
            }
            ACTION_CANCEL -> {
                currentJob?.cancel()
                updateNotification("Flash cancelled", -1)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    fun updateProgress(step: String, percent: Int) {
        updateNotification(step, percent)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "ROM Flash Operations",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows progress of ongoing ROM flash operations"
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String, progress: Int): Notification {
        val tapIntent = Intent(this, MainActivity::class.java)
        val tapPending = PendingIntent.getActivity(
            this, 0, tapIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val cancelIntent = Intent(this, FlashForegroundService::class.java).apply {
            action = ACTION_CANCEL
        }
        val cancelPending = PendingIntent.getService(
            this, 1, cancelIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_flash_notification)
            .setContentTitle("ROM Flasher")
            .setContentText(text)
            .setContentIntent(tapPending)
            .addAction(0, "Cancel", cancelPending)
            .setOngoing(true)
            .apply {
                if (progress >= 0) {
                    setProgress(100, progress, progress == 0)
                }
            }
            .build()
    }

    private fun updateNotification(text: String, progress: Int) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(text, progress))
    }
}
