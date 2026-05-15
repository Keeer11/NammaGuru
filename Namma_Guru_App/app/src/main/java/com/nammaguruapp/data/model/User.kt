package com.nammaguruapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    STUDENT, TUTOR, ADMIN
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val password: String,
    val role: UserRole,
    val name: String,
    val email: String = "",
    val phone: String = "",
    val village: String = "",
    val classStandard: String = "",
    val subjects: String = "",
    val skills: String = "",
    val freeHours: String = "",
    val bio: String = "",
    val isApproved: Boolean = true
)
