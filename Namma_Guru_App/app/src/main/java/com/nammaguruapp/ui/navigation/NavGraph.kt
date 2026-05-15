package com.nammaguruapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.nammaguruapp.data.model.User
import com.nammaguruapp.data.model.UserRole
import com.nammaguruapp.ui.SettingsScreen
import com.nammaguruapp.ui.admin.*
import com.nammaguruapp.ui.auth.*
import com.nammaguruapp.ui.chat.*
import com.nammaguruapp.ui.student.*
import com.nammaguruapp.ui.tutor.*

data class BottomNavItem(val label: String, val icon: ImageVector, val route: String)

@Composable
fun NammaGuruNavHost() {
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.state.collectAsState()
    val navController = rememberNavController()

    val currentUser = authState.currentUser

    if (currentUser == null) {
        // Auth flow
        val authNav = rememberNavController()
        NavHost(authNav, startDestination = Screen.Login.route) {
            composable(Screen.Login.route) {
                LoginScreen(authViewModel, onNavigateToRegister = { role ->
                    authNav.navigate(Screen.Register.createRoute(role))
                })
            }
            composable(
                Screen.Register.route,
                arguments = listOf(navArgument("role") { type = NavType.StringType })
            ) { entry ->
                val initialRole = entry.arguments?.getString("role") ?: "STUDENT"
                RegisterScreen(
                    initialRole = initialRole,
                    authViewModel = authViewModel, 
                    onNavigateToLogin = { authNav.popBackStack() }
                )
            }
        }
    } else {
        // Main app with bottom nav
        val bottomItems = getBottomNavItems(currentUser.role)
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        Scaffold(
            bottomBar = {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = getStartDestination(currentUser.role),
                modifier = Modifier.padding(innerPadding)
            ) {
                // Student screens
                composable(Screen.StudentHome.route) {
                    StudentHomeScreen(currentUser,
                        onGuruClick = { navController.navigate(Screen.GuruDetail.createRoute(it)) },
                        onLogout = { authViewModel.logout() })
                }
                composable(Screen.StudentProfile.route) {
                    StudentProfileScreen(currentUser, onLogout = { authViewModel.logout() })
                }
                composable(
                    Screen.GuruDetail.route,
                    arguments = listOf(navArgument("guruId") { type = NavType.LongType })
                ) { entry ->
                    val guruId = entry.arguments?.getLong("guruId") ?: return@composable
                    GuruDetailScreen(guruId,
                        onBack = { navController.popBackStack() },
                        onChat = { navController.navigate(Screen.Chat.createRoute(it)) })
                }
                composable(Screen.Calendar.route) { CalendarScreen() }
                composable(Screen.WallOfFame.route) { WallOfFameScreen(currentUser) }

                // Tutor screens
                composable(Screen.TutorProfile.route) {
                    TutorProfileScreen(currentUser, onLogout = { authViewModel.logout() })
                }
                composable(Screen.TutorClasses.route) { TutorClassesScreen(currentUser) }
                composable(Screen.TutorAppreciation.route) { TutorAppreciationScreen(currentUser) }

                // Admin screens
                composable(Screen.AdminDashboard.route) {
                    AdminDashboardScreen(currentUser, onLogout = { authViewModel.logout() })
                }
                composable(Screen.AdminProfile.route) {
                    AdminProfileScreen(currentUser, onLogout = { authViewModel.logout() })
                }
                composable(Screen.UserManagement.route) { UserManagementScreen() }
                composable(Screen.ClassManagement.route) { ClassManagementScreen() }

                // Chat screens (shared)
                composable(Screen.ChatList.route) {
                    ChatListScreen(currentUser,
                        onChatClick = { navController.navigate(Screen.Chat.createRoute(it)) })
                }
                composable(
                    Screen.Chat.route,
                    arguments = listOf(navArgument("partnerId") { type = NavType.LongType })
                ) { entry ->
                    val partnerId = entry.arguments?.getLong("partnerId") ?: return@composable
                    ChatScreen(currentUser, partnerId, onBack = { navController.popBackStack() })
                }

                // Settings (shared)
                composable(Screen.Settings.route) {
                    SettingsScreen(currentUser, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

fun getBottomNavItems(role: UserRole): List<BottomNavItem> {
    return when (role) {
        UserRole.STUDENT -> listOf(
            BottomNavItem("Home", Icons.Default.Home, Screen.StudentHome.route),
            BottomNavItem("Wall", Icons.Default.EmojiEvents, Screen.WallOfFame.route),
            BottomNavItem("Chat", Icons.Default.Chat, Screen.ChatList.route),
            BottomNavItem("Profile", Icons.Default.Person, Screen.StudentProfile.route),
            BottomNavItem("Settings", Icons.Default.Settings, Screen.Settings.route)
        )
        UserRole.TUTOR -> listOf(
            BottomNavItem("Profile", Icons.Default.Person, Screen.TutorProfile.route),
            BottomNavItem("Classes", Icons.Default.MenuBook, Screen.TutorClasses.route),
            BottomNavItem("Chat", Icons.Default.Chat, Screen.ChatList.route),
            BottomNavItem("Settings", Icons.Default.Settings, Screen.Settings.route)
        )
        UserRole.ADMIN -> listOf(
            BottomNavItem("Dashboard", Icons.Default.Dashboard, Screen.AdminDashboard.route),
            BottomNavItem("Users", Icons.Default.People, Screen.UserManagement.route),
            BottomNavItem("Classes", Icons.Default.CalendarMonth, Screen.ClassManagement.route),
            BottomNavItem("Profile", Icons.Default.Person, Screen.AdminProfile.route),
            BottomNavItem("Settings", Icons.Default.Settings, Screen.Settings.route)
        )
    }
}

fun getStartDestination(role: UserRole): String {
    return when (role) {
        UserRole.STUDENT -> Screen.StudentHome.route
        UserRole.TUTOR -> Screen.TutorProfile.route
        UserRole.ADMIN -> Screen.AdminDashboard.route
    }
}
