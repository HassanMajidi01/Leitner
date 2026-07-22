package com.example.ui.screens.student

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.ui.components.FlashCardView
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.MainViewModel
import com.example.util.QuestionHelper

@Composable
fun LeitnerReviewScreen(
    viewModel: MainViewModel,
    user: UserEntity,
    onBack: () -> Unit
) {
    val questions by viewModel.getDueQuestions(user.grade).collectAsState()
    val allGradeQuestions by viewModel.getQuestionsByGrade(user.grade).collectAsState()

    val activeSessionQuestions = remember(questions, allGradeQuestions) {
        if (questions.isNotEmpty()) questions else allGradeQuestions
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var wrongCount by remember { mutableIntStateOf(0) }

    val currentQuestion = activeSessionQuestions.getOrNull(currentIndex)
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(18.dp)
            .testTag("leitner_review_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("review_back_btn")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "بازگشت")
                }

                Text(
                    text = "تمرین تستی لایتنر - ${user.grade}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = PrimaryIndigo
                )

                Box(
                    modifier = Modifier
                        .background(PrimaryIndigo.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${currentIndex + 1} از ${activeSessionQuestions.size.coerceAtLeast(1)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PrimaryIndigo
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar
            if (activeSessionQuestions.isNotEmpty()) {
                val progress = (currentIndex + 1).toFloat() / activeSessionQuestions.size
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = AccentAmber,
                    trackColor = Color(0xFFE2E8F0)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (currentQuestion != null && currentIndex < activeSessionQuestions.size) {
                val mcQuestion = remember(currentQuestion.id) {
                    QuestionHelper.generateMultipleChoice(currentQuestion)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                ) {
                    // Interactive Multiple Choice FlashCard
                    FlashCardView(
                        question = currentQuestion,
                        mcQuestion = mcQuestion,
                        selectedOptionIndex = selectedOptionIndex,
                        onOptionSelected = { optionIdx ->
                            if (selectedOptionIndex == null) {
                                selectedOptionIndex = optionIdx
                                val isCorrect = (optionIdx == mcQuestion.correctOptionIndex)
                                if (isCorrect) {
                                    correctCount++
                                } else {
                                    wrongCount++
                                }
                                viewModel.reviewCard(currentQuestion, isCorrect)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Next Question Button (visible after choosing an option)
                    if (selectedOptionIndex != null) {
                        Button(
                            onClick = {
                                selectedOptionIndex = null
                                currentIndex++
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("next_question_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                        ) {
                            Text("سوال بعدی", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            } else {
                // Session Completed Screen
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(64.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "تبریک! آزمون لایتنر به پایان رسید",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = PrimaryIndigo,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "پاسخ‌های شما ارزیابی شد و وضعیت کارت‌ها در لایتنر به‌روزرسانی گردید.",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("پاسخ‌های درست", fontSize = 12.sp, color = CorrectGreen, fontWeight = FontWeight.Bold)
                                Text("$correctCount", fontSize = 24.sp, fontWeight = FontWeight.Black, color = CorrectGreen)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("پاسخ‌های نادرست", fontSize = 12.sp, color = WrongRed, fontWeight = FontWeight.Bold)
                                Text("$wrongCount", fontSize = 24.sp, fontWeight = FontWeight.Black, color = WrongRed)
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Button(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("finish_review_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                        ) {
                            Text("بازگشت به پیشخوان", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

