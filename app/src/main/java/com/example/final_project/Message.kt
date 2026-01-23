package com.example.final_project

data class Message(
    val text: String = "",
    val senderId: String = "",
    val timestamp: Long = 0,
    val imageUrl: String? = null
)
