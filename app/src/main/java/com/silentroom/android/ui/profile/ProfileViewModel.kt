package com.silentroom.android.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.data.model.UpdateUserRequest
import com.silentroom.android.data.remote.ApiService
import com.silentroom.android.data.remote.WebSocketService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val username: String = "",
    val displayName: String = "",
    val profilePictureUrl: String? = null,
    val themeMode: String = TokenManager.THEME_SYSTEM,
    val error: String? = null
)

class ProfileViewModel(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
    private val webSocketService: WebSocketService
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        _uiState.value = _uiState.value.copy(
            themeMode = tokenManager.getThemeMode()
        )
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val user = apiService.getMe()
                tokenManager.saveSession(
                    tokenManager.getToken() ?: "",
                    user.id, user.username, user.displayName
                )
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    username = user.username,
                    displayName = user.displayName,
                    profilePictureUrl = user.profilePictureUrl,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    username = tokenManager.getUsername() ?: "",
                    displayName = tokenManager.getDisplayName() ?: "",
                    error = e.message
                )
            }
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            try {
                apiService.updateMe(UpdateUserRequest(displayName = name))
                tokenManager.updateDisplayName(name)
                _uiState.value = _uiState.value.copy(displayName = name)
            } catch (_: Exception) {
                // silently ignore
            }
        }
    }

    fun setThemeMode(mode: String) {
        tokenManager.setThemeMode(mode)
        _uiState.value = _uiState.value.copy(themeMode = mode)
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            try {
                apiService.signOut()
            } catch (_: Exception) {
                // ignore
            }
            webSocketService.disconnect()
            tokenManager.clearSession()
            onSignedOut()
        }
    }
}
