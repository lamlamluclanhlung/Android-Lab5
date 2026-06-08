package com.example.ex5_fitnessquest

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface StepDao {

    @Insert
    suspend fun insert(record: StepRecord)

    @Query("SELECT * FROM step_records ORDER BY timestamp DESC")
    suspend fun getAllRecords(): List<StepRecord>

    @Query("SELECT SUM(steps) FROM step_records")
    suspend fun getTotalSteps(): Int?
}