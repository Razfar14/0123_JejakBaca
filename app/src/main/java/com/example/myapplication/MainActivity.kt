package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.myapplication.data.local.TokenManager
import com.example.myapplication.data.remote.RetrofitClient
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.ReadingRepository
import com.example.myapplication.ui.navigasi.AppNavGraph
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi dependensi utama (tanpa Room DB)
        val tokenManager = TokenManager(applicationContext)
        val retrofitClient = RetrofitClient(tokenManager)
        val authRepository = AuthRepository(retrofitClient.apiService, tokenManager)
        val readingRepository = ReadingRepository(retrofitClient.apiService, tokenManager)

        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val isLoggedIn by authRepository.isLoggedInFlow.collectAsState(initial = false)
                    val currentUser by authRepository.currentUserFlow.collectAsState(initial = null)
                    AppNavGraph(
                        readingRepository = readingRepository,
                        authRepository = authRepository,
                        isLoggedIn = isLoggedIn,
                        currentUser = currentUser
                    )
                }
            }
        }
    }
}
