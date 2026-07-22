package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StudentProgressDto(
    @Json(name = "studentId") val studentId: String,
    @Json(name = "fullName") val fullName: String,
    @Json(name = "username") val username: String,
    @Json(name = "grade") val grade: String,
    @Json(name = "score") val score: Int = 0,
    @Json(name = "totalReviewed") val totalReviewed: Int = 0,
    @Json(name = "accuracyRate") val accuracyRate: Double = 0.0,
    @Json(name = "box1Count") val box1Count: Int = 0,
    @Json(name = "box2Count") val box2Count: Int = 0,
    @Json(name = "box3Count") val box3Count: Int = 0,
    @Json(name = "box4Count") val box4Count: Int = 0,
    @Json(name = "box5Count") val box5Count: Int = 0
)

@JsonClass(generateAdapter = true)
data class SendFeedbackRequest(
    @Json(name = "studentId") val studentId: String,
    @Json(name = "subject") val subject: String,
    @Json(name = "message") val message: String,
    @Json(name = "gradeAssigned") val gradeAssigned: String = ""
)

@JsonClass(generateAdapter = true)
data class UpdateGradeRequest(
    @Json(name = "grade") val grade: String? = null,
    @Json(name = "score") val score: Int? = null
)

@JsonClass(generateAdapter = true)
data class ApiResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class FeedbacksResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "feedbacks") val feedbacks: List<FeedbackNetworkDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FeedbackNetworkDto(
    @Json(name = "id") val id: String,
    @Json(name = "studentId") val studentId: String,
    @Json(name = "teacherName") val teacherName: String,
    @Json(name = "subject") val subject: String,
    @Json(name = "message") val message: String,
    @Json(name = "gradeAssigned") val gradeAssigned: String = "",
    @Json(name = "createdAt") val createdAt: Long
)
