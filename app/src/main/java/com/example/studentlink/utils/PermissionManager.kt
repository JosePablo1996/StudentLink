package com.example.studentlink.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

object PermissionManager {

    // Lista de permisos necesarios para la cámara
    val cameraPermissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )

    // Lista de permisos necesarios para la galería
    val galleryPermissions = arrayOf(
        Manifest.permission.READ_EXTERNAL_STORAGE
    )

    // Verificar si los permisos están concedidos
    fun hasCameraPermissions(context: Context): Boolean {
        return cameraPermissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasGalleryPermissions(context: Context): Boolean {
        return galleryPermissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }
}

// Composable para manejar permisos de cámara
@Composable
fun CameraPermissionLauncher(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
): androidx.activity.result.ActivityResultLauncher<Array<String>> {
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            onPermissionGranted()
        } else {
            onPermissionDenied()
        }
    }
}

// Composable para manejar permisos de galería
@Composable
fun GalleryPermissionLauncher(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
): androidx.activity.result.ActivityResultLauncher<String> {
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onPermissionGranted()
        } else {
            onPermissionDenied()
        }
    }
}

// Composable para verificar y solicitar permisos automáticamente
@Composable
fun AutoRequestCameraPermission(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
) {
    val context = LocalContext.current
    val permissionLauncher = CameraPermissionLauncher(
        onPermissionGranted = onPermissionGranted,
        onPermissionDenied = onPermissionDenied
    )

    SideEffect {
        if (PermissionManager.hasCameraPermissions(context)) {
            onPermissionGranted()
        } else {
            permissionLauncher.launch(PermissionManager.cameraPermissions)
        }
    }
}