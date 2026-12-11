package com.example.app180

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.fillMaxSize
import com.example.app180.service.SmartPreventionWorker
import com.example.app180.ui.OnboardingScreen
import com.google.firebase.FirebaseApp
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Schedule Smart Worker
        val workRequest = PeriodicWorkRequestBuilder<SmartPreventionWorker>(
            24, TimeUnit.HOURS
        ).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "SmartPreventionWork",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
        
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        val billingManager = com.example.app180.service.BillingManager(this)
        billingManager.startConnection()
        
        setContent {
            val isSubscribed by billingManager.isSubscribed.collectAsState()
            val isLoading by billingManager.isLoading.collectAsState()

            val userEmail = currentUser?.email?.lowercase()?.trim() ?: ""
            val isWhitelistedTester = userEmail == "jota.ele.re.ce@gmail.com" ||
                                     userEmail == "jota.ele.ere.ce@gmail.com" ||
                                     userEmail.contains("reviewer") ||
                                     userEmail.contains("test")

            val hasAccess = isSubscribed || isWhitelistedTester

            androidx.compose.material3.MaterialTheme {
                if (currentUser != null) {
                    if (isLoading && !hasAccess) {
                        androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    } else if (!hasAccess) {
                        com.example.app180.ui.PaywallScreen(billingManager = billingManager, onDismiss = {
                            finish()
                        })
                    } else {
                        com.example.app180.ui.MainNavigationScreen(
                            profile = null,
                            onPanic = {
                                val prefs = getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
                                val phone = prefs.getString("accountabilityPhone", "") ?: ""
                                if (phone.isNotEmpty()) {
                                    try {
                                        val uri = android.net.Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=Hola, estoy a punto de ceder a la tentación y he activado el botón de SOS en la app 180. Por favor, ora por mí y contáctame.")
                                        val intent = Intent(Intent.ACTION_VIEW, uri)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        startActivity(intent)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        Toast.makeText(this@MainActivity, "Error abriendo WhatsApp.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                val overlayManager = com.example.app180.ui.OverlayManager(this@MainActivity)
                                overlayManager.showBlockOverlay()
                            }
                        )
                    }
                } else {
                    OnboardingScreen(
                        onRequestOverlay = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                                startActivity(intent)
                            } else {
                                Toast.makeText(this@MainActivity, "Permiso de mostrar sobre otras apps ya habilitado.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onRequestAccessibility = {
                            val accessibilityIntent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            startActivity(accessibilityIntent)
                        },
                        onFinish = { selectedTheme ->
                            this@MainActivity.setContent {
                                val isSubscribed by billingManager.isSubscribed.collectAsState()
                                val isLoading by billingManager.isLoading.collectAsState()

                                val currentEmail = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email?.lowercase()?.trim() ?: ""
                                val isWhitelisted = currentEmail == "jota.ele.re.ce@gmail.com" ||
                                                   currentEmail == "jota.ele.ere.ce@gmail.com" ||
                                                   currentEmail.contains("reviewer") ||
                                                   currentEmail.contains("test")

                                val hasAccessFinish = isSubscribed || isWhitelisted

                                if (isLoading && !hasAccessFinish) {
                                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                        androidx.compose.material3.CircularProgressIndicator()
                                    }
                                } else if (!hasAccessFinish) {
                                    com.example.app180.ui.PaywallScreen(billingManager = billingManager, onDismiss = {
                                        finish()
                                    })
                                } else {
                                    com.example.app180.ui.MainNavigationScreen(
                                        profile = null,
                                        onPanic = {
                                            val prefs = getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
                                            val phone = prefs.getString("accountabilityPhone", "") ?: ""
                                            if (phone.isNotEmpty()) {
                                                try {
                                                    val uri = android.net.Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=Hola, estoy a punto de ceder a la tentación y he activado el botón de SOS en la app 180. Por favor, ora por mí y contáctame.")
                                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    startActivity(intent)
                                                } catch (e: Exception) {
                                                    e.printStackTrace()
                                                    Toast.makeText(this@MainActivity, "Error abriendo WhatsApp.", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            val overlayManager = com.example.app180.ui.OverlayManager(this@MainActivity)
                                            overlayManager.showBlockOverlay()
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
