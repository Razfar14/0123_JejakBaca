package com.example.myapplication.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.model.User
import com.example.myapplication.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "auth_session_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_AVATAR_KEY = stringPreferencesKey("user_avatar")
        private val USER_ROLE_KEY = stringPreferencesKey("user_role")
    }

    val isLoggedInFlow: Flow<Boolean> = context.authDataStore.data.map { prefs ->
        !prefs[ACCESS_TOKEN_KEY].isNullOrBlank()
    }

    val currentUserFlow: Flow<User?> = context.authDataStore.data.map { prefs ->
        val token = prefs[ACCESS_TOKEN_KEY]
        val userId = prefs[USER_ID_KEY]
        val username = prefs[USERNAME_KEY]
        val email = prefs[USER_EMAIL_KEY]
        if (token.isNullOrBlank() || userId.isNullOrBlank() || username.isNullOrBlank() || email.isNullOrBlank()) {
            null
        } else {
            val role = when (prefs[USER_ROLE_KEY]) {
                UserRole.ADMIN.name -> UserRole.ADMIN
                else -> UserRole.USER
            }
            User(
                id = userId,
                username = username,
                email = email,
                avatarUrl = prefs[USER_AVATAR_KEY],
                role = role
            )
        }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.authDataStore.edit { prefs ->
            prefs[ACCESS_TOKEN_KEY] = accessToken
            prefs[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    suspend fun saveSession(accessToken: String, refreshToken: String, user: User) {
        context.authDataStore.edit { prefs ->
            prefs[ACCESS_TOKEN_KEY] = accessToken
            prefs[REFRESH_TOKEN_KEY] = refreshToken
            prefs[USER_ID_KEY] = user.id
            prefs[USERNAME_KEY] = user.username
            prefs[USER_EMAIL_KEY] = user.email
            if (user.avatarUrl != null) {
                prefs[USER_AVATAR_KEY] = user.avatarUrl
            } else {
                prefs.remove(USER_AVATAR_KEY)
            }
            prefs[USER_ROLE_KEY] = user.role.name
        }
    }

    suspend fun getAccessToken(): String? =
        context.authDataStore.data.map { it[ACCESS_TOKEN_KEY] }.firstOrNull()

    suspend fun getRefreshToken(): String? =
        context.authDataStore.data.map { it[REFRESH_TOKEN_KEY] }.firstOrNull()

    suspend fun getCurrentUser(): User? = currentUserFlow.firstOrNull()

    suspend fun clearSession() {
        context.authDataStore.edit { it.clear() }
    }
}
