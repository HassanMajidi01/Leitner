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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.remote.StudentProgressDto
import com.example.ui.components.PersianGradeDropdown
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.Box1Color
import com.example.ui.theme.Box2Color
import com.example.ui.theme.Box3Color
import com.example.ui.theme.Box4Color
import com.example.ui.theme.Box5Color
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryTeal
import com.example.ui.viewmodel.MainViewModel

@Composable
fun StudentMonitoringScreen(
    viewModel: MainViewModel
) {
    var selectedGradeFilter by remember { mutableStateOf("پایه دوازدهم") }
    var selectedStudentForFeedback by remember { mutableStateOf<StudentProgressDto?>(null) }

    val studentsList by viewModel.teacherStudentsList.collectAsState()

    LaunchedEffect(selectedGradeFilter) {
        viewModel.loadTeacherStudents(selectedGradeFilter)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .testTag("student_monitoring_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "ارزیابی و پایش پیشرفت دانش‌آموزان",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryIndigo
            )
        }

        item {
            PersianGradeDropdown(
                selectedGrade = selectedGradeFilter,
                onGradeSelected = { selectedGradeFilter = it },
                modifier = Modifier.fillMaxWidth(),
                label = "انتخاب پایه جهت ارزیابی:"
            )
        }

        if (studentsList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = "دانش‌آموزی در این پایه تحصیلی یافت نشد.",
                        modifier = Modifier.padding(20.dp),
                        color = Color(0xFF6B7280),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(studentsList) { student ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = student.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFF1F2937)
                                )
                                Text(
                                    text = "کد: ${student.studentId} | نام کاربری: ${student.username}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${student.score}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = AccentAmber
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Box counts breakdown row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BoxBadgeMini("خانه ۱", student.box1Count, Box1Color)
                            BoxBadgeMini("خانه ۲", student.box2Count, Box2Color)
                            BoxBadgeMini("خانه ۳", student.box3Count, Box3Color)
                            BoxBadgeMini("خانه ۴", student.box4Count, Box4Color)
                            BoxBadgeMini("خانه ۵", student.box5Count, Box5Color)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = { selectedStudentForFeedback = student },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("evaluate_student_btn_${student.studentId}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ChatBubble, contentDescription = null, tint = PrimaryIndigo)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت نمره ارزیابی و ارسال پیام بازخورد", fontWeight = FontWeight.Bold, color = PrimaryIndigo, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(70.dp)) }
    }

    // Feedback & Grade Dialog
    if (selectedStudentForFeedback != null) {
        val student = selectedStudentForFeedback!!
        var subject by remember { mutableStateOf("ارزیابی لایتنر") }
        var feedbackMessage by remember { mutableStateOf("") }
        var gradeAssigned by remember { mutableStateOf("۱۹.۵") }

        var feedbackError by remember { mutableStateOf<String?>(null) }
        var isSendingFeedback by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isSendingFeedback) selectedStudentForFeedback = null },
            title = {
                Text(
                    text = "ارسال بازخورد مستقیم به سرور Liara برای ${student.fullName}",
                    fontWeight = FontWeight.Bold,
                    color = PrimaryIndigo,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (feedbackError != null) {
                        Text(text = feedbackError!!, color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("نام درس / موضوع") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = gradeAssigned,
                        onValueChange = { gradeAssigned = it },
                        label = { Text("نمره یا ارزیابی دستی (مثلا ۱۹.۵ یا عالی)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = feedbackMessage,
                        onValueChange = { feedbackMessage = it },
                        label = { Text("متن پیام بازخورد به دانش‌آموز") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (feedbackMessage.isNotBlank()) {
                            isSendingFeedback = true
                            feedbackError = null
                            viewModel.sendTeacherFeedback(
                                studentId = student.studentId,
                                subject = subject,
                                message = feedbackMessage,
                                gradeAssigned = gradeAssigned
                            ) { success, msg ->
                                isSendingFeedback = false
                                if (success) {
                                    selectedStudentForFeedback = null
                                } else {
                                    feedbackError = msg ?: "خطا در برقراری ارتباط با سرور"
                                }
                            }
                        }
                    },
                    enabled = !isSendingFeedback,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                ) {
                    Text(if (isSendingFeedback) "در حال ارسال..." else "ارسال بازخورد", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!isSendingFeedback) selectedStudentForFeedback = null }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun BoxBadgeMini(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(text = "$count", fontWeight = FontWeight.Bold, color = color, fontSize = 12.sp)
        }
        Text(text = label, fontSize = 10.sp, color = Color(0xFF6B7280))
    }
}
