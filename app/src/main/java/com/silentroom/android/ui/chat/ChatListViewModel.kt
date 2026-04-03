package com.silentroom.android.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.data.model.Room
import com.silentroom.android.data.model.WsMessage
import com.silentroom.android.data.remote.ApiService
import com.silentroom.android.data.remote.WebSocketService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatListUiState(
    val isLoading: Boolean = false,
    val rooms: List<Room> = emptyList(),
    val error: String? = null
)

class ChatListViewModel(
    private val apiService: ApiService,
    private val webSocketService: WebSocketService,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChatListUiState())
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    init {
        connectWebSocket()
        observeWebSocketMessages()
    }

    private fun connectWebSocket() {
        val wsUrl = apiService.getWsUrl()
        if (wsUrl.isNotBlank() && tokenManager.getToken() != null) {
            webSocketService.connect(wsUrl)
        }
    }

    private fun observeWebSocketMessages() {
        viewModelScope.launch {
            webSocketService.messages.collect { msg ->
                if (msg.type == "NEW_MESSAGE" || msg.type == "MESSAGE_STATUS") {
                    loadRooms()
                }
            }
        }
    }

    fun loadRooms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.rooms.isEmpty())
            try {
                val rooms = apiService.getRooms()
                _uiState.value = _uiState.value.copy(isLoading = false, rooms = rooms, error = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load rooms"
                )
            }
        }
    }
}
