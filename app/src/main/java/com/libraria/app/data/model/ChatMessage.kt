package com.libraria.app.data.model

data class ChatMessage(
    val id: String = "",
    val senderName: String = "",
    val senderEmail: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
