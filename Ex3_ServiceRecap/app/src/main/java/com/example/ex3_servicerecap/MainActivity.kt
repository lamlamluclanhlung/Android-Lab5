package com.example.ex3_servicerecap

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.os.*
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    private var boundService: CounterBoundService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as CounterBoundService.LocalBinder
            boundService = binder.getService()
            isBound = true

            lifecycleScope.launch {
                repeat(10) {
                    val count = boundService?.getCurrentCount() ?: 0
                    statusText.text = "Bound service count: $count"
                    delay(1000)
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            boundService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)

        val btnBackground = findViewById<Button>(R.id.btnBackground)
        val btnForeground = findViewById<Button>(R.id.btnForeground)
        val btnBind = findViewById<Button>(R.id.btnBind)

        requestNotificationPermissionIfNeeded()

        btnBackground.setOnClickListener {
            statusText.text = "Background task started. Check Logcat."
            startService(Intent(this, BackgroundCountingService::class.java))

            LegacyAsyncTask(statusText).execute()
        }

        btnForeground.setOnClickListener {
            statusText.text = "Foreground service started."
            startService(Intent(this, ForegroundCountingService::class.java))
        }

        btnBind.setOnClickListener {
            statusText.text = "Binding to service..."
            bindService(
                Intent(this, CounterBoundService::class.java),
                connection,
                Context.BIND_AUTO_CREATE
            )
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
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
        super.onDestroy()
    }

    class LegacyAsyncTask(private val textView: TextView) :
        android.os.AsyncTask<Void, Int, String>() {

        override fun doInBackground(vararg params: Void?): String {
            for (i in 1..5) {
                Thread.sleep(500)
                publishProgress(i)
            }
            return "AsyncTask completed!"
        }

        override fun onProgressUpdate(vararg values: Int?) {
            textView.text = "AsyncTask progress: ${values[0]}"
        }

        override fun onPostExecute(result: String?) {
            textView.text = result
        }
    }
}