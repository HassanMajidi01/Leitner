package com.example.data.repository

import android.content.Context
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AppDatabase
import com.example.data.local.DefaultQuestions
import com.example.data.local.FeedbackEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuestionEntity
import com.example.data.local.UserEntity
import com.example.data.remote.CreateQuestionRequest
import com.example.data.remote.LoginRequest
import com.example.data.remote.ProgressSyncRequest
import com.example.data.remote.RegisterRequest
import com.example.data.remote.RetrofitClient
import com.example.data.remote.SendFeedbackRequest
import com.example.data.remote.StudentProgressDto
import com.example.data.remote.SyncCardStateDto
import com.example.data.remote.SyncLogDto
import com.example.data.remote.UpdateGradeRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

class LeitnerRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val userDao = db.userDao()
    private val questionDao = db.questionDao()
    private val logDao = db.activityLogDao()
    private val feedbackDao = db.feedbackDao()
    val preferencesManager = PreferencesManager(context)

    val loggedInUser: Flow<UserEntity?> = userDao.getLoggedInUser()

    // Interval in milliseconds for Leitner boxes:
    // Box 1: 1 day (24h)
    // Box 2: 2 days (48h)
    // Box 3: 4 days (96h)
    // Box 4: 8 days (192h)
    // Box 5: 16 days (384h)
    private fun getIntervalForBox(boxNumber: Int): Long {
        return when (boxNumber) {
            1 -> 24 * 60 * 60 * 1000L
            2 -> 2 * 24 * 60 * 60 * 1000L
            3 -> 4 * 24 * 60 * 60 * 1000L
            4 -> 8 * 24 * 60 * 60 * 1000L
            5 -> 16 * 24 * 60 * 60 * 1000L
            else -> 24 * 60 * 60 * 1000L
        }
    }

    suspend fun checkAndSeedInitialData() = withContext(Dispatchers.IO) {
        // Online-first mode: Sync directly from Liara server if logged in
        val user = userDao.getLoggedInUserSync()
        if (user != null) {
            triggerSync()
        }
    }

    suspend fun login(username: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val api = RetrofitClient.getApiService(baseUrl)
            val response = api.login(LoginRequest(username, password))

            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                val netUser = body.user!!
                val token = body.token ?: "liara_jwt_token_${netUser.id}"

                userDao.logoutAll()
                val userEntity = UserEntity(
                    id = netUser.id,
                    username = netUser.username,
                    fullName = netUser.fullName,
                    role = netUser.role,
                    grade = netUser.grade ?: "پایه اول",
                    teachingSubject = netUser.teachingSubject ?: "",
                    token = token,
                    score = netUser.score ?: 0,
                    isLoggedIn = true
                )
                userDao.insertOrUpdate(userEntity)
                preferencesManager.saveSession(token, userEntity.role, userEntity.id)
                
                // Fetch fresh data from Liara server immediately after login
                triggerSync()
                Result.success(userEntity)
            } else {
                val errorMsg = response.body()?.message ?: "نام کاربری یا رمز عبور اشتباه است یا سرور لیارا پاسخ نمی‌دهد."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("امکان برقراری ارتباط با سرور لیارا وجود ندارد. آدرس API در تنظیمات و اتصال اینترنت خود را بررسی کنید."))
        }
    }

    suspend fun register(
        fullName: String,
        username: String,
        password: String,
        role: String,
        grade: String,
        teachingSubject: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val api = RetrofitClient.getApiService(baseUrl)
            val response = api.register(
                RegisterRequest(
                    fullName = fullName,
                    username = username,
                    password = password,
                    role = role,
                    grade = grade,
                    teachingSubject = teachingSubject
                )
            )

            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                val netUser = body.user!!
                val token = body.token ?: "liara_jwt_token_${netUser.id}"

                userDao.logoutAll()
                val userEntity = UserEntity(
                    id = netUser.id,
                    username = netUser.username,
                    fullName = netUser.fullName,
                    role = netUser.role,
                    grade = netUser.grade ?: grade,
                    teachingSubject = netUser.teachingSubject ?: teachingSubject,
                    token = token,
                    isLoggedIn = true
                )
                userDao.insertOrUpdate(userEntity)
                preferencesManager.saveSession(token, userEntity.role, userEntity.id)
                triggerSync()
                Result.success(userEntity)
            } else {
                val errorMsg = response.body()?.message ?: "خطا در ثبت‌نام. پاسخ معتبری از سرور لیارا دریافت نشد."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در اتصال به سرور لیارا. امکان ثبت‌نام وجود ندارد."))
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        userDao.logoutAll()
        preferencesManager.clearSession()
    }

    // Student Grade Change
    suspend fun updateStudentGrade(studentId: String, newGrade: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val token = preferencesManager.authToken.first()
            val api = RetrofitClient.getApiService(baseUrl) { token }
            val response = api.updateStudentGrade(studentId = studentId, request = UpdateGradeRequest(grade = newGrade))
            if (response.isSuccessful && response.body()?.success == true) {
                userDao.updateStudentGrade(studentId, newGrade)
                triggerSync()
                Result.success(Unit)
            } else {
                Result.failure(Exception("خطا در به‌روزرسانی پایه در سرور لیارا."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در ارتباط با سرور لیارا جهت تغيير پایه."))
        }
    }

    // Leitner Card Review Action (Direct real-time update on Liara API)
    suspend fun reviewCard(
        studentId: String,
        question: QuestionEntity,
        isCorrect: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val currentBox = question.boxNumber
        val newBox = if (isCorrect) {
            (currentBox + 1).coerceAtMost(5)
        } else {
            1 // Reset to Box 1 if wrong
        }

        val nextReviewTime = now + getIntervalForBox(newBox)

        // Update card in local DB
        questionDao.updateCardBox(
            questionId = question.id,
            newBox = newBox,
            lastReviewed = now,
            nextReview = nextReviewTime
        )

        val logId = UUID.randomUUID().toString()
        val log = ActivityLogEntity(
            id = logId,
            studentId = studentId,
            questionId = question.id,
            questionText = question.questionText,
            subject = question.subject,
            isCorrect = isCorrect,
            timestamp = now,
            boxFrom = currentBox,
            boxTo = newBox,
            isSynced = false
        )
        logDao.insertLog(log)

        val user = userDao.getLoggedInUserSync()
        if (user != null) {
            val additionalScore = if (isCorrect) 10 * newBox else 2
            val updatedScore = user.score + additionalScore
            val updatedCount = user.reviewedCardsCount + 1
            userDao.updateStudentStats(user.id, updatedScore, updatedCount)
        }

        // Send progress directly to Liara REST API
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val token = preferencesManager.authToken.first()
            val api = RetrofitClient.getApiService(baseUrl) { token }
            
            val syncLogDto = SyncLogDto(
                id = logId,
                questionId = question.id,
                isCorrect = isCorrect,
                timestamp = now,
                boxFrom = currentBox,
                boxTo = newBox
            )
            val cardStateDto = SyncCardStateDto(
                questionId = question.id,
                boxNumber = newBox,
                lastReviewedAt = now,
                nextReviewAt = nextReviewTime
            )

            val syncResponse = api.syncProgress(
                ProgressSyncRequest(
                    studentId = studentId,
                    grade = user?.grade ?: question.grade,
                    logs = listOf(syncLogDto),
                    cardStates = listOf(cardStateDto)
                )
            )

            if (syncResponse.isSuccessful && syncResponse.body()?.success == true) {
                logDao.markLogsSynced(listOf(logId))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            // Keep log in Room DB for background re-sync
            Result.success(Unit)
        }
    }

    // Queries
    fun getQuestionsByGrade(grade: String): Flow<List<QuestionEntity>> = questionDao.getQuestionsByGrade(grade)
    fun getQuestionsByBox(grade: String, boxNumber: Int): Flow<List<QuestionEntity>> = questionDao.getQuestionsByBox(grade, boxNumber)
    fun getDueQuestions(grade: String): Flow<List<QuestionEntity>> = questionDao.getDueQuestions(grade, System.currentTimeMillis())
    fun getQuestionCountInBox(grade: String, boxNumber: Int): Flow<Int> = questionDao.getQuestionCountInBox(grade, boxNumber)
    fun getActivityLogs(studentId: String): Flow<List<ActivityLogEntity>> = logDao.getLogsForStudent(studentId)
    fun getTeacherFeedbacks(studentId: String): Flow<List<FeedbackEntity>> = feedbackDao.getFeedbacksForStudent(studentId)
    fun getAllStudents(): Flow<List<UserEntity>> = userDao.getAllStudents()

    // Sync Background Engine
    suspend fun triggerSync(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val user = userDao.getLoggedInUserSync() ?: return@withContext Result.failure(Exception("کاربر وارد نشده است"))
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val token = preferencesManager.authToken.first()
            val api = RetrofitClient.getApiService(baseUrl) { token }

            // 1. Sync offline logs and card states to server
            val unsyncedLogs = logDao.getUnsyncedLogs()
            val syncLogDtos = unsyncedLogs.map {
                SyncLogDto(
                    id = it.id,
                    questionId = it.questionId,
                    isCorrect = it.isCorrect,
                    timestamp = it.timestamp,
                    boxFrom = it.boxFrom,
                    boxTo = it.boxTo
                )
            }

            val syncResponse = api.syncProgress(
                ProgressSyncRequest(
                    studentId = user.id,
                    grade = user.grade,
                    logs = syncLogDtos,
                    cardStates = emptyList()
                )
            )

            if (syncResponse.isSuccessful && syncResponse.body()?.success == true) {
                val syncedIds = syncResponse.body()!!.syncedLogIds
                if (syncedIds.isNotEmpty()) {
                    logDao.markLogsSynced(syncedIds)
                }
            }

            // 2. Fetch fresh questions from server
            val questionsResp = api.getQuestions(user.grade)
            if (questionsResp.isSuccessful && questionsResp.body()?.success == true) {
                val netQuestions = questionsResp.body()!!.questions
                if (netQuestions.isNotEmpty()) {
                    val entities = netQuestions.map {
                        QuestionEntity(
                            id = it.id,
                            questionText = it.questionText,
                            answerText = it.answerText,
                            grade = it.grade,
                            subject = it.subject,
                            boxNumber = it.boxNumber,
                            createdById = it.createdById ?: "SYSTEM"
                        )
                    }
                    questionDao.insertAll(entities)
                }
            }

            // 3. Fetch teacher feedbacks
            val feedbackResp = api.getStudentFeedbacks(user.id)
            if (feedbackResp.isSuccessful && feedbackResp.body()?.success == true) {
                val netFeedbacks = feedbackResp.body()!!.feedbacks
                val feedbackEntities = netFeedbacks.map {
                    FeedbackEntity(
                        id = it.id,
                        studentId = it.studentId,
                        teacherName = it.teacherName,
                        subject = it.subject,
                        message = it.message,
                        gradeAssigned = it.gradeAssigned,
                        createdAt = it.createdAt
                    )
                }
                feedbackDao.insertAll(feedbackEntities)
            }

            Result.success("همگام‌سازی با موفقیت انجام شد")
        } catch (e: Exception) {
            Result.failure(Exception("خطا در برقراری ارتباط با سرور. حالت آفلاین فعال است."))
        }
    }

    // Teacher Management
    suspend fun addQuestion(
        questionText: String,
        answerText: String,
        grade: String,
        subject: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val token = preferencesManager.authToken.first()
            val api = RetrofitClient.getApiService(baseUrl) { token }
            val response = api.addQuestion(CreateQuestionRequest(questionText, answerText, grade, subject))

            if (response.isSuccessful && response.body()?.success == true) {
                // Refresh questions from server
                triggerSync()
                Result.success(Unit)
            } else {
                val msg = response.body()?.message ?: "خطا در ثبت سوال در سرور لیارا"
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در برقراری ارتباط با سرور لیارا برای ثبت سوال."))
        }
    }

    suspend fun deleteQuestion(questionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val token = preferencesManager.authToken.first()
            val api = RetrofitClient.getApiService(baseUrl) { token }
            val response = api.deleteQuestion(questionId)

            if (response.isSuccessful && response.body()?.success == true) {
                questionDao.deleteQuestion(questionId)
                Result.success(Unit)
            } else {
                Result.failure(Exception("خطا در حذف سوال از سرور لیارا."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در برقراری ارتباط با سرور لیارا برای حذف سوال."))
        }
    }

    suspend fun sendTeacherFeedback(
        studentId: String,
        subject: String,
        message: String,
        gradeAssigned: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val user = userDao.getLoggedInUserSync()
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val token = preferencesManager.authToken.first()
            val api = RetrofitClient.getApiService(baseUrl) { token }
            val response = api.sendTeacherFeedback(
                SendFeedbackRequest(
                    studentId = studentId,
                    subject = subject,
                    message = message,
                    gradeAssigned = gradeAssigned
                )
            )

            if (response.isSuccessful && response.body()?.success == true) {
                val feedback = FeedbackEntity(
                    id = UUID.randomUUID().toString(),
                    studentId = studentId,
                    teacherName = user?.fullName ?: "معلم مربوطه",
                    subject = subject,
                    message = message,
                    gradeAssigned = gradeAssigned,
                    createdAt = System.currentTimeMillis()
                )
                feedbackDao.insertFeedback(feedback)
                Result.success(Unit)
            } else {
                Result.failure(Exception("خطا در ارسال بازخورد به سرور لیارا."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در برقراری ارتباط با سرور لیارا برای ارسال بازخورد."))
        }
    }

    suspend fun fetchStudentsForTeacher(gradeFilter: String?): List<StudentProgressDto> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = preferencesManager.apiBaseUrl.first()
            val token = preferencesManager.authToken.first()
            val api = RetrofitClient.getApiService(baseUrl) { token }
            val response = api.getStudentsList(gradeFilter)
            if (response.isSuccessful && response.body() != null) {
                return@withContext response.body()!!
            }
        } catch (e: Exception) {
            // If server error, return empty list
        }
        return@withContext emptyList()
    }
}
