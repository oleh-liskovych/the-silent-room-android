package com.silentroom.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.silentroom.android.navigation.SilentRoomNavHost
import com.silentroom.android.ui.theme.SilentRoomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SilentRoomTheme {
                SilentRoomNavHost()
            }
        }
    }
}
