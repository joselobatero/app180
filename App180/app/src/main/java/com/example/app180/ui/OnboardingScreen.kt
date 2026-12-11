package com.example.app180.ui



import android.os.Build

import android.provider.Settings

import androidx.compose.animation.*

import androidx.compose.animation.core.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background

import androidx.compose.foundation.border

import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.*

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import com.example.app180.data.UserProfile

import com.example.app180.data.UserRepository

import kotlinx.coroutines.delay

import kotlinx.coroutines.launch



@OptIn(ExperimentalAnimationApi::class)

@Composable

fun OnboardingScreen(

    onRequestOverlay: () -> Unit,

    onRequestAccessibility: () -> Unit,

    onFinish: (String) -> Unit

) {

    val coroutineScope = rememberCoroutineScope()

    val userRepository = remember { UserRepository() }

    val scrollState = rememberScrollState()



    var currentStep by rememberSaveable { mutableStateOf(1) }

    // Prominent Disclosure for Accessibility
    // Permissions State: Standalone Steps 15, 16, 17
    var overlayActionTaken by rememberSaveable { mutableStateOf(false) }
    var overlayGrantedState by rememberSaveable { mutableStateOf(false) }

    var accessibilityAccepted by rememberSaveable { mutableStateOf(false) } // Non-preselected affirmative checkbox
    var accessibilityActionTaken by rememberSaveable { mutableStateOf(false) }
    var accessibilityGrantedState by rememberSaveable { mutableStateOf(false) }

    var isFinalizingSignup by remember { mutableStateOf(false) }
    var profileStepError by remember { mutableStateOf<String?>(null) }
    var signupStepError by remember { mutableStateOf<String?>(null) }

    // Login Dialog State
    var showLoginDialog by remember { mutableStateOf(false) }
    var loginEmail by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }
    var loginLoading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    // Form State
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var partnerEmail by rememberSaveable { mutableStateOf("") }
    var partnerPhone by rememberSaveable { mutableStateOf("") }
    
    var gender by rememberSaveable { mutableStateOf("") }
    var maritalStatus by rememberSaveable { mutableStateOf("") }

    var frequency by rememberSaveable { mutableStateOf("") }
    var ageOfStart by rememberSaveable { mutableStateOf("") }
    var emotionalTrigger by rememberSaveable { mutableStateOf("") }
    var faithRelation by rememberSaveable { mutableStateOf("") }
    var denomination by rememberSaveable { mutableStateOf("") }
    val selectedTheme = "Sistema"

    

    val symptoms = remember { mutableStateListOf<String>() }

    val goals = remember { mutableStateListOf<String>() }



    val isDark = false

    val darkBackground = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)

    val textLight = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)

    val cardBg = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)

    

    val accentGreen = Color(0xFF34D399)

    val bgAccent2 = Color(0xFF60A5FA)



    val totalSteps = 17

    val nextStep = { if (currentStep < totalSteps) currentStep++; Unit }

    val prevStep = { if (currentStep > 1) currentStep--; Unit }



    Box(

        modifier = Modifier

            .fillMaxSize()

            .background(darkBackground)

    ) {

        AnimatedBackground(accentGreen, bgAccent2)



        Column(

            modifier = Modifier.fillMaxSize()

        ) {

            if (currentStep > 0 && currentStep < 13) {

                Row(

                    modifier = Modifier

                        .fillMaxWidth()

                        .padding(16.dp),

                    verticalAlignment = Alignment.CenterVertically

                ) {

                    IconButton(onClick = prevStep) {

                        Text("←", color = textLight, fontSize = 24.sp)

                    }

                    val progress = (currentStep - 1).toFloat() / 11f

                    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(500))

                    LinearProgressIndicator(

                        progress = { animatedProgress },

                        modifier = Modifier

                            .weight(1f)

                            .height(8.dp)

                            .clip(RoundedCornerShape(4.dp)),

                        color = accentGreen,

                        trackColor = cardBg

                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text("${(animatedProgress * 100).toInt()}%", color = textLight, fontSize = 14.sp)

                }

            }



            AnimatedContent(

                targetState = currentStep,

                transitionSpec = {

                    slideInHorizontally(

                        initialOffsetX = { fullWidth -> if (targetState > initialState) fullWidth else -fullWidth },

                        animationSpec = tween(500, easing = FastOutSlowInEasing)

                    ) togetherWith slideOutHorizontally(

                        targetOffsetX = { fullWidth -> if (targetState > initialState) -fullWidth else fullWidth },

                        animationSpec = tween(500, easing = FastOutSlowInEasing)

                    )

                }, label = "onboarding_animation",

                modifier = Modifier.weight(1f)

            ) { step ->

                Column(

                    modifier = Modifier

                        .fillMaxSize()

                        .verticalScroll(scrollState)

                        .padding(horizontal = 24.dp),

                    verticalArrangement = Arrangement.Center,

                    horizontalAlignment = Alignment.CenterHorizontally

                ) {

                    when (step) {

                        0 -> { LaunchedEffect(Unit) { nextStep() } }

                        1 -> {

                            val infiniteTransition = rememberInfiniteTransition(label = "icon_anim")

                            val scale by infiniteTransition.animateFloat(

                                initialValue = 1f,

                                targetValue = 1.05f,

                                animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),

                                label = "scale"

                            )

                            androidx.compose.foundation.Image(

                                painter = androidx.compose.ui.res.painterResource(id = com.example.app180.R.drawable.logo_180),

                                contentDescription = "Logo 180",

                                modifier = Modifier

                                    .padding(bottom = 16.dp)

                                    .size(140.dp * scale)

                            )

                            

                            Text("Bienvenido a 180", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = textLight, modifier = Modifier.padding(bottom = 8.dp))

                            Text("el giro que necesitas", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = accentGreen, modifier = Modifier.padding(bottom = 16.dp))

                            Text("Dios te ha llamado a vencer la lujuria y la tentación, y estamos aquí para ayudarte.", fontSize = 16.sp, color = textLight.copy(alpha = 0.8f), textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 32.dp))

                            

                            val welcomePoints = listOf("🔥 Dejar el ciclo atrás a través de Dios", "❤️ Profundiza tu fe", "🛡️ Obtén protección constante")

                            welcomePoints.forEach { point ->

                                Row(

                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).background(cardBg, RoundedCornerShape(12.dp)).padding(16.dp),

                                    verticalAlignment = Alignment.CenterVertically

                                ) {

                                    Text(text = point, fontSize = 16.sp, color = textLight, fontWeight = FontWeight.SemiBold)

                                }

                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            Button(onClick = nextStep, colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {

                                Text("Comenzar Prueba →", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            TextButton(onClick = { 

                                loginError = null

                                showLoginDialog = true 

                            }) {

                                Text(

                                    "¿Ya tienes una cuenta? Iniciar sesión",

                                    color = accentGreen,

                                    fontSize = 14.sp,

                                    fontWeight = FontWeight.SemiBold

                                )

                            }

                        }

                        2 -> {

                            QuestionScreen(

                                question = "¿Cuál es tu sexo?",

                                options = listOf("Hombre", "Mujer"),

                                selectedValue = gender,

                                textLight = textLight, accentGreen = accentGreen, cardBg = cardBg,

                                onSelect = { gender = it; nextStep() }

                            )

                        }

                        3 -> {

                            QuestionScreen(

                                question = "¿Cuál es tu estado civil?",

                                options = listOf("Soltero/a", "Casado/a", "Comprometido/a", "Divorciado/a"),

                                selectedValue = maritalStatus,

                                textLight = textLight, accentGreen = accentGreen, cardBg = cardBg,

                                onSelect = { maritalStatus = it; nextStep() }

                            )

                        }

                        4 -> {

                            QuestionScreen(

                                question = "¿Con qué frecuencia sueles ver contenido explícito?",

                                options = listOf("1️⃣ Más de una vez al día", "2️⃣ Una vez al día", "3️⃣ Varias veces a la semana", "4️⃣ Menos de una vez a la semana", "🛡️ No veo, solo quiero prevenir"),

                                selectedValue = frequency,

                                textLight = textLight, accentGreen = accentGreen, cardBg = cardBg,

                                onSelect = { frequency = it; nextStep() }

                            )

                        }

                        5 -> {

                            QuestionScreen(

                                question = "¿A qué edad te encontraste por primera vez con esto?",

                                options = listOf("🧒 Menos de 13 años", "👦 13 a 16 años", "🧑 17 a 24 años", "👨 Más de 24 años"),

                                selectedValue = ageOfStart,

                                textLight = textLight, accentGreen = accentGreen, cardBg = cardBg,

                                onSelect = { ageOfStart = it; nextStep() }

                            )

                        }

                        6 -> {

                            QuestionScreen(

                                question = "¿Usas esto como una forma de lidiar con el malestar emocional, estrés o aburrimiento?",

                                options = listOf("😥 Sí, frecuentemente", "🫤 Sí, de vez en cuando", "🤔 Rara vez", "🙅 No, nunca"),

                                selectedValue = emotionalTrigger,

                                textLight = textLight, accentGreen = accentGreen, cardBg = cardBg,

                                onSelect = { emotionalTrigger = it; nextStep() }

                            )

                        }

                        7 -> {

                            QuestionScreen(

                                question = "¿Cómo describirías tu relación actual con tu Fe?",

                                options = listOf("🥀 Muy Débil", "🌱 Bastante Débil", "🌿 Bastante Fuerte", "🌳 Muy Fuerte"),

                                selectedValue = faithRelation,

                                textLight = textLight, accentGreen = accentGreen, cardBg = cardBg,

                                onSelect = { faithRelation = it; nextStep() }

                            )

                        }

                        8 -> {

                            QuestionScreen(

                                question = "¿Cuál es tu denominación?",

                                options = listOf("⛪ Católico", "🕊️ Evangélico / Cristiano", "📖 Bautista", "🔥 Pentecostal", "✨ No denominacional", "🌱 Estoy recién acercándome a Dios"),

                                selectedValue = denomination,

                                textLight = textLight, accentGreen = accentGreen, cardBg = cardBg,

                                onSelect = { denomination = it; nextStep() }

                            )

                        }

                        9 -> {

                            Text("¿Qué síntomas te afectan?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textLight, modifier = Modifier.padding(bottom = 8.dp), textAlign = TextAlign.Center)

                            Text("Para ayudarnos a detener el problema de raíz.", fontSize = 14.sp, color = textLight.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 24.dp), textAlign = TextAlign.Center)

                            

                            val symptomOpts = listOf("🙏 Desconectado de la espiritualidad", "😔 Culpa y vergüenza", "🧠 Niebla cerebral y mala concentración", "📉 Baja motivación y energía", "💔 Dificultades de relación", "😴 Mala calidad del sueño")

                            symptomOpts.forEach { option ->

                                MultiSelectOption(option, symptoms.contains(option), textLight, accentGreen, cardBg) { 

                                    if (symptoms.contains(option)) symptoms.remove(option) else symptoms.add(option)

                                }

                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(onClick = nextStep, colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {

                                Text("Rompamos el Ciclo →", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                            }

                        }

                        10 -> {

                            Text("Rastrea tus metas", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textLight, modifier = Modifier.padding(bottom = 8.dp), textAlign = TextAlign.Center)

                            Text("Cada viaje es diferente. Selecciona las metas en las que te quieres enfocar.", fontSize = 14.sp, color = textLight.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 24.dp), textAlign = TextAlign.Center)

                            

                            val goalOpts = listOf("⚡ Más energía y motivación", "😊 Mejorar mi estado de ánimo", "📖 Profundizar mi fe", "💖 Relaciones más fuertes", "🎯 Encontrar mi propósito")

                            goalOpts.forEach { option ->

                                MultiSelectOption(option, goals.contains(option), textLight, accentGreen, cardBg) { 

                                    if (goals.contains(option)) goals.remove(option) else goals.add(option)

                                }

                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(onClick = nextStep, colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {

                                Text("Selecciona Metas →", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                            }

                        }

                        11 -> {
                            Text("Crea tu Perfil", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textLight, modifier = Modifier.padding(bottom = 24.dp), textAlign = TextAlign.Center)
                            
                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    name = it
                                    profileStepError = null
                                },
                                label = { Text("Tu Nombre") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentGreen, unfocusedBorderColor = cardBg, focusedLabelColor = accentGreen, unfocusedLabelColor = textLight),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    // Elimina saltos de línea y espacios invisibles de autocompletado
                                    email = it.replace("\\s+".toRegex(), "")
                                    profileStepError = null
                                },
                                label = { Text("Tu Email") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentGreen, unfocusedBorderColor = cardBg, focusedLabelColor = accentGreen, unfocusedLabelColor = textLight),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    profileStepError = null
                                },
                                label = { Text("Contraseña (mín 6 caracteres)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentGreen, unfocusedBorderColor = cardBg, focusedLabelColor = accentGreen, unfocusedLabelColor = textLight),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (profileStepError != null) {
                                Text(
                                    text = profileStepError ?: "",
                                    color = Color(0xFFEF4444),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            Button(
                                onClick = {
                                    val cleanName = name.trim()
                                    val cleanEmail = email.trim().replace("\\s+".toRegex(), "")
                                    val cleanPass = password.trim()

                                    name = cleanName
                                    email = cleanEmail
                                    password = cleanPass

                                    when {
                                        cleanName.isEmpty() -> {
                                            profileStepError = "Por favor ingresa tu nombre."
                                        }
                                        cleanEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                                            profileStepError = "Por favor ingresa un correo electrónico válido."
                                        }
                                        cleanPass.length < 6 -> {
                                            profileStepError = "La contraseña debe tener al menos 6 caracteres."
                                        }
                                        else -> {
                                            profileStepError = null
                                            signupStepError = null
                                            nextStep()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            ) {
                                Text("Siguiente →", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(onClick = { 
                                loginError = null
                                showLoginDialog = true 
                            }) {
                                Text(
                                    "¿Ya tienes una cuenta? Iniciar sesión",
                                    color = accentGreen,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        12 -> {
                            Text("No luches solo 🤝", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textLight, modifier = Modifier.padding(bottom = 16.dp), textAlign = TextAlign.Center)
                            Text("La Biblia dice en Eclesiastés 4:12 que 'cordón de tres dobleces no se rompe pronto'. Añade a un amigo, mentor o líder de confianza. Le notificaremos si detectamos peligro o si necesitas ayuda de emergencia.", fontSize = 14.sp, color = textLight.copy(alpha = 0.8f), modifier = Modifier.padding(bottom = 24.dp), textAlign = TextAlign.Center)
                            
                            OutlinedTextField(
                                value = partnerEmail,
                                onValueChange = { partnerEmail = it.replace("\\s+".toRegex(), "") },
                                label = { Text("Email de tu compañero") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentGreen, unfocusedBorderColor = cardBg, focusedLabelColor = accentGreen, unfocusedLabelColor = textLight),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = partnerPhone,
                                onValueChange = { partnerPhone = it },
                                label = { Text("WhatsApp (Ej: +569...)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentGreen, unfocusedBorderColor = cardBg, focusedLabelColor = accentGreen, unfocusedLabelColor = textLight),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Button(
                                onClick = {
                                    partnerEmail = partnerEmail.trim().replace("\\s+".toRegex(), "")
                                    partnerPhone = partnerPhone.trim()
                                    nextStep()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            ) {
                                Text("Siguiente →", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        13 -> {

                            var loadProgress by remember { mutableStateOf(0) }

                            LaunchedEffect(Unit) {

                                while (loadProgress < 100) {

                                    delay(30)

                                    loadProgress += 1

                                }

                                delay(50)

                                nextStep()

                            }

                            Text("$loadProgress%", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = textLight)

                            LinearProgressIndicator(progress = { loadProgress / 100f }, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), color = accentGreen, trackColor = cardBg)

                            Text("Calculando...", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textLight)

                            Text("Analizando patrones de comportamiento...", fontSize = 14.sp, color = textLight.copy(alpha = 0.6f))

                        }

                        14 -> {

                            val plan = remember(frequency, emotionalTrigger, faithRelation, denomination, symptoms, goals) {

                                calculatePlan(gender, maritalStatus, frequency, emotionalTrigger, faithRelation, denomination, symptoms.toList(), goals.toList())

                            }



                            Surface(

                                color = accentGreen.copy(alpha = 0.15f),

                                shape = RoundedCornerShape(16.dp),

                                modifier = Modifier.padding(bottom = 12.dp)

                            ) {

                                Text(

                                    text = plan.badge,

                                    color = accentGreen,

                                    fontSize = 13.sp,

                                    fontWeight = FontWeight.Bold,

                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)

                                )

                            }



                            Text(

                                text = plan.title,

                                fontSize = 24.sp,

                                fontWeight = FontWeight.Bold,

                                color = textLight,

                                textAlign = TextAlign.Center,

                                modifier = Modifier.padding(bottom = 8.dp)

                            )



                            Text(

                                text = plan.description,

                                fontSize = 14.sp,

                                color = textLight.copy(alpha = 0.75f),

                                textAlign = TextAlign.Center,

                                lineHeight = 20.sp,

                                modifier = Modifier.padding(bottom = 20.dp)

                            )



                            // Trigger Diagnosis Card

                            Card(

                                colors = CardDefaults.cardColors(containerColor = cardBg),

                                shape = RoundedCornerShape(16.dp),

                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)

                            ) {

                                Column(modifier = Modifier.padding(16.dp)) {

                                    Row(verticalAlignment = Alignment.CenterVertically) {

                                        Text("🎯", fontSize = 18.sp)

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text("Área de Vulnerabilidad Principal", fontWeight = FontWeight.Bold, color = textLight, fontSize = 15.sp)

                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(plan.triggerDiagnosis, fontSize = 13.sp, color = textLight.copy(alpha = 0.8f), lineHeight = 18.sp)

                                }

                            }



                            // Recommended Daily Actions Card

                            Card(

                                colors = CardDefaults.cardColors(containerColor = cardBg),

                                shape = RoundedCornerShape(16.dp),

                                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)

                            ) {

                                Column(modifier = Modifier.padding(16.dp)) {

                                    Row(verticalAlignment = Alignment.CenterVertically) {

                                        Text("⚡", fontSize = 18.sp)

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text("Hábitos de Victoria Diaria", fontWeight = FontWeight.Bold, color = textLight, fontSize = 15.sp)

                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(

                                        "Diseñados para reprogramar tus hábitos y añadidos a tus compromisos diarios:",

                                        fontSize = 12.sp,

                                        color = textLight.copy(alpha = 0.6f),

                                        modifier = Modifier.padding(bottom = 12.dp)

                                    )



                                    plan.recommendedActions.forEach { action ->

                                        Row(

                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),

                                            verticalAlignment = Alignment.CenterVertically

                                        ) {

                                            Box(

                                                modifier = Modifier.size(20.dp).background(accentGreen.copy(alpha = 0.2f), CircleShape),

                                                contentAlignment = Alignment.Center

                                            ) {

                                                Text("✓", color = accentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            Text(action, fontSize = 13.sp, color = textLight, fontWeight = FontWeight.Medium)

                                        }

                                    }

                                }

                            }



                            Button(

                                onClick = nextStep,

                                colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground),

                                shape = RoundedCornerShape(24.dp),

                                modifier = Modifier.fillMaxWidth().height(56.dp)

                            ) {

                                Text("Activar mi Protección 🛡️ →", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                            }

                        }

                        15 -> {
                            // Paso 15: Permiso Independiente 1 - Superposición en pantalla
                            Surface(
                                color = accentGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = "Paso 1 de 2: Permisos",
                                    color = accentGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Text(
                                text = "Alerta Visual en Pantalla",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = textLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Text(
                                text = "Permiso: Mostrar sobre otras aplicaciones",
                                fontSize = 13.sp,
                                color = textLight.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )

                            Card(
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text("¿Para qué lo usaremos?", fontWeight = FontWeight.Bold, color = textLight, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Este permiso permite que aparezca el Escudo Protector en tu pantalla de inmediato cuando detectemos contenido peligroso, bloqueando la exposición visual involuntaria al instante.",
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = textLight.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            if (!overlayActionTaken) {
                                Button(
                                    onClick = {
                                        overlayActionTaken = true
                                        overlayGrantedState = true
                                        onRequestOverlay()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = accentGreen, contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) {
                                    Text("Habilitar Permiso de Superposición", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = {
                                        overlayGrantedState = false
                                        nextStep()
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, textLight.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text("Omitir por ahora", fontSize = 14.sp, color = textLight.copy(alpha = 0.8f))
                                }
                            } else {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = accentGreen.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("✓", fontSize = 20.sp, color = accentGreen, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Has iniciado la configuración del permiso.", fontSize = 13.sp, color = textLight, fontWeight = FontWeight.Medium)
                                    }
                                }

                                Button(
                                    onClick = nextStep,
                                    colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth().height(54.dp)
                                ) {
                                    Text("Continuar al siguiente permiso →", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                TextButton(onClick = { onRequestOverlay() }) {
                                    Text("Volver a abrir pantalla de permiso", color = accentGreen, fontSize = 13.sp)
                                }
                            }
                        }

                        16 -> {
                            // Paso 16: PANTALLA EXCLUSIVA Y DEDICADA A LA API ACCESSIBILITYSERVICE
                            val context = androidx.compose.ui.platform.LocalContext.current

                            Surface(
                                color = accentGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(bottom = 10.dp)
                            ) {
                                Text(
                                    text = "Divulgación de Privacidad y Consentimiento",
                                    color = accentGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                )
                            }

                            Text(
                                text = "Divulgación de la API AccessibilityService",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = textLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = "Servicio de Accesibilidad de Android",
                                fontSize = 13.sp,
                                color = textLight.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Card con especificación exacta de datos: QUÉ, POR QUÉ y CÓMO (Requisito estricto Google Play)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("1. ¿Qué datos específicos supervisa la app?", fontWeight = FontWeight.Bold, color = textLight, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "180 lee y supervisa en tiempo real las direcciones web (URLs) que visitas y el texto visible en pantalla dentro de los navegadores web de tu dispositivo (como Google Chrome, Samsung Internet, Firefox y navegadores compatibles).",
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = textLight.copy(alpha = 0.85f)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = textLight.copy(alpha = 0.1f))
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text("2. ¿Con qué propósito se utiliza esta información?", fontWeight = FontWeight.Bold, color = textLight, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "El único y exclusivo propósito es la protección del usuario contra contenido perjudicial. La app analiza las URLs y el contenido de las páginas para detectar de forma proactiva pornografía, sitios web para adultos y términos explícitos.",
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = textLight.copy(alpha = 0.85f)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = textLight.copy(alpha = 0.1f))
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text("3. ¿Cómo utiliza la información para bloquear el contenido?", fontWeight = FontWeight.Bold, color = textLight, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Cuando la API detecta que una URL o término coincide con una categoría explícita en nuestra lista de bloqueo local, el servicio de accesibilidad ejecuta una acción inmediata de retroceso en la navegación e invoca la pantalla de bloqueo de 180, impidiendo que el contenido para adultos se renderice en tu pantalla.",
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = textLight.copy(alpha = 0.85f)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = textLight.copy(alpha = 0.1f))
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text("4. Garantía Estricta de Privacidad:", fontWeight = FontWeight.Bold, color = textLight, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• El análisis es 100% local y efímero en la memoria RAM del teléfono.\n" +
                                                "• NO se recopilan, graban ni almacenan contraseñas, mensajes privados ni datos bancarios.\n" +
                                                "• NINGÚN dato supervisado se almacena ni se transmite a servidores externos.",
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = textLight.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            // Acción afirmativa inequívoca: Casilla NO preseleccionada
                            Card(
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { accessibilityAccepted = !accessibilityAccepted }
                                        .padding(14.dp)
                                ) {
                                    Checkbox(
                                        checked = accessibilityAccepted,
                                        onCheckedChange = { accessibilityAccepted = it },
                                        colors = CheckboxDefaults.colors(checkedColor = accentGreen, uncheckedColor = textLight.copy(alpha = 0.6f))
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "He leído y acepto expresamente el uso de la API AccessibilityService para la supervisión y bloqueo de contenido web perjudicial.",
                                        fontSize = 12.sp,
                                        fontWeight = if (accessibilityAccepted) FontWeight.Bold else FontWeight.Normal,
                                        color = textLight,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            // Botones de consentimiento
                            if (!accessibilityActionTaken) {
                                Button(
                                    onClick = {
                                        accessibilityActionTaken = true
                                        accessibilityGrantedState = true
                                        android.widget.Toast.makeText(context, "Busca 'Aplicaciones instaladas' o 'Servicios descargados' -> 'App180' y activa el interruptor", android.widget.Toast.LENGTH_LONG).show()
                                        onRequestAccessibility()
                                    },
                                    enabled = accessibilityAccepted, // Deshabilitado hasta que el usuario marque la casilla afirmativa
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accentGreen,
                                        contentColor = Color.White,
                                        disabledContainerColor = accentGreen.copy(alpha = 0.3f),
                                        disabledContentColor = Color.White.copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) {
                                    Text("Aceptar y Habilitar en Ajustes", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = {
                                        accessibilityGrantedState = false
                                        nextStep()
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, textLight.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text("Rechazar / Ahora no", fontSize = 14.sp, color = textLight.copy(alpha = 0.8f))
                                }
                            } else {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = cardBg),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("💡", fontSize = 18.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Instrucciones en Ajustes", fontWeight = FontWeight.Bold, color = textLight, fontSize = 14.sp)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "En la pantalla de Ajustes que se abrió, entra en 'Aplicaciones instaladas' o 'Servicios descargados', busca 'App180' y activa el interruptor.",
                                            fontSize = 13.sp,
                                            color = textLight.copy(alpha = 0.85f),
                                            lineHeight = 18.sp
                                        )
                                    }
                                }

                                Button(
                                    onClick = nextStep,
                                    colors = ButtonDefaults.buttonColors(containerColor = textLight, contentColor = darkBackground),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth().height(54.dp)
                                ) {
                                    Text("Continuar al siguiente paso →", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                TextButton(onClick = {
                                    android.widget.Toast.makeText(context, "Busca 'Aplicaciones instaladas' o 'Servicios descargados' -> 'App180'", android.widget.Toast.LENGTH_LONG).show()
                                    onRequestAccessibility()
                                }) {
                                    Text("Volver a abrir Ajustes de Accesibilidad", color = accentGreen, fontSize = 13.sp)
                                }
                            }
                        }

                        17 -> {
                            // Paso 17: Finalizar Configuración y Crear Cuenta
                            val context = androidx.compose.ui.platform.LocalContext.current

                            Surface(
                                color = accentGreen.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = "Paso Final",
                                    color = accentGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Text(
                                text = "¡Todo listo para comenzar! 🛡️",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = textLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Text(
                                text = "Tu plan personalizado está listo para activarse.",
                                fontSize = 14.sp,
                                color = textLight.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )

                            // Resumen de Permisos
                            Card(
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = if (overlayGrantedState) "✓" else "⚠️",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (overlayGrantedState) accentGreen else Color(0xFFF59E0B)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("1. Alerta Visual (Superposición)", fontWeight = FontWeight.Bold, color = textLight, fontSize = 14.sp)
                                            Text(
                                                text = if (overlayGrantedState) "Habilitado correctamente" else "No habilitado",
                                                fontSize = 12.sp,
                                                color = if (overlayGrantedState) accentGreen else Color(0xFFF59E0B)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = textLight.copy(alpha = 0.1f))
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = if (accessibilityGrantedState) "✓" else "⚠️",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (accessibilityGrantedState) accentGreen else Color(0xFFF59E0B)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("2. Protección Web (Accesibilidad)", fontWeight = FontWeight.Bold, color = textLight, fontSize = 14.sp)
                                            Text(
                                                text = if (accessibilityGrantedState) "Habilitado correctamente" else "No habilitado",
                                                fontSize = 12.sp,
                                                color = if (accessibilityGrantedState) accentGreen else Color(0xFFF59E0B)
                                            )
                                        }
                                    }
                                }
                            }

                            if (!overlayGrantedState || !accessibilityGrantedState) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF59E0B).copy(alpha = 0.12f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                                        Text("ℹ️", fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Puedes activar o modificar los permisos pendientes más adelante desde los Ajustes de tu teléfono para contar con la protección completa en cualquier momento.",
                                            fontSize = 13.sp,
                                            color = textLight,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = accentGreen.copy(alpha = 0.12f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("🎉", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "¡Excelente! Tus escudos de protección están configurados para cuidar tu integridad en todo momento.",
                                            fontSize = 13.sp,
                                            color = textLight,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }

                            if (signupStepError != null) {
                                Text(
                                    text = signupStepError ?: "",
                                    color = Color(0xFFEF4444),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    if (isFinalizingSignup) return@Button
                                    val cleanEmail = email.trim().replace("\\s+".toRegex(), "")
                                    val cleanPass = password.trim()
                                    val cleanName = name.trim()
                                    email = cleanEmail
                                    password = cleanPass
                                    name = cleanName

                                    isFinalizingSignup = true
                                    signupStepError = null
                                    coroutineScope.launch {
                                        val success = userRepository.signUp(cleanEmail, cleanPass, cleanName)
                                        if (success) {
                                            val profile = UserProfile(
                                                name = cleanName,
                                                email = cleanEmail,
                                                accountabilityPartnerEmail = partnerEmail.trim().replace("\\s+".toRegex(), ""),
                                                accountabilityPartnerPhone = partnerPhone.trim(),
                                                preferredTheme = selectedTheme,
                                                struggles = symptoms.toList(),
                                                gender = gender,
                                                maritalStatus = maritalStatus
                                            )
                                            userRepository.saveProfile(profile)
                                            
                                            val plan = calculatePlan(gender, maritalStatus, frequency, emotionalTrigger, faithRelation, denomination, symptoms.toList(), goals.toList())
                                            val prefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
                                            prefs.edit()
                                                .putString("userGender", gender)
                                                .putString("userMaritalStatus", maritalStatus)
                                                .putString("accountabilityPhone", partnerPhone.trim())
                                                .putStringSet("personalized_actions", plan.recommendedActions.toSet())
                                                .putString("personalized_plan_title", plan.title)
                                                .putBoolean("overlay_permission_granted", overlayGrantedState)
                                                .putBoolean("accessibility_permission_granted", accessibilityGrantedState)
                                                .apply()
                                                
                                            onFinish(selectedTheme)
                                        } else {
                                            isFinalizingSignup = false
                                            val errorMsg = userRepository.lastErrorMessage ?: "Error al crear la cuenta. Intenta de nuevo."
                                            signupStepError = errorMsg
                                            android.widget.Toast.makeText(context, errorMsg, android.widget.Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                enabled = !isFinalizingSignup,
                                colors = ButtonDefaults.buttonColors(containerColor = accentGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            ) {
                                if (isFinalizingSignup) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("Finalizar y Entrar al Dashboard 💪", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (signupStepError != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                TextButton(onClick = {
                                    signupStepError = null
                                    currentStep = 11
                                }) {
                                    Text("✏️ Corregir correo o contraseña", color = accentGreen, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }




                    }

                }

            }

        }



        if (showLoginDialog) {

            val context = androidx.compose.ui.platform.LocalContext.current

            AlertDialog(

                onDismissRequest = { if (!loginLoading) showLoginDialog = false },

                title = {

                    Text("Iniciar Sesión", fontWeight = FontWeight.Bold, color = textLight)

                },

                text = {

                    Column(modifier = Modifier.fillMaxWidth()) {

                        Text(

                            "Ingresa con tu cuenta registrada para acceder a 180.",

                            fontSize = 14.sp,

                            color = textLight.copy(alpha = 0.7f),

                            modifier = Modifier.padding(bottom = 16.dp)

                        )

                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = { loginEmail = it.replace("\\s+".toRegex(), "") },
                            label = { Text("Email") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentGreen,
                                unfocusedBorderColor = darkBackground.copy(alpha = 0.3f),
                                focusedLabelColor = accentGreen,
                                unfocusedLabelColor = textLight,
                                focusedTextColor = textLight,
                                unfocusedTextColor = textLight
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Contraseña") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            colors = OutlinedTextFieldDefaults.colors(

                                focusedBorderColor = accentGreen,

                                unfocusedBorderColor = darkBackground.copy(alpha = 0.3f),

                                focusedLabelColor = accentGreen,

                                unfocusedLabelColor = textLight,

                                focusedTextColor = textLight,

                                unfocusedTextColor = textLight

                            ),

                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),

                            shape = RoundedCornerShape(12.dp)

                        )

                        if (loginError != null) {

                            Text(

                                loginError ?: "",

                                color = Color(0xFFEF4444),

                                fontSize = 13.sp,

                                modifier = Modifier.padding(top = 4.dp)

                            )

                        }

                    }

                },

                confirmButton = {

                    Button(

                        onClick = {

                            if (loginEmail.isBlank() || loginPassword.isBlank()) {

                                loginError = "Por favor completa ambos campos."

                                return@Button

                            }

                            loginLoading = true

                            loginError = null

                            coroutineScope.launch {

                                val success = userRepository.signIn(loginEmail.trim(), loginPassword.trim())

                                if (success) {

                                    val profile = userRepository.getProfile()

                                    val prefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)

                                    if (profile != null) {

                                        prefs.edit()

                                            .putString("userGender", profile.gender)

                                            .putString("userMaritalStatus", profile.maritalStatus)

                                            .putString("accountabilityPhone", profile.accountabilityPartnerPhone)

                                            .apply()

                                    }

                                    showLoginDialog = false

                                    onFinish(profile?.preferredTheme ?: "Sistema")

                                } else {

                                    loginError = "Credenciales incorrectas o error de conexión."

                                    loginLoading = false

                                }

                            }

                        },

                        enabled = !loginLoading,

                        colors = ButtonDefaults.buttonColors(containerColor = accentGreen, contentColor = Color.White),

                        shape = RoundedCornerShape(12.dp)

                    ) {

                        if (loginLoading) {

                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)

                        } else {

                            Text("Entrar", fontWeight = FontWeight.Bold)

                        }

                    }

                },

                dismissButton = {

                    TextButton(

                        onClick = { showLoginDialog = false },

                        enabled = !loginLoading

                    ) {

                        Text("Cancelar", color = textLight.copy(alpha = 0.7f))

                    }

                },

                containerColor = cardBg,

                shape = RoundedCornerShape(20.dp)

            )

        }




    }

}



@Composable

fun QuestionScreen(question: String, options: List<String>, selectedValue: String, textLight: Color, accentGreen: Color, cardBg: Color, onSelect: (String) -> Unit) {

    Text(question, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textLight, modifier = Modifier.padding(bottom = 32.dp), textAlign = TextAlign.Center)

    options.forEach { option ->

        val isSelected = selectedValue == option

        Row(

            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)

                .background(if (isSelected) accentGreen.copy(alpha = 0.2f) else cardBg, RoundedCornerShape(16.dp))

                .border(2.dp, if (isSelected) accentGreen else Color.Transparent, RoundedCornerShape(16.dp))

                .clickable { onSelect(option) }

                .padding(20.dp),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Text(text = option, fontSize = 16.sp, color = textLight, fontWeight = FontWeight.Medium)

        }

    }

}



@Composable

fun MultiSelectOption(option: String, isSelected: Boolean, textLight: Color, accentGreen: Color, cardBg: Color, onClick: () -> Unit) {

    Row(

        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)

            .background(if (isSelected) accentGreen.copy(alpha = 0.2f) else cardBg, RoundedCornerShape(16.dp))

            .border(2.dp, if (isSelected) accentGreen else Color.Transparent, RoundedCornerShape(16.dp))

            .clickable(onClick = onClick)

            .padding(16.dp),

        verticalAlignment = Alignment.CenterVertically

    ) {

        Box(modifier = Modifier.size(24.dp).background(if (isSelected) accentGreen else Color.Transparent, CircleShape).border(2.dp, if (isSelected) accentGreen else Color.Gray, CircleShape), contentAlignment = Alignment.Center) {

            if (isSelected) {

                Text("✓", color = Color.White, fontSize = 14.sp)

            }

        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(text = option, fontSize = 16.sp, color = textLight)

    }

}



@Composable

fun AnimatedBackground(color1: Color, color2: Color) {

    val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")

    val rotation by infiniteTransition.animateFloat(

        initialValue = 0f,

        targetValue = 360f,

        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Restart),

        label = "rotation"

    )



    Box(modifier = Modifier.fillMaxSize()) {

        Box(

            modifier = Modifier

                .size(400.dp)

                .offset(x = (-100).dp, y = (-100).dp)

                .rotate(rotation)

                .blur(100.dp)

                .background(color1.copy(alpha = 0.15f), CircleShape)

        )

        Box(

            modifier = Modifier

                .size(500.dp)

                .align(Alignment.BottomEnd)

                .offset(x = 150.dp, y = 150.dp)

                .rotate(-rotation)

                .blur(120.dp)

                .background(color2.copy(alpha = 0.2f), CircleShape)

        )

    }

}



data class PersonalizedPlan(

    val title: String,

    val badge: String,

    val description: String,

    val triggerDiagnosis: String,

    val recommendedActions: List<String>

)



fun calculatePlan(

    gender: String,

    maritalStatus: String,

    frequency: String,

    emotionalTrigger: String,

    faithRelation: String,

    denomination: String,

    symptoms: List<String>,

    goals: List<String>

): PersonalizedPlan {

    val isPreventive = frequency.contains("prevenir", ignoreCase = true)

    val isHighFreq = frequency.contains("Más de una", ignoreCase = true) || frequency.contains("Una vez al día", ignoreCase = true)



    // Plan D: Planes de Hábitos y Claridad Mental

    val planTitle = when {

        isPreventive -> "Plan Blindaje y Crecimiento Personal"

        isHighFreq -> "Plan Reinicio y Claridad Mental"

        else -> "Plan Autocontrol y Hábitos Saludables"

    }



    // Nivel A: Enfoque Bíblico y Carácter Cristiano

    val planBadge = when {

        isPreventive -> "Nivel: Vigilancia y Paz 🛡️"

        isHighFreq -> "Nivel: Ruptura y Nuevo Comienzo 🔥"

        else -> "Nivel: Templanza y Carácter 🌱"

    }



    val planDesc = when {

        isPreventive -> "Tu objetivo principal es proteger tu corazón y blindar tus entornos digitales con sabiduría, consolidando una vida de integridad y paz constante."

        isHighFreq -> "Quebraremos el ciclo automático de recompensa inmediata y restauraremos la claridad mental, reemplazando la gratificación pasajera por dominio propio y propósito."

        else -> "Reentrenaremos las respuestas automáticas ante los momentos de vulnerabilidad, fortaleciendo el autocontrol y construyendo hábitos diarios sólidos."

    }



    val triggerDiag = when {

        emotionalTrigger.contains("frecuentemente", ignoreCase = true) || emotionalTrigger.contains("de vez en cuando", ignoreCase = true) ->

            "Vulnerabilidad detectada: Válvula de escape emocional. Buscas alivio rápido ante el estrés, el cansancio o la soledad. Desarrollaremos respuestas saludables para canalizar esas emociones."

        else ->

            "Vulnerabilidad detectada: Momentos de ocio desatento. El riesgo aparece en tiempos muertos o navegando a solas en el teléfono. Blindaremos tus rutinas nocturnas y de descanso."

    }



    val actions = mutableListOf<String>()



    if (emotionalTrigger.contains("frecuentemente", ignoreCase = true) || emotionalTrigger.contains("de vez en cuando", ignoreCase = true)) {

        actions.add("Pausa de 5 min y respiración ante el estrés")

    }



    if (symptoms.any { it.contains("sueño", ignoreCase = true) } || isHighFreq) {

        actions.add("Dejar el teléfono fuera del dormitorio al dormir")

    }



    if (symptoms.any { it.contains("espiritualidad", ignoreCase = true) } || faithRelation.contains("Débil", ignoreCase = true)) {

        actions.add("Lectura de 1 Salmo o Proverbio al despertar")

    }



    if (goals.any { it.contains("energía", ignoreCase = true) } || symptoms.any { it.contains("motivación", ignoreCase = true) }) {

        actions.add("Realizar 15 min de caminata o ejercicio físico")

    }



    // Fallbacks if fewer than 2 actions

    if (actions.size < 2) {

        actions.add("Revisar y purificar mis redes sociales")

    }

    if (actions.size < 3) {

        actions.add("Agradecer a Dios por 3 bendiciones al terminar el día")

    }



    return PersonalizedPlan(

        title = planTitle,

        badge = planBadge,

        description = planDesc,

        triggerDiagnosis = triggerDiag,

        recommendedActions = actions.take(3)

    )

}

