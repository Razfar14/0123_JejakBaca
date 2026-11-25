package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

enum class UserRole {
    @SerializedName("user") USER,
    @SerializedName("admin") ADMIN
}

enum class MediaType(val label: String) {
    @SerializedName("manga") MANGA("Manga"),
    @SerializedName("manhwa") MANHWA("Manhwa"),
    @SerializedName("donghua") DONGHUA("Donghua"),
    @SerializedName("novel") NOVEL("Novel")
}

enum class ReadingStatus(val label: String) {
    @SerializedName("reading") READING("Sedang Dibaca"),
    @SerializedName("marinating") MARINATING("Marinasi"),
    @SerializedName("dropped") DROPPED("Drop")
}

enum class NewsCategory {
    @SerializedName("news") NEWS,
    @SerializedName("recommendation") RECOMMENDATION
}

// --- 1. USER & AUTH ---
data class User(
    @SerializedName("id") val id: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("role") val role: UserRole = UserRole.USER
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("user") val user: User? = null
)

// --- 2. CATATAN PER CHAPTER ---
data class ChapterNote(
    @SerializedName("id") val id: String,
    @SerializedName("reading_entry_id") val readingEntryId: String,
    @SerializedName("chapter_number") val chapterNumber: Int,
    @SerializedName("content") val content: String,
    @SerializedName("created_at") val createdAt: String = ""
)

data class ChapterNoteDraft(
    val tempId: Long = System.nanoTime(),
    @SerializedName("chapter_number") val chapterNumber: Int,
    @SerializedName("content") val content: String
)

// --- 3. RIWAYAT BACAAN (READING ENTRY) ---
data class ReadingEntry(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String = "user-1",
    @SerializedName("title") val title: String,
    @SerializedName("media_type") val mediaType: MediaType = MediaType.MANHWA,
    @SerializedName("status") val status: ReadingStatus = ReadingStatus.READING,
    @SerializedName("current_chapter") val currentChapter: Int = 0,
    @SerializedName("total_chapters") val totalChapters: Int? = null,
    @SerializedName("cover_url") val coverUrl: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("notes") val notes: List<ChapterNote> = emptyList(),
    @SerializedName("updated_at") val updatedAt: String = ""
)

/** Payload Tambah / Edit Bacaan */
data class UpsertReadingRequest(
    @SerializedName("title") val title: String,
    @SerializedName("media_type") val mediaType: MediaType = MediaType.MANHWA,
    @SerializedName("cover_url") val coverUrl: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("current_chapter") val currentChapter: Int? = null,
    @SerializedName("status") val status: ReadingStatus = ReadingStatus.READING,
    @SerializedName("chapter_notes") val chapterNotes: List<ChapterNoteDraft> = emptyList()
)

// --- 4. FORUM PENGGEMAR ---
data class ForumPost(
    @SerializedName("id") val id: String,
    @SerializedName("author") val author: User,
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("media_type") val mediaType: MediaType? = null,
    @SerializedName("like_count") val likeCount: Int = 0,
    @SerializedName("comment_count") val commentCount: Int = 0,
    @SerializedName("created_at") val createdAt: String = ""
)

// --- 5. BERITA & REKOMENDASI ADMIN ---
data class NewsItem(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("summary") val summary: String,
    @SerializedName("content") val content: String,
    @SerializedName("category") val category: NewsCategory,
    @SerializedName("banner_url") val bannerUrl: String? = null,
    @SerializedName("author_name") val authorName: String,
    @SerializedName("published_at") val publishedAt: String = ""
)
