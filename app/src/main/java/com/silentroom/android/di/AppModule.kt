package com.silentroom.android.di

import com.silentroom.android.ui.auth.AuthViewModel
import com.silentroom.android.ui.chat.ChatListViewModel
import com.silentroom.android.ui.chat.ChatDetailViewModel
import com.silentroom.android.ui.contacts.ContactsViewModel
import com.silentroom.android.ui.profile.ProfileViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::AuthViewModel)
    viewModelOf(::ChatListViewModel)
    viewModelOf(::ChatDetailViewModel)
    viewModelOf(::ContactsViewModel)
    viewModelOf(::ProfileViewModel)
}
