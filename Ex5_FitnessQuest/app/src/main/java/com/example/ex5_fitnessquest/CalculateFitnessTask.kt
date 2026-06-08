package com.example.ex5_fitnessquest

import android.os.AsyncTask

@Suppress("DEPRECATION")
class CalculateFitnessTask(
    private val callback: (Double, Int) -> Unit
) : AsyncTask<Int, Void, Pair<Double, Int>>() {

    override fun doInBackground(vararg params: Int?): Pair<Double, Int> {
        val steps = params[0] ?: 0
        val calories = steps * 0.04
        val points = steps / 100

        return Pair(calories, points)
    }

    override fun onPostExecute(result: Pair<Double, Int>) {
        callback(result.first, result.second)
    }
}