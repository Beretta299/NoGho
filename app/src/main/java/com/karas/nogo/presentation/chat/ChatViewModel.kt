package com.karas.nogo.presentation.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karas.nogo.data.model.Message
import com.karas.nogo.data.repository.MatchRepository
import com.karas.nogo.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val matchId: String = savedStateHandle.get<String>("matchId") ?: ""
    private val userName: String = savedStateHandle.get<String>("userName") ?: ""

    private val _uiState = MutableStateFlow(ChatUiState(userName = userName))
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _messageText = MutableStateFlow("")
    val messageText: StateFlow<String> = _messageText.asStateFlow()

    init {
        loadMessages()
    }

    fun updateMessageText(text: String) {
        _messageText.value = text
    }

    fun sendMessage() {
        viewModelScope.launch {
            val message = _messageText.value.trim()
            if (message.isNotEmpty()) {
                try {
                    val currentUserId = userRepository.getCurrentUserId()
                    matchRepository.sendMessage(matchId, currentUserId, message)
                    _messageText.value = ""
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        error = e.message ?: "Failed to send message"
                    )
                }
            }
        }
    }

    private fun loadMessages() {
        viewModelScope.launch {
            try {
                val currentUserId = userRepository.getCurrentUserId()

                matchRepository.getMessages(matchId)
                    .catch { e ->
                        _uiState.value = _uiState.value.copy(
                            error = e.message ?: "Failed to load messages"
                        )
                    }
                    .collect { messages ->
                        _uiState.value = _uiState.value.copy(
                            messages = messages,
                            currentUserId = currentUserId,
                            isLoading = false,
                            error = null
                        )

                        // Mark messages as read
                        matchRepository.markMessagesAsRead(matchId, currentUserId)
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to load messages",
                    isLoading = false
                )
            }
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val currentUserId: String = "",
    val userName: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)
