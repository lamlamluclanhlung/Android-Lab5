package com.example.ex5_fitnessquest

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class StepForegroundService : Service() {

    private val channelId = "fitness_quest_channel"
    private val notificationId = 101
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            notificationId,
            buildNotification(StepRepository.currentSteps)
        )

        serviceScope.launch {
            for (i in 1..15) {
                val addedSteps = Random.nextInt(200, 601)

                StepRepository.addSteps(
                    this@StepForegroundService,
                    addedSteps
                )

                updateNotification(StepRepository.currentSteps)

                delay(2000)
            }

            stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun buildNotification(steps: Int) =
        NotificationCompat.Builder(this, channelId)
            .setContentTitle("Fitness Quest Running")
            .setContentText("Steps: $steps - Keep going, warrior!")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    private fun updateNotification(steps: Int) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(notificationId, buildNotification(steps))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Fitness Quest Channel",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}