package com.roko.auth.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.roko.auth.presentation.register.RegisterRoot
import com.roko.auth.presentation.register_success.RegisterSuccessRoot

fun NavGraphBuilder.authGraph(
    navController: NavController,
    onLoginSuccess: () -> Unit
) {
    navigation<AuthGraphRoutes.Graph>(
        startDestination = AuthGraphRoutes.Register
    ) {

        composable<AuthGraphRoutes.Register> {
            RegisterRoot(
                onRegisterSuccess = { givenEmail ->
                    navController.navigate(AuthGraphRoutes.RegisterSuccess(email = givenEmail))
                }
            )
        }

        composable<AuthGraphRoutes.RegisterSuccess> {
            RegisterSuccessRoot()
        }
    }
}