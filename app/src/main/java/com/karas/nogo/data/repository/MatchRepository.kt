package com.karas.nogo.data.repository

import com.karas.nogo.data.api.CreateMessageRequest
import com.karas.nogo.data.api.NoGoApiService
import com.karas.nogo.data.database.MatchDao
import com.karas.nogo.data.database.MessageDao
import com.karas.nogo.data.model.Match
import com.karas.nogo.data.model.Message
import kotlinx.coroutines.flow.Flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepository @Inject constructor(
    private val apiService: NoGoApiService,
    private val matchDao: MatchDao,
    private val messageDao: MessageDao
) {

    companion object {
        const val MAX_MATCHES = 3
    }

    fun getMatches(userId: String): Flow<List<Match>> {
        return matchDao.getMatchesForUser(userId)
    }

    suspend fun getMatchCount(userId: String): Int {
        return matchDao.getMatchCount(userId)
    }

    suspend fun canAddMatch(userId: String): Boolean {
        return getMatchCount(userId) < MAX_MATCHES
    }

    suspend fun addMatch(match: Match) {
        val currentCount = getMatchCount(match.currentUserId)
        if (currentCount < MAX_MATCHES) {
            matchDao.insertMatch(match)
        }
    }

    fun getMessages(matchId: String): Flow<List<Message>> {
        return messageDao.getMessagesForMatch(matchId)
    }

    suspend fun sendMessage(matchId: String, senderId: String, content: String): Message {
        val message = Message(
            id = UUID.randomUUID().toString(),
            matchId = matchId,
            senderId = senderId,
            content = content,
            timestamp = System.currentTimeMillis()
        )

        // Try to send via API first
        try {
            val request = CreateMessageRequest(senderId, content)
            val response = apiService.sendMessage(matchId, request)
            if (response.isSuccessful) {
                response.body()?.let { apiMessage ->
                    messageDao.insertMessage(apiMessage)
                    return apiMessage
                }
            }
        } catch (e: Exception) {
            // Fallback to local storage
        }

        // Fallback: store locally
        messageDao.insertMessage(message)
        return message
    }

    suspend fun markMessagesAsRead(matchId: String, currentUserId: String) {
        messageDao.markMessagesAsRead(matchId, currentUserId)
    }

    fun getUnreadMessageCount(userId: String): Flow<Int> {
        return messageDao.getUnreadMessageCount(userId)
    }
}
