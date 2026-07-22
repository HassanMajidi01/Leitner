package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    @Json(name = "fullName") val fullName: String,
    @Json(name = "username") val username: String,
    @Json(name = "password") val password: String,
    @Json(name = "role") val role: String, // "STUDENT" or "TEACHER"
    @Json(name = "grade") val grade: String = "پایه اول",
    @Json(name = "teachingSubject") val teachingSubject: String = ""
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "username") val username: String,
    @Json(name = "password") val password: String
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String? = null,
    @Json(name = "token") val token: String? = null,
    @Json(name = "user") val user: UserNetworkDto? = null
)

@JsonClass(generateAdapter = true)
data class UserNetworkDto(
    @Json(name = "id") val id: String,
    @Json(name = "username") val username: String,
    @Json(name = "fullName") val fullName: String,
    @Json(name = "role") val role: String,
    @Json(name = "grade") val grade: String? = null,
    @Json(name = "teachingSubject") val teachingSubject: String? = null,
    @Json(name = "score") val score: Int? = 0
)
