package com.anik.chatnow.ui.screen.auth

import android.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.anik.chatnow.ui.components.ErrorDialog
import com.anik.chatnow.ui.components.ProgressDialog
import com.anik.chatnow.ui.components.SuccessDialog
import com.anik.chatnow.viewmodel.auth.AuthViewModel
import com.anik.chatnow.viewmodel.auth.OTPViewModel
import kotlinx.coroutines.delay
import java.nio.file.WatchEvent

@Composable
fun OtpScreen(
    modifier: Modifier,
    phoneNumber: String? = "",
    otpViewModel: OTPViewModel = hiltViewModel<OTPViewModel>(),
    authViewModel: AuthViewModel,
    navigateToSignupScreen: () -> Unit,
) {
    val displayCode by otpViewModel.displayCode.collectAsState()
    val realCode by otpViewModel.realCode.collectAsState()
    val isVerifyingCode by authViewModel.isVerifyingOtp.collectAsState()
    val isAuthSuccessful by authViewModel.isAuthSuccessful.collectAsState()
    val authError by authViewModel.authError.collectAsState()
    val dialogState by authViewModel.dialogState.collectAsState()

    var isResendEnabled by remember { mutableStateOf(false) }


    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Verify $phoneNumber",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Waiting to automatically detect an SMS sent to",
            fontSize = 17.sp,
            modifier = Modifier.padding(8.dp),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = displayCode,
            onValueChange = { newInput ->
                if (newInput.length < displayCode.length) {
                    otpViewModel.deleteLastDigit()
                } else {
                    otpViewModel.updateCode(newInput)
                }
            },
            textStyle = TextStyle(
                fontSize = 24.sp, letterSpacing = 10.sp,
                textAlign = TextAlign.Center,
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(224.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter 6-digit code", fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                authViewModel.verifyCode(realCode)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = realCode.length == 6
        ) {
            Text("Verify Code")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { /* Handle resend */ },
            enabled = isResendEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Resend Code")
        }
    }

    if (isVerifyingCode) {
        ProgressDialog("Verifying OTP")
    }
    if (isAuthSuccessful == true && dialogState) {
        SuccessDialog(title = "Success", text = "Verification completed successfully!")

        LaunchedEffect(Unit) {
            delay(2000)
            authViewModel.hideDialog()
            navigateToSignupScreen()
        }

    } else if (isAuthSuccessful == false && authError.isNotEmpty() && dialogState) {
        // Show Error Dialog
        ErrorDialog(title = "Failed", error = authError) {
            authViewModel.hideDialog()
        }


    }

}