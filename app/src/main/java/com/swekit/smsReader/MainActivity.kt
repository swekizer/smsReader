package com.swekit.smsReader

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val SMS_PERMISSION_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        requestSmsPermissions()

        val syncCodeEditText = findViewById<EditText>(R.id.syncCodeEditText)
        val pairButton = findViewById<Button>(R.id.pairButton)
        
        // Load existing code if present
        val sharedPref = getSharedPreferences("SmsPrefs", Context.MODE_PRIVATE)
        syncCodeEditText.setText(sharedPref.getString("SYNC_CODE", ""))

        pairButton.setOnClickListener {
            val code = syncCodeEditText.text.toString().trim()
            if (code.length == 6) {
                with (sharedPref.edit()) {
                    putString("SYNC_CODE", code)
                    apply()
                }
                Toast.makeText(this, "Device Paired Successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Code must be 6 characters", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun requestSmsPermissions() {
        val permissions = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), SMS_PERMISSION_CODE)
        }
    }
}
