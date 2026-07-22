package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QuestionDto(
    @Json(name = "id") val id: String,
    @Json(name = "questionText") val questionText: String,
    @Json(name = "answerText") val answerText: String,
    @Json(name = "grade") val grade: String,
    @Json(name = "subject") val subject: String,
    @Json(name = "boxNumber") val boxNumber: Int = 1,
    @Json(name = "createdById") val createdById: String? = "SYSTEM"
)

@JsonClass(generateAdapter = true)
data class CreateQuestionRequest(
    @Json(name = "questionText") val questionText: String,
    @Json(name = "answerText") val answerText: String,
    @Json(name = "grade") val grade: String,
    @Json(name = "subject") val subject: String
)

@JsonClass(generateAdapter = true)
data class QuestionsResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "questions") val questions: List<QuestionDto> = emptyList()
)
