package com.example.app180.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun BlockScreen(selectedTheme: String) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
    
    // Trap the back button
    BackHandler {
        // Go home, minimizing our app, BUT we do not let them close this screen
        val homeIntent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_HOME)
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(homeIntent)
    }

    val isDark = selectedTheme == "Pausa y Calma (Oscuro)"
    val darkBackground = if (isDark) Color(0xFF1A1A1A) else Color(0xFFFBF9F5)
    val textLight = if (isDark) Color(0xFFFBF9F5) else Color(0xFF1F2421)
    val cardBg = if (isDark) Color(0xFF2D2D2D) else Color(0xFFFFFFFF)
    
    val accentGreen = when (selectedTheme) {
        "Océano (Azul)" -> Color(0xFF3A7CA5)
        "Atardecer (Cálido)" -> Color(0xFFE07A5F)
        "Serenidad (Claro)" -> Color(0xFF4A6B53)
        else -> Color(0xFF56A67B) // Pausa y Calma
    }

    var secondsRemaining by remember { mutableStateOf(0) }
    var currentBlockMinutes by remember { mutableStateOf(3) }

    LaunchedEffect(Unit) {
        var endTime = sharedPrefs.getLong("blockEndTime", 0L)
        // Force a new block if it's already expired or about to expire
        if (endTime < System.currentTimeMillis() + 1000L) {
            val durationMins = sharedPrefs.getInt("blockDurationMinutes", 3)
            currentBlockMinutes = durationMins
            endTime = System.currentTimeMillis() + (durationMins * 60000L)
            
            sharedPrefs.edit()
                .putLong("blockEndTime", endTime)
                .putInt("blockDurationMinutes", durationMins + 1)
                .commit()
        } else {
            currentBlockMinutes = sharedPrefs.getInt("blockDurationMinutes", 3) - 1
            if (currentBlockMinutes < 3) currentBlockMinutes = 3
        }
        
        while (true) {
            val updatedEndTime = sharedPrefs.getLong("blockEndTime", 0L)
            val now = System.currentTimeMillis()
            val remaining = ((updatedEndTime - now) / 1000).toInt()
            if (remaining <= 0) {
                secondsRemaining = 0
                break
            } else {
                secondsRemaining = remaining
            }
            delay(1000)
        }
    }

    val minutes = secondsRemaining / 60
    val seconds = secondsRemaining % 60
    val timeStr = String.format("%02d:%02d", minutes, seconds)

    if (secondsRemaining <= 0) {
        PostBlockAssessmentScreen(selectedTheme = selectedTheme) {
            (context as? Activity)?.finish()
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(darkBackground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = accentGreen.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Espacio de Pausa",
                        color = accentGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Status Pill
            Surface(
                color = accentGreen.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Box(modifier = Modifier.size(8.dp).background(accentGreen, RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PAUSA DE $currentBlockMinutes MIN", color = accentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            val blockReason = sharedPrefs.getString("blockReason", "") ?: ""
            if (blockReason.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = blockReason,
                    color = androidx.compose.ui.graphics.Color(0xFFE57373),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val relationshipStatus = sharedPrefs.getString("relationshipStatus", "Soltero") ?: "Soltero"
            val mainPurpose = sharedPrefs.getString("mainPurpose", "Quiero vivir con integridad.") ?: "Quiero vivir con integridad."
            val titleText = if (relationshipStatus == "Casado") "Recuerda por quienes estás luchando..." else "Recuerda por qué tomaste este desafío..."
            
            Text(
                text = titleText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textLight,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "\"$mainPurpose\"",
                fontSize = 20.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = accentGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Timer display
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                CircularProgressIndicator(
                    progress = { secondsRemaining / 420f },
                    color = accentGreen,
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 8.dp,
                    trackColor = Color.Transparent
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = accentGreen, modifier = Modifier.size(24.dp))
                    Text(text = timeStr, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = textLight)
                    Text("Espacio seguro activo", fontSize = 12.sp, color = textLight.copy(alpha = 0.6f))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedButton(
                    onClick = { 
                        val newEndTime = sharedPrefs.getLong("blockEndTime", 0L) + 60000L
                        sharedPrefs.edit().putLong("blockEndTime", newEndTime).apply()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accentGreen)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("+1 min")
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Tools Section
            Text(
                "Música de Adoración",
                fontWeight = FontWeight.Bold,
                color = textLight,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(16.dp))

            var searchQuery by remember { mutableStateOf("") }
            
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Escribe una alabanza...") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentGreen,
                    unfocusedBorderColor = cardBg,
                    focusedTextColor = textLight,
                    unfocusedTextColor = textLight
                ),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = accentGreen) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { 
                        if (searchQuery.isNotBlank()) {
                            sharedPrefs.edit().putLong("freePassUntil", System.currentTimeMillis() + 15000L).apply()
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEARCH)
                            intent.setPackage("com.spotify.music")
                            intent.putExtra("query", searchQuery)
                            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Fallback if spotify is not installed
                                val webIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://open.spotify.com/search/$searchQuery"))
                                webIntent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                context.startActivity(webIntent)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = cardBg, contentColor = textLight)
                ) {
                    Text("Spotify", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { 
                        if (searchQuery.isNotBlank()) {
                            sharedPrefs.edit().putLong("freePassUntil", System.currentTimeMillis() + 15000L).apply()
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEARCH)
                            intent.setPackage("com.google.android.youtube")
                            intent.putExtra("query", searchQuery)
                            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                val webIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com/results?search_query=$searchQuery"))
                                webIntent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                context.startActivity(webIntent)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = cardBg, contentColor = textLight)
                ) {
                    Text("YouTube", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scripture
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Default.FormatQuote, contentDescription = null, tint = accentGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "“Por nada estéis afanosos; antes bien, sean conocidas vuestras peticiones delante de Dios en toda oración y ruego, con acción de gracias.”",
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = textLight,
                        lineHeight = 24.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Filipenses 4:6-7", fontWeight = FontWeight.Bold, color = accentGreen)
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun PostBlockAssessmentScreen(selectedTheme: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val isDark = selectedTheme == "Pausa y Calma (Oscuro)"
    val darkBackground = if (isDark) Color(0xFF1A1A1A) else Color(0xFFFBF9F5)
    val textLight = if (isDark) Color(0xFFFBF9F5) else Color(0xFF1F2421)
    val cardBg = if (isDark) Color(0xFF2D2D2D) else Color(0xFFFFFFFF)
    val accentGreen = Color(0xFFE07A5F) // Use a warm color for assessment

    Box(modifier = Modifier.fillMaxSize().background(darkBackground), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("¿Cómo estás ahora?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textLight)
            Spacer(modifier = Modifier.height(32.dp))
            
            val options = listOf(
                "Estoy bien",
                "Sigo luchando",
                "Quiero orar",
                "Necesito hablar con alguien"
            )
            
            options.forEach { option ->
                Button(
                    onClick = {
                        val sharedPrefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
                        sharedPrefs.edit().putBoolean("pendingAssessment", false).apply()
                        
                        if (option == "Necesito hablar con alguien") {
                            val phone = sharedPrefs.getString("accountabilityPhone", "") ?: ""
                            if (phone.isNotBlank()) {
                                val url = "https://api.whatsapp.com/send?phone=$phone&text=He%20solicitado%20apoyo.%20%C2%BFPuedes%20comunicarte%20conmigo%3F"
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                                intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // WhatsApp not installed
                                }
                            }
                        }
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = cardBg, contentColor = textLight),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(4.dp)
                ) {
                    Text(option, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
