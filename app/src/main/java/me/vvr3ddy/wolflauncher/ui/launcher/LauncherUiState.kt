package me.vvr3ddy.wolflauncher.ui.launcher

import me.vvr3ddy.wolflauncher.domain.LauncherApp

data class LauncherUiState(
    val apps: List<LauncherApp> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)
