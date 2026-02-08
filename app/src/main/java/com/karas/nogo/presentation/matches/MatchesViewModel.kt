package com.karas.nogo.presentation.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karas.nogo.data.model.Match
import com.karas.nogo.data.model.UserProfile
import com.karas.nogo.data.repository.MatchRepository
import com.karas.nogo.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchesViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchesUiState())
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    init {
        loadMatches()
    }

    private fun loadMatches() {
        viewModelScope.launch {
            try {
                val currentUserId = userRepository.getCurrentUserId()

                matchRepository.getMatches(currentUserId)
                    .catch { e ->
                        _uiState.value = _uiState.value.copy(
                            error = e.message ?: "Failed to load matches"
                        )
                    }
                    .collect { matches ->
                        val matchProfiles = matches.map { match ->
                            val otherUserId = if (match.currentUserId == currentUserId) {
                                match.matchedUserId
                            } else {
                                match.currentUserId
                            }

                            // In a real app, you'd fetch user details from API/database
                            MatchProfile(
                                match = match,
                                user = createMockUserProfile(otherUserId)
                            )
                        }

                        val matchCount = matchRepository.getMatchCount(currentUserId)
                        val maxMatches = MatchRepository.MAX_MATCHES
                        val remainingMatches = maxMatches - matchCount

                        _uiState.value = _uiState.value.copy(
                            matches = matchProfiles,
                            matchCount = matchCount,
                            remainingMatches = remainingMatches,
                            maxMatches = maxMatches,
                            isLoading = false,
                            error = null
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to load matches",
                    isLoading = false
                )
            }
        }
    }

    private fun createMockUserProfile(userId: String): UserProfile {
        val names = listOf("Emma", "Olivia", "Ava", "Isabella", "Sophia", "Charlotte", "Mia", "Amelia")
        val bios = listOf("Love hiking and coffee ☕", "Adventure seeker 🌟", "Dog lover and bookworm 📚")

        return UserProfile(
            id = userId,
            name = names.random(),
            age = (22..35).random(),
            bio = bios.random(),
            photos = listOf("https://picsum.photos/400/600?random=${userId.hashCode()}"),
            interests = listOf("Travel", "Photography"),
            isVerified = true
        )
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class MatchesUiState(
    val matches: List<MatchProfile> = emptyList(),
    val matchCount: Int = 0,
    val remainingMatches: Int = 3,
    val maxMatches: Int = 3,
    val isLoading: Boolean = true,
    val error: String? = null
)

data class MatchProfile(
    val match: Match,
    val user: UserProfile
)
