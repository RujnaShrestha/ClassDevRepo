package com.example.classdev.utils

import android.app.Activity
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest

class ImageUtils(
    private val activity: Activity,
    private val registryOwner: ActivityResultRegistryOwner
) {

    private lateinit var galleryLauncher:
            ActivityResultLauncher<PickVisualMediaRequest>

    private var onImageSelectedCallback: ((Uri?) -> Unit)? = null

    fun registerLaunchers(onImageSelected: (Uri?) -> Unit) {
        onImageSelectedCallback = onImageSelected

        galleryLauncher = registryOwner.activityResultRegistry.register(
            "galleryLauncher",
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            onImageSelectedCallback?.invoke(uri)
        }
    }

    fun launchImagePicker() {
        galleryLauncher.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }
}