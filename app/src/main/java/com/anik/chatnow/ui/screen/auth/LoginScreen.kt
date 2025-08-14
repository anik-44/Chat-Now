package com.anik.chatnow.ui.screen.auth

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.anik.chatnow.ui.components.CountryCodePickerView
import com.anik.chatnow.ui.components.ProgressDialog
import com.anik.chatnow.viewmodel.auth.AuthViewModel
import com.anik.chatnow.viewmodel.auth.LoginViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    loginViewModel: LoginViewModel = hiltViewModel(),
    authViewModel: AuthViewModel,
    navigateToOtpScreen: (phoneNumber: String) -> Unit,

    ) {

    val loginData by loginViewModel.loginData.collectAsState()
    val confirmDialogState by loginViewModel.dialogState.collectAsState()
    val sendingOtpDialogState by authViewModel.isSendingOtp.collectAsState()

    val context = LocalContext.current
    val activity = context as? ComponentActivity

    Column(
        modifier = modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to ChatNow",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 28.dp),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Verify Your Number",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF515151),
            modifier = Modifier.padding(top = 10.dp)
        )

        Text(
            "Please enter your mobile number.You will get a SMS including a verification code.",
            fontSize = 16.sp,
            fontFamily = FontFamily.SansSerif,
            color = Color(0xFF515151),
            modifier = Modifier.padding(15.dp),
            textAlign = TextAlign.Center
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            CountryCodePickerView(defaultVal = 91) { code ->
                loginViewModel.updateCountryCode(code)
            }

            TextField(
                value = loginData.phoneNumber,
                onValueChange = { loginViewModel.updatePhoneNumber(it) },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 20.sp
                )
            )
        }


        Button(
            onClick = {
                loginViewModel.showDialog()
            },
            enabled = loginViewModel.isNextBtnEnabled(),
            modifier = Modifier.padding(start = 20.dp, top = 10.dp, end = 20.dp, bottom = 20.dp),
            shape = RoundedCornerShape(5.dp),
        ) {
            Text("Next")
        }

        if (sendingOtpDialogState) {
            ProgressDialog("Sending a Verification Code")
        }

        if (confirmDialogState) {
            AlertDialog(onDismissRequest = {
                loginViewModel.hideDialog()
            }, text = {
                Text(
                    text = "We will be verifying the phone number: ${loginData.countryCode} ${loginData.phoneNumber} \n Is this OK, or Would you like to edit the phone number?",
                    style = MaterialTheme.typography.bodyMedium
                )
            }, confirmButton = {
                TextButton(
                    onClick = {
                        loginViewModel.hideDialog()
                        activity?.let {
                            authViewModel.startVerification(
                                phoneNumber = "${loginData.countryCode}${loginData.phoneNumber}",
                                activity = activity
                            )
                        }
                        navigateToOtpScreen("${loginData.countryCode} ${loginData.phoneNumber}")
                    }) {
                    Text("Ok", style = MaterialTheme.typography.titleMedium)
                }
            }, dismissButton = {
                TextButton(
                    onClick = {
                        loginViewModel.hideDialog()
                    }) {
                    Text(
                        "Edit",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            })

        }
    }
}


