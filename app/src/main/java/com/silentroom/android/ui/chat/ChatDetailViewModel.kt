package com.silentroom.android.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.data.model.Message
import com.silentroom.android.data.model.Room
import com.silentroom.android.data.model.WsMessage
import com.silentroom.android.data.remote.ApiService
import com.silentroom.android.data.remote.WebSocketService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatDetailUiState(
    val isLoading: Boolean = false,
    val messages: List<Message> = emptyList(),
    val isTyping: Boolean = false,
    val error: String? = null
)

class ChatDetailViewModel(
    private val apiService: ApiService,
    private val webSocketService: WebSocketService,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChatDetailUiState())
    val uiState: StateFlow<ChatDetailUiState> = _uiState.asStateFlow()

    private var currentRoomId: String? = null
    private var typingJob: kotlinx.coroutines.Job? = null

    fun initialize(room: Room) {
        currentRoomId = room.id
        loadMessages(room.id)
        joinRoom(room.id)
        observeWebSocketMessages(room.id)
    }

    private fun joinRoom(roomId: String) {
        webSocketService.send(WsMessage(type = "JOIN_ROOM", roomId = roomId))
    }

    private fun observeWebSocketMessages(roomId: String) {
        viewModelScope.launch {
            webSocketService.messages.collect { msg ->
                when (msg.type) {
                    "NEW_MESSAGE" -> {
                        if (msg.roomId == roomId) {
                            val newMessage = Message(
                                id = msg.messageId ?: UUID.randomUUID().toString(),
                                roomId = msg.roomId ?: roomId,
                                senderId = msg.senderId ?: "",
                                senderUsername = msg.senderUsername ?: "",
                                senderDisplayName = msg.senderDisplayName ?: "",
                                content = msg.content ?: "",
                                messageType = msg.messageType ?: "TEXT",
                                status = msg.status ?: "SENT",
                                createdAt = msg.timestamp ?: ""
                            )
                            val currentMessages = _uiState.value.messages.toMutableList()
                            // Remove optimistic message if this is a confirmation
                            val existingIndex = currentMessages.indexOfFirst {
                                it.content == newMessage.content &&
                                it.senderId == newMessage.senderId &&
                                it.status == "CREATED"
                            }
                            if (existingIndex >= 0) {
                                currentMessages[existingIndex] = newMessage
                            } else {
                                currentMessages.add(newMessage)
                            }
                            _uiState.value = _uiState.value.copy(messages = currentMessages)

                            // Mark as read if from other user
                            if (msg.senderId != tokenManager.getUserId()) {
                                webSocketService.send(WsMessage(type = "MESSAGE_READ", roomId = roomId))
                            }
                        }
                    }
                    "IS_TYPING" -> {
                        if (msg.roomId == roomId && msg.senderId != tokenManager.getUserId()) {
                            _uiState.value = _uiState.value.copy(isTyping = true)
                            typingJob?.cancel()
                            typingJob = viewModelScope.launch {
                                kotlinx.coroutines.delay(3000)
                                _uiState.value = _uiState.value.copy(isTyping = false)
                            }
                        }
                    }
                    "MESSAGE_STATUS" -> {
                        if (msg.roomId == roomId && msg.messageId != null) {
                            val updated = _uiState.value.messages.map { m ->
                                if (m.id == msg.messageId) m.copy(status = msg.status ?: m.status)
                                else m
                            }
                            _uiState.value = _uiState.value.copy(messages = updated)
                        }
                    }
                }
            }
        }
    }

    private fun loadMessages(roomId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val page = apiService.getMessages(roomId)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    messages = page.messages.reversed(),
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load messages"
                )
            }
        }
    }

    fun sendMessage(content: String) {
        val roomId = currentRoomId ?: return
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return

        // Optimistic UI
        val optimistic = Message(
            id = UUID.randomUUID().toString(),
            roomId = roomId,
            senderId = tokenManager.getUserId() ?: "",
            senderUsername = tokenManager.getUsername() ?: "",
            senderDisplayName = tokenManager.getDisplayName() ?: "",
            content = trimmed,
            messageType = "TEXT",
            status = "CREATED",
            createdAt = java.time.Instant.now().toString()
        )
        _uiState.value = _uiState.value.copy(messages = _uiState.value.messages + optimistic)
        webSocketService.send(WsMessage(type = "SEND_MESSAGE", roomId = roomId, content = trimmed))
    }

    fun sendTyping() {
        val roomId = currentRoomId ?: return
        webSocketService.send(WsMessage(type = "IS_TYPING", roomId = roomId))
    }
}
