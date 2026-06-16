package com.example.disasteralert

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object ApiClient {
    private val client = OkHttpClient()
    private const val BASE_URL = "http://10.0.2.2:3000"

    fun sendResponse(
        userName: String,
        status: String,
        location: String,
        timestamp: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val json = JSONObject().apply {
                    put("userName", userName)
                    put("status", status)
                    put("location", location)
                    put("timestamp", timestamp)
                }

                val body = json.toString()
                    .toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("$BASE_URL/api/response")
                    .post(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        onSuccess()
                    } else {
                        onError("Server error: ${response.code}")
                    }
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error")
            }
        }.start()
    }

    fun getCurrentAlert(
        onSuccess: (Int, Boolean, String) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val request = Request.Builder()
                    .url("$BASE_URL/api/current-alert")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: ""
                        val json = JSONObject(body)
                        val id = json.optInt("id", 0)
                        val active = json.optBoolean("active", false)
                        val message = json.optString("message", "No active alert")
                        onSuccess(id, active, message)
                    } else {
                        onError("Server error: ${response.code}")
                    }
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error")
            }
        }.start()
    }
}