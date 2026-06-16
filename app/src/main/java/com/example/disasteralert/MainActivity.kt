package com.example.disasteralert

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var btnSafe: Button
    private lateinit var btnHelp: Button

    private val channelId = "emergency_alert_channel"
    private val handler = Handler(Looper.getMainLooper())
    private val alertCheckInterval = 2000L

    private lateinit var tvCity: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvWeather: TextView
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 🔔 Notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }

        tvCity = findViewById(R.id.tvCity)
        tvTime = findViewById(R.id.tvTime)
        tvWeather = findViewById(R.id.tvWeather)
        tvStatus = findViewById(R.id.tvStatus)

        btnSafe = findViewById(R.id.btnSafe)
        btnHelp = findViewById(R.id.btnHelp)

        // ⚙️ Settings
        val btnSettings = findViewById<TextView>(R.id.btnSettings)

        btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        // ✅ SAFE
        btnSafe.setOnClickListener {
            sendResponse("SAFE")
        }

        // 🆘 HELP
        btnHelp.setOnClickListener {
            sendResponse("NEED HELP")
        }

        // 🕒 Time
        updateTime()
        handler.post(timeRunnable)

        // 🌦 Weather
        tvWeather.text = "32°C"

        // 📍 Location
        requestLocationPermission()

        getCurrentLocation {
            runOnUiThread {
                tvCity.text = it
            }
        }

        // 🔔 Notification channel
        createNotificationChannel()

        // 🔁 Alert checking
        handler.post(alertChecker)
    }

    // 📤 Send response
    private fun sendResponse(status: String) {

        ApiClient.sendResponse(
            userName = "Sathish",
            status = status,
            location = tvCity.text.toString(),
            timestamp = System.currentTimeMillis().toString(),

            onSuccess = {
                runOnUiThread {
                    Toast.makeText(this, "Response Sent", Toast.LENGTH_SHORT).show()
                }
            },

            onError = {
                runOnUiThread {
                    Toast.makeText(this, "Failed", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // 🕒 Time updater
    private val timeRunnable = object : Runnable {
        override fun run() {
            updateTime()
            handler.postDelayed(this, 1000)
        }
    }

    private fun updateTime() {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        tvTime.text = time
    }

    // 🔁 Alert checker
    private val alertChecker = object : Runnable {
        override fun run() {
            checkServerAlert()
            handler.postDelayed(this, alertCheckInterval)
        }
    }

    // 🚨 Check alerts
    private fun checkServerAlert() {

        ApiClient.getCurrentAlert(

            onSuccess = { alertId, active, message ->

                runOnUiThread {

                    if (active) {

                        tvStatus.text = message

                        showEmergencyNotification(
                            "🚨 Emergency Alert",
                            message
                        )
                    } else {

                        tvStatus.text = "No active alerts"
                    }
                }
            },

            onError = {

                runOnUiThread {
                    // Don't show server error repeatedly
                }
            }
        )
    }

    // 🔔 Notification
    private fun showEmergencyNotification(
        title: String,
        message: String
    ) {

        val intent = Intent(this, AlertActivity::class.java).apply {
            putExtra("message", message)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // ✅ SAFE action
        val safeIntent =
            Intent(this, AlertActionReceiver::class.java).apply {
                action = "SAFE_ACTION"
            }

        val safePendingIntent = PendingIntent.getBroadcast(
            this,
            1,
            safeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 🆘 HELP action
        val helpIntent =
            Intent(this, AlertActionReceiver::class.java).apply {
                action = "HELP_ACTION"
            }

        val helpPendingIntent = PendingIntent.getBroadcast(
            this,
            2,
            helpIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)

            .setSmallIcon(android.R.drawable.ic_dialog_alert)

            .setContentTitle(title)

            .setContentText(message)

            .setPriority(NotificationCompat.PRIORITY_MAX)

            .setContentIntent(pendingIntent)

            .setAutoCancel(true)

            .addAction(
                0,
                "SAFE",
                safePendingIntent
            )

            .addAction(
                0,
                "NEED HELP",
                helpPendingIntent
            )

            .build()

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        NotificationManagerCompat
            .from(this)
            .notify(1, notification)
    }

    // 📍 Location
    private fun getCurrentLocation(
        onLocation: (String) -> Unit
    ) {

        val fusedLocationClient =
            com.google.android.gms.location.LocationServices
                .getFusedLocationProviderClient(this)

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            onLocation("Permission needed")
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    val city =
                        "Lat:${location.latitude}, Lng:${location.longitude}"

                    onLocation(city)

                } else {

                    onLocation("Location unavailable")
                }
            }
    }

    // 📍 Permission
    private fun requestLocationPermission() {

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            102
        )
    }

    // 🔔 Notification channel
    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}