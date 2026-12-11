package com.example.app180.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

data class DevotionalItem(val day: Int, val title: String, val verse: String, val content: String)

val DEVOTIONALS = listOf(
    DevotionalItem(1, "Nueva Creación", "De modo que si alguno está en Cristo, nueva criatura es; las cosas viejas pasaron; he aquí todas son hechas nuevas. (2 Corintios 5:17)", "Tu pasado no define tu futuro. Cada día que eliges decir 'no' a la tentación, estás reafirmando tu nueva identidad en Cristo. El cerebro puede sanar y tu espíritu ya ha sido renovado. Camina hoy en esa libertad."),
    DevotionalItem(2, "Huir de la Pasión", "Huye también de las pasiones juveniles, y sigue la justicia, la fe, el amor y la paz. (2 Timoteo 2:22)", "Nota que Pablo no le dice a Timoteo que 'luche' contra las pasiones, le dice que 'huya'. A veces la victoria no está en quedarse a resistir mirando la pantalla, sino en apagar el teléfono y salir a caminar. ¿De qué necesitas huir hoy?"),
    DevotionalItem(3, "Ojos Puros", "Hice pacto con mis ojos; ¿Cómo, pues, había yo de mirar a una virgen? (Job 31:1)", "Job entendía que la batalla comienza en la mirada. El cerebro procesa las imágenes y dispara la dopamina en milisegundos. Hacer un pacto con tus ojos significa decidir *antes* de que aparezca la tentación qué vas a hacer cuando la veas."),
    DevotionalItem(4, "Gracia Suficiente", "Y me ha dicho: Bástate mi gracia; porque mi poder se perfecciona en la debilidad. (2 Corintios 12:9)", "Si caíste ayer, la culpa intentará mantenerte en el suelo hoy. Pero la gracia de Dios te dice: Levántate. Tu debilidad es el escenario perfecto para que Él muestre su fuerza. No te escondas, corre hacia Él."),
    DevotionalItem(5, "Renovando la Mente", "No os conforméis a este siglo, sino transformaos por medio de la renovación de vuestro entendimiento. (Romanos 12:2)", "La neuroplasticidad es un concepto bíblico. Lo que consumes moldea tu cerebro. Al dejar la pornografía y leer la Palabra, literalmente estás re-cableando tus neuronas. Mantente firme, estás siendo transformado.")
    // Más devocionales se añadirían aquí para llegar a los 180...
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevotionalScreen(onBack: () -> Unit, onComplete: () -> Unit) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
    
    val isDark = sharedPrefs.getBoolean("isDarkMode", false)
    val bgColor = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accentGreen = Color(0xFF34D399)

    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val devIndex = dayOfYear % DEVOTIONALS.size
    val todayDevotional = DEVOTIONALS[devIndex]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Devocional Diario", color = textPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        containerColor = bgColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(todayDevotional.title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            Spacer(modifier = Modifier.height(24.dp))
            
            // Verso
            Card(colors = CardDefaults.cardColors(containerColor = accentGreen.copy(alpha=0.1f)), modifier = Modifier.fillMaxWidth()) {
                Text(todayDevotional.verse, fontSize = 18.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, color = textPrimary, modifier = Modifier.padding(16.dp))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text(todayDevotional.content, fontSize = 16.sp, color = textSecondary, lineHeight = 24.sp)
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = {
                    val gamification = com.example.app180.data.GamificationManager(context)
                    gamification.setDevotionalCompleted()
                    onComplete()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentGreen),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("He reflexionado en esto (+50 XP)", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
