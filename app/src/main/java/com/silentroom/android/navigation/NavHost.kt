package com.silentroom.android.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.silentroom.android.ui.auth.SignInScreen
import com.silentroom.android.ui.auth.SignUpScreen

@Composable
fun SilentRoomNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "sign_in") {
        composable("sign_in") {
            SignInScreen(
                onSignInSuccess = { navController.navigate("main") { popUpTo("sign_in") { inclusive = true } } },
                onNavigateToSignUp = { navController.navigate("sign_up") }
            )
        }
        composable("sign_up") {
            SignUpScreen(
                onSignUpSuccess = { navController.navigate("main") { popUpTo("sign_in") { inclusive = true } } },
                onNavigateToSignIn = { navController.popBackStack() }
            )
        }
        composable("main") {
            // TODO: Main screen with bottom navigation (Chats, Contacts, Profile)
        }
    }
}
