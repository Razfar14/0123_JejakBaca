package com.example.myapplication.data.remote

import com.example.myapplication.data.local.TokenManager
import com.example.readtrack.data.local.TokenManager
import com.example.readtrack.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApiProvider: () -> ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        synchronized(this) {
            val currentToken = runBlocking { tokenManager.getAccessToken() }
            val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenManager.getRefreshToken() } ?: return null
            val refreshRes = runBlocking {
                try {
                    refreshApiProvider().refreshToken(RefreshTokenRequest(refreshToken))
                } catch (_: Exception) {
                    null
                }
            }

            val newTokens = refreshRes?.body()
            return if (refreshRes != null && refreshRes.isSuccessful && newTokens != null) {
                runBlocking { tokenManager.saveTokens(newTokens.accessToken, newTokens.refreshToken) }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${newTokens.accessToken}")
                    .build()
            } else {
                runBlocking { tokenManager.clearSession() }
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}