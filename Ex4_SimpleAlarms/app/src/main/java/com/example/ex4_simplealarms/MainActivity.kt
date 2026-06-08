package com.example.ex4_simplealarms

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var alarmListText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        alarmListText = findViewById(R.id.alarmListText)

        findViewById<Button>(R.id.addAlarmButton).setOnClickListener {
            val intent = Intent(this, AddAlarmActivity::class.java)
            startActivity(intent)
        }

        loadAlarm()
    }

    override fun onResume() {
        super.onResume()
        loadAlarm()
    }

    private fun loadAlarm() {
        val prefs = getSharedPreferences("alarms", MODE_PRIVATE)
        val time = prefs.getString("time", null)
        val label = prefs.getString("label", null)

        if (time == null) {
            alarmListText.text = "No alarms yet"
        } else {
            alarmListText.text = "$time\n$label\nM T W Th F Sa Su"
        }
    }
}