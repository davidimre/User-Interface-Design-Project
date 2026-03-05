package com.example.uidapp

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class SetRemindersActivity : AppCompatActivity() {
    private val reminderTimes = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_reminders)

        loadReminderTimes()

        val backButton: Button = findViewById(R.id.backButton)
        backButton.setOnClickListener {
            saveReminderTimes()
            val resultIntent = Intent()
            resultIntent.putExtra("reminderTimes", HashMap(reminderTimes))
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        findViewById<Button>(R.id.setMedicationReminder).setOnClickListener {
            openTimePicker("Take medication")
        }

        findViewById<Button>(R.id.setMealReminder).setOnClickListener {
            openTimePicker("Eat breakfast")
        }

        findViewById<Button>(R.id.setWaterReminder).setOnClickListener {
            openTimePicker("Drink water")
        }

        findViewById<Button>(R.id.setDoctorReminder).setOnClickListener {
            openTimePicker("Doctor's Appointment")
        }

        findViewById<Button>(R.id.setWalkReminder).setOnClickListener {
            openTimePicker("Daily Walk")
        }

        findViewById<Button>(R.id.setNightReminder).setOnClickListener {
            openTimePicker("Nighttime Bathroom")
        }
    }

    private fun openTimePicker(reminderType: String) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            val calendarInstance = Calendar.getInstance()
            calendarInstance.set(Calendar.HOUR_OF_DAY, selectedHour)
            calendarInstance.set(Calendar.MINUTE, selectedMinute)

            val amPm = if (calendarInstance.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            val formattedTime = String.format("%02d:%02d %s", calendarInstance.get(Calendar.HOUR), selectedMinute, amPm)

            if (reminderTimes.containsValue(formattedTime)) {
                Toast.makeText(this, "Time already set for another reminder!", Toast.LENGTH_SHORT).show()
                return@TimePickerDialog
            }

            reminderTimes[reminderType] = formattedTime

            println("Updated reminderTimes: $reminderTimes")

            Toast.makeText(this, "$reminderType set for $formattedTime", Toast.LENGTH_SHORT).show()
        }, hour, minute, false).show()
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


    private fun loadReminderTimes() {
        val sharedPreferences = getSharedPreferences("ReminderPrefs", Context.MODE_PRIVATE)
        for (key in listOf(
            "Take medication",
            "Eat breakfast",
            "Drink water",
            "Doctor's Appointment",
            "Daily Walk",
            "Nighttime Bathroom"
        )) {
            sharedPreferences.getString(key, null)?.let { savedTime ->
                reminderTimes[key] = savedTime
            }
        }
        println("Reminder times loaded: $reminderTimes")
    }

}

