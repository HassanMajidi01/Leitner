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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.ui.components.BoxBadgeCard
import com.example.ui.components.PersianGradeDropdown
import com.example.ui.components.SyncStatusBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryTeal
import com.example.ui.viewmodel.MainViewModel

@Composable
fun StudentHomeScreen(
    viewModel: MainViewModel,
    user: UserEntity,
    onStartReview: () -> Unit
) {
    val dueQuestions by viewModel.getDueQuestions(user.grade).collectAsState()
    val allQuestions by viewModel.getQuestionsByGrade(user.grade).collectAsState()

    val box1Count by viewModel.getBoxCount(user.grade, 1).collectAsState()
    val box2Count by viewModel.getBoxCount(user.grade, 2).collectAsState()
    val box3Count by viewModel.getBoxCount(user.grade, 3).collectAsState()
    val box4Count by viewModel.getBoxCount(user.grade, 4).collectAsState()
    val box5Count by viewModel.getBoxCount(user.grade, 5).collectAsState()

    val isSyncing by viewModel.isSyncing.collectAsState()

    val totalCards = allQuestions.size.coerceAtLeast(1)
    val masteredCards = box5Count
    val progressPercent = ((masteredCards.toFloat() / totalCards) * 100).toInt()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .testTag("student_home_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(12.dp)) }

            // Student Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF3F51B5),
                                        Color(0xFF283593)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "سلام، ${user.fullName}",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "کد دانش‌آموزی: ${user.id}",
                                        color = AccentAmber,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                SyncStatusBadge(
                                    isSyncing = isSyncing,
                                    isOfflineMode = false,
                                    onSyncClick = { viewModel.triggerSync() }
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Grade Change Selector
                            PersianGradeDropdown(
                                selectedGrade = user.grade,
                                onGradeSelected = { newGrade ->
                                    viewModel.updateStudentGrade(newGrade)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = "پایه فعال شما:"
                            )
                        }
                    }
                }
            }

            // Stats Summary Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Ready to review
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_ready_review"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${dueQuestions.size}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "آماده مرور",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }
                    }

                    // Score
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_score"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFF57F17),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${user.score}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFF57F17)
                            )
                            Text(
                                text = "امتیاز تحصیلی",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57F17)
                            )
                        }
                    }

                    // Total Cards
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_total_cards"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${allQuestions.size}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = PrimaryIndigo
                            )
                            Text(
                                text = "کل کارتها",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryIndigo
                            )
                        }
                    }
                }
            }

            // Mastered Progress Bar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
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
                            Text(
                                text = "میزان تسلط کامل (خانه ۵)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1F2937)
                            )
                            Text(
                                text = "$progressPercent٪",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = SecondaryTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progressPercent.toFloat() / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            color = SecondaryTeal,
                            trackColor = Color(0xFFE0F2F1)
                        )
                    }
                }
            }

            // Leitner Box Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "وضعیت ۵ خانه لایتنر",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                    IconButton(
                        onClick = { viewModel.triggerSync() },
                        modifier = Modifier.testTag("refresh_home_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "بروزرسانی")
                    }
                }
            }

            // 5 Box Badge Cards
            item { BoxBadgeCard(boxNumber = 1, cardCount = box1Count, intervalDays = 1, onClick = onStartReview) }
            item { BoxBadgeCard(boxNumber = 2, cardCount = box2Count, intervalDays = 2, onClick = onStartReview) }
            item { BoxBadgeCard(boxNumber = 3, cardCount = box3Count, intervalDays = 4, onClick = onStartReview) }
            item { BoxBadgeCard(boxNumber = 4, cardCount = box4Count, intervalDays = 8, onClick = onStartReview) }
            item { BoxBadgeCard(boxNumber = 5, cardCount = box5Count, intervalDays = 16, onClick = onStartReview) }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Start Review FAB
        FloatingActionButton(
            onClick = onStartReview,
            containerColor = AccentAmber,
            contentColor = Color.Black,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("start_review_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "مرور لایتنر",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
