package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.repository.ReadingRepository

class AppViewModelFactory(
    private val repository: ReadingRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ReadingViewModel::class.java) ->
                ReadingViewModel(repository) as T
            modelClass.isAssignableFrom(ReadingFormViewModel::class.java) ->
                ReadingFormViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}