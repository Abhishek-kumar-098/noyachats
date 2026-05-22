package com.example.noyachats.data.api

import com.example.noyachats.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("users/me")
    suspend fun getMe(): Response<User>

    @GET("users/search")
    suspend fun searchUsers(@Query("q") query: String): Response<List<User>>

    @PUT("users/me")
    suspend fun updateProfile(@Body body: Map<String, String>): Response<User>

    @GET("rooms")
    suspend fun getRooms(): Response<List<Room>>

    @POST("rooms/direct")
    suspend fun createDirectRoom(@Body request: DirectRoomRequest): Response<Room>

    @POST("rooms/group")
    suspend fun createGroupRoom(@Body request: GroupRoomRequest): Response<Room>

    @GET("messages/{roomId}")
    suspend fun getMessages(
        @Path("roomId") roomId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<List<Message>>

    @DELETE("messages/{id}")
    suspend fun deleteMessage(@Path("id") messageId: String): Response<Map<String, String>>
}
