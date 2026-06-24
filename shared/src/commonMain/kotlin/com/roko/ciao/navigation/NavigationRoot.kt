package com.roko.ciao.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.roko.auth.presentation.navigation.AuthGraphRoutes
import com.roko.auth.presentation.navigation.authGraph

@Composable
fun NavigationRoot(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = AuthGraphRoutes.Graph
    ) {
        authGraph(
            navController = navController,
            onLoginSuccess = { }
        )
    }

}