package com.netfa.app.display

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

/**
 * Experimental probe only. It tests whether an accessibility overlay can remain
 * visible during the device's screen-off/AOD transition. It does not keep the
 * display awake and cannot force Android's hardware Doze display to render apps.
 */
class AodOverlayProbeService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var overlay: FrameLayout? = null
    private var clockView: TextView? = null
    private var dateView: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var registered = false
    private val startedAt = System.currentTimeMillis()

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    Log.i(TAG, "SCREEN_OFF received; scheduling overlay attempt")
                    handler.postDelayed({ showProbe() }, 500L)
                }
                Intent.ACTION_SCREEN_ON -> {
                    // Accessibility overlays are ordinary system-window overlays,
                    // not part of Samsung's hardware AOD. Remove immediately when
                    // the display wakes so the probe never covers other apps.
                    Log.i(TAG, "Screen waking; removing probe overlay")
                    removeProbe()
                }
                Intent.ACTION_USER_PRESENT -> {
                    Log.i(TAG, "User unlocked; ensuring probe overlay is removed")
                    removeProbe()
                }
            }
        }
    }

    private val ticker = object : Runnable {
        override fun run() {
            updateClock()
            // Small periodic movement is only a burn-in precaution for testing.
            val minute = System.currentTimeMillis() / 60_000L
            val params = layoutParams
            val root = overlay
            if (params != null && root != null) {
                params.x = (sin(minute.toDouble() * 1.7) * dp(7)).toInt()
                params.y = (sin(minute.toDouble() * 2.3) * dp(9)).toInt()
                runCatching { windowManager?.updateViewLayout(root, params) }
            }
            handler.postDelayed(this, 60_000L)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(screenReceiver, filter)
        }
        registered = true
        Log.i(TAG, "AOD overlay probe service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = removeProbe()

    private fun showProbe() {
        if (overlay != null) return
        val root = FrameLayout(this).apply { setBackgroundColor(Color.TRANSPARENT) }
        val stack = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        clockView = TextView(this).apply {
            setTextColor(Color.rgb(190, 225, 255))
            textSize = 42f
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        dateView = TextView(this).apply {
            setTextColor(Color.rgb(130, 150, 170))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }
        stack.addView(clockView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        stack.addView(dateView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        stack.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )
        root.addView(stack)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            title = "NETFA AOD compatibility probe"
        }
        try {
            windowManager?.addView(root, params)
            overlay = root
            layoutParams = params
            updateClock()
            handler.removeCallbacks(ticker)
            handler.postDelayed(ticker, 60_000L)
            Log.i(TAG, "Overlay addView succeeded; uptimeMs=${System.currentTimeMillis() - startedAt}")
        } catch (error: Exception) {
            Log.e(TAG, "Overlay addView failed", error)
            overlay = null
            layoutParams = null
        }
    }

    private fun updateClock() {
        val now = Date()
        clockView?.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        val battery = getSystemService(BATTERY_SERVICE) as BatteryManager
        val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val batteryText = if (level in 0..100) " • $level%" else ""
        dateView?.text = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now) +
            batteryText + " • NETFA TEST"
    }

    private fun removeProbe() {
        handler.removeCallbacks(ticker)
        overlay?.let { view ->
            runCatching { windowManager?.removeView(view) }
                .onFailure { Log.w(TAG, "Overlay removal issue", it) }
        }
        overlay = null
        clockView = null
        dateView = null
        layoutParams = null
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        removeProbe()
        if (registered) runCatching { unregisterReceiver(screenReceiver) }
        registered = false
        super.onDestroy()
    }

    companion object {
        private const val TAG = "NETFA-AOD-Probe"
    }
}
