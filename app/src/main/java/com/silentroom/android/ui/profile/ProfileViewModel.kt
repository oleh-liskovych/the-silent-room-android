package com.silentroom.android.ui.profile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileUiState(
    val isLoading: Boolean = false,
    val username: String = "",
    val displayName: String = "",
    val profilePictureUrl: String? = null,
    val error: String? = null
)

class ProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        // TODO: Implement with SDK
        _uiState.value = _uiState.value.copy(isLoading = true)
    }

    fun updateDisplayName(name: String) {
        // TODO: Implement with SDK
    }

    fun signOut() {
        // TODO: Implement with SDK
    }
}
