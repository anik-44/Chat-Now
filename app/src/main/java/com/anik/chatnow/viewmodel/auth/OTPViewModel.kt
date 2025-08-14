package com.anik.chatnow.viewmodel.auth

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class OTPViewModel @Inject constructor() : ViewModel() {

    private val _realCode = MutableStateFlow("")
    val realCode = _realCode.asStateFlow()

    val maxDigits = 6

    private val _displayCode = MutableStateFlow("".padEnd(maxDigits, '*'))
    val displayCode = _displayCode.asStateFlow()

    fun updateCode(input: String) {
        val sanitizedInput = input.filter { it.isDigit() }

        val updatedInput = if (sanitizedInput.length <= maxDigits) sanitizedInput else sanitizedInput.take(maxDigits)

        _realCode.value = updatedInput
        _displayCode.value = updatedInput.padEnd(maxDigits, '*')
    }

    fun deleteLastDigit() {
        if (_realCode.value.isNotEmpty()) {
            _realCode.value = _realCode.value.dropLast(1)
            _displayCode.value = _realCode.value.padEnd(maxDigits, '*')
        }
    }
}