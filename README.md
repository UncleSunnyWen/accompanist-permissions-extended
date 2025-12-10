# 📘 accompanist-permissions-extended

🇺🇸 English | [🇨🇳 中文说明](README_zh.md)  
[![](https://jitpack.io/v/UncleSunnyWen/accompanist-permissions-extended.svg)](https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended)

---

## ✨ Overview

`accompanist-permissions-extended` is an enhanced version of the official  
[**Accompanist Permissions**](https://google.github.io/accompanist/permissions/) library, offering clearer and more controllable  
permission handling for Jetpack Compose.

This library focuses on:

- ✔ Permission state management
    
- ✔ Permission request handling
    
- ✔ Multi-permission support
    
- ✔ Distinguishing between _requestable_ and _permanently denied_ states
    

📌 **UI components are NOT included in this library.**  
The UI elements used in examples — `RationaleBanner` and `DeniedGuideDialog` —  
live in a separate repository:

👉 UI components (copy into your project):  
[https://github.com/UncleSunnyWen/permissions-ui](https://github.com/UncleSunnyWen/permissions-ui)

---

## 🚀 Installation

### 1. Add JitPack in `settings.gradle`

```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

### 2. Add the dependency

```gradle
dependencies {
    // Permission logic (this library)
    implementation("com.github.UncleSunnyWen:accompanist-permissions-extended:<version>")

    // UI components (must be copied from repo)
    // https://github.com/UncleSunnyWen/permissions-ui
}
```

🔍 Latest version:  
[https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended](https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended)

---

## 🧭 Recommended Permission UX Flow

This library manages logic only; UI components should follow:

### 🟦 1. RationaleBanner

Shown before requesting permission to explain why it is needed.  
It can be dismissed once the system dialog finishes.

### 🟥 2. DeniedGuideDialog

Shown when a permission is permanently denied:

- Explains why the permission is required
    
- Navigates to system settings when user taps "Confirm"
    

---

# 📸 Example: Single Permission (Camera)

```kotlin
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermissionExample() {
    // UI state for banners/dialogs
    var showRationale by remember { mutableStateOf(false) }
    var showDeniedGuide by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Permission state
    val camera = rememberPermissionState(Manifest.permission.CAMERA)

    // Rationale banner (from UI repo)
    RationaleBanner(
        visible = showRationale,
        title = "Camera permission required",
        message = "We need access to the camera to take photos."
    )

    // Permanently denied dialog
    DeniedGuideDialog(
        visible = showDeniedGuide,
        onDismiss = { showDeniedGuide = false },
        onConfirm = { context.openAppSettings() } // Navigate to settings
    )

    Button(onClick = {
        when {
            camera.status.isGranted -> {
                openCamera() // Permission granted
            }

            camera.status.isRequestable -> {
                // First request or can request again
                showRationale = true
                camera.launchPermissionRequest {
                    showRationale = false // Hide when system dialog closes
                }
            }

            camera.status.isPermanentlyDenied -> {
                showDeniedGuide = true // Permanently denied -> show guide dialog
            }
        }
    }) {
        Text("Open Camera")
    }
}
```

---

# 🎤 Example: Multiple Permissions (Camera + Microphone)

```kotlin
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MediaPermissionsExample() {
    // UI visibility state
    var showRationale by remember { mutableStateOf(false) }
    var showDeniedGuide by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Multi-permission state
    val permissions = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    )

    RationaleBanner(
        visible = showRationale,
        title = "Camera & Microphone required",
        message = "We need these permissions to record video."
    )

    DeniedGuideDialog(
        visible = showDeniedGuide,
        onDismiss = { showDeniedGuide = false },
        onConfirm = { context.openAppSettings() }
    )

    Button(onClick = {
        when {
            permissions.allPermissionsGranted -> {
                startRecording() // All granted
            }

            permissions.hasRequestablePermissions -> {
                // At least one permission can be requested
                showRationale = true
                permissions.launchMultiplePermissionRequest {
                    showRationale = false
                }
            }

            permissions.hasPermanentlyDeniedPermissions -> {
                showDeniedGuide = true // Some permissions permanently denied
            }
        }
    }) {
        Text("Start Recording")
    }
}
```

---

## 📄 License

This project is based on the original **Accompanist Permissions** library.

```
Copyright 2020 The Android Open Source Project
Modifications Copyright 2025 Sunny Wen
```

Licensed under the Apache License 2.0.  
See the `LICENSE` file for details.