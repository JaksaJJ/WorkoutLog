package com.example.workoutlog

import android.annotation.SuppressLint
import android.app.Notification
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.coroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RestTimerService : LifecycleService() {

    companion object {
        const val CHANNEL_TIMER = "rest-timer-channel"
        const val CHANNEL_DONE = "rest-done-channel"
        const val NOTIFICATION_ID_TIMER = 15
        const val NOTIFICATION_ID_DONE = 16
        const val EXTRA_SECONDS = "extra_seconds"
        const val DEFAULT_REST_SECONDS = 120
    }

    private var timerJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val seconds = intent?.getIntExtra(EXTRA_SECONDS, DEFAULT_REST_SECONDS) ?: DEFAULT_REST_SECONDS
        createNotificationChannels()
        startForeground(NOTIFICATION_ID_TIMER, timerNotification(seconds))

        timerJob?.cancel()
        timerJob = lifecycle.coroutineScope.launch {
            for (remaining in seconds downTo 1) {
                updateTimerNotification(remaining)
                delay(1000)
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            showDoneNotification()
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun createNotificationChannels() {
        val manager = NotificationManagerCompat.from(this)
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_TIMER, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("Rest timer")
                .build()
        )
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_DONE, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName("Rest finished")
                .build()
        )
    }

    private fun timerNotification(remaining: Int): Notification {
        val time = "${remaining / 60}:${"%02d".format(remaining % 60)}"
        return NotificationCompat.Builder(this, CHANNEL_TIMER).apply {
            setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            setContentTitle("Rest")
            setContentText("Remaining: $time")
            setOnlyAlertOnce(true)
            setOngoing(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                foregroundServiceBehavior = Notification.FOREGROUND_SERVICE_IMMEDIATE
            }
        }.build()
    }

    @SuppressLint("MissingPermission")
    private fun updateTimerNotification(remaining: Int) {
        NotificationManagerCompat.from(this)
            .notify(NOTIFICATION_ID_TIMER, timerNotification(remaining))
    }

    @SuppressLint("MissingPermission")
    private fun showDoneNotification() {
        val notification = NotificationCompat.Builder(this, CHANNEL_DONE)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Rest over")
            .setContentText("Time for your next set")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID_DONE, notification)
    }
}