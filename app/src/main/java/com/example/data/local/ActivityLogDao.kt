package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs WHERE studentId = :studentId ORDER BY timestamp DESC")
    fun getLogsForStudent(studentId: String): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLogEntity)

    @Query("SELECT * FROM activity_logs WHERE isSynced = 0")
    suspend fun getUnsyncedLogs(): List<ActivityLogEntity>

    @Query("UPDATE activity_logs SET isSynced = 1 WHERE id IN (:logIds)")
    suspend fun markLogsSynced(logIds: List<String>)

    @Query("SELECT COUNT(*) FROM activity_logs WHERE studentId = :studentId AND timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getDailyAnsweredCount(studentId: String, startTime: Long, endTime: Long): Int
}
