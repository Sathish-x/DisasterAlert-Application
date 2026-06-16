package com.example.disasteralert

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class AlertWorker(context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    override fun doWork(): Result {

        ApiClient.getCurrentAlert(
            onSuccess = { alertId, active, message ->
                if (active) {
                    showNotification(message)
                }
            },
            onError = {}
        )

        return Result.success()
    }

    private fun showNotification(message: String) {
        val notification = NotificationCompat.Builder(applicationContext, "emergency_alert_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 Disaster Alert")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val manager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(2, notification)
    }
}