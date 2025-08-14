package com.anik.chatnow.ui.screen.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.anik.chatnow.viewmodel.splash.SplashViewModel
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun SplashScreen(
    modifier: Modifier,
    navigateToNext: (route: String) -> Unit,
    splashViewModel: SplashViewModel = hiltViewModel<SplashViewModel>(),
) {

    LaunchedEffect(Unit) {
        val isAuthenticated = withTimeoutOrNull(5000L) {
            splashViewModel.isUserAuthenticated()
        } == true

        var nextRoute = "login"
        if (isAuthenticated) {
            nextRoute = "home"
            splashViewModel.setOnlineStatus()
        }
        navigateToNext(nextRoute)
    }
}