package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    fun getLoggedInUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getLoggedInUserSync(): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'STUDENT'")
    fun getAllStudents(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(user: UserEntity)

    @Query("UPDATE users SET grade = :newGrade WHERE id = :studentId")
    suspend fun updateStudentGrade(studentId: String, newGrade: String)

    @Query("UPDATE users SET score = :score, reviewedCardsCount = :reviewedCount WHERE id = :studentId")
    suspend fun updateStudentStats(studentId: String, score: Int, reviewedCount: Int)

    @Query("UPDATE users SET isLoggedIn = 0")
    suspend fun logoutAll()
}
