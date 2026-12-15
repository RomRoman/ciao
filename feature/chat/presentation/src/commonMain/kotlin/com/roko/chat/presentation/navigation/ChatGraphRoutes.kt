package com.roko.chat.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.roko.chat.presentation.chat_list_detail.ChatListDetailsAdaptiveLayout
import kotlinx.serialization.Serializable


interface ChatGraphRoutes {

    @Serializable
    data object Graph: ChatGraphRoutes

    @Serializable
    data class ChatListDetailRoute(val chatId: String? = null): ChatGraphRoutes
}

fun NavGraphBuilder.chatGraph(
    navController: NavController
) {
    navigation<ChatGraphRoutes.Graph>(
        startDestination = ChatGraphRoutes.ChatListDetailRoute(null)
    ) {
        composable<ChatGraphRoutes.ChatListDetailRoute>(
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "ciao://chat_detail/{chatId}"
                }
            )
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<ChatGraphRoutes.ChatListDetailRoute>()
            ChatListDetailsAdaptiveLayout(
                initialChatId = route.chatId,
                onLogout = {
                    // TODO: Logout logic
                }
            )
        }
    }
}