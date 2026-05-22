package com.example.noyachats.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_prefs")

class TokenManager(private val context: Context) {

    companion object {
        val TOKEN_KEY    = stringPreferencesKey("jwt_token")
        val USER_ID_KEY  = stringPreferencesKey("user_id")
        val USERNAME_KEY = stringPreferencesKey("username")
        val EMAIL_KEY    = stringPreferencesKey("email")
        val AVATAR_KEY   = stringPreferencesKey("avatar")
    }

    val tokenFlow: Flow<String>  = context.dataStore.data.map { it[TOKEN_KEY]   ?: "" }
    val userIdFlow: Flow<String> = context.dataStore.data.map { it[USER_ID_KEY] ?: "" }

    fun getTokenSync(): String  = runBlocking { tokenFlow.first() }
    fun getUserIdSync(): String = runBlocking { userIdFlow.first() }
    fun isLoggedIn(): Boolean   = getTokenSync().isNotEmpty()

    suspend fun saveSession(
        token: String, userId: String,
        username: String, email: String, avatar: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY]    = token
            prefs[USER_ID_KEY]  = userId
            prefs[USERNAME_KEY] = username
            prefs[EMAIL_KEY]    = email
            prefs[AVATAR_KEY]   = avatar
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    fun getUsername(): String = runBlocking {
        context.dataStore.data.map { it[USERNAME_KEY] ?: "" }.first()
    }

    fun getAvatar(): String = runBlocking {
        context.dataStore.data.map { it[AVATAR_KEY] ?: "" }.first()
    }
}
