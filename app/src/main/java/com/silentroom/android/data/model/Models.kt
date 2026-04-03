package com.silentroom.android.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val username: String,
    val displayName: String,
    val email: String,
    val profilePictureUrl: String? = null,
    val createdAt: String = ""
)

@Serializable
data class TokenResponse(
    val accessToken: String,
    val tokenType: String? = null,
    val expiresIn: Long = 0
)

@Serializable
data class Contact(
    val id: String,
    val userId: String,
    val contactId: String,
    val contactUsername: String,
    val contactDisplayName: String,
    val contactProfilePictureUrl: String? = null,
    val status: String,
    val createdAt: String = ""
)

@Serializable
data class RoomMember(
    val userId: String,
    val username: String,
    val displayName: String,
    val profilePictureUrl: String? = null
)

@Serializable
data class Message(
    val id: String,
    val roomId: String,
    val senderId: String,
    val senderUsername: String,
    val senderDisplayName: String,
    val content: String,
    val messageType: String = "TEXT",
    val status: String = "SENT",
    val createdAt: String = ""
)

@Serializable
data class Room(
    val id: String,
    val name: String? = null,
    val isGroup: Boolean = false,
    val members: List<RoomMember> = emptyList(),
    val lastMessage: Message? = null,
    val createdAt: String = ""
)

@Serializable
data class MessagePage(
    val messages: List<Message>,
    val page: Int,
    val pageSize: Int,
    val totalPages: Int,
    val totalCount: Int
)

@Serializable
data class WsMessage(
    val type: String,
    val roomId: String? = null,
    val content: String? = null,
    val messageId: String? = null,
    val senderId: String? = null,
    val senderUsername: String? = null,
    val senderDisplayName: String? = null,
    val messageType: String? = null,
    val status: String? = null,
    val timestamp: String? = null,
    val error: String? = null
)

@Serializable
data class SignUpRequest(
    val username: String,
    val displayName: String,
    val email: String,
    val password: String
)

@Serializable
data class SignInRequest(
    val email: String,
    val password: String
)

@Serializable
data class InviteRequest(
    val username: String
)

@Serializable
data class InvitationResponseBody(
    val accept: Boolean
)

@Serializable
data class UpdateUserRequest(
    val displayName: String? = null,
    val email: String? = null,
    val password: String? = null
)
