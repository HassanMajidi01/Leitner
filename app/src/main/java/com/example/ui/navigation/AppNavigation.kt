package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.student.LeitnerReviewScreen
import com.example.ui.screens.student.StudentHomeScreen
import com.example.ui.screens.student.StudentStatsScreen
import com.example.ui.screens.student.TeacherFeedbackScreen
import com.example.ui.screens.teacher.StudentMonitoringScreen
import com.example.ui.screens.teacher.TeacherHomeScreen
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.viewmodel.MainViewModel

sealed class NavTab(val route: String, val title: String, val icon: ImageVector) {
    // Student Tabs
    object StudentHome : NavTab("student_home", "پیشخوان", Icons.Default.Home)
    object StudentReview : NavTab("student_review", "تمرین", Icons.Default.PlayArrow)
    object StudentStats : NavTab("student_stats", "آمار", Icons.Default.BarChart)
    object StudentFeedback : NavTab("student_feedback", "پیام‌ها", Icons.Default.ChatBubble)

    // Teacher Tabs
    object TeacherHome : NavTab("teacher_home", "بانک سوالات", Icons.Default.Book)
    object TeacherMonitoring : NavTab("teacher_monitoring", "دانش‌آموزان", Icons.Default.People)

    // Shared Tab
    object Settings : NavTab("settings", "تنظیمات", Icons.Default.Settings)
}

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val loggedInUser by viewModel.loggedInUser.collectAsState()
    var isRegisterScreen by remember { mutableStateOf(false) }

    val user = loggedInUser

    if (user == null) {
        if (isRegisterScreen) {
            RegisterScreen(
                viewModel = viewModel,
                onNavigateBackToLogin = { isRegisterScreen = false },
                onRegisterSuccess = { isRegisterScreen = false }
            )
        } else {
            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegister = { isRegisterScreen = true },
                onLoginSuccess = { /* state changes automatically */ }
            )
        }
    } else {
        // Logged In Shell with Role-based Tabs
        var selectedTabRoute by remember(user.role) {
            mutableStateOf(if (user.role == "TEACHER") NavTab.TeacherHome.route else NavTab.StudentHome.route)
        }

        val studentTabs = listOf(
            NavTab.StudentHome,
            NavTab.StudentReview,
            NavTab.StudentStats,
            NavTab.StudentFeedback,
            NavTab.Settings
        )

        val teacherTabs = listOf(
            NavTab.TeacherHome,
            NavTab.TeacherMonitoring,
            NavTab.Settings
        )

        val currentTabs = if (user.role == "TEACHER") teacherTabs else studentTabs

        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = PrimaryIndigo
                ) {
                    currentTabs.forEach { tab ->
                        val isSelected = (selectedTabRoute == tab.route)
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTabRoute = tab.route },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryIndigo,
                                selectedTextColor = PrimaryIndigo,
                                indicatorColor = PrimaryIndigo.copy(alpha = 0.15f),
                                unselectedIconColor = Color(0xFF9CA3AF),
                                unselectedTextColor = Color(0xFF9CA3AF)
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (selectedTabRoute) {
                    NavTab.StudentHome.route -> {
                        StudentHomeScreen(
                            viewModel = viewModel,
                            user = user,
                            onStartReview = { selectedTabRoute = NavTab.StudentReview.route }
                        )
                    }
                    NavTab.StudentReview.route -> {
                        LeitnerReviewScreen(
                            viewModel = viewModel,
                            user = user,
                            onBack = { selectedTabRoute = NavTab.StudentHome.route }
                        )
                    }
                    NavTab.StudentStats.route -> {
                        StudentStatsScreen(
                            viewModel = viewModel,
                            user = user
                        )
                    }
                    NavTab.StudentFeedback.route -> {
                        TeacherFeedbackScreen(
                            viewModel = viewModel,
                            user = user
                        )
                    }
                    NavTab.TeacherHome.route -> {
                        TeacherHomeScreen(
                            viewModel = viewModel,
                            user = user
                        )
                    }
                    NavTab.TeacherMonitoring.route -> {
                        StudentMonitoringScreen(
                            viewModel = viewModel
                        )
                    }
                    NavTab.Settings.route -> {
                        SettingsScreen(
                            viewModel = viewModel,
                            user = user,
                            onLogout = { /* automatically returns to login */ }
                        )
                    }
                }
            }
        }
    }
}
