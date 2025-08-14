package com.anik.chatnow.data.repository

import android.app.Activity
import androidx.activity.ComponentActivity
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider


interface AuthRepository {

    fun startPhoneNumberVerification(
        phoneNumber: String,
        activity: ComponentActivity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks,
    )

    fun signInWithCredential(
        credential: PhoneAuthCredential,
        onSuccess: (Boolean, Boolean) -> Unit,
        onFailure: (Exception) -> Unit,
    )

    fun verifyCode(
        verificationId: String?,
        code: String,
        onSuccess: (PhoneAuthCredential) -> Unit,
        onFailure: (Exception) -> Unit,
    )

    fun resendOtp(
        phoneNumber: String,
        activity: ComponentActivity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks,
        resendToken: PhoneAuthProvider.ForceResendingToken,
    )
}
