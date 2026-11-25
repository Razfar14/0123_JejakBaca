package com.example.myapplication.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.ReadingRepository
import com.example.myapplication.model.MediaType
import com.example.myapplication.model.ReadingEntry
import com.example.myapplication.model.ReadingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReadingListUiState(
    val isLoading: Boolean = false,
    val allEntries: List<ReadingEntry> = emptyList(),
    val filteredEntries: List<ReadingEntry> = emptyList(),
    val selectedStatus: ReadingStatus? = null,
    val selectedType: MediaType? = null,
    val errorMessage: String? = null
)

class ReadingViewModel(
    private val repository: ReadingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReadingListUiState())
    val uiState: StateFlow<ReadingListUiState> = _uiState.asStateFlow()

    fun loadReadings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.fetchReadings()
                .onSuccess { items ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            allEntries = items,
                            filteredEntries = applyFilters(items, state.selectedStatus, state.selectedType)
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Gagal memuat data") }
                }
        }
    }

    fun filterByStatus(status: ReadingStatus?) {
        _uiState.update { state ->
            state.copy(
                selectedStatus = status,
                filteredEntries = applyFilters(state.allEntries, status, state.selectedType)
            )
        }
    }

    fun incrementChapter(entry: ReadingEntry) {
        viewModelScope.launch {
            repository.incrementChapter(entry).onSuccess { loadReadings() }
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    private fun applyFilters(
        items: List<ReadingEntry>,
        status: ReadingStatus?,
        type: MediaType?
    ): List<ReadingEntry> = items.filter {
        (status == null || it.status == status) && (type == null || it.mediaType == type)
    }
}