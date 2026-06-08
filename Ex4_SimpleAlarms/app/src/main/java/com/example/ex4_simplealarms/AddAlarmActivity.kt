package com.example.ex4_simplealarms

import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TimePicker
import androidx.appcompat.app.AppCompatActivity

class AddAlarmActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var labelInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_alarm)

        timePicker = findViewById(R.id.timePicker)
        labelInput = findViewById(R.id.labelInput)

        findViewById<Button>(R.id.saveAlarmButton).setOnClickListener {
            saveAlarm()
            finish()
        }
    }

    private fun saveAlarm() {
        val hour: Int
        val minute: Int

        if (Build.VERSION.SDK_INT >= 23) {
            hour = timePicker.hour
            minute = timePicker.minute
        } else {
            hour = timePicker.currentHour
            minute = timePicker.currentMinute
        }

        val label = labelInput.text.toString().ifBlank {
            "A New Alarm!"
        }

        val timeText = String.format("%02d:%02d", hour, minute)

        getSharedPreferences("alarms", MODE_PRIVATE)
            .edit()
            .putString("time", timeText)
            .putString("label", label)
            .apply()
    }
}