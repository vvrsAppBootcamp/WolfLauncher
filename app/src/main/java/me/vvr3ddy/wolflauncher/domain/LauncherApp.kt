package me.vvr3ddy.wolflauncher.domain

import android.content.ComponentName
import android.os.UserHandle

data class LauncherApp(
    val label: String,
    val packageName: String,
    val componentName: ComponentName,
    val user: UserHandle
)