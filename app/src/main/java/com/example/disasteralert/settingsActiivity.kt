package com.example.disasteralert

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val tvName = findViewById<TextView>(R.id.tvName)
        val tvLocation = findViewById<TextView>(R.id.tvLocation)
        val tvHelp = findViewById<TextView>(R.id.tvHelp)

        tvName.text = "👤 Name: Sathish"
        tvLocation.text = "📍 Location: India"
        tvHelp.text = "❓ Help: Contact support or check guide"
    }
}