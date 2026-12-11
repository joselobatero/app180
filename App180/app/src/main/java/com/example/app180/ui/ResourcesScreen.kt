package com.example.app180.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ResourceItem(val title: String, val subtitle: String, val author: String, val url: String)

@Composable
fun ResourcesScreen() {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
    val isDark = sharedPrefs.getBoolean("isDarkMode", false)
    val gender = sharedPrefs.getString("userGender", "") ?: ""
    val maritalStatus = sharedPrefs.getString("userMaritalStatus", "") ?: ""
    
    val bgColor = if (isDark) Color(0xFF000000) else Color(0xFFF0F2F5)
    val cardBg = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accentGreen = Color(0xFF34D399)

    val resources = mutableListOf<ResourceItem>()

    resources.add(ResourceItem(
        "El oscuro secreto sobre la pornografía",
        "El famoso actor comparte abiertamente cómo la adicción casi destruyó su vida y su matrimonio, y cómo encontró libertad.",
        "Terry Crews",
        "https://www.youtube.com/results?search_query=terry+crews+pornografia+espa%C3%B1ol"
    ))

    if (gender == "Mujer") {
        resources.add(ResourceItem(
            "Testimonio de una mujer valiente",
            "La lucha silenciosa de muchas mujeres contra la adicción, contada desde la vulnerabilidad, la gracia y la victoria en la fe.",
            "Seminario de Mujeres",
            "https://www.youtube.com/results?search_query=testimonio+mujer+adiccion+pornografia+cristiana"
        ))
    }

    if (maritalStatus == "Soltero/a") {
        resources.add(ResourceItem(
            "Lidiando con la tentación en la soltería",
            "Consejos prácticos y bíblicos para mantener la pureza cuando vives solo o estás soltero, evitando el aislamiento.",
            "Pastor Sugel Michelén",
            "https://www.youtube.com/results?search_query=sugel+michelen+pureza+solteria"
        ))
    } else if (maritalStatus == "Casado/a") {
        resources.add(ResourceItem(
            "El impacto de la pornografía en el matrimonio",
            "Una charla cruda y honesta sobre el daño invisible en la intimidad y cómo el perdón y la gracia reconstruyen la relación.",
            "Seminario de Restauración",
            "https://www.youtube.com/results?search_query=el+impacto+de+la+pornografia+en+el+matrimonio"
        ))
    }

    resources.add(ResourceItem(
        "La neurociencia de la adicción (y cómo sanar)",
        "Descubre qué le sucede a tu cerebro cuando consumes pornografía y cómo la plasticidad cerebral permite la sanidad total.",
        "Dr. Carlos Montoya",
        "https://www.youtube.com/results?search_query=neurociencia+adiccion+pornografia"
    ))

    resources.add(ResourceItem(
        "Cómo limpiar tu Instagram y Redes",
        "Tutorial paso a paso para usar la función de 'No me interesa', bloquear palabras clave y silenciar cuentas que son tropiezo.",
        "Guía de Limpieza Digital",
        "https://www.youtube.com/results?search_query=como+limpiar+instagram+contenido+inapropiado"
    ))

    resources.add(ResourceItem(
        "Configuración Segura en tu Celular",
        "Aprende a bloquear contenido explícito a nivel de sistema operativo y navegador para proteger tus ojos.",
        "Guía de Limpieza Digital",
        "https://www.youtube.com/results?search_query=bloquear+contenido+explicito+celular"
    ))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Recursos de Apoyo", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textPrimary)
        Text("Explora contenido para fortalecer tu mente y espíritu.", fontSize = 14.sp, color = textSecondary, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
        
        resources.forEach { resource ->
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(resource.url))
                    intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(intent)
                }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = accentGreen.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.PlayCircle, contentDescription = null, tint = accentGreen, modifier = Modifier.padding(8.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(resource.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(resource.subtitle, fontSize = 14.sp, color = textSecondary, lineHeight = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Por: ${resource.author}", fontSize = 12.sp, color = accentGreen, fontWeight = FontWeight.Medium)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(80.dp))
    }
}

