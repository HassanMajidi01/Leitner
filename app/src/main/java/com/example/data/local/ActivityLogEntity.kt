package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val questionId: String,
    val questionText: String,
    val subject: String,
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val boxFrom: Int,
    val boxTo: Int,
    val isSynced: Boolean = false
)
