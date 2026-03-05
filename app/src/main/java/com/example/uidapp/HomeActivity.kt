package com.example.uidapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class HomeActivity : AppCompatActivity() {

    private val REQUEST_CODE_SPEECH_INPUT = 1
    private val REQUEST_CODE_RECORD_AUDIO = 2

    private lateinit var notificationBanner: LinearLayout
    private lateinit var notificationText: TextView
    private lateinit var secondNotificationBanner: LinearLayout
    private lateinit var secondNotificationText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        notificationBanner = findViewById(R.id.notification_banner)
        notificationText = findViewById(R.id.tv_notification)
        secondNotificationBanner = findViewById(R.id.second_notification_banner)
        secondNotificationText = findViewById(R.id.tv_second_notification)

        val emergencyCallButton = findViewById<Button>(R.id.btn_emergency_call)
        val voiceConfirmationButton = findViewById<ImageButton>(R.id.btn_voice_confirmation)
        val videoCallButton = findViewById<Button>(R.id.btn_videocall_caregiver)
        val trackLocationButton = findViewById<Button>(R.id.btn_track_location)
        val dailyScheduleButton = findViewById<Button>(R.id.btn_daily_schedule)
        val voiceSearchButton = findViewById<Button>(R.id.btn_voice_search)
        val takeItButton = findViewById<Button>(R.id.btn_take_medication)
        val remindLaterButton = findViewById<Button>(R.id.btn_remind_me_later)

        takeItButton.setOnClickListener {
            notificationBanner.visibility = View.GONE
            Toast.makeText(this, "Medication Confirmed", Toast.LENGTH_SHORT).show()
            showBreakfastReminder()
        }

        remindLaterButton.setOnClickListener {
            notificationBanner.visibility = View.GONE
            Toast.makeText(this, "Reminder Set for Later", Toast.LENGTH_SHORT).show()
            showBreakfastReminder()
        }

        voiceConfirmationButton.setOnClickListener {
            if (SpeechRecognizer.isRecognitionAvailable(this)) {
                startVoiceRecognition()
            } else {
                Toast.makeText(this, "Voice recognition is not available on this device", Toast.LENGTH_SHORT).show()
            }
        }

        emergencyCallButton.setOnClickListener {
            val intent = Intent(this, CallActivity::class.java)
            startActivity(intent)
        }

        videoCallButton.setOnClickListener {
            val intent = Intent(this, VideoCallActivity::class.java)
            startActivity(intent)
        }

        trackLocationButton.setOnClickListener {
            val intent = Intent(this, LocationTrackingActivity::class.java)
            startActivity(intent)
        }

        dailyScheduleButton.setOnClickListener {
            val intent = Intent(this, DailyScheduleActivity::class.java)
            startActivity(intent)
        }

        voiceSearchButton.setOnClickListener {
            val intent = Intent(this, VoiceSearchActivity::class.java)
            startActivity(intent)
        }

        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_CODE_RECORD_AUDIO)
        }
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now to confirm")

        try {
            startActivityForResult(intent, REQUEST_CODE_SPEECH_INPUT)
        } catch (e: Exception) {
            Toast.makeText(this, "An error occurred while starting voice recognition", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_SPEECH_INPUT && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val recognizedText = result?.get(0) ?: ""

            if (recognizedText.contains("take", ignoreCase = true)) {
                notificationBanner.visibility = View.GONE
                Toast.makeText(this, "Medication Confirmed via Voice Command", Toast.LENGTH_SHORT).show()
                showBreakfastReminder()
            } else if (recognizedText.contains("remind", ignoreCase = true)) {
                Toast.makeText(this, "Reminder Set via Voice Command", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Unrecognized command: $recognizedText", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showBreakfastReminder() {
        Handler(Looper.getMainLooper()).postDelayed({
            secondNotificationText.text = "You forgot to have breakfast"

            secondNotificationBanner.visibility = View.VISIBLE

            Handler(Looper.getMainLooper()).postDelayed({
                secondNotificationBanner.visibility = View.GONE
            }, 3000)
        }, 5000)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_RECORD_AUDIO) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Microphone permission granted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Microphone permission is required for voice recognition", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
