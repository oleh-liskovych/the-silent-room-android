package com.silentroom.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.navigation.SilentRoomNavHost
import com.silentroom.android.ui.theme.SilentRoomTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val tokenManager: TokenManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by remember { mutableStateOf(tokenManager.getThemeMode()) }
            SilentRoomTheme(themeMode = themeMode) {
                SilentRoomNavHost()
            }
        }
    }
}
