package com.example.disasteralert

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class AlertActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alert)

        val message = intent.getStringExtra("message") ?: "Emergency Alert"

        val tvMessage = findViewById<TextView>(R.id.tvAlertMessage)
        val btnSafe = findViewById<Button>(R.id.btnSafe)
        val btnHelp = findViewById<Button>(R.id.btnHelp)

        tvMessage.text = message

        btnSafe.setOnClickListener {
            sendResponse("SAFE")
        }

        btnHelp.setOnClickListener {
            sendResponse("NEED HELP")
        }
    }

    private fun sendResponse(status: String) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        ApiClient.sendResponse(
            userName = "User",
            status = status,
            location = "Unknown",
            timestamp = timestamp,
            onSuccess = {
                runOnUiThread {
                    Toast.makeText(this, "$status sent", Toast.LENGTH_SHORT).show()
                    finish()
                }
            },
            onError = {
                runOnUiThread {
                    Toast.makeText(this, "Error sending response", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}