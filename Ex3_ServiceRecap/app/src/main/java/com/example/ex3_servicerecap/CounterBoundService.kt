package com.example.ex3_servicerecap

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*

class CounterBoundService : Service() {

    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private var count = 0

    inner class LocalBinder : Binder() {
        fun getService(): CounterBoundService = this@CounterBoundService
    }

    override fun onCreate() {
        super.onCreate()

        serviceScope.launch {
            while (true) {
                delay(1000)
                count++
            }
        }
    }

    fun getCurrentCount(): Int {
        return count
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}