package com.example.app180.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app180.data.GamificationManager
import com.example.app180.data.UserProfile

@Composable
fun ProfileScreen(profile: UserProfile?, onThemeChanged: () -> Unit) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
    val gamification = remember { GamificationManager(context) }
    
    var isDark by remember { mutableStateOf(sharedPrefs.getBoolean("isDarkMode", false)) }
    
    val bgColor = if (isDark) Color(0xFF000000) else Color(0xFFF0F2F5)
    val cardBg = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accentGreen = Color(0xFF34D399)

    var gratitudeText by remember { mutableStateOf(sharedPrefs.getString("gratitude_${System.currentTimeMillis() / (1000 * 60 * 60 * 24)}", "") ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Perfil y Configuraciones", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textPrimary)
        Spacer(modifier = Modifier.height(24.dp))

        // Profile Info Card
        Card(colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = accentGreen.copy(alpha = 0.2f), shape = RoundedCornerShape(24.dp), modifier = Modifier.size(64.dp)) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = accentGreen, modifier = Modifier.padding(16.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(profile?.name?.takeIf { it.isNotBlank() } ?: "Guerrero", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Text("Nivel ${gamification.getCurrentLevel()} • ${gamification.getPoints()} Puntos", fontSize = 14.sp, color = textSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Subscription Card
        Text("Suscripción", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary, modifier = Modifier.padding(bottom = 12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Estado: Premium", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/account/subscriptions"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = cardBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, textSecondary.copy(alpha=0.3f))
                ) {
                    Text("Gestionar Suscripción", color = textPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Settings
        Text("Preferencias", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary, modifier = Modifier.padding(bottom = 12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = textSecondary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Modo Oscuro", fontSize = 16.sp, color = textPrimary)
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = { checked ->
                        isDark = checked
                        sharedPrefs.edit().putBoolean("isDarkMode", checked).apply()
                        onThemeChanged()
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = accentGreen, checkedTrackColor = accentGreen.copy(alpha=0.5f))
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Gratitude Journal
        Text("Diario de Gratitud", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary, modifier = Modifier.padding(bottom = 12.dp))
        Text("¿Por qué estás agradecido hoy? Escribirlo te ayuda a enfocarte en la gracia de Dios.", fontSize = 14.sp, color = textSecondary, modifier = Modifier.padding(bottom = 16.dp))
        
        OutlinedTextField(
            value = gratitudeText,
            onValueChange = { 
                gratitudeText = it
                sharedPrefs.edit().putString("gratitude_${System.currentTimeMillis() / (1000 * 60 * 60 * 24)}", it).apply()
            },
            placeholder = { Text("Hoy estoy agradecido por...", color = textSecondary.copy(alpha=0.5f)) },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentGreen,
                unfocusedBorderColor = cardBg,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}
