package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val questionText: String,
    val answerText: String,
    val grade: String, // e.g. "پایه دوازدهم"
    val subject: String, // e.g. "ریاضی", "فیزیک", "زیست", "ادبیات"
    val boxNumber: Int = 1, // 1, 2, 3, 4, 5
    val lastReviewedAt: Long = 0L,
    val nextReviewAt: Long = 0L,
    val createdById: String = "SYSTEM",
    val isSynced: Boolean = true
)
