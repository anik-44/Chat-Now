package com.anik.chatnow.ui.screen.auth

import android.os.Build
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.anik.chatnow.ui.components.ErrorDialog
import com.anik.chatnow.ui.components.PickerType
import com.anik.chatnow.ui.components.SuccessDialog
import com.anik.chatnow.ui.components.rememberLegacyPickerLauncher
import com.anik.chatnow.ui.components.rememberPhotoPickerLauncher
import com.anik.chatnow.viewmodel.auth.Resource
import com.anik.chatnow.viewmodel.auth.SignUpViewModel
import kotlinx.coroutines.delay

@Composable
fun SignUpScreen(
    navigateToHome: () -> Unit,
    signUpViewModel: SignUpViewModel = hiltViewModel(),
) {

    val profileDataState by signUpViewModel.profileDataState.collectAsState()
    val signupState by signUpViewModel.signupState.collectAsState()


    val pickerType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        PickerType.PhotoPicker
    } else {
        PickerType.LegacyPicker
    }

    val photoPickerLauncher = rememberPhotoPickerLauncher { uri ->
        signUpViewModel.onImageSelected(uri)
    }

    val legacyPickerLauncher = rememberLegacyPickerLauncher { uri ->
        signUpViewModel.onImageSelected(uri)
    }


    val launchImagePicker = {
        when (pickerType) {
            PickerType.PhotoPicker -> photoPickerLauncher.launch(
                PickVisualMediaRequest(PickVisualMedia.ImageOnly)
            )

            PickerType.LegacyPicker -> legacyPickerLauncher.launch("image/*")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp).statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Profile Info",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Please provide your name and a profile photo",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(15.dp)
        )

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.Gray)
                .clickable {
                    launchImagePicker()
                }, contentAlignment = Alignment.Center
        ) {
            profileDataState.imageUri?.let {
                AsyncImage(
                    model = it,
                    contentDescription = "Profile Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } ?: Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Default Avatar",
                modifier = Modifier.size(80.dp),
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = profileDataState.name,
            onValueChange = {
                signUpViewModel.updateName(it)
            },
            label = { Text("Type your name here") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                signUpViewModel.createProfile()
            },
            enabled = profileDataState.name.isNotBlank(),
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Text(text = "NEXT", fontSize = 18.sp)
        }

        when (signupState) {
            is Resource.Error<String> -> {
                val message = (signupState as Resource.Error<String>).error
                ErrorDialog(title = "Signup Failed", error = message) {
                    signUpViewModel.resetSignupState()
                }
            }

            Resource.Idle -> {}

            Resource.Loading -> {
                CircularProgressIndicator()
            }

            is Resource.Success<String> -> {
                val message = (signupState as Resource.Success<String>).data
                SuccessDialog(
                    title = "Success", text = message
                )
                LaunchedEffect(Unit) {
                    delay(2000)
                    navigateToHome()
                }
            }
        }
    }
}


