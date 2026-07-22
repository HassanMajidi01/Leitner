package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY boxNumber ASC, id ASC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE grade = :grade ORDER BY boxNumber ASC")
    fun getQuestionsByGrade(grade: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE grade = :grade AND boxNumber = :boxNumber")
    fun getQuestionsByBox(grade: String, boxNumber: Int): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE grade = :grade AND (nextReviewAt <= :currentTime OR nextReviewAt = 0)")
    fun getDueQuestions(grade: String, currentTime: Long): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions WHERE grade = :grade")
    fun getQuestionCountByGrade(grade: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM questions WHERE grade = :grade AND boxNumber = :boxNumber")
    fun getQuestionCountInBox(grade: String, boxNumber: Int): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(question: QuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)

    @Query("UPDATE questions SET boxNumber = :newBox, lastReviewedAt = :lastReviewed, nextReviewAt = :nextReview, isSynced = 0 WHERE id = :questionId")
    suspend fun updateCardBox(questionId: String, newBox: Int, lastReviewed: Long, nextReview: Long)

    @Query("DELETE FROM questions WHERE id = :questionId")
    suspend fun deleteQuestion(questionId: String)

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getTotalCountSync(): Int
}
