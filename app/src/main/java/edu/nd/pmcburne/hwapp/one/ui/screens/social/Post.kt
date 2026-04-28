package edu.nd.pmcburne.hwapp.one.ui.screens.social

import com.google.firebase.Timestamp

data class Post(
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val imageUrl: String = "",
    val caption: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val likedBy: List<String> = emptyList()
)

data class Comment(
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val text: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
