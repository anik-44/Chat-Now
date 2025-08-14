package com.anik.chatnow.viewmodel.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anik.chatnow.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository,
) : ViewModel() {

    fun isUserAuthenticated(): Boolean {
        return auth.currentUser != null
    }

    fun setOnlineStatus() {
        if (isUserAuthenticated()) {
            viewModelScope.launch(Dispatchers.IO) {
                userRepository.setOnlineStatus(true)
            }
        }
    }

    fun setOfflineStatus() {
        if (isUserAuthenticated()) {
            viewModelScope.launch(Dispatchers.IO) {
                userRepository.setOnlineStatus(false)
            }
        }
    }

}
