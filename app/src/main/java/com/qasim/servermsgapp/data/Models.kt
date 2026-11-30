package com.qasim.servermsgapp.data

import java.util.Date

/** Stored in Firestore at users/{uid} */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = ""
)

/** Stored in Firestore at chats/{chatId}/messages/{messageId} */
data class Message(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Date? = null
)
