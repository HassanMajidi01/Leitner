package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teacher_feedbacks")
data class FeedbackEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val teacherName: String,
    val subject: String,
    val message: String,
    val gradeAssigned: String = "", // e.g. "19.5"
    val createdAt: Long = System.currentTimeMillis()
)
