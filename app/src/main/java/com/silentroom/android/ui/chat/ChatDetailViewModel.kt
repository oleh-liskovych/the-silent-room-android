package com.silentroom.android.ui.chat

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ChatDetailUiState(
    val isLoading: Boolean = false,
    val messages: List<Any> = emptyList(),
    val error: String? = null
)

class ChatDetailViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ChatDetailUiState())
    val uiState: StateFlow<ChatDetailUiState> = _uiState.asStateFlow()

    fun loadMessages(roomId: String) {
        // TODO: Implement with SDK
        _uiState.value = _uiState.value.copy(isLoading = true)
    }

    fun sendMessage(roomId: String, content: String) {
        // TODO: Implement with SDK
    }
}
