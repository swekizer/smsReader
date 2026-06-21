package com.swekit.smsReader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            
            val sharedPref = context?.getSharedPreferences("SmsPrefs", Context.MODE_PRIVATE)
            val syncCode = sharedPref?.getString("SYNC_CODE", null)

            if (syncCode.isNullOrEmpty()) {
                Log.e("SmsReceiver", "No Sync Code found! Aborting SMS forward.")
                return
            }

            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val sender = sms.displayOriginatingAddress ?: "Unknown"
                val message = sms.displayMessageBody ?: ""
                val timestamp = sms.timestampMillis

                // Format timestamp safely to UTC ISO 8601
                val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val receivedAt = formatter.format(Date(timestamp))

                Log.d("SmsReceiver", "SMS from $sender: $message")

                // Push to Backend in a background thread
                Thread {
                    var connection: HttpURLConnection? = null
                    try {
                        val url = URL("https://sms2web.onrender.com/sms")

                        // Include the syncCode in the payload!
                        val jsonPayload = JSONObject().apply {
                            put("sender", sender)
                            put("message", message)
                            put("receivedAt", receivedAt)
                            put("syncCode", syncCode)
                        }.toString()

                        connection = (url.openConnection() as HttpURLConnection).apply {
                            requestMethod = "POST"
                            setRequestProperty("Content-Type", "application/json; utf-8")
                            setRequestProperty("Accept", "application/json")
                            doOutput = true
                            connectTimeout = 10000
                            readTimeout = 10000
                        }

                        // Write data to the stream
                        OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                            writer.write(jsonPayload)
                            writer.flush()
                        }

                        val responseCode = connection.responseCode
                        if (responseCode in 200..299) {
                            Log.d("SmsReceiver", "Successfully pushed SMS. Response: $responseCode")
                        } else {
                            Log.e("SmsReceiver", "Failed to push. Server returned code: $responseCode")
                        }

                    } catch (e: Exception) {
                        Log.e("SmsReceiver", "Error sending SMS", e)
                    } finally {
                        connection?.disconnect()
                    }
                }.start()
            }
        }
    }
}