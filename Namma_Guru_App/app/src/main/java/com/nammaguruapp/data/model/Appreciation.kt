package com.nammaguruapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appreciations")
data class Appreciation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val tutorId: Long,
    val tutorName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
