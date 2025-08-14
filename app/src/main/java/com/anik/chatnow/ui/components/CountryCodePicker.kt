package com.anik.chatnow.ui.components

import android.content.Context
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.hbb20.CountryCodePicker

@Composable
fun CountryCodePickerView(defaultVal: Int, onCountrySelected: (String) -> Unit) {
    val context = LocalContext.current
    AndroidView(
        factory = { ctx: Context ->
            CountryCodePicker(ctx).apply {
                setTextSize(50)
                setDefaultCountryUsingPhoneCode(defaultVal)
                setOnCountryChangeListener { onCountrySelected(selectedCountryCodeWithPlus) }
            }
        },
        modifier = Modifier.wrapContentSize(),
    )
}


