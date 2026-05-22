package com.example.noyachats.data.models

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("_id") val id: String = "",
    val username: String = "",
    val email: String = "",
    val avatar: String = "",
    val status: String = "Hey there! I am using Nova Chat 🌟",
    val isOnline: Boolean = false,
    val lastSeen: String = ""
)

data class Message(
    @SerializedName("_id") val id: String = "",
    val roomId: String = "",
    val senderId: User = User(),
    val content: String = "",
    val type: String = "text",
    val timestamp: String = "",
    val read: List<String> = emptyList()
)

data class Room(
    @SerializedName("_id") val id: String = "",
    val name: String = "",
    val type: String = "direct",
    val members: List<User> = emptyList(),
    val lastMessage: Message? = null,
    val avatar: String = "",
    val createdAt: String = ""
)

data class AuthRequest(val email: String, val password: String)
data class RegisterRequest(val username: String, val email: String, val password: String)
data class AuthResponse(val token: String, val user: User)
data class DirectRoomRequest(val userId: String)
data class GroupRoomRequest(val name: String, val memberIds: List<String>)
