package com.example.app180.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app180.data.Post
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    onNavigateToThread: (String) -> Unit
) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
    val isDark = sharedPrefs.getBoolean("isDarkMode", false)
    val bgColor = if (isDark) Color(0xFF000000) else Color(0xFFF0F2F5)
    val cardBg = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accentGreen = Color(0xFF34D399)

    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    var showCreateDialog by remember { mutableStateOf(false) }

    val firestore = FirebaseFirestore.getInstance()

    // Fetch posts
    LaunchedEffect(Unit) {
        firestore.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val postsList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Post::class.java)?.copy(id = doc.id)
                    }
                    posts = postsList
                }
                isLoading = false
            }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = accentGreen,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva publicación")
            }
        },
        containerColor = bgColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Comunidad 180", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            Text("Comparte tu testimonio, anima a otros y descubre que no estás solo.", fontSize = 14.sp, color = textSecondary)
            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = accentGreen)
                }
            } else if (posts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay publicaciones aún. ¡Sé el primero!", color = textSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(posts) { post ->
                        PostCard(
                            post = post,
                            cardBg = cardBg,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            onClick = { onNavigateToThread(post.id) },
                            onReport = {
                                // Simple report logic
                                firestore.collection("posts").document(post.id)
                                    .update("reportCount", post.reportCount + 1)
                                Toast.makeText(context, "Publicación reportada y enviada a revisión.", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePostDialog(
            cardBg = cardBg,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            accentGreen = accentGreen,
            onDismiss = { showCreateDialog = false },
            onSubmit = { text, isAnonymous ->
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser != null) {
                    val profileName = sharedPrefs.getString("profileName", "Usuario") ?: "Usuario"
                    val newPost = Post(
                        authorId = currentUser.uid,
                        authorName = profileName,
                        text = text,
                        timestamp = Timestamp.now(),
                        isAnonymous = isAnonymous,
                        commentCount = 0,
                        reportCount = 0
                    )
                    firestore.collection("posts").add(newPost)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Publicado con éxito", Toast.LENGTH_SHORT).show()
                            showCreateDialog = false
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Error al publicar", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(context, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun PostCard(
    post: Post,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    onClick: () -> Unit,
    onReport: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = textSecondary.copy(alpha = 0.2f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = textSecondary, modifier = Modifier.padding(8.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (post.isAnonymous) "Anónimo" else post.authorName,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            fontSize = 16.sp
                        )
                        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                        val dateString = post.timestamp.toDate()?.let { sdf.format(it) } ?: ""
                        Text(text = dateString, color = textSecondary, fontSize = 12.sp)
                    }
                }
                
                Box {
                    IconButton(onClick = { expandedMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = textSecondary)
                    }
                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Reportar") },
                            onClick = {
                                expandedMenu = false
                                onReport()
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Body
            Text(
                text = post.text,
                color = textPrimary,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Footer
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = textSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("${post.commentCount} respuestas", color = textSecondary, fontSize = 14.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostDialog(
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentGreen: Color,
    onDismiss: () -> Unit,
    onSubmit: (String, Boolean) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardBg,
        title = { Text("Nueva Publicación", color = textPrimary) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Escribe tu testimonio, progreso o lo que necesites compartir...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedBorderColor = accentGreen,
                        unfocusedBorderColor = textSecondary.copy(alpha=0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { isAnonymous = !isAnonymous }) {
                    Checkbox(
                        checked = isAnonymous,
                        onCheckedChange = { isAnonymous = it },
                        colors = CheckboxDefaults.colors(checkedColor = accentGreen)
                    )
                    Text("Publicar como Anónimo", color = textPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onSubmit(text, isAnonymous) },
                colors = ButtonDefaults.buttonColors(containerColor = accentGreen)
            ) {
                Text("Publicar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = textSecondary)
            }
        }
    )
}
