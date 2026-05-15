package com.nammaguruapp.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register/{role}") {
        fun createRoute(role: String) = "register/$role"
    }

    // Student
    object StudentHome : Screen("student_home")
    object StudentProfile : Screen("student_profile")
    object GuruDetail : Screen("guru_detail/{guruId}") {
        fun createRoute(guruId: Long) = "guru_detail/$guruId"
    }
    object Calendar : Screen("calendar")
    object WallOfFame : Screen("wall_of_fame")

    // Tutor
    object TutorProfile : Screen("tutor_profile")
    object TutorClasses : Screen("tutor_classes")
    object TutorAppreciation : Screen("tutor_appreciation")

    // Admin
    object AdminDashboard : Screen("admin_dashboard")
    object AdminProfile : Screen("admin_profile")
    object UserManagement : Screen("user_management")
    object ClassManagement : Screen("class_management")

    // Chat
    object ChatList : Screen("chat_list")
    object Chat : Screen("chat/{partnerId}") {
        fun createRoute(partnerId: Long) = "chat/$partnerId"
    }

    // Settings (shared)
    object Settings : Screen("settings")
}
