package com.nammaguruapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_sessions")
data class ClassSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val tutorId: Long,
    val tutorName: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "Samudaya Bhavana",
    val description: String = ""
)
