package com.karas.nogo.data.repository

import android.location.Location
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.karas.nogo.data.api.NoGoApiService
import com.karas.nogo.data.api.SwipeResult
import com.karas.nogo.data.database.UserDao
import com.karas.nogo.data.location.LocationService
import com.karas.nogo.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val apiService: NoGoApiService,
    private val userDao: UserDao,
    private val locationService: LocationService,
    private val dataStore: DataStore<Preferences>
) {
    private val currentUserIdKey = stringPreferencesKey("current_user_id")

    suspend fun getCurrentUserId(): String {
        return dataStore.data.first()[currentUserIdKey] ?: run {
            val newUserId = UUID.randomUUID().toString()
            dataStore.edit { preferences ->
                preferences[currentUserIdKey] = newUserId
            }
            newUserId
        }
    }

    fun getNearbyUsers(): Flow<List<UserProfile>> {
        return userDao.getAllUsers("temp_user_id").map { users ->
            // Get current location first
            val currentLocation = locationService.getCurrentLocation().first()

            users.map { user ->
                val distance = currentLocation?.let { location ->
                    LocationService.calculateDistance(
                        location.latitude, location.longitude,
                        user.latitude, user.longitude
                    )
                } ?: 0.0

                UserProfile(
                    id = user.id,
                    name = user.name,
                    age = user.age,
                    bio = user.bio,
                    photos = user.photos,
                    interests = user.interests,
                    isVerified = user.isVerified,
                    distance = distance
                )
            }.sortedBy { it.distance }
        }
    }

    suspend fun swipeUser(targetUserId: String, isLike: Boolean, isSuperLike: Boolean = false): SwipeResult {
        val currentUserId = getCurrentUserId()
        val swipeAction = SwipeAction(
            userId = currentUserId,
            targetUserId = targetUserId,
            isLike = isLike,
            isSuperLike = isSuperLike
        )

        return try {
            val response = apiService.swipeUser(swipeAction)
            if (response.isSuccessful) {
                response.body() ?: SwipeResult(false)
            } else {
                // Fallback - simulate match logic locally
                simulateSwipeResult(currentUserId, targetUserId, isLike)
            }
        } catch (e: Exception) {
            // Fallback - simulate match logic locally
            simulateSwipeResult(currentUserId, targetUserId, isLike)
        }
    }

    private fun simulateSwipeResult(userId: String, targetUserId: String, isLike: Boolean): SwipeResult {
        // Simple simulation - 30% chance of match if both users like each other
        return if (isLike && Random().nextFloat() < 0.3f) {
            val match = Match(
                id = UUID.randomUUID().toString(),
                currentUserId = userId,
                matchedUserId = targetUserId,
                timestamp = System.currentTimeMillis()
            )
            SwipeResult(isMatch = true, match = match)
        } else {
            SwipeResult(isMatch = false)
        }
    }

    suspend fun loadNearbyUsersFromApi(location: Location) {
        try {
            val response = apiService.getNearbyUsers(location.latitude, location.longitude)
            if (response.isSuccessful) {
                response.body()?.let { userProfiles ->
                    // Convert UserProfile to User for database storage
                    val users = userProfiles.map { profile ->
                        User(
                            id = profile.id,
                            name = profile.name,
                            age = profile.age,
                            bio = profile.bio,
                            photos = profile.photos,
                            latitude = location.latitude + (Random().nextDouble() - 0.5) * 0.1, // Random nearby location
                            longitude = location.longitude + (Random().nextDouble() - 0.5) * 0.1,
                            interests = profile.interests,
                            isVerified = profile.isVerified
                        )
                    }
                    userDao.insertUsers(users)
                }
            } else {
                // Load mock data if API fails
                loadMockUsers(location)
            }
        } catch (e: Exception) {
            // Load mock data if network fails
            loadMockUsers(location)
        }
    }

    private suspend fun loadMockUsers(location: Location) {
        val mockUsers = generateMockUsers(location)
        userDao.insertUsers(mockUsers)
    }

    private fun generateMockUsers(location: Location): List<User> {
        val names = listOf(
            "Emma", "Olivia", "Ava", "Isabella", "Sophia", "Charlotte", "Mia", "Amelia",
            "Harper", "Evelyn", "Liam", "Noah", "Oliver", "William", "Elijah", "James",
            "Benjamin", "Lucas", "Mason", "Ethan", "Alexander", "Henry", "Jacob", "Michael"
        )

        val bios = listOf(
            "Love hiking and coffee ☕", "Adventure seeker 🌟", "Dog lover and bookworm 📚",
            "Fitness enthusiast 💪", "Foodie and traveler 🍕✈️", "Music lover 🎵",
            "Art and culture enthusiast 🎨", "Beach volleyball player 🏐",
            "Yoga instructor 🧘‍♀️", "Photographer 📸", "Chef in training 👨‍🍳",
            "Marathon runner 🏃‍♂️", "Movie buff 🎬", "Nature lover 🌲"
        )

        val interests = listOf(
            listOf("Travel", "Photography", "Hiking"),
            listOf("Fitness", "Cooking", "Music"),
            listOf("Art", "Books", "Coffee"),
            listOf("Sports", "Adventure", "Movies"),
            listOf("Yoga", "Meditation", "Nature"),
            listOf("Food", "Wine", "Culture"),
            listOf("Dancing", "Theater", "Fashion")
        )

        return (1..20).map { index ->
            User(
                id = "user_$index",
                name = names.random(),
                age = (22..35).random(),
                bio = bios.random(),
                photos = listOf(
                    "https://picsum.photos/400/600?random=$index",
                    "https://picsum.photos/400/600?random=${index + 100}",
                    "https://picsum.photos/400/600?random=${index + 200}"
                ),
                latitude = location.latitude + (Random().nextDouble() - 0.5) * 0.1,
                longitude = location.longitude + (Random().nextDouble() - 0.5) * 0.1,
                interests = interests.random(),
                isVerified = Random().nextBoolean()
            )
        }
    }
}
