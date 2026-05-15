package com.nammaguruapp.data.dao

import androidx.room.*
import com.nammaguruapp.data.model.ClassSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassDao {
    @Query("SELECT * FROM class_sessions ORDER BY date ASC")
    fun getAllSessions(): Flow<List<ClassSession>>

    @Query("SELECT * FROM class_sessions WHERE tutorId = :tutorId ORDER BY date ASC")
    fun getSessionsByTutor(tutorId: Long): Flow<List<ClassSession>>

    @Insert
    suspend fun insert(session: ClassSession): Long

    @Update
    suspend fun update(session: ClassSession): Int

    @Delete
    suspend fun delete(session: ClassSession): Int

    @Query("SELECT COUNT(*) FROM class_sessions")
    suspend fun countSessions(): Int
}
