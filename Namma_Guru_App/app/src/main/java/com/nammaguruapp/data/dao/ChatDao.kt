package com.nammaguruapp.data.dao

import androidx.room.*
import com.nammaguruapp.data.model.ChatMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("""SELECT * FROM chat_messages 
        WHERE (senderId = :userId AND receiverId = :otherUserId) 
        OR (senderId = :otherUserId AND receiverId = :userId) 
        ORDER BY timestamp ASC""")
    fun getMessages(userId: Long, otherUserId: Long): Flow<List<ChatMessage>>

    @Insert
    suspend fun insert(message: ChatMessage): Long

    @Query("""SELECT DISTINCT 
        CASE WHEN senderId = :userId THEN receiverId ELSE senderId END 
        FROM chat_messages WHERE senderId = :userId OR receiverId = :userId""")
    suspend fun getChatPartnerIds(userId: Long): List<Long>

    @Query("""SELECT * FROM chat_messages 
        WHERE (senderId = :userId AND receiverId = :partnerId) 
        OR (senderId = :partnerId AND receiverId = :userId) 
        ORDER BY timestamp DESC LIMIT 1""")
    suspend fun getLastMessage(userId: Long, partnerId: Long): ChatMessage?
}
