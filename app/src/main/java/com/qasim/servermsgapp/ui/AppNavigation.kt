package com.qasim.servermsgapp.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qasim.servermsgapp.data.ChatRepository

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    // Skip the login screen if the user is already signed in
    val start = remember { if (ChatRepository.currentUserId != null) "users" else "login" }

    NavHost(navController = nav, startDestination = start) {

        composable("login") {
            LoginScreen(
                onLoggedIn = {
                    nav.navigate("users") {
                        popUpTo(nav.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable("users") {
            UsersScreen(
                onOpenChat = { user ->
                    nav.navigate("chat/${user.uid}/${Uri.encode(user.name)}")
                },
                onLogout = {
                    ChatRepository.logOut()
                    nav.navigate("login") {
                        popUpTo(nav.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "chat/{uid}/{name}",
            arguments = listOf(
                navArgument("uid") { type = NavType.StringType },
                navArgument("name") { type = NavType.StringType }
            )
        ) { entry ->
            ChatScreen(
                otherName = entry.arguments?.getString("name").orEmpty(),
                onBack = { nav.popBackStack() }
            )
        }
    }
}
