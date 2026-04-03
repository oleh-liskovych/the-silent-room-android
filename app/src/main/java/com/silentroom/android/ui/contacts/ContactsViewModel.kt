package com.silentroom.android.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentroom.android.data.model.Contact
import com.silentroom.android.data.model.InviteRequest
import com.silentroom.android.data.model.Room
import com.silentroom.android.data.remote.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ContactsUiState(
    val isLoading: Boolean = false,
    val contacts: List<Contact> = emptyList(),
    val incomingInvitations: List<Contact> = emptyList(),
    val outgoingInvitations: List<Contact> = emptyList(),
    val error: String? = null
)

class ContactsViewModel(
    private val apiService: ApiService
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val contacts = apiService.getContacts()
                val incoming = apiService.getIncomingInvitations()
                val outgoing = apiService.getOutgoingInvitations()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    contacts = contacts,
                    incomingInvitations = incoming,
                    outgoingInvitations = outgoing
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load contacts"
                )
            }
        }
    }

    fun sendInvitation(username: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                apiService.sendInvitation(InviteRequest(username))
                loadContacts()
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to send invitation")
            }
        }
    }

    fun respondToInvitation(id: String, accept: Boolean) {
        viewModelScope.launch {
            try {
                apiService.respondToInvitation(id, accept)
                loadContacts()
            } catch (_: Exception) {
                // silently ignore
            }
        }
    }

    fun removeContact(id: String) {
        viewModelScope.launch {
            try {
                apiService.removeContact(id)
                loadContacts()
            } catch (_: Exception) {
                // silently ignore
            }
        }
    }

    suspend fun getDirectRoom(contactId: String): Room {
        return apiService.getDirectRoom(contactId)
    }
}
