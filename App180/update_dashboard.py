import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/DashboardScreen.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

target1 = """                    Text("Buenos días, $firstName", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Text("Bienvenido a tu espacio seguro.", fontSize = 14.sp, color = textSecondary)"""

replacement1 = """                    Text("Buenos días, $firstName", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Text("Tu giro comenzó por una razón.", fontSize = 14.sp, color = textSecondary)
                    
                    val mainPurpose = sharedPrefs.getString("mainPurpose", "Quiero vivir con integridad.") ?: "Quiero vivir con integridad."
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("\"$mainPurpose\"", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 16.sp, color = accentGreen, fontWeight = FontWeight.Bold)"""

if target1 not in code:
    # Try alternate encoding string
    target1 = target1.replace("Buenos días", "Buenos das")
    
if target1 in code:
    code = code.replace(target1, replacement1)

target2 = """                    Text("Compromiso Diario", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Spacer(modifier = Modifier.height(16.dp))

                    var c1 by remember { mutableStateOf(false) }
                    var c2 by remember { mutableStateOf(false) }
                    var c3 by remember { mutableStateOf(false) }

                    CommitmentRow("Oración matutina", c1, textPrimary) { c1 = it }
                    CommitmentRow("Estudio de la Biblia (10 min)", c2, textPrimary) { c2 = it }
                    CommitmentRow("Evitar redes sociales antes de dormir", c3, textPrimary) { c3 = it }"""

replacement2 = """                    Text("Mis Planes 180", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Spacer(modifier = Modifier.height(16.dp))

                    val commitmentsString = sharedPrefs.getString("commitments", "") ?: ""
                    val commitments = commitmentsString.split("|").filter { it.isNotBlank() }
                    
                    if (commitments.isEmpty()) {
                        Text("Aún no has definido tus planes 180. Ve a la pestaña 'Proceso' para agregarlos.", color = textSecondary, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 14.sp)
                    } else {
                        commitments.forEachIndexed { index, commitment ->
                            var c by remember { mutableStateOf(sharedPrefs.getBoolean("commitment_done_$index", false)) }
                            CommitmentRow(commitment, c, textPrimary) { 
                                c = it
                                sharedPrefs.edit().putBoolean("commitment_done_$index", it).apply()
                            }
                        }
                    }"""

if target2 not in code:
    target2 = target2.replace("Oración matutina", "Oracin matutina")
    
if target2 in code:
    code = code.replace(target2, replacement2)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
