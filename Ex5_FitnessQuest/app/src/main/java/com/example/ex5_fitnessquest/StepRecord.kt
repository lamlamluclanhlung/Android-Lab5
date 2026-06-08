package com.example.ex5_fitnessquest

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "step_records")
data class StepRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val steps: Int,
    val calories: Double,
    val points: Int,
    val timestamp: Long = System.currentTimeMillis()
)