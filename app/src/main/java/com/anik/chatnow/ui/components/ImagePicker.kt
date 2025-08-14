package com.anik.chatnow.ui.components

import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable


sealed class PickerType {
    object PhotoPicker : PickerType()
    object LegacyPicker : PickerType()
}

@Composable
fun rememberPhotoPickerLauncher(
    onResult: (Uri?) -> Unit,
): ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?> {
    return rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), onResult)
}

@Composable
fun rememberLegacyPickerLauncher(
    onResult: (Uri?) -> Unit,
): ManagedActivityResultLauncher<String, Uri?> {
    return rememberLauncherForActivityResult(ActivityResultContracts.GetContent(), onResult)
}
