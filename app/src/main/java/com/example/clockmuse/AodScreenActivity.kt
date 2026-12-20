package com.example.clockmuse

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AodScreenActivity : Activity() {
    private lateinit var clock: TextView
    private val updater = object : Runnable {
        override fun run() {
            renderClock()
            if (::clock.isInitialized) {
                val delay = 60_000L - (System.currentTimeMillis() % 60_000L)
                clock.postDelayed(this, delay)
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.attributes = window.attributes.apply { screenBrightness = 0.12f }
        clock = TextView(this).apply {
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setOnClickListener { finish() }
            contentDescription = "Full-screen clock. Tap to close."
        }
        setContentView(clock)
        updater.run()
    }
    override fun onDestroy() {
        if (::clock.isInitialized) clock.removeCallbacks(updater)
        super.onDestroy()
    }
    private fun renderClock() {
        val prefs = getSharedPreferences("clockmuse", MODE_PRIVATE)
        val color = when (prefs.getInt("color", 0)) {
            1 -> Color.WHITE
            2 -> Color.rgb(194, 181, 255)
            3 -> Color.rgb(180, 225, 242)
            4 -> Color.rgb(155, 255, 208)
            else -> Color.rgb(225, 198, 139)
        }
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val date = SimpleDateFormat("EEEE  •  dd MMM", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault())
        clock.setTextColor(color)
        clock.textSize = 50f
        clock.text = when (prefs.getInt("style", 0)) {
            1 -> "${time.substring(0, 2)}\n${time.substring(3, 5)}\n\n$date"
            2 -> "◷\n$time\n\n$date"
            3 -> "${time.replace(":", "  ")}\n\n$date"
            4 -> "✧  $time  ✧\n\n$date"
            5 -> "$time\n$date"
            else -> "$time\n\n$date"
        }
        clock.alpha = .88f
        clock.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }
}
