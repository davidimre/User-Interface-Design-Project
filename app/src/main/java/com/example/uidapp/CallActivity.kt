package com.example.uidapp


import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class CallActivity : AppCompatActivity() {

    private val CALL_PHONE_PERMISSION = 1001
    private val reminderTimes = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call)

        val backButton: Button = findViewById(R.id.backButton)
        backButton.setOnClickListener {
            saveReminderTimes() // Save reminder times
            val resultIntent = Intent()
            resultIntent.putExtra("reminderTimes", HashMap(reminderTimes))
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        val callButton = findViewById<Button>(R.id.btn_call)
        callButton.setOnClickListener {
            makePhoneCall("1234567890")
        }
    }

    private fun saveReminderTimes() {
        val sharedPreferences = getSharedPreferences("ReminderPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        for ((key, value) in reminderTimes) {
            editor.putString(key, value)
        }
        editor.apply()
        println("Reminder times saved: $reminderTimes")
    }

    private fun makePhoneCall(phoneNumber: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$phoneNumber"))
            startActivity(intent)
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                CALL_PHONE_PERMISSION
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CALL_PHONE_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted! Try the call again.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission denied. Cannot make the call.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
