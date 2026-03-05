package com.example.uidapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DailyScheduleActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var tasks: MutableList<Task>
    private lateinit var notificationBanner: LinearLayout
    private lateinit var notificationText: TextView
    private val reminderTimes = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daily_schedule)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        notificationBanner = findViewById(R.id.doctors_reminder_banner)
        notificationText = findViewById(R.id.tv_doctors_reminder)

        tasks = mutableListOf(
            Task("Take medication", "9:00 AM", false),
            Task("Eat breakfast", "9:30 AM", false),
            Task("Drink water", "10:10 AM", false),
            Task("Doctor's Appointment", "12:00 PM", false),
            Task("Daily Walk", "4:00 PM", false),
            Task("Nighttime Bathroom", "8:00 PM", false)
        )
        loadTaskStates()
        loadReminderTimes()

        val backButton: Button = findViewById(R.id.backButton)
        backButton.setOnClickListener {
            saveReminderTimes()
            saveTaskStates()
            finish()
        }

        taskAdapter = TaskAdapter(tasks) { task ->
            saveTaskStates()
            println("Task updated: $task")
        }
        recyclerView.adapter = taskAdapter

        val editButton: FloatingActionButton = findViewById(R.id.editButton)
        editButton.setOnClickListener {
            val intent = Intent(this, SetRemindersActivity::class.java)
            startActivityForResult(intent, 1)
        }

        showDoctorsAppointmentReminder()
    }

    private fun saveTaskStates() {
        val sharedPreferences = getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        for (task in tasks) {
            editor.putBoolean(task.title, task.isCompleted)
        }
        editor.apply()
        println("Task states saved: $tasks")
    }

    private fun loadTaskStates() {
        val sharedPreferences = getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        tasks.forEach { task ->
            task.isCompleted = sharedPreferences.getBoolean(task.title, false)
        }
        println("Task states loaded: $tasks")
    }

    private fun saveReminderTimes() {
        val sharedPreferences = getSharedPreferences("ReminderPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        tasks.forEach { task ->
            editor.putString("${task.title}_time", task.time)
        }
        editor.apply()
        println("Reminder times saved: $tasks")
    }


    private fun loadReminderTimes() {
        val sharedPreferences = getSharedPreferences("ReminderPrefs", Context.MODE_PRIVATE)
        tasks.forEach { task ->
            sharedPreferences.getString("${task.title}_time", task.time)?.let { savedTime ->
                task.time = savedTime
            }
        }
        println("Reminder times loaded: $tasks")
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            val updatedTimes = data?.getSerializableExtra("reminderTimes") as? HashMap<String, String>
            if (updatedTimes != null) {
                tasks.forEach { task ->
                    updatedTimes[task.title]?.let { newTime ->
                        task.time = newTime
                    }
                }
                saveReminderTimes()
            }

            loadTaskStates()
            loadReminderTimes()
            taskAdapter.notifyDataSetChanged()
        }
    }



    private fun showDoctorsAppointmentReminder() {
        notificationText.text = "You forgot to go to the doctor's appointment."
        notificationBanner.visibility = View.VISIBLE

        // Hide the reminder after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            notificationBanner.visibility = View.GONE
        }, 3000)
    }
}
