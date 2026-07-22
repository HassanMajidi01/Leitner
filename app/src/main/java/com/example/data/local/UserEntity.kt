package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String, // Student ID or UUID
    val username: String,
    val fullName: String,
    val role: String, // "STUDENT" or "TEACHER"
    val grade: String, // e.g. "پایه دوازدهم"
    val teachingSubject: String = "", // for teacher
    val token: String = "",
    val score: Int = 0,
    val totalCardsCount: Int = 0,
    val reviewedCardsCount: Int = 0,
    val isLoggedIn: Boolean = true
)
