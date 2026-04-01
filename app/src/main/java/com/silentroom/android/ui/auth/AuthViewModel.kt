package com.silentroom.android.ui.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) {
        // TODO: Implement with SDK
        _uiState.value = _uiState.value.copy(isLoading = true)
    }

    fun signUp(username: String, displayName: String, email: String, password: String) {
        // TODO: Implement with SDK
        _uiState.value = _uiState.value.copy(isLoading = true)
    }
}
