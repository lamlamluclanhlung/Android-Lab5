package com.example.ex5_fitnessquest

import android.content.Context

object StepRepository {

    @Volatile
    var currentSteps: Int = 0

    suspend fun addSteps(context: Context, amount: Int) {
        currentSteps += amount

        val steps = currentSteps
        val calories = calculateCalories(steps)
        val points = calculatePoints(steps)

        val record = StepRecord(
            steps = steps,
            calories = calories,
            points = points
        )

        AppDatabase.getDatabase(context).stepDao().insert(record)
    }

    fun calculateCalories(steps: Int): Double {
        return steps * 0.04
    }

    fun calculatePoints(steps: Int): Int {
        return steps / 100
    }

    fun getBadge(steps: Int): String {
        return when {
            steps >= 10000 -> "🏆 Golden Warrior Badge"
            steps >= 7000 -> "🥈 Silver Warrior Badge"
            steps >= 3000 -> "🥉 Bronze Warrior Badge"
            else -> "🌱 Beginner Quest"
        }
    }
}