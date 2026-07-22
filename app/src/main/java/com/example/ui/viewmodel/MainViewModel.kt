package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActivityLogEntity
import com.example.data.local.DefaultQuestions
import com.example.data.local.FeedbackEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.UserEntity
import com.example.data.remote.StudentProgressDto
import com.example.data.repository.LeitnerRepository
import com.example.ui.components.DailyCount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = LeitnerRepository(application)

    val loggedInUser: StateFlow<UserEntity?> = repository.loggedInUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _teacherStudentsList = MutableStateFlow<List<StudentProgressDto>>(emptyList())
    val teacherStudentsList: StateFlow<List<StudentProgressDto>> = _teacherStudentsList.asStateFlow()

    init {
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }
    }

    fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.login(username, password)
            if (res.isSuccess) {
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "خطا در ورود")
            }
        }
    }

    fun register(
        fullName: String,
        username: String,
        password: String,
        role: String,
        grade: String,
        teachingSubject: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.register(fullName, username, password, role, grade, teachingSubject)
            if (res.isSuccess) {
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "خطا در ثبت‌نام")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun updateStudentGrade(newGrade: String) {
        viewModelScope.launch {
            val user = loggedInUser.value
            if (user != null) {
                repository.updateStudentGrade(user.id, newGrade)
            }
        }
    }

    fun reviewCard(question: QuestionEntity, isCorrect: Boolean) {
        viewModelScope.launch {
            val user = loggedInUser.value ?: return@launch
            repository.reviewCard(user.id, question, isCorrect)
        }
    }

    fun triggerSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = null
            val res = repository.triggerSync()
            _isSyncing.value = false
            _syncMessage.value = res.getOrElse { it.message }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun updateApiBaseUrl(newUrl: String) {
        viewModelScope.launch {
            repository.preferencesManager.updateBaseUrl(newUrl)
        }
    }

    fun updatePostgresUrl(newUrl: String) {
        viewModelScope.launch {
            repository.preferencesManager.updatePostgresUrl(newUrl)
        }
    }

    // Teacher actions
    fun addQuestion(
        questionText: String,
        answerText: String,
        grade: String,
        subject: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.addQuestion(questionText, answerText, grade, subject)
            if (result.isSuccess) {
                onComplete(true, null)
            } else {
                onComplete(false, result.exceptionOrNull()?.message)
            }
        }
    }

    fun deleteQuestion(questionId: String, onComplete: ((Boolean, String?) -> Unit)? = null) {
        viewModelScope.launch {
            val result = repository.deleteQuestion(questionId)
            onComplete?.invoke(result.isSuccess, result.exceptionOrNull()?.message)
        }
    }

    fun loadTeacherStudents(gradeFilter: String?) {
        viewModelScope.launch {
            val list = repository.fetchStudentsForTeacher(gradeFilter)
            _teacherStudentsList.value = list
        }
    }

    fun sendTeacherFeedback(
        studentId: String,
        subject: String,
        message: String,
        gradeAssigned: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.sendTeacherFeedback(studentId, subject, message, gradeAssigned)
            if (result.isSuccess) {
                onComplete(true, null)
            } else {
                onComplete(false, result.exceptionOrNull()?.message)
            }
        }
    }

    fun getQuestionsByGrade(grade: String): StateFlow<List<QuestionEntity>> {
        return repository.getQuestionsByGrade(grade).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun getDueQuestions(grade: String): StateFlow<List<QuestionEntity>> {
        return repository.getDueQuestions(grade).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun getBoxCount(grade: String, boxNumber: Int): StateFlow<Int> {
        return repository.getQuestionCountInBox(grade, boxNumber).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    }

    fun getActivityLogs(studentId: String): StateFlow<List<ActivityLogEntity>> {
        return repository.getActivityLogs(studentId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun getTeacherFeedbacks(studentId: String): StateFlow<List<FeedbackEntity>> {
        return repository.getTeacherFeedbacks(studentId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
}
