package com.nammaguruapp.data.dao

import androidx.room.*
import com.nammaguruapp.data.model.User
import com.nammaguruapp.data.model.UserRole
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): User?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: UserRole): Flow<List<User>>

    @Query("SELECT * FROM users WHERE role = :role AND skills LIKE '%' || :skill || '%'")
    fun getTutorsBySkill(role: UserRole, skill: String): Flow<List<User>>

    @Query("SELECT * FROM users WHERE role = :role AND village LIKE '%' || :village || '%'")
    fun getTutorsByVillage(role: UserRole, village: String): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Long): User?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersList(): List<User>

    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    suspend fun countByRole(role: UserRole): Int

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Insert
    suspend fun insert(user: User): Long

    @Update
    suspend fun update(user: User): Int

    @Delete
    suspend fun delete(user: User): Int
}
