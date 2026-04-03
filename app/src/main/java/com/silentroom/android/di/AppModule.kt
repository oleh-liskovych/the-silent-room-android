package com.silentroom.android.di

import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.data.remote.ApiService
import com.silentroom.android.data.remote.WebSocketService
import com.silentroom.android.ui.auth.AuthViewModel
import com.silentroom.android.ui.chat.ChatDetailViewModel
import com.silentroom.android.ui.chat.ChatListViewModel
import com.silentroom.android.ui.contacts.ContactsViewModel
import com.silentroom.android.ui.profile.ProfileViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = true
                })
            }
            install(WebSockets)
        }
    }

    single { TokenManager(androidContext()) }
    single { ApiService(get(), get()) }
    single { WebSocketService(get()) }

    viewModelOf(::AuthViewModel)
    viewModelOf(::ChatListViewModel)
    viewModelOf(::ChatDetailViewModel)
    viewModelOf(::ContactsViewModel)
    viewModelOf(::ProfileViewModel)
}
