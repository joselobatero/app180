package com.example.app180.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.app180.data.UserProfile
import kotlin.math.min

@Composable
fun DashboardScreen(profile: UserProfile?, selectedTheme: String = "", onPanic: () -> Unit, onReadDevotional: () -> Unit = {}) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)

    // Unified Theme: Light / Dark Mode support with high contrast
    val isDark = sharedPrefs.getBoolean("isDarkMode", false)
    val bgColor = if (isDark) Color(0xFF000000) else Color(0xFFF0F2F5) // True Black / Light Gray
    val cardBg = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF) // Slate 800 / White
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val accentOrange = Color(0xFFF59E0B)
    val accentPurple = Color(0xFF8B5CF6)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B) // Slate 400 / Slate 500
    val accentGreen = Color(0xFF34D399) // Emerald 400
    val accentBlue = Color(0xFF60A5FA) // Blue 400

    val userName = profile?.name?.takeIf { it.isNotBlank() } ?: "Guerrero"
    
    val gamification = remember { com.example.app180.data.GamificationManager(context) }
    var daysDiff by remember { mutableIntStateOf(gamification.getStreakDays()) }
    var currentLevel by remember { mutableIntStateOf(gamification.getCurrentLevel()) }
    var levelProgress by remember { mutableIntStateOf(gamification.getLevelProgress()) }
    var totalPoints by remember { mutableIntStateOf(gamification.getPoints()) }
    var isDevoCompleted by remember { mutableStateOf(gamification.isDevotionalCompletedToday()) }
    
    // Refresh stats when commitments change
    val refreshStats = {
        daysDiff = gamification.getStreakDays()
        currentLevel = gamification.getCurrentLevel()
        levelProgress = gamification.getLevelProgress()
        totalPoints = gamification.getPoints()
        isDevoCompleted = gamification.isDevotionalCompletedToday()
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                refreshStats()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top App Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accentGreen.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, accentGreen.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Spa, contentDescription = null, tint = accentGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("180 Sanctuary", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                
                IconButton(onClick = { }) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = textPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Greeting
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Buenos días, $userName",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            }
            Text(
                text = "La gracia abunda hoy. Camina con calma.",
                fontSize = 14.sp,
                color = textSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Stats Row (Streak, Level, Bonus)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Streak Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = accentOrange.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = accentOrange, modifier = Modifier.padding(12.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Racha diaria", fontSize = 14.sp, color = textSecondary)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("$daysDiff", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                                Text(" días", fontSize = 14.sp, color = textPrimary, modifier = Modifier.padding(bottom = 2.dp))
                            }
                        }
                    }
                }

                // Level Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = accentBlue.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Outlined.Diamond, contentDescription = null, tint = accentBlue, modifier = Modifier.padding(12.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nivel actual", fontSize = 14.sp, color = textSecondary)
                            Text("Nivel $currentLevel", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (levelProgress / 500f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = accentBlue,
                                trackColor = cardBg.copy(alpha = 0.5f)
                            )
                            Text("$levelProgress / 500 pts", fontSize = 12.sp, color = textSecondary, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
                    
                // Bonus Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = accentOrange.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = accentOrange, modifier = Modifier.padding(12.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bonificación", fontSize = 14.sp, color = textSecondary)
                            Text("$totalPoints Puntos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        }
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = accentOrange, modifier = Modifier.size(24.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Compromisos del día (Today's Commitments)
            val isMarried = profile?.maritalStatus?.contains("Casado", ignoreCase = true) == true
            
            var prayerChecked by remember { mutableStateOf(gamification.isCommitmentCompleted("orar")) }
            var bibleChecked by remember { mutableStateOf(gamification.isCommitmentCompleted("biblia")) }
            var praiseChecked by remember { mutableStateOf(gamification.isCommitmentCompleted("alabanza")) }
            var othersChecked by remember { mutableStateOf(gamification.isCommitmentCompleted("orar_otros")) }

            var spousePrayerChecked by remember { mutableStateOf(gamification.isCommitmentCompleted("orar_conyuge")) }
            var spouseTalkChecked by remember { mutableStateOf(gamification.isCommitmentCompleted("hablar_conyuge")) }

            val personalizedPlanTitle = remember { sharedPrefs.getString("personalized_plan_title", null) }
            val personalizedActions = remember {
                val savedSet = sharedPrefs.getStringSet("personalized_actions", null)
                if (savedSet != null && savedSet.isNotEmpty()) {
                    savedSet.toList().sorted()
                } else {
                    listOf(
                        "Pausa de 5 min y respiración ante el estrés",
                        "Dejar el teléfono fuera del dormitorio al dormir"
                    )
                }
            }
            val personalizedCheckedStates = remember {
                mutableStateMapOf<Int, Boolean>().apply {
                    personalizedActions.indices.forEach { idx ->
                        this[idx] = gamification.isCommitmentCompleted("p_action_$idx")
                    }
                }
            }

            var customCommitmentText by remember { mutableStateOf(sharedPrefs.getString("custom_commitment_text", "") ?: "") }
            var customChecked by remember { mutableStateOf(gamification.isCommitmentCompleted("custom_1")) }
            var isAddingCustom by remember { mutableStateOf(false) }
            var tempCustomText by remember { mutableStateOf("") }
            
            val totalCommitments = 4 + (if (isMarried) 2 else 0) + (if (customCommitmentText.isNotBlank()) 1 else 0) + personalizedActions.size
            
            val completedCount = listOf(
                prayerChecked, bibleChecked, praiseChecked, othersChecked,
                if (isMarried) spousePrayerChecked else false,
                if (isMarried) spouseTalkChecked else false,
                if (customCommitmentText.isNotBlank()) customChecked else false
            ).count { it } + personalizedCheckedStates.values.count { it }

            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = accentGreen.copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = accentGreen, modifier = Modifier.padding(8.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Compromisos de hoy", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Text("$completedCount de $totalCommitments completados", fontSize = 12.sp, color = textSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = textSecondary.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    CommitmentRow("Hablar 10 minutos con Dios", prayerChecked, textPrimary) { 
                        prayerChecked = it; gamification.setCommitmentCompleted("orar", it); refreshStats() 
                    }
                    CommitmentRow("Leer un capitulo de la biblia", bibleChecked, textPrimary) { 
                        bibleChecked = it; gamification.setCommitmentCompleted("biblia", it); refreshStats() 
                    }
                    CommitmentRow("Escuchar una alabanza", praiseChecked, textPrimary) { 
                        praiseChecked = it; gamification.setCommitmentCompleted("alabanza", it); refreshStats() 
                    }
                    CommitmentRow("Orar por otros", othersChecked, textPrimary) { 
                        othersChecked = it; gamification.setCommitmentCompleted("orar_otros", it); refreshStats() 
                    }
                    
                    if (isMarried) {
                        CommitmentRow("Orar junto a mi conyuge", spousePrayerChecked, textPrimary) { 
                            spousePrayerChecked = it; gamification.setCommitmentCompleted("orar_conyuge", it); refreshStats() 
                        }
                        CommitmentRow("Conversar 10 minutos con mi conyuge", spouseTalkChecked, textPrimary) { 
                            spouseTalkChecked = it; gamification.setCommitmentCompleted("hablar_conyuge", it); refreshStats() 
                        }
                    }

                    if (personalizedActions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🎯 ${personalizedPlanTitle ?: "Plan Personalizado"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        personalizedActions.forEachIndexed { index, actionText ->
                            val isActionChecked = personalizedCheckedStates[index] ?: false
                            CommitmentRow(actionText, isActionChecked, textPrimary) { checked ->
                                personalizedCheckedStates[index] = checked
                                gamification.setCommitmentCompleted("p_action_$index", checked)
                                refreshStats()
                            }
                        }
                    }
                    
                    if (customCommitmentText.isNotBlank()) {
                        CommitmentRow(customCommitmentText, customChecked, textPrimary) { 
                            customChecked = it; gamification.setCommitmentCompleted("custom_1", it); refreshStats() 
                        }
                    } else if (isAddingCustom) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            TextField(
                                value = tempCustomText,
                                onValueChange = { tempCustomText = it },
                                placeholder = { Text("Escribe un compromiso...") },
                                modifier = Modifier.weight(1f),
                                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent)
                            )
                            IconButton(onClick = {
                                if (tempCustomText.isNotBlank()) {
                                    customCommitmentText = tempCustomText
                                    sharedPrefs.edit().putString("custom_commitment_text", tempCustomText).apply()
                                    isAddingCustom = false
                                }
                            }) {
                                Icon(Icons.Default.Check, contentDescription = "Guardar", tint = accentGreen)
                            }
                        }
                    } else {
                        TextButton(onClick = { isAddingCustom = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("+ Agregar compromiso propio (+10pts)", color = accentGreen)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Devocional del Da
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Image Header
                    Box(modifier = Modifier.fillMaxWidth().height(140.dp).background(accentGreen.copy(alpha = 0.2f))) {
                        AsyncImage(
                            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDjdyiIYrGoDEAsRKBSKxC8f-zt8depuyJ6XFDNmZA_Fj3AupUvNuwyptJwjE-j18TM5h1JCvxKRkOC0PQ2EI4Vvq39xcxB6x3cumh5bukT9zUMWpiCPoC9nqbPV3msa7nxZD6kbYWhlEFTibtaTG2GbwInimTK69HjDW-eHXoUepILKHQna3VUI44o_9ajWbu7ZqU-mpc1o6SJW6HmFlIpDaAx118MlDwRvSdclwJb5Epc1IoY8rN3Zdvb0BET32irqEteCyDz8w",
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                        Box(modifier = Modifier.padding(16.dp).align(Alignment.BottomStart).background(accentGreen, RoundedCornerShape(12.dp))) {
                            Text("Devocional del Día", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                        }
                    }
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Anclados en la Gracia", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text("2 Corintios 5:17 • Reflexión de 4 min", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = textSecondary, modifier = Modifier.padding(top = 4.dp))
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(modifier = Modifier.width(2.dp).height(40.dp), color = accentGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "“De modo que si alguno está en Cristo, nueva criatura es; las cosas viejas pasaron; he aquí todas son hechas nuevas.”",
                                fontStyle = FontStyle.Italic, fontSize = 14.sp, color = textPrimary, fontWeight = FontWeight.Medium
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Tu historia no se define por tus caídas pasadas, sino por la tierna fidelidad de Dios que te sostiene cada mañana.",
                            fontSize = 12.sp, color = textSecondary, lineHeight = 18.sp
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { 
                                    if (!isDevoCompleted) onReadDevotional()
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDevoCompleted) cardBg else accentGreen,
                                    contentColor = if (isDevoCompleted) textSecondary else Color.White
                                ),
                                border = if (isDevoCompleted) androidx.compose.foundation.BorderStroke(1.dp, textSecondary.copy(alpha=0.3f)) else null,
                                shape = RoundedCornerShape(24.dp),
                                enabled = !isDevoCompleted
                            ) {
                                Icon(if (isDevoCompleted) Icons.Default.Check else Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isDevoCompleted) "Completado" else "Leer", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tu progreso & Logros recientes
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PersonOutline, contentDescription = null, tint = textPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tu progreso", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        CircularProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier.size(120.dp),
                            color = textSecondary.copy(alpha = 0.2f),
                            strokeWidth = 10.dp,
                            trackColor = Color.Transparent
                        )
                        CircularProgressIndicator(
                            progress = { (levelProgress / 500f).coerceIn(0f, 1f) },
                            modifier = Modifier.size(120.dp),
                            color = accentGreen,
                            strokeWidth = 10.dp,
                            trackColor = Color.Transparent
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Nivel $currentLevel", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Text("$levelProgress / 500 pts", fontSize = 12.sp, color = textSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    Text("Logros recientes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Spacer(modifier = Modifier.height(16.dp))

                    AchievementRow(Icons.Default.LocalFireDepartment, "Racha de 7 días", "Consecutivos", Color(0xFFEF4444), Color(0xFFFCA5A5), textPrimary, textSecondary)
                    AchievementRow(Icons.AutoMirrored.Filled.MenuBook, "Devocional completado", "3 días seguidos", accentOrange, Color(0xFFFDE68A), textPrimary, textSecondary)
                    AchievementRow(Icons.Default.PersonOutline, "Comunidad activa", "Participación en el foro", accentPurple, Color(0xFFDDD6FE), textPrimary, textSecondary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Refugio Seguro & Líneas de Vida
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = accentGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Refugio Seguro & Líneas de Vida", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            }
            Text("Cero culpa. Sin condenación. Asistencia amorosa.", fontSize = 12.sp, color = textSecondary, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

            // Pausa 180 (Panic Button)
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, accentGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(color = accentGreen, shape = RoundedCornerShape(16.dp), modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = Color.White, modifier = Modifier.padding(12.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Pausa 180 (SOS)", fontWeight = FontWeight.Bold, color = textPrimary)
                            Text("Espacio de calma", fontSize = 12.sp, color = textSecondary)
                        }
                    }
                    Button(
                        onClick = onPanic,
                        colors = ButtonDefaults.buttonColors(containerColor = accentGreen),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Iniciar", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun CommitmentRow(text: String, isChecked: Boolean, textColor: Color, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!isChecked) }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(if (isChecked) Color(0xFF34D399) else Color.Transparent, CircleShape)
                .border(2.dp, if (isChecked) Color.Transparent else Color(0xFF64748B).copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isChecked) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, fontSize = 14.sp, color = textColor)
    }
}

@Composable
fun AchievementRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, color: Color, bgColor: Color, textPrimary: Color, textSecondary: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = bgColor.copy(alpha = 0.2f), shape = CircleShape, modifier = Modifier.size(48.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.padding(12.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            Text(subtitle, fontSize = 12.sp, color = textSecondary)
        }
}
}
