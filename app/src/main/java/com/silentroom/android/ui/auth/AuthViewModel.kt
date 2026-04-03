package com.silentroom.android.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.data.remote.ApiService
import com.silentroom.android.data.model.SignInRequest
import com.silentroom.android.data.model.SignUpRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val tokenResponse = apiService.signIn(SignInRequest(email, password))
                tokenManager.saveSession(tokenResponse.accessToken, "", "", "")
                val user = apiService.getMe()
                tokenManager.saveSession(tokenResponse.accessToken, user.id, user.username, user.displayName)
                _uiState.value = _uiState.value.copy(isLoading = false, isAuthenticated = true)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Sign in failed"
                )
            }
        }
    }

    fun signUp(username: String, displayName: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                apiService.signUp(SignUpRequest(username, displayName, email, password))
                val tokenResponse = apiService.signIn(SignInRequest(email, password))
                tokenManager.saveSession(tokenResponse.accessToken, "", "", "")
                val user = apiService.getMe()
                tokenManager.saveSession(tokenResponse.accessToken, user.id, user.username, user.displayName)
                _uiState.value = _uiState.value.copy(isLoading = false, isAuthenticated = true)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Sign up failed"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
