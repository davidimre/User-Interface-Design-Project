package com.example.uidapp
import android.content.Intent
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import java.util.Locale
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator

class LocationTrackingActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var mapContainer: RelativeLayout
    private lateinit var userMarker: ImageView
    private lateinit var goHomeButton: Button
    private lateinit var dangerView: TextView
    private lateinit var waterReminderBanner: RelativeLayout
    private lateinit var tvWaterReminder: TextView
    private val reminderTimes = mutableMapOf<String, String>()
    private val handler = Handler(Looper.getMainLooper())

    private var containerWidth = 0
    private var containerHeight = 0

    private var currentX = 0f
    private var currentY = 0f

    private var isGoingHome = false
    private var isHome = false

    private var dangerActive = true //

    private var currentNotification: String? = null

    private val directions = listOf(
        Direction("Go in front for 200m", 0f, -200f, partialUpdates = true),
        Direction("Turn to the right and go in front for 50m", 50f, 0f, partialUpdates = false),
        Direction("Arrived Home", 0f, 0f, partialUpdates = false)
    )
    private var directionIndex = 0

    private val step = 1f
    private val frameDelay = 40L
    private val pauseAfterDir = 1000L

    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location_tracking)

        mapContainer = findViewById(R.id.mapContainer)
        userMarker = findViewById(R.id.userMarker)
        goHomeButton = findViewById(R.id.goHomeButton)
        dangerView = findViewById(R.id.dangerView)
        waterReminderBanner = findViewById(R.id.waterReminderBanner)
        tvWaterReminder = findViewById(R.id.tv_waterReminder)

        val backButton: Button = findViewById(R.id.backButton)
        backButton.setOnClickListener {
            saveReminderTimes()
            val resultIntent = Intent()
            resultIntent.putExtra("reminderTimes", HashMap(reminderTimes))
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        tts = TextToSpeech(this, this)

        mapContainer.viewTreeObserver.addOnGlobalLayoutListener {
            containerWidth = mapContainer.width
            containerHeight = mapContainer.height

            if (currentX == 0f && currentY == 0f) {
                currentX = containerWidth / 2f
                currentY = containerHeight / 2f
                updateMarkerPosition()

                dangerView.visibility = View.VISIBLE
            }
        }

        goHomeButton.setOnClickListener {
            if (isHome) {
                Toast.makeText(this, "User is already home", Toast.LENGTH_SHORT).show()
            } else {
                isGoingHome = true
                directionIndex = 0
                startNextDirection()
            }
        }

        scheduleDrinkWaterNotification()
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
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Language not supported")
            }
        } else {
            Log.e("TTS", "Initialization failed")
        }
    }

    private fun scheduleDrinkWaterNotification(delay: Long = 2000L) {
        handler.postDelayed({
            showDrinkWaterNotification()
        }, delay)
    }

    private fun showDrinkWaterNotification() {
        tvWaterReminder.text = "Don't forget to drink water!"
        waterReminderBanner.visibility = View.VISIBLE

        handler.postDelayed({
            waterReminderBanner.visibility = View.GONE
        }, 5000)
    }

    private fun startNextDirection() {
        if (!isGoingHome || directionIndex >= directions.size) return

        val dir = directions[directionIndex]

        if (dir.message.contains("Arrived Home", ignoreCase = true)) {
            isHome = true
            isGoingHome = false
            showNotification(dir.message)
            return
        }

        showNotification(dir.message)

        handler.postDelayed({
            movePin(dir)
        }, pauseAfterDir)
    }

    private fun movePin(direction: Direction) {
        val targetX = currentX + direction.dx
        val targetY = currentY + direction.dy
        val totalDist = hypot(direction.dx.toDouble(), direction.dy.toDouble()).toFloat()
        var partial100Shown = false

        handler.post(object : Runnable {
            override fun run() {
                val dx = targetX - currentX
                val dy = targetY - currentY
                val distLeft = hypot(dx, dy)

                if (dangerActive) {
                    dangerView.visibility = View.GONE
                    dangerActive = false
                }

                if (direction.partialUpdates && totalDist >= 200f && !partial100Shown) {
                    val distTraveled = totalDist - distLeft
                    if (distTraveled >= 100f) {
                        val partialMessage = direction.message.replace("200m", "100m")
                        showNotification(partialMessage)
                        partial100Shown = true
                    }
                }

                if (distLeft <= step) {
                    currentX = targetX
                    currentY = targetY
                    clampPosition()
                    updateMarkerPosition()

                    directionIndex++
                    startNextDirection()
                } else {
                    val ratio = step / distLeft
                    currentX += dx * ratio
                    currentY += dy * ratio

                    clampPosition()
                    updateMarkerPosition()

                    handler.postDelayed(this, frameDelay)
                }
            }
        })
    }

    private fun showNotification(message: String) {
        if (currentNotification == message) return
        currentNotification = message
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    private fun clampPosition() {
        currentX = max(0f, min(currentX, containerWidth.toFloat()))
        currentY = max(0f, min(currentY, containerHeight.toFloat()))
    }

    private fun updateMarkerPosition() {
        val params = userMarker.layoutParams as RelativeLayout.LayoutParams
        params.leftMargin = (currentX - userMarker.width / 2).toInt()
        params.topMargin = (currentY - userMarker.height / 2).toInt()
        userMarker.layoutParams = params
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}

data class Direction(
    val message: String,
    val dx: Float,
    val dy: Float,
    val partialUpdates: Boolean
)
