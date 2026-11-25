package com.example.myapplication.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.ReadingRepository
import com.example.myapplication.model.ChapterNoteDraft
import com.example.myapplication.model.MediaType
import com.example.myapplication.model.ReadingStatus
import com.example.myapplication.model.UpsertReadingRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReadingFormUiState(
    val editingReadingId: String? = null,
    val isLoadingInitialData: Boolean = false,
    val isSaving: Boolean = false,
    val isSaveSuccess: Boolean = false,
    val title: String = "",
    val mediaType: MediaType = MediaType.MANHWA,
    val coverUrl: String = "",
    val description: String = "",
    val currentChapterInput: String = "",
    val status: ReadingStatus = ReadingStatus.READING,
    val noteChapterInput: String = "",
    val noteContentInput: String = "",
    val chapterNotes: List<ChapterNoteDraft> = emptyList(),
    val titleError: String? = null,
    val coverUrlError: String? = null,
    val currentChapterError: String? = null,
    val noteInputError: String? = null,
    val generalError: String? = null
) {
    val isEditMode: Boolean get() = editingReadingId != null
}

class ReadingFormViewModel(
    private val repository: ReadingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReadingFormUiState())
    val uiState: StateFlow<ReadingFormUiState> = _uiState.asStateFlow()

    fun loadReadingForEdit(readingId: String?) {
        if (readingId.isNullOrBlank() || _uiState.value.editingReadingId == readingId) return
        viewModelScope.launch {
            _uiState.update { it.copy(editingReadingId = readingId, isLoadingInitialData = true) }
            repository.getReadingById(readingId)
                .onSuccess { entry ->
                    _uiState.update {
                        it.copy(
                            isLoadingInitialData = false,
                            title = entry.title,
                            mediaType = entry.mediaType,
                            coverUrl = entry.coverUrl.orEmpty(),
                            description = entry.description.orEmpty(),
                            currentChapterInput = entry.currentChapter.toString(),
                            status = entry.status,
                            chapterNotes = entry.notes.map { n ->
                                ChapterNoteDraft(chapterNumber = n.chapterNumber, content = n.content)
                            }
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingInitialData = false, generalError = e.message) }
                }
        }
    }

    fun onTitleChange(v: String) = _uiState.update { it.copy(title = v, titleError = null) }
    fun onMediaTypeChange(v: MediaType) = _uiState.update { it.copy(mediaType = v) }
    fun onCoverUrlChange(v: String) = _uiState.update { it.copy(coverUrl = v, coverUrlError = null) }
    fun onDescriptionChange(v: String) = _uiState.update { it.copy(description = v) }
    fun onCurrentChapterChange(v: String) = _uiState.update { it.copy(currentChapterInput = v, currentChapterError = null) }
    fun onStatusChange(v: ReadingStatus) = _uiState.update { it.copy(status = v) }
    fun onNoteChapterChange(v: String) = _uiState.update { it.copy(noteChapterInput = v, noteInputError = null) }
    fun onNoteContentChange(v: String) = _uiState.update { it.copy(noteContentInput = v, noteInputError = null) }

    fun addChapterNote() {
        val s = _uiState.value
        val ch = s.noteChapterInput.trim().toIntOrNull()
        val content = s.noteContentInput.trim()
        when {
            ch == null || ch < 0 -> _uiState.update { it.copy(noteInputError = "Nomor chapter harus angka >= 0") }
            content.isEmpty() -> _uiState.update { it.copy(noteInputError = "Isi catatan tidak boleh kosong") }
            else -> _uiState.update {
                it.copy(
                    chapterNotes = it.chapterNotes + ChapterNoteDraft(chapterNumber = ch, content = content),
                    noteChapterInput = "",
                    noteContentInput = "",
                    noteInputError = null
                )
            }
        }
    }

    fun removeChapterNote(tempId: Long) {
        _uiState.update { s -> s.copy(chapterNotes = s.chapterNotes.filterNot { it.tempId == tempId }) }
    }

    private fun validate(): Boolean {
        val s = _uiState.value
        val titleErr = if (s.title.isBlank()) "Judul bacaan wajib diisi" else null
        val url = s.coverUrl.trim()
        val coverErr = if (url.isNotEmpty() && !url.startsWith("http://") && !url.startsWith("https://")) {
            "URL cover harus diawali http:// atau https://"
        } else null
        val chText = s.currentChapterInput.trim()
        val chErr = if (chText.isNotEmpty() && (chText.toIntOrNull() == null || chText.toInt() < 0)) {
            "Chapter harus berupa angka bulat positif"
        } else null
        val noteErr = if (s.noteChapterInput.isNotBlank() || s.noteContentInput.isNotBlank()) {
            "Tekan tombol '+' untuk memasukkan catatan atau kosongkan input catatan"
        } else null

        _uiState.update {
            it.copy(titleError = titleErr, coverUrlError = coverErr, currentChapterError = chErr, noteInputError = noteErr)
        }
        return titleErr == null && coverErr == null && chErr == null && noteErr == null
    }

    fun submitForm() {
        if (!validate()) return
        val s = _uiState.value
        val payload = UpsertReadingRequest(
            title = s.title.trim(),
            mediaType = s.mediaType,
            coverUrl = s.coverUrl.trim().ifEmpty { null },
            description = s.description.trim().ifEmpty { null },
            currentChapter = s.currentChapterInput.trim().toIntOrNull(),
            status = s.status,
            chapterNotes = s.chapterNotes
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }
            val result = if (s.isEditMode) {
                repository.updateReading(s.editingReadingId!!, payload)
            } else {
                repository.createReading(payload)
            }
            result
                .onSuccess { _uiState.update { it.copy(isSaving = false, isSaveSuccess = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, generalError = e.message) } }
        }
    }
}