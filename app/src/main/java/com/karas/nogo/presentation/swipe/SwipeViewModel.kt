package com.karas.nogo.presentation.swipe

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karas.nogo.data.api.SwipeResult
import com.karas.nogo.data.location.LocationService
import com.karas.nogo.data.model.UserProfile
import com.karas.nogo.data.repository.MatchRepository
import com.karas.nogo.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SwipeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val matchRepository: MatchRepository,
    private val locationService: LocationService
) : ViewModel() {

    private val _uiState = MutableStateFlow(SwipeUiState())
    val uiState: StateFlow<SwipeUiState> = _uiState.asStateFlow()

    init {
        loadNearbyUsers()
        loadMatchCount()
    }

    private fun loadMatchCount() {
        viewModelScope.launch {
            try {
                val currentUserId = userRepository.getCurrentUserId()
                val matchCount = matchRepository.getMatchCount(currentUserId)
                val maxMatches = MatchRepository.MAX_MATCHES
                _uiState.value = _uiState.value.copy(
                    matchCount = matchCount,
                    remainingMatches = maxMatches - matchCount,
                    maxMatches = maxMatches
                )
            } catch (e: Exception) {
                // Silent fail for match count
            }
        }
    }

    fun onSwipe(userId: String, isLike: Boolean, isSuperLike: Boolean) {
        viewModelScope.launch {
            try {
                val currentUserId = userRepository.getCurrentUserId()

                // Check if user can add more matches before swiping
                if (isLike || isSuperLike) {
                    val canAddMatch = matchRepository.canAddMatch(currentUserId)
                    if (!canAddMatch) {
                        _uiState.value = _uiState.value.copy(
                            error = "You've reached the maximum of ${MatchRepository.MAX_MATCHES} matches. Remove a match to continue."
                        )
                        return@launch
                    }
                }

                val result = userRepository.swipeUser(userId, isLike, isSuperLike)

                // Remove the swiped user from the list
                val currentUsers = _uiState.value.nearbyUsers.toMutableList()
                currentUsers.removeAll { it.id == userId }
                _uiState.value = _uiState.value.copy(nearbyUsers = currentUsers)

                if (result.isMatch) {
                    result.match?.let { match ->
                        matchRepository.addMatch(match)
                        loadMatchCount() // Reload count after adding match
                        _uiState.value = _uiState.value.copy(
                            showMatchDialog = true,
                            lastMatch = currentUsers.find { it.id == userId }
                        )
                    }
                }

                // Load more users if running low
                if (currentUsers.size < 3) {
                    loadNearbyUsers()
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "An error occurred"
                )
            }
        }
    }

    fun dismissMatchDialog() {
        _uiState.value = _uiState.value.copy(
            showMatchDialog = false,
            lastMatch = null
        )
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun refreshUsers() {
        loadNearbyUsers()
    }

    private fun loadNearbyUsers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // Get current location and load users from API
                locationService.getCurrentLocation().first()?.let { location ->
                    userRepository.loadNearbyUsersFromApi(location)
                }

                // Collect nearby users from database
                userRepository.getNearbyUsers()
                    .catch { e ->
                        _uiState.value = _uiState.value.copy(
                            error = e.message ?: "Failed to load users",
                            isLoading = false
                        )
                    }
                    .collect { users ->
                        _uiState.value = _uiState.value.copy(
                            nearbyUsers = users,
                            isLoading = false,
                            error = null
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to load users",
                    isLoading = false
                )
            }
        }
    }
}

data class SwipeUiState(
    val nearbyUsers: List<UserProfile> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showMatchDialog: Boolean = false,
    val lastMatch: UserProfile? = null,
    val matchCount: Int = 0,
    val remainingMatches: Int = 3,
    val maxMatches: Int = 3
)
