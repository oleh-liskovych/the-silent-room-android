package com.silentroom.android.ui.contacts

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ContactsUiState(
    val isLoading: Boolean = false,
    val contacts: List<Any> = emptyList(),
    val incomingInvitations: List<Any> = emptyList(),
    val outgoingInvitations: List<Any> = emptyList(),
    val error: String? = null
)

class ContactsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    fun loadContacts() {
        // TODO: Implement with SDK
        _uiState.value = _uiState.value.copy(isLoading = true)
    }

    fun sendInvitation(username: String) {
        // TODO: Implement with SDK
    }

    fun respondToInvitation(id: String, accept: Boolean) {
        // TODO: Implement with SDK
    }
}
