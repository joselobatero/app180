package com.example.app180.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessScreen(selectedTheme: String) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
    
    val isDark = selectedTheme == "Pausa y Calma (Oscuro)"
    val darkBackground = if (isDark) Color(0xFF1A1A1A) else Color(0xFFFBF9F5)
    val textLight = if (isDark) Color(0xFFFBF9F5) else Color(0xFF1F2421)
    val cardBg = if (isDark) Color(0xFF2D2D2D) else Color(0xFFFFFFFF)
    val accentGreen = Color(0xFFE07A5F)
    val accentBlue = Color(0xFF3A7CA5)

    var mainPurpose by remember { mutableStateOf(sharedPrefs.getString("mainPurpose", "") ?: "") }
    var relationshipStatus by remember { mutableStateOf(sharedPrefs.getString("relationshipStatus", "Soltero") ?: "Soltero") }
    
    var isEditingPurpose by remember { mutableStateOf(mainPurpose.isEmpty()) }
    var editPurposeText by remember { mutableStateOf(mainPurpose) }
    
    var showCommitmentDialog by remember { mutableStateOf(false) }
    var newCommitmentText by remember { mutableStateOf("") }
    
    // Commitments list (could be saved to Firestore, but for simplicity here we use SharedPreferences as CSV or JSON)
    var commitmentsString by remember { mutableStateOf(sharedPrefs.getString("commitments", "") ?: "") }
    val commitments = commitmentsString.split("|").filter { it.isNotBlank() }

    fun savePurpose(newPurpose: String, newStatus: String) {
        sharedPrefs.edit()
            .putString("mainPurpose", newPurpose)
            .putString("relationshipStatus", newStatus)
            .apply()
        mainPurpose = newPurpose
        relationshipStatus = newStatus
        isEditingPurpose = false
        
        // Save to Firestore optionally
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .update(
                    mapOf(
                        "mainPurpose" to newPurpose,
                        "relationshipStatus" to newStatus
                    )
                )
        }
    }

    fun addCommitment(text: String) {
        if (text.isBlank()) return
        val newList = if (commitmentsString.isEmpty()) text else "$commitmentsString|$text"
        sharedPrefs.edit().putString("commitments", newList).apply()
        commitmentsString = newList
        showCommitmentDialog = false
        newCommitmentText = ""
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("Mi Proceso 180", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textLight)
            Spacer(modifier = Modifier.height(24.dp))
        }

        // PURPOSE SECTION
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Mi Propósito", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = accentBlue)
                        if (!isEditingPurpose) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = textLight, modifier = Modifier.clickable {
                                editPurposeText = mainPurpose
                                isEditingPurpose = true
                            })
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (isEditingPurpose) {
                        OutlinedTextField(
                            value = editPurposeText,
                            onValueChange = { editPurposeText = it },
                            label = { Text("¿Por qué o por quién estás luchando?") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentBlue, unfocusedBorderColor = textLight.copy(alpha=0.3f),
                                focusedTextColor = textLight, unfocusedTextColor = textLight
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Estado:", color = textLight)
                            Spacer(modifier = Modifier.width(8.dp))
                            // Simple toggle
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { relationshipStatus = "Soltero" }) {
                                RadioButton(selected = relationshipStatus == "Soltero", onClick = { relationshipStatus = "Soltero" }, colors = RadioButtonDefaults.colors(selectedColor = accentBlue))
                                Text("Soltero", color = textLight)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { relationshipStatus = "Casado" }) {
                                RadioButton(selected = relationshipStatus == "Casado", onClick = { relationshipStatus = "Casado" }, colors = RadioButtonDefaults.colors(selectedColor = accentBlue))
                                Text("Casado", color = textLight)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { savePurpose(editPurposeText, relationshipStatus) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = accentBlue)
                        ) {
                            Text("Guardar Propósito")
                        }
                    } else {
                        Text("\"$mainPurpose\"", fontStyle = FontStyle.Italic, fontSize = 16.sp, color = textLight)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // COMMITMENTS SECTION
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Mis Planes 180", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = textLight)
                TextButton(onClick = { showCommitmentDialog = true }) {
                    Text("+ Nuevo", color = accentGreen, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Planes específicos: 'Si ocurre X, haré Y' o hábitos diarios.", fontSize = 14.sp, color = textLight.copy(alpha=0.7f), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            
            if (commitments.isEmpty()) {
                Text("Aún no tienes compromisos. ¡Añade uno para fortalecer tu proceso!", color = textLight.copy(alpha=0.5f), fontStyle = FontStyle.Italic)
            } else {
                commitments.forEach { commitment ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = accentGreen, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(commitment, color = textLight, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }

    if (showCommitmentDialog) {
        AlertDialog(
            onDismissRequest = { showCommitmentDialog = false },
            title = { Text("Nuevo Plan 180") },
            text = {
                Column {
                    Text("Define una acción clara. Ejemplo: 'Voy a orar 10 min al despertar'.")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newCommitmentText,
                        onValueChange = { newCommitmentText = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { addCommitment(newCommitmentText) }) { Text("Añadir") }
            },
            dismissButton = {
                TextButton(onClick = { showCommitmentDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
