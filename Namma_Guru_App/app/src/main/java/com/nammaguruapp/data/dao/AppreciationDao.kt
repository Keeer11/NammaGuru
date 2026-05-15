package com.nammaguruapp.data.dao

import androidx.room.*
import com.nammaguruapp.data.model.Appreciation
import kotlinx.coroutines.flow.Flow

@Dao
interface AppreciationDao {
    @Query("SELECT * FROM appreciations ORDER BY timestamp DESC")
    fun getAllAppreciations(): Flow<List<Appreciation>>

    @Query("SELECT * FROM appreciations WHERE tutorId = :tutorId ORDER BY timestamp DESC")
    fun getAppreciationsForTutor(tutorId: Long): Flow<List<Appreciation>>

    @Insert
    suspend fun insert(appreciation: Appreciation): Long

    @Query("SELECT COUNT(*) FROM appreciations")
    suspend fun countAppreciations(): Int
}
