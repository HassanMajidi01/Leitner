package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ProgressSyncRequest(
    @Json(name = "studentId") val studentId: String,
    @Json(name = "grade") val grade: String,
    @Json(name = "logs") val logs: List<SyncLogDto>,
    @Json(name = "cardStates") val cardStates: List<SyncCardStateDto>
)

@JsonClass(generateAdapter = true)
data class SyncLogDto(
    @Json(name = "id") val id: String,
    @Json(name = "questionId") val questionId: String,
    @Json(name = "isCorrect") val isCorrect: Boolean,
    @Json(name = "timestamp") val timestamp: Long,
    @Json(name = "boxFrom") val boxFrom: Int,
    @Json(name = "boxTo") val boxTo: Int
)

@JsonClass(generateAdapter = true)
data class SyncCardStateDto(
    @Json(name = "questionId") val questionId: String,
    @Json(name = "boxNumber") val boxNumber: Int,
    @Json(name = "lastReviewedAt") val lastReviewedAt: Long,
    @Json(name = "nextReviewAt") val nextReviewAt: Long
)

@JsonClass(generateAdapter = true)
data class SyncResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String? = null,
    @Json(name = "syncedLogIds") val syncedLogIds: List<String> = emptyList()
)
