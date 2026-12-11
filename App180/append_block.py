import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/BlockScreen.kt'
with io.open(path, 'a', encoding='utf-8') as f:
    f.write('''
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
''')
