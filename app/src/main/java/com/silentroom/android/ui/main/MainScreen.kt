package com.silentroom.android.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.silentroom.android.data.model.Room
import com.silentroom.android.ui.chat.ChatDetailScreen
import com.silentroom.android.ui.chat.ChatListScreen
import com.silentroom.android.ui.contacts.ContactsScreen
import com.silentroom.android.ui.contacts.InviteScreen
import com.silentroom.android.ui.profile.ProfileScreen

private enum class Screen { MAIN, CHAT, INVITE }

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem("chats", "Chats", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    BottomNavItem("contacts", "Contacts", Icons.Filled.Contacts, Icons.Outlined.Contacts),
    BottomNavItem("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onSignOut: () -> Unit) {
    var screen by remember { mutableStateOf(Screen.MAIN) }
    var activeTab by remember { mutableStateOf("chats") }
    var selectedRoom by remember { mutableStateOf<Room?>(null) }

    when (screen) {
        Screen.CHAT -> {
            selectedRoom?.let { room ->
                ChatDetailScreen(
                    room = room,
                    onBack = {
                        screen = Screen.MAIN
                        selectedRoom = null
                    }
                )
            }
        }
        Screen.INVITE -> {
            InviteScreen(
                onBack = { screen = Screen.MAIN },
                onInviteSent = { screen = Screen.MAIN }
            )
        }
        Screen.MAIN -> {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            NavigationBarItem(
                                selected = activeTab == item.route,
                                onClick = { activeTab = item.route },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == item.route) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    when (activeTab) {
                        "chats" -> ChatListScreen(
                            onSelectRoom = { room ->
                                selectedRoom = room
                                screen = Screen.CHAT
                            }
                        )
                        "contacts" -> ContactsScreen(
                            onInvite = { screen = Screen.INVITE },
                            onOpenChat = { room ->
                                selectedRoom = room
                                screen = Screen.CHAT
                            }
                        )
                        "profile" -> ProfileScreen(onSignOut = onSignOut)
                    }
                }
            }
        }
    }
}
