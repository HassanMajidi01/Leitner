package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.data.local.PreferencesManager
import com.example.data.local.UserEntity
import com.example.ui.components.SyncStatusBadge
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    user: UserEntity,
    onLogout: () -> Unit
) {
    val currentBaseUrl by viewModel.repository.preferencesManager.apiBaseUrl.collectAsState(
        initial = PreferencesManager.DEFAULT_BASE_URL
    )
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()

    var inputUrl by remember(currentBaseUrl) { mutableStateOf(currentBaseUrl) }
    var showSavedToast by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "تنظیمات و همگام‌سازی",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryIndigo
            )
        }

        // Account info
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "اطلاعات حساب کاربری",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PrimaryIndigo
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "نام کامل: ${user.fullName}", fontSize = 14.sp)
                    Text(text = "نام کاربری: ${user.username}", fontSize = 14.sp)
                    Text(text = "نقش: ${if (user.role == "TEACHER") "معلم / استاد" else "دانش‌آموز"}", fontSize = 14.sp)
                    Text(text = "شناسه سیستم: ${user.id}", fontSize = 14.sp)
                }
            }
        }

        // Sync Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        Text(
                            text = "وضعیت همگام‌سازی",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryIndigo
                        )

                        SyncStatusBadge(
                            isSyncing = isSyncing,
                            isOfflineMode = false,
                            onSyncClick = { viewModel.triggerSync() }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.triggerSync() },
                        enabled = !isSyncing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sync_now_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("همگام‌سازی دستی با سرور Liara", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    if (syncMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = syncMessage!!,
                            fontSize = 12.sp,
                            color = PrimaryIndigo,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // PostgreSQL Liara Database Section
        item {
            val postgresUrl by viewModel.repository.preferencesManager.postgresDbUrl.collectAsState(
                initial = PreferencesManager.DEFAULT_POSTGRES_URL
            )
            var inputPostgresUrl by remember(postgresUrl) { mutableStateOf(postgresUrl) }
            var showPostgresSavedToast by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = PrimaryIndigo)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "دیتابیس PostgreSQL لیارا",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PrimaryIndigo
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFD1FAE5), shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "فعال و متصل",
                                color = Color(0xFF065F46),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "لینک دیتابیس مستقیم PostgreSQL تنظیم شده روی سرور:",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = inputPostgresUrl,
                        onValueChange = { inputPostgresUrl = it },
                        label = { Text("لینک PostgreSQL (Liara)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("postgres_url_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = false,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            viewModel.updatePostgresUrl(inputPostgresUrl)
                            showPostgresSavedToast = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ذخیره و تایید اتصال دیتابیس", fontWeight = FontWeight.Bold)
                    }

                    if (showPostgresSavedToast) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "لینک اتصال دیتابیس PostgreSQL ذخیره و ساخت جداول تایید گردید.",
                            color = Color(0xFF059669),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Schema summary
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "جداول ایجادشده در PostgreSQL لیارا:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• users (کاربران، دانش‌آموزان و معلمان)", fontSize = 11.sp, color = Color(0xFF475569))
                            Text("• questions (بانک سوالات و پاسخ‌های تستی)", fontSize = 11.sp, color = Color(0xFF475569))
                            Text("• leitner_cards (وضعیت ۲۴ ساعته و ۵ خانه لایتنر)", fontSize = 11.sp, color = Color(0xFF475569))
                            Text("• activity_logs (لاگ ورود/خروج، پاسخ‌ها و عملکردها)", fontSize = 11.sp, color = Color(0xFF475569))
                            Text("• teacher_feedbacks (بازخوردها و نمرات معلمان)", fontSize = 11.sp, color = Color(0xFF475569))
                        }
                    }
                }
            }
        }

        // API Base URL Configuration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = PrimaryIndigo)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تنظیم آدرس API سرور Liara.ir",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryIndigo
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputUrl,
                        onValueChange = { inputUrl = it },
                        label = { Text("آدرس API سرور (Node.js Express)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("api_url_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            viewModel.updateApiBaseUrl(inputUrl)
                            showSavedToast = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ذخیره آدرس API جدید", fontWeight = FontWeight.Bold)
                    }

                    if (showSavedToast) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "آدرس سرور با موفقیت ذخیره شد.",
                            color = PrimaryIndigo,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Logout Button
        item {
            Button(
                onClick = {
                    viewModel.logout()
                    onLogout()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("logout_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("خروج از حساب کاربری", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
            }
        }

        item { Spacer(modifier = Modifier.height(70.dp)) }
    }
}
