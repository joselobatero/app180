package com.example.app180.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app180.data.Comment
import com.example.app180.data.Post
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(
    postId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", Context.MODE_PRIVATE)
    val isDark = sharedPrefs.getBoolean("isDarkMode", false)
    val bgColor = if (isDark) Color(0xFF000000) else Color(0xFFF0F2F5)
    val cardBg = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accentGreen = Color(0xFF34D399)

    var post by remember { mutableStateOf<Post?>(null) }
    var comments by remember { mutableStateOf<List<Comment>>(emptyList()) }
    var newCommentText by remember { mutableStateOf("") }
    
    val firestore = FirebaseFirestore.getInstance()

    // Fetch original post
    LaunchedEffect(postId) {
        firestore.collection("posts").document(postId)
            .addSnapshotListener { snapshot, e ->
                if (e == null && snapshot != null && snapshot.exists()) {
                    post = snapshot.toObject(Post::class.java)?.copy(id = snapshot.id)
                }
            }
        
        // Fetch comments
        firestore.collection("posts").document(postId).collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e == null && snapshot != null) {
                    val commentsList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Comment::class.java)?.copy(id = doc.id)
                    }
                    comments = commentsList
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hilo", color = textPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cardBg)
            )
        },
        containerColor = bgColor,
        bottomBar = {
            Surface(
                color = cardBg,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        placeholder = { Text("Escribe un mensaje de apoyo...") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedBorderColor = accentGreen,
                            unfocusedBorderColor = textSecondary.copy(alpha=0.3f)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(
                        onClick = {
                            if (newCommentText.isNotBlank()) {
                                val currentUser = FirebaseAuth.getInstance().currentUser
                                if (currentUser != null) {
                                    val profileName = sharedPrefs.getString("profileName", "Usuario") ?: "Usuario"
                                    val comment = Comment(
                                        postId = postId,
                                        authorId = currentUser.uid,
                                        authorName = profileName, // Comments are not anonymous by default to encourage responsibility, or could be.
                                        text = newCommentText,
                                        timestamp = Timestamp.now()
                                    )
                                    // Add comment
                                    firestore.collection("posts").document(postId)
                                        .collection("comments").add(comment)
                                    
                                    // Update post comment count
                                    firestore.collection("posts").document(postId)
                                        .update("commentCount", FieldValue.increment(1))
                                    
                                    newCommentText = ""
                                } else {
                                    Toast.makeText(context, "Debes iniciar sesión para comentar", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.background(accentGreen, CircleShape)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color.White, modifier = Modifier.padding(8.dp).size(20.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Original Post
            item {
                post?.let { p ->
                    PostCard(
                        post = p,
                        cardBg = cardBg,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        onClick = { }, // already in thread
                        onReport = {
                            firestore.collection("posts").document(p.id)
                                .update("reportCount", p.reportCount + 1)
                            Toast.makeText(context, "Publicación reportada.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = textSecondary.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Respuestas", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 18.sp)
            }

            // Comments
            items(comments) { comment ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = textSecondary.copy(alpha = 0.2f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = textSecondary, modifier = Modifier.padding(6.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .background(cardBg, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                            .weight(1f)
                    ) {
                        Text(comment.authorName, fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(comment.text, color = textPrimary, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                        val dateString = comment.timestamp.toDate()?.let { sdf.format(it) } ?: ""
                        Text(dateString, color = textSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
