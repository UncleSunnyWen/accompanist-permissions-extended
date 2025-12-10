# accompanist-permissions-extended

[![](https://jitpack.io/v/UncleSunnyWen/accompanist-permissions-extended.svg)](https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended)

An enhanced version of **Accompanist Permissions**, providing a more structured and iOS-style permission flow for Jetpack Compose.

This library provides **permission state & logic only**.  
The UI components used in the examples — `RationaleBanner` and `DeniedGuideDialog` —  
are part of a separate repository and **not published to Maven/JitPack**.

UI components repo:

👉 [https://github.com/UncleSunnyWen/permissions-ui](https://github.com/UncleSunnyWen/permissions-ui)

You may copy the components you need directly into your project.

---

## Installation

Add JitPack to your root `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Add the dependency:

```kotlin
dependencies {
    // Permission logic (this library)
    // Replace <version> with the latest version from JitPack
    implementation("com.github.UncleSunnyWen:accompanist-permissions-extended:<version>")

    // UI components (RationaleBanner, DeniedGuideDialog)
    // Not published to Maven/JitPack.
    // Please copy from:
    // https://github.com/UncleSunnyWen/permissions-ui
}
```

Latest version:

👉 [https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended](https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended)

---

## Usage

This library focuses on **permission state management**.

Example UI components (`RationaleBanner`, `DeniedGuideDialog`) must be copied from  
the companion UI repository:

👉 [https://github.com/UncleSunnyWen/permissions-ui](https://github.com/UncleSunnyWen/permissions-ui)

These examples demonstrate the recommended permission UX:

- **RationaleBanner**  
    Shown **together with** the system permission dialog (iOS-style).  
    It disappears after the system dialog finishes.
    
- **DeniedGuideDialog**  
    Shown when permission is permanently denied.  
    Only after the user taps **Confirm**, the app navigates to system settings.
    

---

## Single Permission Example

```kotlin
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermissionExample() {
    var showRationale by remember { mutableStateOf(false) }
    var showDeniedGuide by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val camera = rememberPermissionState(Manifest.permission.CAMERA)

    // UI components from:
    // https://github.com/UncleSunnyWen/permissions-ui
    RationaleBanner(
        visible = showRationale,
        title = "Camera access required",
        message = "We need camera access to take photos."
    )

    DeniedGuideDialog(
        visible = showDeniedGuide,
        onDismiss = { showDeniedGuide = false },
        onConfirm = { context.openAppSettings() }
    )

    Button(onClick = {
        when {
            camera.status.isGranted -> {
                openCamera()
            }

            camera.status.isRequestable -> {
                // Show banner AND the system permission dialog
                showRationale = true
                camera.launchPermissionRequest {
                    showRationale = false // hide after system dialog returns
                }
            }

            camera.status.isPermanentlyDenied -> {
                showDeniedGuide = true
            }
        }
    }) {
        Text("Open Camera")
    }
}
```

---

## Multiple Permissions Example

```kotlin
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MediaPermissionsExample() {
    var showRationale by remember { mutableStateOf(false) }
    var showDeniedGuide by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val permissions = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    )

    RationaleBanner(
        visible = showRationale,
        title = "Camera & Microphone required",
        message = "We need both permissions to record video."
    )

    DeniedGuideDialog(
        visible = showDeniedGuide,
        onDismiss = { showDeniedGuide = false },
        onConfirm = { context.openAppSettings() }
    )

    Button(onClick = {
        when {
            permissions.allPermissionsGranted -> {
                startRecording()
            }

            permissions.hasRequestablePermissions -> {
                showRationale = true
                permissions.launchMultiplePermissionRequest {
                    showRationale = false
                }
            }

            permissions.hasPermanentlyDeniedPermissions -> {
                showDeniedGuide = true
            }
        }
    }) {
        Text("Start Recording")
    }
}
```

---

## License

This project is based on the original **Accompanist Permissions** library.

```
Copyright 2020 The Android Open Source Project
Modifications Copyright 2025 Sunny Wen
```

Licensed under the Apache License, Version 2.0.  
See the `LICENSE` file for details.

---
