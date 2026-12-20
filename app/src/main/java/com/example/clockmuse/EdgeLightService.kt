package com.example.clockmuse

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ComponentName
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.SweepGradient
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager

/** Optional edge overlay. Idle mode is static; pulse runs only during media playback. */
class EdgeLightService : Service() {
    private lateinit var windowManager: WindowManager
    private var edgeView: EdgeOverlayView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val mediaPoll = object : Runnable {
        override fun run() {
            edgeView?.setMusicActive(isMusicPlaying())
            handler.postDelayed(this, 5_000L)
        }
    }
    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(44, buildNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopSelf()
            return START_NOT_STICKY
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (edgeView == null) {
            val view = EdgeOverlayView()
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP or Gravity.START }
            try {
                windowManager.addView(view, params)
                edgeView = view
            } catch (_: Exception) {
                stopSelf()
                return START_NOT_STICKY
            }
        }
        handler.removeCallbacks(mediaPoll)
        mediaPoll.run()
        return START_NOT_STICKY
    }
    override fun onDestroy() {
        handler.removeCallbacks(mediaPoll)
        edgeView?.let { try { windowManager.removeView(it) } catch (_: Exception) { } }
        edgeView = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
    private fun isMusicPlaying(): Boolean = try {
        val manager = getSystemService(MEDIA_SESSION_SERVICE) as MediaSessionManager
        val sessions = manager.getActiveSessions(ComponentName(this, MediaMonitorService::class.java))
        sessions.any { it.playbackState?.state == PlaybackState.STATE_PLAYING }
    } catch (_: SecurityException) { false } catch (_: Exception) { false }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("clockmuse_edge", "ClockMuse edge lights", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }
    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 1, Intent(this, EdgeLightService::class.java).setAction("STOP"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, "clockmuse_edge") else Notification.Builder(this)
        return builder.setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("ClockMuse edge lights")
            .setContentText("Optional edge effect is active. Tap Stop to turn it off.")
            .setContentIntent(open).setOngoing(true)
            .addAction(Notification.Action.Builder(
                android.graphics.drawable.Icon.createWithResource(this, android.R.drawable.ic_media_pause), "Stop", stop
            ).build()).build()
    }
    inner class EdgeOverlayView : View(this@EdgeLightService) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        private val edgeRect = RectF()
        private var edgeShader: SweepGradient? = null
        private var musicActive = false
        private var pulseVisible = true
        private val colors = intArrayOf(Color.rgb(30,185,255), Color.rgb(180,110,255), Color.rgb(255,190,95), Color.rgb(30,185,255))
        private val pulse = object : Runnable {
            override fun run() {
                if (!musicActive) return
                pulseVisible = !pulseVisible
                invalidate()
                postDelayed(this, 650L)
            }
        }
        init { setBackgroundColor(Color.TRANSPARENT) }
        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w,h,oldw,oldh)
            val inset = 16f * resources.displayMetrics.density
            edgeRect.set(inset,inset,w-inset,h-inset)
            edgeShader = SweepGradient(w/2f,h/2f,colors,null)
        }
        fun setMusicActive(active: Boolean) {
            if (musicActive == active) return
            musicActive = active
            removeCallbacks(pulse)
            pulseVisible = true
            if (active) post(pulse)
            invalidate()
        }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            paint.strokeWidth = if (musicActive) 6f else 4f
            paint.alpha = if (!musicActive) 105 else if (pulseVisible) 190 else 85
            paint.shader = edgeShader
            canvas.drawRoundRect(edgeRect,32f,32f,paint)
            paint.shader = null
            paint.alpha = 255
        }
        override fun onDetachedFromWindow() {
            removeCallbacks(pulse)
            super.onDetachedFromWindow()
        }
    }
}