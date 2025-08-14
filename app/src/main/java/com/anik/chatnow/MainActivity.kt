package com.anik.chatnow

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.anik.chatnow.ui.navigation.ChatNavHost
import com.anik.chatnow.ui.theme.ChatNowTheme
import com.anik.chatnow.viewmodel.splash.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val splashViewModel: SplashViewModel by viewModels<SplashViewModel>()

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChatNowTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    ChatNavHost(
                        navController = rememberNavController(),
                        modifier = Modifier.statusBarsPadding()
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        splashViewModel.setOnlineStatus()
    }

    override fun onPause() {
        super.onPause()
        splashViewModel.setOfflineStatus()
    }

    override fun onStop() {
        super.onStop()
        splashViewModel.setOfflineStatus()
    }

}
