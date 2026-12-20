package com.example.clockmuse

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private var selectedStyle = 0
    private var selectedColor = 0
    private lateinit var preview: TextView
    private lateinit var status: TextView
    private val clockColors = intArrayOf(Color.rgb(225,198,139), Color.WHITE, Color.rgb(194,181,255), Color.rgb(180,225,242), Color.rgb(155,255,208))
    private val colorNames = arrayOf("Gold","White","Lavender","Ice blue","Mint")
    private val styleNames = arrayOf("Classic","Stacked","Analog","Outline","Neon","Minimal")
    private val clockTick = object : Runnable {
        override fun run() {
            if (::preview.isInitialized) updatePreview()
            preview.postDelayed(this, 60_000L - (System.currentTimeMillis() % 60_000L))
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("clockmuse", MODE_PRIVATE)
        selectedStyle = prefs.getInt("style",0).coerceIn(styleNames.indices)
        selectedColor = prefs.getInt("color",0).coerceIn(clockColors.indices)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22),dp(28),dp(22),dp(26))
            setBackgroundColor(Color.rgb(10,10,14))
        }
        page.addView(label("CLOCKMUSE FREE",clockColors[0],13f))
        page.addView(TextView(this).apply {
            text = "Make your screen yours."
            textSize = 27f
            typeface = Typeface.create("sans-serif-medium",Typeface.NORMAL)
            setTextColor(Color.WHITE)
            setPadding(0,dp(12),0,dp(5))
        })
        page.addView(label("Free clock styles, live wallpaper and edge effects.",Color.LTGRAY,14f))
        preview = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 52f
            typeface = Typeface.create("sans-serif-light",Typeface.NORMAL)
            setPadding(dp(10),dp(42),dp(10),dp(42))
            setBackgroundColor(Color.BLACK)
        }
        page.addView(preview,LinearLayout.LayoutParams(-1,dp(220)).apply { topMargin=dp(22); bottomMargin=dp(20) })
        page.addView(section("CLOCK DESIGNS"))
        styleNames.toList().chunked(3).forEach { group ->
            val row = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
            group.forEach { name ->
                val index = styleNames.indexOf(name)
                row.addView(choiceButton(name) { selectedStyle=index; saveAndRefresh() })
            }
            page.addView(row,LinearLayout.LayoutParams(-1,-2))
        }
        page.addView(section("ACCENT COLOUR"))
        colorNames.toList().chunked(3).forEach { group ->
            val row = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
            group.forEach { name ->
                val index = colorNames.indexOf(name)
                row.addView(choiceButton(name) { selectedColor=index; saveAndRefresh() })
            }
            page.addView(row,LinearLayout.LayoutParams(-1,-2))
        }
        page.addView(actionButton("SET LIVE WALLPAPER") {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,ComponentName(this@MainActivity,ClockWallpaperService::class.java))
            }
            try { startActivity(intent) } catch (_: Exception) { startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)) }
        })
        page.addView(actionButton("OPEN FULL-SCREEN CLOCK") { startActivity(Intent(this,AodScreenActivity::class.java)) })
        page.addView(actionButton("ENABLE EDGE LIGHTS") { enableEdgeLights() })
        page.addView(actionButton("ENABLE MUSIC PLAYBACK ACCESS") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) })
        page.addView(actionButton("STOP EDGE LIGHTS") { stopService(Intent(this,EdgeLightService::class.java)); status.text="Edge lights stopped." })
        status = label("Choose a design, then apply it. Edge lights need display-over-other-apps permission.",Color.GRAY,12f)
        status.setPadding(0,dp(14),0,0)
        page.addView(status)
        page.addView(label("Note: full-screen clock keeps the display awake while open. A true screen-off AOD depends on device hardware and software.",Color.GRAY,11f).apply { setPadding(0,dp(12),0,0) })
        setContentView(ScrollView(this).apply { isFillViewport=true; addView(page) })
        saveAndRefresh()
    }
    override fun onResume() {
        super.onResume()
        if (::preview.isInitialized) { preview.removeCallbacks(clockTick); clockTick.run() }
        if (::status.isInitialized && Build.VERSION.SDK_INT>=Build.VERSION_CODES.M) {
            status.text=if (Settings.canDrawOverlays(this)) "Overlay permission granted. Edge lights are ready." else "Edge lights need display-over-other-apps permission."
        }
    }
    override fun onPause() { if (::preview.isInitialized) preview.removeCallbacks(clockTick); super.onPause() }
    override fun onDestroy() { if (::preview.isInitialized) preview.removeCallbacks(clockTick); super.onDestroy() }
    private fun enableEdgeLights() {
        if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))
            return
        }
        val intent=Intent(this,EdgeLightService::class.java)
        if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        status.text="Edge lights started. Use Stop Edge Lights to turn them off."
    }
    private fun saveAndRefresh() {
        getSharedPreferences("clockmuse",MODE_PRIVATE).edit().putInt("style",selectedStyle).putInt("color",selectedColor).apply()
        updatePreview()
    }
    private fun updatePreview() {
        val now=Date()
        val time=SimpleDateFormat("HH:mm",Locale.getDefault()).format(now)
        val date=SimpleDateFormat("EEEE  •  dd MMM",Locale.getDefault()).format(now).uppercase(Locale.getDefault())
        preview.setTextColor(clockColors[selectedColor])
        preview.text=when(selectedStyle) {
            1 -> "${time.substring(0,2)}\n${time.substring(3,5)}\n\n$date"
            2 -> "◷\n$time\n\n$date"
            3 -> "${time.replace(":","  ")}\n\n$date"
            4 -> "✧  $time  ✧\n\n$date"
            5 -> "$time\n$date"
            else -> "$time\n\n$date"
        }
        preview.textSize=if(selectedStyle==1) 46f else 42f
    }
    private fun section(text:String)=label(text,clockColors[0],12f).apply { setPadding(0,dp(14),0,dp(4)) }
    private fun label(text:String,color:Int,size:Float)=TextView(this).apply { this.text=text; setTextColor(color); textSize=size }
    private fun choiceButton(text:String,action:()->Unit)=Button(this).apply {
        this.text=text; textSize=10f; isAllCaps=false; setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(37,37,45)); setPadding(dp(2),dp(3),dp(2),dp(3))
        layoutParams=LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(2),dp(3),dp(2),dp(3)) }
        setOnClickListener { action() }
    }
    private fun actionButton(text:String,action:()->Unit)=Button(this).apply {
        this.text=text; textSize=13f; isAllCaps=false; setTextColor(Color.BLACK); setBackgroundColor(clockColors[0])
        layoutParams=LinearLayout.LayoutParams(-1,dp(52)).apply { topMargin=dp(10) }
        setOnClickListener { action() }
    }
    private fun dp(value:Int)=(value*resources.displayMetrics.density).toInt()
}