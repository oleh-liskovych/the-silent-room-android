package com.silentroom.android.data.remote

import com.silentroom.android.data.model.WsMessage
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.DefaultWebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WebSocketService(
    private val client: HttpClient
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var job: Job? = null
    private var session: DefaultWebSocketSession? = null

    private val _messages = MutableSharedFlow<WsMessage>(extraBufferCapacity = 64)
    val messages: SharedFlow<WsMessage> = _messages.asSharedFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun connect(wsUrl: String) {
        disconnect()
        job = CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            while (isActive) {
                try {
                    client.webSocket(urlString = wsUrl) {
                        session = this
                        _isConnected.value = true
                        try {
                            for (frame in incoming) {
                                if (frame is Frame.Text) {
                                    try {
                                        val msg = json.decodeFromString<WsMessage>(frame.readText())
                                        _messages.emit(msg)
                                    } catch (_: Exception) {
                                        // ignore malformed messages
                                    }
                                }
                            }
                        } finally {
                            session = null
                            _isConnected.value = false
                        }
                    }
                } catch (_: Exception) {
                    _isConnected.value = false
                }
                delay(3000) // reconnect delay
            }
        }
    }

    fun send(message: WsMessage) {
        val currentSession = session ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                currentSession.send(Frame.Text(json.encodeToString(message)))
            } catch (_: Exception) {
                // ignore send failures
            }
        }
    }

    fun disconnect() {
        job?.cancel()
        job = null
        CoroutineScope(Dispatchers.IO).launch {
            try {
                session?.close()
            } catch (_: Exception) {
                // ignore close failures
            }
        }
        session = null
        _isConnected.value = false
    }
}
