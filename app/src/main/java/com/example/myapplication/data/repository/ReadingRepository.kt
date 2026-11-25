package com.example.myapplication.data.repository


import com.example.myapplication.data.local.TokenManager
import com.example.myapplication.data.remote.ApiService
import com.example.myapplication.model.*
import kotlinx.coroutines.delay

class ReadingRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    companion object {
        // Ubah menjadi false jika server pada Repo API sudah dijalankan!
        const val USE_MOCK_DATA = true
    }

    // Penyimpanan sementara di memori (hanya dipakai saat USE_MOCK_DATA = true)
    private val mockEntries = mutableListOf(
        ReadingEntry(
            id = "1",
            title = "Omniscient Reader's Viewpoint",
            mediaType = MediaType.MANHWA,
            status = ReadingStatus.READING,
            currentChapter = 210,
            description = "Kim Dokja bertahan hidup di dunia novel favoritnya.",
            notes = listOf(
                ChapterNote("n1", "1", 210, "Arc Demon Realm mulai seru!")
            )
        ),
        ReadingEntry(
            id = "2",
            title = "Shadow Slave",
            mediaType = MediaType.NOVEL,
            status = ReadingStatus.MARINATING,
            currentChapter = 1540,
            notes = listOf(
                ChapterNote("n2", "2", 1540, "Nabung 100 chapter dulu sebelum lanjut arc perang.")
            )
        ),
        ReadingEntry(
            id = "3",
            title = "Battle Through the Heavens",
            mediaType = MediaType.DONGHUA,
            status = ReadingStatus.READING,
            currentChapter = 115
        ),
        ReadingEntry(
            id = "4",
            title = "Jujutsu Kaisen",
            mediaType = MediaType.MANGA,
            status = ReadingStatus.DROPPED,
            currentChapter = 236
        )
    )

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        if (USE_MOCK_DATA) {
            delay(400)
            tokenManager.saveTokens("dummy_access_token", "dummy_refresh_token")
        } else {
            val res = apiService.login(LoginRequest(email, password))
            tokenManager.saveTokens(res.accessToken, res.refreshToken)
        }
    }

    suspend fun logout() {
        runCatching { if (!USE_MOCK_DATA) apiService.logout() }
        tokenManager.clearSession()
    }

    suspend fun fetchReadings(): Result<List<ReadingEntry>> = runCatching {
        if (USE_MOCK_DATA) {
            delay(300)
            mockEntries.toList()
        } else {
            apiService.getReadingEntries()
        }
    }

    suspend fun getReadingById(id: String): Result<ReadingEntry> = runCatching {
        if (USE_MOCK_DATA) {
            mockEntries.first { it.id == id }
        } else {
            apiService.getReadingEntryById(id)
        }
    }

    suspend fun createReading(req: UpsertReadingRequest): Result<ReadingEntry> = runCatching {
        if (USE_MOCK_DATA) {
            delay(300)
            val newId = (System.currentTimeMillis() % 100000).toString()
            val entry = ReadingEntry(
                id = newId,
                title = req.title,
                mediaType = req.mediaType,
                status = req.status,
                currentChapter = req.currentChapter ?: 0,
                coverUrl = req.coverUrl,
                description = req.description,
                notes = req.chapterNotes.mapIndexed { idx, draft ->
                    ChapterNote("n-$newId-$idx", newId, draft.chapterNumber, draft.content)
                }
            )
            mockEntries.add(0, entry)
            entry
        } else {
            apiService.createReadingEntry(req)
        }
    }

    suspend fun updateReading(id: String, req: UpsertReadingRequest): Result<ReadingEntry> = runCatching {
        if (USE_MOCK_DATA) {
            delay(300)
            val index = mockEntries.indexOfFirst { it.id == id }
            val updated = ReadingEntry(
                id = id,
                title = req.title,
                mediaType = req.mediaType,
                status = req.status,
                currentChapter = req.currentChapter ?: 0,
                coverUrl = req.coverUrl,
                description = req.description,
                notes = req.chapterNotes.mapIndexed { idx, draft ->
                    ChapterNote("n-$id-$idx", id, draft.chapterNumber, draft.content)
                }
            )
            if (index != -1) mockEntries[index] = updated
            updated
        } else {
            apiService.updateReadingEntry(id, req)
        }
    }

    suspend fun incrementChapter(entry: ReadingEntry): Result<ReadingEntry> {
        val req = UpsertReadingRequest(
            title = entry.title,
            mediaType = entry.mediaType,
            coverUrl = entry.coverUrl,
            description = entry.description,
            currentChapter = entry.currentChapter + 1,
            status = entry.status,
            chapterNotes = entry.notes.map { ChapterNoteDraft(chapterNumber = it.chapterNumber, content = it.content) }
        )
        return updateReading(entry.id, req)
    }
}