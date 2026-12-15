package com.mreapps.manga_translator.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mreapps.manga_translator.auth.AuthViewModel
import com.mreapps.manga_translator.screens.ShowLoginScreen
import com.mreapps.manga_translator.screens.ShowMainScreen
import kotlinx.serialization.Serializable

@Serializable
object Login
@Serializable
object Home

fun NavController.goToLogin(){
    navigate(Login) { launchSingleTop = true }
}

fun NavController.goToHome(){
    navigate(Home) { launchSingleTop = true }
}
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    startScreenshotFlow: () -> Unit
){
    val navControl = rememberNavController()

    NavHost(
        navController = navControl,
        startDestination = Home
    ){
        composable<Login>{
            ShowLoginScreen(
                modifier = Modifier.fillMaxSize(),
                onLogin = {email, password ->
                    authViewModel.login(email, password)
                },
                onHomeClick = {navControl.goToHome()}
            )
        }
        composable<Home> {
            ShowMainScreen(
                modifier = Modifier.fillMaxSize(),
                startScreenshotFlow = startScreenshotFlow,
                onLoginClick = {navControl.goToLogin()}
            )
        }
    }
}