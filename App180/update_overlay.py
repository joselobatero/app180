import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/OverlayManager.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

target = """    private val layoutParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
        PixelFormat.TRANSLUCENT
    )

    fun showWarningOverlay(customMessage: String? = null) {
        if (isBlocked || warningView != null) return

        val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
        val selectedTheme = sharedPrefs.getString("selectedTheme", "Pausa y Calma (Oscuro)") ?: "Pausa y Calma (Oscuro)"
        
        val isDark = selectedTheme == "Pausa y Calma (Oscuro)"
        val darkBackground = if (isDark) Color.parseColor("#E61A1A1A") else Color.parseColor("#E6FBF9F5") // Semi-transparent bg
        val textLight = if (isDark) Color.parseColor("#FBF9F5") else Color.parseColor("#1F2421")

        // In a real app, inflate a beautiful XML or use Compose for the overlay.
        // For simplicity in this base logic, we create a basic view dynamically.
        val view = TextView(context).apply {
            text = customMessage ?: "🚨 Terreno Peligroso. Te sugerimos salir."
            textSize = 24f
            gravity = Gravity.CENTER
            setBackgroundColor(darkBackground) // Theme background
            setTextColor(textLight)
            setPadding(32, 32, 32, 32)
            
            // Allow user to dismiss the warning (giving them the choice to 180)
            setOnClickListener {
                removeWarningOverlay()
            }
        }

        warningView = view
        windowManager.addView(warningView, layoutParams)
        
        // Auto-remove warning after 2.5 seconds if not clicked
        view.postDelayed({ removeWarningOverlay() }, 2500)
    }"""

replacement = """    private val layoutParams = WindowManager.LayoutParams(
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
        y = 100 // some margin from top
    }

    fun showWarningOverlay(customMessage: String? = null) {
        if (isBlocked || warningView != null) return

        val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
        val selectedTheme = sharedPrefs.getString("selectedTheme", "Pausa y Calma (Oscuro)") ?: "Pausa y Calma (Oscuro)"
        
        val isDark = selectedTheme == "Pausa y Calma (Oscuro)"
        val darkBackground = if (isDark) Color.parseColor("#F01A1A1A") else Color.parseColor("#F0FBF9F5") // Less transparent
        val textLight = if (isDark) Color.parseColor("#FBF9F5") else Color.parseColor("#1F2421")
        val accent = Color.parseColor("#E07A5F") // A warning color

        // Create a popup container
        val container = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            setBackgroundColor(darkBackground)
            setPadding(32, 48, 32, 48)
            gravity = Gravity.CENTER_VERTICAL
            
            // Add elevation/border if possible, or just rely on background
        }

        val textView = TextView(context).apply {
            text = customMessage ?: "🚨 Terreno Peligroso. Te sugerimos salir."
            textSize = 18f
            setTextColor(textLight)
            layoutParams = android.widget.LinearLayout.LayoutParams(
                0,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        val closeBtn = Button(context).apply {
            text = "CERRAR"
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener {
                removeWarningOverlay()
            }
        }
        
        container.addView(textView)
        container.addView(closeBtn)

        warningView = container
        windowManager.addView(warningView, layoutParams)
        
        // Auto-remove warning after 5 seconds if not clicked
        container.postDelayed({ removeWarningOverlay() }, 5000)
    }"""

code = code.replace(target, replacement)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
