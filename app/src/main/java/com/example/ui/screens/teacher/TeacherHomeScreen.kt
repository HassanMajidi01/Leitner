package com.example.ui.screens.teacher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.ui.components.PersianGradeDropdown
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.MainViewModel

@Composable
fun TeacherHomeScreen(
    viewModel: MainViewModel,
    user: UserEntity
) {
    var selectedGradeFilter by remember { mutableStateOf("پایه دوازدهم") }
    var showAddDialog by remember { mutableStateOf(false) }

    val questions by viewModel.getQuestionsByGrade(selectedGradeFilter).collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
                .testTag("teacher_home_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "پنل معلم - مدیریت بانک سوالات",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryIndigo
                )
            }

            // Grade Filter
            item {
                PersianGradeDropdown(
                    selectedGrade = selectedGradeFilter,
                    onGradeSelected = { selectedGradeFilter = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = "فیلتر پایه تحصیلی سوالات:"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سوالات موجود (${questions.size} سوال)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                }
            }

            if (questions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = "برای این پایه تحصیلی هنوز سوالی ثبت نشده است.",
                            modifier = Modifier.padding(20.dp),
                            color = Color(0xFF6B7280),
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(questions) { q ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(PrimaryIndigo.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = q.subject,
                                        color = PrimaryIndigo,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteQuestion(q.id) },
                                    modifier = Modifier.testTag("delete_question_btn_${q.id}")
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "حذف", tint = WrongRed)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "سوال: ${q.questionText}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF1F2937)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "پاسخ: ${q.answerText}",
                                fontSize = 13.sp,
                                color = Color(0xFF4B5563)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Add Question FAB
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = PrimaryIndigo,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_question_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("افزودن سوال جدید", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }

    // Add Question Dialog
    if (showAddDialog) {
        var questionText by remember { mutableStateOf("") }
        var answerText by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("ریاضی") }
        var dialogGrade by remember { mutableStateOf(selectedGradeFilter) }

        var dialogError by remember { mutableStateOf<String?>(null) }
        var isAdding by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isAdding) showAddDialog = false },
            title = {
                Text("افزودن سوال جدید به سرور Liara", fontWeight = FontWeight.Bold, color = PrimaryIndigo)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (dialogError != null) {
                        Text(text = dialogError!!, color = WrongRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    PersianGradeDropdown(
                        selectedGrade = dialogGrade,
                        onGradeSelected = { dialogGrade = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "پایه تحصیلی:"
                    )

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("درس / موضوع") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = { Text("متن سوال (فرمول یا متن)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = answerText,
                        onValueChange = { answerText = it },
                        label = { Text("پاسخ صحیح سوال") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (questionText.isNotBlank() && answerText.isNotBlank()) {
                            isAdding = true
                            dialogError = null
                            viewModel.addQuestion(
                                questionText = questionText,
                                answerText = answerText,
                                grade = dialogGrade,
                                subject = subject
                            ) { success, msg ->
                                isAdding = false
                                if (success) {
                                    showAddDialog = false
                                } else {
                                    dialogError = msg ?: "خطا در برقراری ارتباط با سرور"
                                }
                            }
                        }
                    },
                    enabled = !isAdding,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                ) {
                    Text(if (isAdding) "در حال ارسال..." else "ذخیره در سرور لیارا", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!isAdding) showAddDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}
