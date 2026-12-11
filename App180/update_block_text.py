import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/BlockScreen.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

# Replace Tómate un respiro and Todo estará bien
target1 = """            Text(
                text = "Tómate un respiro",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = textLight
            )
            
            Text(
                text = "Todo estará bien. Conecta con tu calma interior y desacelera el ritmo.",
                fontSize = 16.sp,
                color = textLight.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )"""

replacement1 = """            val relationshipStatus = sharedPrefs.getString("relationshipStatus", "Soltero") ?: "Soltero"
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
                text = "\\\"$mainPurpose\\\"",
                fontSize = 20.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = accentGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp)
            )"""
            
code = code.replace(target1, replacement1)

target2 = """            if (remaining <= 0) {
                secondsRemaining = 0
                (context as? Activity)?.finish()
                break
            } else {"""

replacement2 = """            if (remaining <= 0) {
                secondsRemaining = 0
                break
            } else {"""
            
code = code.replace(target2, replacement2)


target3 = """        val minutes = secondsRemaining / 60
        val seconds = secondsRemaining % 60
        val timeStr = String.format("%02d:%02d", minutes, seconds)

        Box(modifier = Modifier.fillMaxSize().background(darkBackground)) {"""

replacement3 = """        val minutes = secondsRemaining / 60
        val seconds = secondsRemaining % 60
        val timeStr = String.format("%02d:%02d", minutes, seconds)

        if (secondsRemaining <= 0) {
            PostBlockAssessmentScreen(selectedTheme = selectedTheme) {
                (context as? Activity)?.finish()
            }
            return
        }

        Box(modifier = Modifier.fillMaxSize().background(darkBackground)) {"""

code = code.replace(target3, replacement3)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
