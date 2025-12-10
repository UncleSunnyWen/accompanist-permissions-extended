# 📘 accompanist-permissions-extended（中文说明）

[🇺🇸 English](README.md) | 🇨🇳 中文说明  
[![](https://jitpack.io/v/UncleSunnyWen/accompanist-permissions-extended.svg)](https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended)

---

## ✨ 简介

`accompanist-permissions-extended` 是对官方[**Accompanist Permissions**](https://google.github.io/accompanist/permissions/) 的增强版，  
提供更清晰、更可控的 Jetpack Compose 权限处理流程。

本库专注于：

- ✔ 权限状态管理
    
- ✔ 权限请求逻辑封装
    
- ✔ 多权限处理
    
- ✔ 区分「可再次请求」与「永久拒绝」
    

📌 **本库不包含 UI 组件。**  
示例中的 `RationaleBanner` 和 `DeniedGuideDialog` 来自单独的仓库：

👉 UI 组件仓库（需要复制到你的项目）：  
[https://github.com/UncleSunnyWen/permissions-ui](https://github.com/UncleSunnyWen/permissions-ui)

---

## 🚀 安装

### 1. 在 `settings.gradle` 添加 JitPack

```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

### 2. 添加依赖

```gradle
dependencies {
    // 权限逻辑（本库）
    implementation("com.github.UncleSunnyWen:accompanist-permissions-extended:<version>")

    // UI 组件（需从仓库复制）
    // https://github.com/UncleSunnyWen/permissions-ui
}
```

🔍 最新版本：  
[https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended](https://jitpack.io/#UncleSunnyWen/accompanist-permissions-extended)

---

## 🧭 推荐的权限交互流程

本库负责逻辑部分；UI 请结合以下流程使用：

### 🟦 1. RationaleBanner（说明提示）

用于在权限请求前向用户展示原因说明。  
当系统权限对话框结束后可主动隐藏。

### 🟥 2. DeniedGuideDialog（引导前往设置）

当权限被永久拒绝（无法再次弹出系统权限对话框）时显示：

- 说明权限必要性
    
- 用户点击“确认”后跳转系统设置页面
    

---

# 📸 示例一：相机权限（单权限）

```kotlin
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermissionExample() {
    // 控制 UI 组件显隐
    var showRationale by remember { mutableStateOf(false) }
    var showDeniedGuide by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // 单权限状态管理
    val camera = rememberPermissionState(Manifest.permission.CAMERA)

    // 说明提示（从 UI 仓库复制）
    RationaleBanner(
        visible = showRationale,
        title = "需要相机权限",
        message = "拍摄照片需要相机权限。"
    )

    // 永久拒绝后的引导弹窗
    DeniedGuideDialog(
        visible = showDeniedGuide,
        onDismiss = { showDeniedGuide = false },
        onConfirm = { context.openAppSettings() } // 跳转系统设置
    )

    Button(onClick = {
        when {
            camera.status.isGranted -> {
                openCamera() // 已授权
            }

            camera.status.isRequestable -> {
                // 可请求权限（包括第一次请求）
                showRationale = true
                camera.launchPermissionRequest {
                    showRationale = false // 系统对话框关闭后隐藏提示
                }
            }

            camera.status.isPermanentlyDenied -> {
                showDeniedGuide = true // 永久拒绝 -> 引导前往设置
            }
        }
    }) {
        Text("打开相机")
    }
}
```

---

# 🎤 示例二：相机 + 麦克风（多权限）

```kotlin
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MediaPermissionsExample() {
    var showRationale by remember { mutableStateOf(false) }
    var showDeniedGuide by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // 多权限状态管理
    val permissions = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    )

    RationaleBanner(
        visible = showRationale,
        title = "需要相机与麦克风权限",
        message = "录制视频需要相机与麦克风权限。"
    )

    DeniedGuideDialog(
        visible = showDeniedGuide,
        onDismiss = { showDeniedGuide = false },
        onConfirm = { context.openAppSettings() } // 跳转系统设置
    )

    Button(onClick = {
        when {
            permissions.allPermissionsGranted -> {
                startRecording() // 已全部授权
            }

            permissions.hasRequestablePermissions -> {
                // 存在可以再次请求的权限
                showRationale = true
                permissions.launchMultiplePermissionRequest {
                    showRationale = false
                }
            }

            permissions.hasPermanentlyDeniedPermissions -> {
                showDeniedGuide = true // 存在永久拒绝的权限
            }
        }
    }) {
        Text("开始录制")
    }
}
```

---

## 📄 License

本项目基于官方 **Accompanist Permissions** 进行扩展与修改：

```
Copyright 2020 The Android Open Source Project
Modifications Copyright 2025 Sunny Wen
```

遵循 Apache License 2.0。  
详情请见 `LICENSE` 文件。