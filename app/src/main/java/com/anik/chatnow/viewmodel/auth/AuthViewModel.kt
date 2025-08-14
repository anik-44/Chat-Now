package com.anik.chatnow.viewmodel.auth

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.anik.chatnow.data.repository.AuthRepository
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {


    private val _isSendingOtp = MutableStateFlow(false)
    private val _isVerifyingOtp = MutableStateFlow(false)
    private val _isAuthSuccessful: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    private val _authError = MutableStateFlow("")
    private val _dialogState = MutableStateFlow(false)

    val isSendingOtp = _isSendingOtp.asStateFlow()
    val isVerifyingOtp = _isVerifyingOtp.asStateFlow()
    val isAuthSuccessful = _isAuthSuccessful.asStateFlow()
    val authError = _authError.asStateFlow()
    val dialogState = _dialogState.asStateFlow()

    var isNewUser by mutableStateOf<Boolean?>(null)

    private var verifyId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    fun startVerification(phoneNumber: String, activity: ComponentActivity) {
        _isSendingOtp.value = true

        authRepository.startPhoneNumberVerification(
            phoneNumber,
            activity,
            object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    _isSendingOtp.value = false
                    signInWithCredential(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    _isSendingOtp.value = false
                    _authError.value = "Verification failed: ${e.message}"
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken,
                ) {
                    _isSendingOtp.value = false
                    verifyId = verificationId
                    resendToken = token
                }
            })
    }

    fun verifyCode(code: String) {
        _isVerifyingOtp.value = true
        authRepository.verifyCode(verifyId, code, { credential ->
            signInWithCredential(credential)
        }, { exception ->
            _authError.value = "Verification failed:\n ${exception.message}"
        })
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        _isVerifyingOtp.value = true

        authRepository.signInWithCredential(credential, { success, newUser ->
            _isVerifyingOtp.value = false
            if (success) {
                _isAuthSuccessful.value = true
                _dialogState.value = true
                isNewUser = newUser
            } else {
                _isAuthSuccessful.value = false
                _dialogState.value = true
                _authError.value = "Verification failed. Try Again"
            }
        }, { exception ->
            _isVerifyingOtp.value = false
            _isAuthSuccessful.value = false
            _dialogState.value = true
            _authError.value = "Verification failed:\n ${exception.message}"
        })
    }

    fun hideDialog() {
        _dialogState.value = false
    }
}
