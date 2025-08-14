package com.anik.chatnow.viewmodel.auth

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class LoginData(
    val phoneNumber: String = "",
    val countryCode: String = "+91",
)


@HiltViewModel
class LoginViewModel @Inject constructor() : ViewModel() {

    private val _loginData = MutableStateFlow(LoginData())
    private val _confirmDialogState = MutableStateFlow(false)

    val loginData = _loginData.asStateFlow()
    val dialogState = _confirmDialogState.asStateFlow()


    fun updatePhoneNumber(phoneNumber: String) {
        _loginData.value = _loginData.value.copy(phoneNumber = phoneNumber)
    }

    fun updateCountryCode(countryCode: String) {
        _loginData.value = _loginData.value.copy(countryCode = countryCode)
    }

    fun isNextBtnEnabled(): Boolean {
        return _loginData.value.phoneNumber.trim().length == 10
    }

    fun showDialog() {
        _confirmDialogState.value = true
    }

    fun hideDialog() {
        _confirmDialogState.value = false
    }

}