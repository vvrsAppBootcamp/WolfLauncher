package me.vvr3ddy.wolflauncher.domain

import android.content.ComponentName
import android.os.UserHandle

data class LauncherApp(
    val label: String,
    val packageName: String,
    val componentName: ComponentName,
    val user: UserHandle,
    var systemCategory: Int,
)

enum class AppCategory {
    SOCIAL,
    PRODUCTIVITY,
    ENTERTAINMENT,
    MUSIC,
    PHOTOGRAPHY,
    NEWS,
    NAVIGATION,
    FINANCE,
    SHOPPING,
    HEALTH,
    EDUCATION,
    GAMES,
    UTILITIES,
    OTHER
}