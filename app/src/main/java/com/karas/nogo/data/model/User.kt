package com.karas.nogo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "users")
@JsonClass(generateAdapter = true)
data class User(
    @PrimaryKey
    val id: String,
    val name: String,
    val age: Int,
    val bio: String,
    val photos: List<String>,
    val latitude: Double,
    val longitude: Double,
    val interests: List<String>,
    val isVerified: Boolean = false,
    val lastActive: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: String,
    val name: String,
    val age: Int,
    val bio: String,
    val photos: List<String>,
    val interests: List<String>,
    val isVerified: Boolean = false,
    val distance: Double = 0.0
)

@Entity(tableName = "matches")
@JsonClass(generateAdapter = true)
data class Match(
    @PrimaryKey
    val id: String,
    val currentUserId: String,
    val matchedUserId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSuperLike: Boolean = false
)

@Entity(tableName = "messages")
@JsonClass(generateAdapter = true)
data class Message(
    @PrimaryKey
    val id: String,
    val matchId: String,
    val senderId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@JsonClass(generateAdapter = true)
data class SwipeAction(
    val userId: String,
    val targetUserId: String,
    val isLike: Boolean,
    val isSuperLike: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
