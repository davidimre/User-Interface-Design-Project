package com.example.uidapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class VoiceSearchActivity : AppCompatActivity() {
    private val RQ_SPEECH_RECOGNITION = 102
    private lateinit var btnButton: Button
    private lateinit var tvText: TextView
    private lateinit var nighttimeReminderBanner: LinearLayout
    private lateinit var nighttimeReminderText: TextView
    private val reminderTimes = mutableMapOf<String, String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_voice)

        btnButton = findViewById(R.id.btn_button)
        tvText = findViewById(R.id.tv_text)
        nighttimeReminderBanner = findViewById(R.id.nighttime_reminder_banner)
        nighttimeReminderText = findViewById(R.id.tv_nighttime_reminder)

        val backButton: Button = findViewById(R.id.backButton)
        backButton.setOnClickListener {
            saveReminderTimes()
            val resultIntent = Intent()
            resultIntent.putExtra("reminderTimes", HashMap(reminderTimes))
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        btnButton.setOnClickListener {
            askSpeechInput()
        }

        showNighttimeReminder()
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RQ_SPEECH_RECOGNITION && resultCode == Activity.RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val recognizedText = result?.get(0).toString()

            tvText.text = recognizedText

            searchGoogle(recognizedText)
        }
    }

    private fun askSpeechInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition is not available", Toast.LENGTH_SHORT).show()
        } else {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say Something")
            startActivityForResult(i, RQ_SPEECH_RECOGNITION)
        }
    }

    private fun searchGoogle(query: String) {
        val url = "https://www.google.com/search?q=" + Uri.encode(query)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    private fun showNighttimeReminder() {
        Handler(mainLooper).postDelayed({
            nighttimeReminderBanner.visibility = LinearLayout.VISIBLE
            Toast.makeText(this, "Nighttime reminder displayed", Toast.LENGTH_SHORT).show()

            Handler(mainLooper).postDelayed({
                nighttimeReminderBanner.visibility = LinearLayout.GONE
            }, 5000)
        }, 1000)
    }
}
