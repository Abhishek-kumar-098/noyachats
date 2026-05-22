package com.example.noyachats.data.repository

import com.example.noyachats.data.api.RetrofitClient
import com.example.noyachats.data.models.*
import com.example.noyachats.utils.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

class ChatRepository(private val tokenManager: TokenManager) {

    private val api = RetrofitClient.apiService

    suspend fun login(email: String, password: String): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.login(AuthRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()!!
                tokenManager.saveSession(body.token, body.user.id, body.user.username, body.user.email, body.user.avatar)
                Result.Success(body)
            } else Result.Error("Invalid credentials")
        } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
    }

    suspend fun register(username: String, email: String, password: String): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.register(RegisterRequest(username, email, password))
            if (response.isSuccessful) {
                val body = response.body()!!
                tokenManager.saveSession(body.token, body.user.id, body.user.username, body.user.email, body.user.avatar)
                Result.Success(body)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Registration failed"
                Result.Error(errorMsg)
            }
        } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
    }

    suspend fun getRooms(): Result<List<Room>> = withContext(Dispatchers.IO) {
        try {
            val r = api.getRooms()
            if (r.isSuccessful) Result.Success(r.body()!!) else Result.Error("Failed to load conversations")
        } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
    }

    suspend fun getMessages(roomId: String): Result<List<Message>> = withContext(Dispatchers.IO) {
        try {
            val r = api.getMessages(roomId)
            if (r.isSuccessful) Result.Success(r.body()!!) else Result.Error("Failed to load messages")
        } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
    }

    suspend fun searchUsers(query: String): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            val r = api.searchUsers(query)
            if (r.isSuccessful) Result.Success(r.body()!!) else Result.Error("Search failed")
        } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
    }

    suspend fun createDirectRoom(userId: String): Result<Room> = withContext(Dispatchers.IO) {
        try {
            val r = api.createDirectRoom(DirectRoomRequest(userId))
            if (r.isSuccessful) Result.Success(r.body()!!) else Result.Error("Failed to create chat")
        } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
    }

    suspend fun logout() { tokenManager.clearSession() }

    fun getCurrentUserId() = tokenManager.getUserIdSync()
    fun getUsername()      = tokenManager.getUsername()
    fun getAvatar()        = tokenManager.getAvatar()
}
