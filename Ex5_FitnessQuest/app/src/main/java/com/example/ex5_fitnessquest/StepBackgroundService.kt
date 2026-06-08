package com.example.ex5_fitnessquest

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class StepBackgroundService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        serviceScope.launch {
            for (i in 1..10) {
                val addedSteps = Random.nextInt(300, 801)

                StepRepository.addSteps(
                    this@StepBackgroundService,
                    addedSteps
                )

                Log.d(
                    "FitnessBackground",
                    "Added $addedSteps steps. Total = ${StepRepository.currentSteps}"
                )

                delay(2000)
            }

            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}