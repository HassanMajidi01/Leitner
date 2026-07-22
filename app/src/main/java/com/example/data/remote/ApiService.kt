package com.example.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("api/questions")
    suspend fun getQuestions(@Query("grade") grade: String): Response<QuestionsResponse>

    @POST("api/questions")
    suspend fun addQuestion(@Body request: CreateQuestionRequest): Response<ApiResponse>

    @DELETE("api/questions/{id}")
    suspend fun deleteQuestion(@Path("id") id: String): Response<ApiResponse>

    @POST("api/progress/sync")
    suspend fun syncProgress(@Body request: ProgressSyncRequest): Response<SyncResponse>

    @GET("api/teacher/students")
    suspend fun getStudentsList(@Query("grade") grade: String? = null): Response<List<StudentProgressDto>>

    @POST("api/teacher/feedback")
    suspend fun sendTeacherFeedback(@Body request: SendFeedbackRequest): Response<ApiResponse>

    @PUT("api/student/grade")
    suspend fun updateStudentGrade(
        @Query("studentId") studentId: String? = null,
        @Body request: UpdateGradeRequest
    ): Response<ApiResponse>

    @GET("api/student/feedbacks")
    suspend fun getStudentFeedbacks(@Query("studentId") studentId: String): Response<FeedbacksResponse>
}
