package com.anik.chatnow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.anik.chatnow.ui.screen.auth.LoginScreen
import com.anik.chatnow.ui.screen.auth.OtpScreen
import com.anik.chatnow.ui.screen.auth.SignUpScreen
import com.anik.chatnow.ui.screen.home.HomeScreen
import com.anik.chatnow.ui.screen.chat.ChatScreen
import com.anik.chatnow.ui.screen.splash.SplashScreen
import com.anik.chatnow.viewmodel.auth.AuthViewModel

@Composable
fun ChatNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val authViewModel: AuthViewModel = hiltViewModel() // Shared ViewModel

    NavHost(navController = navController, startDestination = "splash", modifier = modifier) {

        composable(route = "splash") {
            SplashScreen(modifier, navigateToNext = { route: String ->
                navController.navigate(route) {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            })
        }

        composable(route = "login") {
            LoginScreen(navigateToOtpScreen = { phoneNumber ->
                navController.navigate("otpVerification/${phoneNumber}")
            }, authViewModel = authViewModel)
        }

        composable(
            route = "otpVerification/{phone_number}",
            arguments = listOf(navArgument(name = "phone_number") {
                type = NavType.StringType
            })
        ) { navBackStackEntry ->
            val phoneNumber = navBackStackEntry.arguments?.getString("phone_number")
            OtpScreen(
                modifier, phoneNumber, authViewModel = authViewModel, navigateToSignupScreen = {
                    navController.navigate("signup") {
                        popUpTo(0) { inclusive = true }
                    }
                })
        }

        composable(route = "signup") {
            SignUpScreen(navigateToHome = {
                navController.navigate("home") {
                    popUpTo(0) { inclusive = true }
                }
            })
        }

        composable(route = "home") {
            HomeScreen(navigateToChats = { uid ->
                navController.navigate("chats/${uid}")
            })
        }

        composable(
            route = "chats/{uid}", arguments = listOf(navArgument("uid") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            ChatScreen(modifier, navigateBack = {
                navController.navigateUp()
            })
        }
    }

}

