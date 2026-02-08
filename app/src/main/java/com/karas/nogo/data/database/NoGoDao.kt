package com.karas.nogo.data.database

import androidx.room.*
import com.karas.nogo.data.model.User
import com.karas.nogo.data.model.Match
import com.karas.nogo.data.model.Message
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id != :currentUserId ORDER BY lastActive DESC")
    fun getAllUsers(currentUserId: String): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches WHERE currentUserId = :userId OR matchedUserId = :userId ORDER BY timestamp DESC")
    fun getMatchesForUser(userId: String): Flow<List<Match>>

    @Query("SELECT COUNT(*) FROM matches WHERE currentUserId = :userId OR matchedUserId = :userId")
    suspend fun getMatchCount(userId: String): Int

    @Query("SELECT * FROM matches WHERE (currentUserId = :userId1 AND matchedUserId = :userId2) OR (currentUserId = :userId2 AND matchedUserId = :userId1)")
    suspend fun getMatch(userId1: String, userId2: String): Match?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE matchId = :matchId ORDER BY timestamp ASC")
    fun getMessagesForMatch(matchId: String): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("UPDATE messages SET isRead = 1 WHERE matchId = :matchId AND senderId != :currentUserId")
    suspend fun markMessagesAsRead(matchId: String, currentUserId: String)

    @Query("SELECT COUNT(*) FROM messages WHERE matchId IN (SELECT id FROM matches WHERE currentUserId = :userId OR matchedUserId = :userId) AND isRead = 0 AND senderId != :userId")
    fun getUnreadMessageCount(userId: String): Flow<Int>
}
