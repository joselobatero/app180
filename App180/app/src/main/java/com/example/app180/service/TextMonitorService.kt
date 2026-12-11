package com.example.app180.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.app180.ui.OverlayManager

class TextMonitorService : AccessibilityService() {

    private lateinit var overlayManager: OverlayManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val blacklistedKeywords = listOf(
        "onlyfans",
        "pornhub",
        "xvideos",
        "nsfw",
        "porno",
        "porn",
        "xxx"
    )

    private val suggestiveKeywords = listOf(
        "bikini",
        "lencería",
        "sensual",
        "sexy",
        "erótic",
        "erotic"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        overlayManager = OverlayManager(this)

        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 100
        }
        this.serviceInfo = info
        Log.d("TextMonitorService", "Servicio de accesibilidad conectado y listo.")
    }

    private val educationalKeywords = listOf(
        "adicción", "addiction", "terry crews", "consecuencias", "neurociencia",
        "impacto", "daño", "recuperación", "recovery", "fight the new drug",
        "sugel", "matrimonio", "salud mental", "cerebro"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val activePackage = rootInActiveWindow?.packageName?.toString() ?: return
        
        // Skip scanning our own app and system UI to prevent infinite loops
        if (activePackage == "com.legacy.app180" || 
            activePackage == "com.example.app180" || 
            activePackage == "com.android.systemui" || 
            activePackage.contains("inputmethod") ||
            activePackage.contains("launcher") || 
            activePackage == "android") return

        // ENFORCE 7-MINUTE BLOCK
        val sharedPrefs = getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
        
        val freePassUntil = sharedPrefs.getLong("freePassUntil", 0L)
        if (System.currentTimeMillis() < freePassUntil) {
            // User is currently in the 15-second grace period to pick a song. Do not enforce block.
            return
        }

        val blockEndTime = sharedPrefs.getLong("blockEndTime", 0L)
        if (System.currentTimeMillis() < blockEndTime) {
            // Trap triggered! Return home and show block screen
            performGlobalAction(GLOBAL_ACTION_HOME)
            mainHandler.post { 
                val blockIntent = android.content.Intent(this, com.example.app180.BlockActivity::class.java).apply {
                    flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(blockIntent)
            }
            return
        }

        val rootNode = rootInActiveWindow ?: return
        
        // Collect all text from the screen
        val screenTextBuilder = java.lang.StringBuilder()
        collectTextFromNodes(rootNode, screenTextBuilder)
        val fullScreenText = screenTextBuilder.toString()
        
        // Check for educational context
        val isEducational = educationalKeywords.any { fullScreenText.contains(it) }
        
        // Define messaging apps where context might just be conversation
        val isMessagingApp = activePackage.contains("whatsapp") || 
                             activePackage.contains("telegram") || 
                             activePackage.contains("orca") || 
                             activePackage.contains("instagram")
                             
        val incognitoKeywords = listOf("incógnito", "incognito", "inprivate", "private tab")
        if (incognitoKeywords.any { fullScreenText.contains(it) }) {
            Log.w("TextMonitorService", "ADVERTENCIA: Incógnito detectado. Mostrando advertencia.")
            mainHandler.post { overlayManager.showWarningOverlay("ADVERTENCIA. Aquí puede haber contenido que te haga mal.") }
            return
        }
        
        if (!isEducational) {
            // Check for explicit/blacklisted content
            for (keyword in blacklistedKeywords) {
                if (Regex("\\b$keyword\\b").containsMatchIn(fullScreenText)) {
                    if (isMessagingApp) {
                        Log.w("TextMonitorService", "ALERTA (Mensajería): Palabra prohibida detectada ($keyword). Mostrando advertencia.")
                        mainHandler.post { overlayManager.showWarningOverlay("Este contenido puede hacerte tropezar. Recuerda por quién estás luchando. Puedes limpiar tus redes sociales para proteger tus ojos.") }
                    } else {
                        Log.w("TextMonitorService", "ALERTA: Palabra prohibida detectada ($keyword). Lanzando bloqueo.")
                        mainHandler.post { overlayManager.showBlockOverlay("Bloqueo causado porque había contenido explícito relacionado con: $keyword") }
                    }
                    return
                }
            }

            // Check for suggestive content
            for (keyword in suggestiveKeywords) {
                if (Regex("\\b$keyword\\b").containsMatchIn(fullScreenText)) {
                    Log.w("TextMonitorService", "ADVERTENCIA: Palabra sugerente detectada ($keyword). Lanzando alerta.")
                    mainHandler.post { overlayManager.showWarningOverlay("Este contenido puede hacerte tropezar. Recuerda por quién estás luchando. Puedes limpiar tus redes sociales para proteger tus ojos.") }
                    break
                }
            }
        }
    }

    private fun collectTextFromNodes(node: AccessibilityNodeInfo, builder: java.lang.StringBuilder) {
        val nodeText = node.text?.toString()?.lowercase() ?: node.contentDescription?.toString()?.lowercase()
        if (nodeText != null) {
            builder.append(nodeText).append(" ")
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                collectTextFromNodes(child, builder)
                child.recycle()
            }
        }
    }

    override fun onInterrupt() {
        Log.e("TextMonitorService", "Servicio de accesibilidad interrumpido.")
    }
}
