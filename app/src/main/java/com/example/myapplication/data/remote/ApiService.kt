package com.example.myapplication.data.remote

import com.example.myapplication.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("api/v1/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<AuthResponse>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<Unit>

    // Riwayat Bacaan
    @GET("api/v1/readings")
    suspend fun getReadingEntries(
        @Query("status") status: String? = null,
        @Query("type") mediaType: String? = null
    ): List<ReadingEntry>

    @GET("api/v1/readings/{id}")
    suspend fun getReadingEntryById(@Path("id") readingId: String): ReadingEntry

    @POST("api/v1/readings")
    suspend fun createReadingEntry(@Body request: UpsertReadingRequest): ReadingEntry

    @PUT("api/v1/readings/{id}")
    suspend fun updateReadingEntry(
        @Path("id") readingId: String,
        @Body request: UpsertReadingRequest
    ): ReadingEntry

    @DELETE("api/v1/readings/{id}")
    suspend fun deleteReadingEntry(@Path("id") readingId: String): Response<Unit>

    // Catatan per Chapter
    @GET("api/v1/readings/{id}/notes")
    suspend fun getChapterNotes(@Path("id") readingId: String): List<ChapterNote>

    @POST("api/v1/readings/{id}/notes")
    suspend fun addChapterNote(
        @Path("id") readingId: String,
        @Body note: ChapterNoteDraft
    ): ChapterNote

    // Forum & Berita Admin
    @GET("api/v1/forum/posts")
    suspend fun getForumPosts(): List<ForumPost>

    @GET("api/v1/news")
    suspend fun getAdminNews(): List<NewsItem>
}