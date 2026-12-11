package com.example.app180.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class OverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var warningView: View? = null
    private var isBlocked = false
    private var lastWarningTime = 0L

    private val warningLayoutParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        y = 50 // small margin from top
    }

    fun showWarningOverlay(customMessage: String? = null) {
        if (isBlocked || warningView != null) return
        
        // Throttle warnings to once every 60 seconds to avoid annoyance for legitimate use cases (e.g. Incognito for Web Dev)
        val now = System.currentTimeMillis()
        if (now - lastWarningTime < 60000) return
        lastWarningTime = now

        val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
        val selectedTheme = sharedPrefs.getString("selectedTheme", "Pausa y Calma (Oscuro)") ?: "Pausa y Calma (Oscuro)"
        
        val isDark = selectedTheme == "Pausa y Calma (Oscuro)"
        val darkBackground = if (isDark) Color.parseColor("#F21A1A1A") else Color.parseColor("#F2FBF9F5")
        val textLight = if (isDark) Color.parseColor("#FBF9F5") else Color.parseColor("#1F2421")

        // Create a popup container
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(darkBackground)
            setPadding(32, 48, 32, 48)
            gravity = Gravity.CENTER_VERTICAL
            
            // Allow user to dismiss the warning by clicking it
            setOnClickListener {
                removeWarningOverlay()
            }
        }

        val textView = TextView(context).apply {
            text = customMessage ?: "Advertencia. Terreno Peligroso."
            textSize = 16f
            setTextColor(textLight)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        val closeBtn = Button(context).apply {
            text = "X"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#E07A5F"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = 16
            }
            setOnClickListener {
                removeWarningOverlay()
            }
        }
        
        container.addView(textView)
        container.addView(closeBtn)

        // Add a wrapper to give it some side margins
        val wrapper = FrameLayout(context).apply {
            val padding = 32
            setPadding(padding, padding, padding, padding)
            addView(container)
        }

        warningView = wrapper
        windowManager.addView(warningView, warningLayoutParams)
        
        // Auto-remove warning after 4 seconds if not clicked
        wrapper.postDelayed({ removeWarningOverlay() }, 4000)
    }

    private fun removeWarningOverlay() {
        warningView?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
            warningView = null
        }
    }

    fun showBlockOverlay(reason: String? = null) {
        if (isBlocked) return
        isBlocked = true
        removeWarningOverlay() // Clear warning if present

        val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
        sharedPrefs.edit()
            .putLong("lastIncidentDate", System.currentTimeMillis())
            .putBoolean("pendingAssessment", true)
            .putString("blockReason", reason ?: "Bloqueo de seguridad preventivo")
            .apply()

        // Start the beautiful Compose BlockActivity
        val blockIntent = Intent(context, com.example.app180.BlockActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        context.startActivity(blockIntent)

        // Reset isBlocked after a slight delay so it can trigger again later if needed
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            isBlocked = false
        }, 5000)
    }
}
