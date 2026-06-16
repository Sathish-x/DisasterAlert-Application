package com.example.disasteralert

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AlertActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        when (intent.action) {

            "SAFE_ACTION" -> {
                Toast.makeText(context, "Marked SAFE", Toast.LENGTH_SHORT).show()

                ApiClient.sendResponse(
                    userName = "Sathish",
                    status = "SAFE",
                    location = "User Location",
                    timestamp = System.currentTimeMillis().toString(),

                    onSuccess = {},

                    onError = {}
                )
            }

            "HELP_ACTION" -> {
                Toast.makeText(context, "HELP request sent", Toast.LENGTH_SHORT).show()

                ApiClient.sendResponse(
                    userName = "Sathish",
                    status = "NEED HELP",
                    location = "User Location",
                    timestamp = System.currentTimeMillis().toString(),

                    onSuccess = {},

                    onError = {}
                )
            }
        }
    }
}