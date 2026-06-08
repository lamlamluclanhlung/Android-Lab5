package com.example.ex5_fitnessquest

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

class StepBoundService : Service() {

    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): StepBoundService {
            return this@StepBoundService
        }
    }

    fun getSteps(): Int {
        return StepRepository.currentSteps
    }

    fun getCalories(): Double {
        return StepRepository.calculateCalories(StepRepository.currentSteps)
    }

    fun getPoints(): Int {
        return StepRepository.calculatePoints(StepRepository.currentSteps)
    }

    fun getBadge(): String {
        return StepRepository.getBadge(StepRepository.currentSteps)
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
}