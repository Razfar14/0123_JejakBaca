package com.example.myapplication.data.repository

import com.example.myapplication.data.local.TokenManager
import com.example.myapplication.data.remote.ApiService
import com.example.myapplication.model.LoginRequest
import com.example.myapplication.model.RegisterRequest
import com.example.myapplication.model.User
import com.example.myapplication.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private data class MockAccount(
        val user: User,
        val password: String
    )

    // Akun bawaan untuk pengujian Role-Based UI (Reader & Admin) pada mode mock
    private val mockAccounts = mutableListOf(
        MockAccount(
            user = User(
                id = "user-1",
                username = "ReaderDemo",
                email = "reader@jejakbaca.com",
                role = UserRole.USER
            ),
            password = "password123"
        ),
        MockAccount(
            user = User(
                id = "admin-1",
                username = "AdminKurator",
                email = "admin@jejakbaca.com",
                role = UserRole.ADMIN
            ),
            password = "admin123"
        )
    )

    val isLoggedInFlow: Flow<Boolean> = tokenManager.isLoggedInFlow
    val currentUserFlow: Flow<User?> = tokenManager.currentUserFlow

    suspend fun login(email: String, password: String): Result<User> = runCatching {
        val cleanEmail = email.trim().lowercase()
        if (ReadingRepository.USE_MOCK_DATA) {
            delay(400)
            val matched = mockAccounts.find { it.user.email.equals(cleanEmail, ignoreCase = true) }
                ?: throw IllegalArgumentException("Akun tidak ditemukan. Gunakan akun demo atau daftar baru.")
            if (matched.password != password) {
                throw IllegalArgumentException("Password salah. Silakan coba lagi.")
            }
            tokenManager.saveSession(
                accessToken = "mock_access_${matched.user.id}_${System.currentTimeMillis()}",
                refreshToken = "mock_refresh_${matched.user.id}_${System.currentTimeMillis()}",
                user = matched.user
            )
            matched.user
        } else {
            val response = apiService.login(LoginRequest(email = cleanEmail, password = password))
            val user = response.user ?: User(
                id = "unknown",
                username = cleanEmail.substringBefore("@"),
                email = cleanEmail,
                role = UserRole.USER
            )
            tokenManager.saveSession(response.accessToken, response.refreshToken, user)
            user
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<User> = runCatching {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim().lowercase()
        if (ReadingRepository.USE_MOCK_DATA) {
            delay(450)
            val exists = mockAccounts.any { it.user.email.equals(cleanEmail, ignoreCase = true) }
            if (exists) {
                throw IllegalArgumentException("Email sudah terdaftar. Silakan masuk dengan akun tersebut.")
            }
            val newUser = User(
                id = "user-${System.currentTimeMillis() % 100000}",
                username = cleanUsername,
                email = cleanEmail,
                role = UserRole.USER
            )
            mockAccounts.add(MockAccount(user = newUser, password = password))
            tokenManager.saveSession(
                accessToken = "mock_access_${newUser.id}_${System.currentTimeMillis()}",
                refreshToken = "mock_refresh_${newUser.id}_${System.currentTimeMillis()}",
                user = newUser
            )
            newUser
        } else {
            val response = apiService.register(
                RegisterRequest(
                    username = cleanUsername,
                    email = cleanEmail,
                    password = password
                )
            )
            val user = response.user ?: User(
                id = "unknown",
                username = cleanUsername,
                email = cleanEmail,
                role = UserRole.USER
            )
            tokenManager.saveSession(response.accessToken, response.refreshToken, user)
            user
        }
    }

    suspend fun logout() {
        runCatching {
            if (!ReadingRepository.USE_MOCK_DATA) {
                apiService.logout()
            }
        }
        tokenManager.clearSession()
    }
}
