package com.silentroom.android.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.silentroom.android.data.local.TokenManager
import com.silentroom.android.ui.auth.SignInScreen
import com.silentroom.android.ui.auth.SignUpScreen
import com.silentroom.android.ui.main.MainScreen
import org.koin.compose.koinInject

@Composable
fun SilentRoomNavHost() {
    val navController = rememberNavController()
    val tokenManager: TokenManager = koinInject()
    val startDest = if (tokenManager.getToken() != null) "main" else "sign_in"

    NavHost(navController = navController, startDestination = startDest) {
        composable("sign_in") {
            SignInScreen(
                onSignInSuccess = {
                    navController.navigate("main") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate("sign_up") }
            )
        }
        composable("sign_up") {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate("main") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToSignIn = { navController.popBackStack() }
            )
        }
        composable("main") {
            MainScreen(
                onSignOut = {
                    navController.navigate("sign_in") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
