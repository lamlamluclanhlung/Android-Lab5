package com.example.ex5_fitnessquest

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
class MainActivity : AppCompatActivity() {

    private lateinit var stepsText: TextView
    private lateinit var caloriesText: TextView
    private lateinit var pointsText: TextView
    private lateinit var badgeText: TextView
    private lateinit var statusText: TextView
    private lateinit var stepProgressBar: ProgressBar

    private var boundService: StepBoundService? = null
    private var isBound = false
    private var updateJob: Job? = null

    private val connection = object : ServiceConnection {

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as StepBoundService.LocalBinder
            boundService = binder.getService()
            isBound = true

            statusText.text = "Status: Bound service connected"

            updateJob = lifecycleScope.launch {
                while (isBound) {
                    val steps = boundService?.getSteps() ?: 0
                    val calories = boundService?.getCalories() ?: 0.0
                    val points = boundService?.getPoints() ?: 0
                    val badge = boundService?.getBadge() ?: "Beginner Quest"

                    updateUI(steps, calories, points, badge)

                    delay(1000)
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            boundService = null
            updateJob?.cancel()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        stepsText = findViewById(R.id.stepsText)
        caloriesText = findViewById(R.id.caloriesText)
        pointsText = findViewById(R.id.pointsText)
        badgeText = findViewById(R.id.badgeText)
        statusText = findViewById(R.id.statusText)
        stepProgressBar = findViewById(R.id.stepProgressBar)

        val startBackgroundButton = findViewById<Button>(R.id.startBackgroundButton)
        val startForegroundButton = findViewById<Button>(R.id.startForegroundButton)
        val bindServiceButton = findViewById<Button>(R.id.bindServiceButton)
        val asyncTaskButton = findViewById<Button>(R.id.asyncTaskButton)

        requestNotificationPermissionIfNeeded()

        startBackgroundButton.setOnClickListener {
            startService(Intent(this, StepBackgroundService::class.java))
            statusText.text = "Status: Background Service started. Check Logcat."
        }

        startForegroundButton.setOnClickListener {
            val intent = Intent(this, StepForegroundService::class.java)
            ContextCompat.startForegroundService(this, intent)
            statusText.text = "Status: Foreground Service started. Check notification."
        }

        bindServiceButton.setOnClickListener {
            bindService(
                Intent(this, StepBoundService::class.java),
                connection,
                Context.BIND_AUTO_CREATE
            )
            statusText.text = "Status: Binding to service..."
        }

        asyncTaskButton.setOnClickListener {
            val steps = StepRepository.currentSteps

            CalculateFitnessTask { calories, points ->
                caloriesText.text = "Calories: %.2f kcal".format(calories)
                pointsText.text = "Points: $points"
                statusText.text = "Status: AsyncTask calculated calories and points"
            }.execute(steps)
        }

        updateUI(
            StepRepository.currentSteps,
            StepRepository.calculateCalories(StepRepository.currentSteps),
            StepRepository.calculatePoints(StepRepository.currentSteps),
            StepRepository.getBadge(StepRepository.currentSteps)
        )
    }

    private fun updateUI(
        steps: Int,
        calories: Double,
        points: Int,
        badge: String
    ) {
        stepsText.text = "Steps: $steps / 10000"
        caloriesText.text = "Calories: %.2f kcal".format(calories)
        pointsText.text = "Points: $points"
        badgeText.text = "Badge: $badge"
        stepProgressBar.progress = steps.coerceAtMost(10000)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS

            if (ActivityCompat.checkSelfPermission(this, permission)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(permission),
                    100
                )
            }
        }
    }

    override fun onDestroy() {
        if (isBound) {
            unbindService(connection)
            isBound = false
        }

        updateJob?.cancel()
        super.onDestroy()
    }
}