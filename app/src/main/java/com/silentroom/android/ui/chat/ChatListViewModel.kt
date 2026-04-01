package com.silentroom.android.ui.chat

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ChatListUiState(
    val isLoading: Boolean = false,
    val rooms: List<Any> = emptyList(),
    val error: String? = null
)

class ChatListViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ChatListUiState())
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    fun loadRooms() {
        // TODO: Implement with SDK
        _uiState.value = _uiState.value.copy(isLoading = true)
    }
}
