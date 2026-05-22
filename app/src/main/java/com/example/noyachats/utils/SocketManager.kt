package com.example.noyachats.utils

import android.util.Log
import com.example.noyachats.BuildConfig
import com.example.noyachats.data.models.Message
import com.google.gson.Gson
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.runBlocking
import org.json.JSONObject

object SocketManager {

    private var socket: Socket? = null
    private val gson = Gson()
    private var tokenManager: TokenManager? = null

    private val _newMessage  = MutableSharedFlow<Message>(replay = 0)
    val newMessage: SharedFlow<Message> = _newMessage

    private val _userTyping  = MutableSharedFlow<Pair<String, Boolean>>(replay = 0)
    val userTyping: SharedFlow<Pair<String, Boolean>> = _userTyping

    private val _userOnline  = MutableSharedFlow<Pair<String, Boolean>>(replay = 0)
    val userOnline: SharedFlow<Pair<String, Boolean>> = _userOnline

    fun init(tm: TokenManager) { tokenManager = tm }

    fun connect() {
        val token = tokenManager?.getTokenSync() ?: return
        if (token.isEmpty()) return
        try {
            val opts = IO.Options.builder().setAuth(mapOf("token" to token)).build()
            socket = IO.socket(BuildConfig.SOCKET_URL, opts)

            socket?.on(Socket.EVENT_CONNECT) { Log.d("Socket", "Connected ✅") }

            socket?.on("new_message") { args ->
                args.firstOrNull()?.let {
                    val msg = gson.fromJson(it.toString(), Message::class.java)
                    runBlocking { _newMessage.emit(msg) }
                }
            }
            socket?.on("user_typing") { args ->
                args.firstOrNull()?.let {
                    val obj = JSONObject(it.toString())
                    runBlocking { _userTyping.emit(obj.getString("userId") to obj.getBoolean("isTyping")) }
                }
            }
            socket?.on("user_online") { args ->
                args.firstOrNull()?.let {
                    val obj = JSONObject(it.toString())
                    runBlocking { _userOnline.emit(obj.getString("userId") to obj.getBoolean("online")) }
                }
            }
            socket?.connect()
        } catch (e: Exception) {
            Log.e("Socket", "Error: ${e.message}")
        }
    }

    fun disconnect()  { socket?.disconnect() }
    fun isConnected() = socket?.connected() ?: false

    fun joinRoom(roomId: String) { socket?.emit("join_room", roomId) }

    fun sendMessage(roomId: String, content: String) {
        socket?.emit("send_message", JSONObject().apply {
            put("roomId", roomId); put("content", content); put("type", "text")
        })
    }

    fun sendTyping(roomId: String, isTyping: Boolean) {
        socket?.emit("typing", JSONObject().apply {
            put("roomId", roomId); put("isTyping", isTyping)
        })
    }
}
