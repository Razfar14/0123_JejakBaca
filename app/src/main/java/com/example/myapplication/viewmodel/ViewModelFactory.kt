package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.ReadingRepository

class AppViewModelFactory(
    private val readingRepository: ReadingRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(authRepository) as T
            modelClass.isAssignableFrom(ReadingViewModel::class.java) ->
                ReadingViewModel(readingRepository) as T
            modelClass.isAssignableFrom(ReadingFormViewModel::class.java) ->
                ReadingFormViewModel(readingRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
