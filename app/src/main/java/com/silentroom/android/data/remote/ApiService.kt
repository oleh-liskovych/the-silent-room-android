package com.silentroom.android.data.remote

import com.silentroom.android.BuildConfig
import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.data.model.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class ApiService(
    private val client: HttpClient,
    private val tokenManager: TokenManager
) {
    var baseUrl: String = BuildConfig.API_BASE_URL

    private fun HttpRequestBuilder.authenticated() {
        tokenManager.getToken()?.let {
            header(HttpHeaders.Authorization, "Bearer $it")
        }
    }

    // Auth
    suspend fun signUp(request: SignUpRequest): User {
        return client.post("$baseUrl/api/users") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun signIn(request: SignInRequest): TokenResponse {
        return client.post("$baseUrl/api/token") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun signOut() {
        client.delete("$baseUrl/api/token") {
            authenticated()
        }
    }

    // Users
    suspend fun getMe(): User {
        return client.get("$baseUrl/api/users/me") {
            authenticated()
        }.body()
    }

    suspend fun updateMe(request: UpdateUserRequest): User {
        return client.put("$baseUrl/api/users/me") {
            contentType(ContentType.Application.Json)
            setBody(request)
            authenticated()
        }.body()
    }

    suspend fun deleteProfilePicture(): User {
        return client.delete("$baseUrl/api/users/me/profile-picture") {
            authenticated()
        }.body()
    }

    // Contacts
    suspend fun getContacts(): List<Contact> {
        return client.get("$baseUrl/api/contacts") {
            authenticated()
        }.body()
    }

    suspend fun getIncomingInvitations(): List<Contact> {
        return client.get("$baseUrl/api/contacts/invitations/incoming") {
            authenticated()
        }.body()
    }

    suspend fun getOutgoingInvitations(): List<Contact> {
        return client.get("$baseUrl/api/contacts/invitations/outgoing") {
            authenticated()
        }.body()
    }

    suspend fun sendInvitation(request: InviteRequest): Contact {
        return client.post("$baseUrl/api/contacts/invite") {
            contentType(ContentType.Application.Json)
            setBody(request)
            authenticated()
        }.body()
    }

    suspend fun respondToInvitation(id: String, accept: Boolean): Contact {
        return client.post("$baseUrl/api/contacts/invitations/$id/respond") {
            contentType(ContentType.Application.Json)
            setBody(InvitationResponseBody(accept))
            authenticated()
        }.body()
    }

    suspend fun removeContact(id: String) {
        client.delete("$baseUrl/api/contacts/$id") {
            authenticated()
        }
    }

    // Rooms
    suspend fun getRooms(): List<Room> {
        return client.get("$baseUrl/api/rooms") {
            authenticated()
        }.body()
    }

    suspend fun getRoom(id: String): Room {
        return client.get("$baseUrl/api/rooms/$id") {
            authenticated()
        }.body()
    }

    suspend fun getDirectRoom(userId: String): Room {
        return client.get("$baseUrl/api/rooms/direct/$userId") {
            authenticated()
        }.body()
    }

    suspend fun getMessages(roomId: String, page: Int = 1, pageSize: Int = 50): MessagePage {
        return client.get("$baseUrl/api/rooms/$roomId/messages?page=$page&pageSize=$pageSize") {
            authenticated()
        }.body()
    }

    fun getWsUrl(): String {
        val wsBase = baseUrl.replace("http", "ws")
        val token = tokenManager.getToken() ?: ""
        return "$wsBase/ws/$token"
    }
}
