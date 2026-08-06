package me.vvr3ddy.wolflauncher.ui.library

import me.vvr3ddy.wolflauncher.domain.AppCategory
import me.vvr3ddy.wolflauncher.domain.LauncherApp

data class AppCategoryGroup(
    val category: AppCategory,
    val apps: List<LauncherApp>,
)