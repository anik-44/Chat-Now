package com.anik.chatnow.data.repository

import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(private val auth: FirebaseAuth) : AuthRepository {
    override fun startPhoneNumberVerification(
        phoneNumber: String,
        activity: ComponentActivity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks,
    ) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    override fun signInWithCredential(
        credential: PhoneAuthCredential,
        onSuccess: (Boolean, Boolean) -> Unit,
        onFailure: (Exception) -> Unit,
    ) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val isNewUser = task.result?.additionalUserInfo?.isNewUser == true
                    onSuccess(true, isNewUser)
                } else {
                    onFailure(task.exception ?: Exception("Unknown error"))
                }
            }
    }

    override fun verifyCode(
        verificationId: String?,
        code: String,
        onSuccess: (PhoneAuthCredential) -> Unit,
        onFailure: (Exception) -> Unit,
    ) {
        verificationId?.let {
            val credential = PhoneAuthProvider.getCredential(it, code)
            onSuccess(credential)
        } ?: onFailure(Exception("Verification ID is null"))
    }

    override fun resendOtp(
        phoneNumber: String,
        activity: ComponentActivity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks,
        resendToken: PhoneAuthProvider.ForceResendingToken,
    ) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)// Activity (for callback binding)
            .setCallbacks(callbacks) //OnVerificationStateChangedCallbacks
            .setForceResendingToken(resendToken)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }
}
