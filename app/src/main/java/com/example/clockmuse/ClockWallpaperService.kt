package com.example.clockmuse

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

class ClockWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = ClockEngine()

    inner class ClockEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private val background = Paint().apply { color = Color.BLACK }
        private val clock = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        private val detail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        private val tick = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) handler.postDelayed(this, 60_000L)
            }
        }
        override fun onVisibilityChanged(visibleNow: Boolean) {
            visible = visibleNow
            handler.removeCallbacks(tick)
            if (visible) tick.run()
        }
        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            drawFrame()
        }
        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(tick)
            super.onSurfaceDestroyed(holder)
        }
        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(tick)
            super.onDestroy()
        }
        private fun drawFrame() {
            var canvas: Canvas? = null
            try {
                canvas = surfaceHolder.lockCanvas() ?: return
                val w = canvas.width.toFloat()
                val h = canvas.height.toFloat()
                canvas.drawRect(0f, 0f, w, h, background)
                val prefs = getSharedPreferences("clockmuse", MODE_PRIVATE)
                val style = prefs.getInt("style", 0)
                val color = when (prefs.getInt("color", 0)) {
                    1 -> Color.WHITE
                    2 -> Color.rgb(194, 181, 255)
                    3 -> Color.rgb(180, 225, 242)
                    4 -> Color.rgb(155, 255, 208)
                    else -> Color.rgb(225, 198, 139)
                }
                clock.color = color
                detail.color = color
                val now = Date()
                val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
                val day = SimpleDateFormat("EEEE  •  dd MMM", Locale.getDefault()).format(now).uppercase(Locale.getDefault())
                val minuteBucket = Calendar.getInstance().get(Calendar.MINUTE) / 5
                val shiftX = ((minuteBucket % 3) - 1) * w * .006f
                val shiftY = (((minuteBucket + 1) % 3) - 1) * h * .004f
                val cx = w / 2f + shiftX
                val cy = h / 2f + shiftY
                detail.textSize = w * .035f
                when (style) {
                    1 -> {
                        clock.textSize = w * .25f
                        canvas.drawText(time.substring(0, 2), cx, cy - h * .015f, clock)
                        canvas.drawText(time.substring(3, 5), cx, cy + h * .16f, clock)
                        detail.textSize = w * .032f
                        canvas.drawText(day, cx, cy + h * .25f, detail)
                    }
                    2 -> drawAnalog(canvas, cx, cy, minOf(w, h) * .24f, color, now)
                    3 -> {
                        clock.style = Paint.Style.STROKE
                        clock.strokeWidth = 2f
                        clock.textSize = w * .20f
                        canvas.drawText(time, cx, cy + h * .035f, clock)
                        clock.style = Paint.Style.FILL
                        canvas.drawText(day, cx, cy + h * .10f, detail)
                    }
                    4 -> {
                        clock.textSize = w * .18f
                        clock.setShadowLayer(18f, 0f, 0f, color)
                        canvas.drawText("✧  $time  ✧", cx, cy, clock)
                        clock.clearShadowLayer()
                        canvas.drawText(day, cx, cy + h * .075f, detail)
                    }
                    5 -> {
                        clock.textSize = w * .19f
                        canvas.drawText(time, cx, cy, clock)
                        detail.textSize = w * .026f
                        canvas.drawText(day, cx, cy + h * .055f, detail)
                    }
                    else -> {
                        clock.textSize = w * .22f
                        canvas.drawText(time, cx, cy, clock)
                        canvas.drawText(day, cx, cy + h * .065f, detail)
                    }
                }
            } catch (_: Exception) {
            } finally {
                if (canvas != null) surfaceHolder.unlockCanvasAndPost(canvas)
            }
        }
        private fun drawAnalog(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int, now: Date) {
            val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawCircle(cx, cy, radius, ring)
            for (i in 0 until 12) {
                val a = Math.toRadians(i * 30.0 - 90.0)
                val inner = radius * .84f
                val outer = radius * .96f
                canvas.drawLine(
                    cx + cos(a).toFloat() * inner, cy + sin(a).toFloat() * inner,
                    cx + cos(a).toFloat() * outer, cy + sin(a).toFloat() * outer, ring
                )
            }
            val cal = Calendar.getInstance().apply { time = now }
            val hour = (cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60.0) * 30.0 - 90.0
            val minute = cal.get(Calendar.MINUTE) * 6.0 - 90.0
            val hands = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                strokeCap = Paint.Cap.ROUND
            }
            fun hand(angle: Double, length: Float, width: Float) {
                hands.strokeWidth = width
                val a = Math.toRadians(angle)
                canvas.drawLine(cx, cy, cx + cos(a).toFloat() * length, cy + sin(a).toFloat() * length, hands)
            }
            hand(hour, radius * .52f, 7f)
            hand(minute, radius * .76f, 4f)
            canvas.drawCircle(cx, cy, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
        }
    }
}
