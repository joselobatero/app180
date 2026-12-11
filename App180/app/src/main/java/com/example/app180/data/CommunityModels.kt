package com.example.app180.data

import com.google.firebase.Timestamp

data class Post(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val isAnonymous: Boolean = false,
    val commentCount: Int = 0,
    val reportCount: Int = 0
)

data class Comment(
    val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
