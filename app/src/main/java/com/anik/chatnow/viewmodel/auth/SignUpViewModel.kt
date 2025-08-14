package com.anik.chatnow.viewmodel.auth

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anik.chatnow.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(private val userRepository: UserRepository) :
    ViewModel() {

    private val _profileDataState = MutableStateFlow<ProfileDataState>(ProfileDataState())
    val profileDataState = _profileDataState.asStateFlow()

    private val _signupState = MutableStateFlow<Resource<String>>(Resource.Idle)
    val signupState = _signupState.asStateFlow()

    fun createProfile() {
        _signupState.value = Resource.Loading

        val imageUri = _profileDataState.value.imageUri
        viewModelScope.launch {
            try {
                val publicImageUrlResult = if (imageUri != null) {
                    userRepository.uploadProfileImage(imageUri)
                } else {
                    //TODO: Add a default Image Url
                    Result.success("")
                }
                publicImageUrlResult.onSuccess { profileImageUrl ->
                    userRepository.createProfile(
                        name = _profileDataState.value.name,
                        imageUrl = profileImageUrl,
                        thumbnail = profileImageUrl,
                        status = "",
                        onlineStatus = false,
                    )
                    _signupState.value = Resource.Success("User created successfully!")
                }.onFailure { error ->
                    _signupState.value = Resource.Error("Signup failed: ${error.message}")
                }

            } catch (e: Exception) {
                _signupState.value = Resource.Error("Signup failed: ${e.message}")
            }
        }

    }

    fun onImageSelected(uri: Uri?) {
        if (uri != null) {
            _profileDataState.update { it.copy(imageUri = uri) }
        }
    }

    fun updateName(name: String) {
        _profileDataState.update { it.copy(name = name) }
    }

    fun resetSignupState() {
        _signupState.value = Resource.Idle
    }

}

data class ProfileDataState(
    val name: String = "",
    val imageUri: Uri? = null,
)

sealed class Resource<out T> {
    object Idle : Resource<Nothing>()
    object Loading : Resource<Nothing>()
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error<out T>(val error: T) : Resource<T>()
}
