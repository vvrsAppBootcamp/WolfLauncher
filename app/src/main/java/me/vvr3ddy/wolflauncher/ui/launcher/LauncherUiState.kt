package me.vvr3ddy.wolflauncher.ui.launcher

import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

data class LauncherUiState(
    val apps: List<LauncherApp> = emptyList(),
    val categoryGroups: List<AppCategoryGroup> = emptyList(),
    val recentlyInstalled: List<LauncherApp> = emptyList(),
    val recentlyUsed: List<LauncherApp> = emptyList(),

    val hasUsageAccess: Boolean = false,

    val searchQuery: String = "",
    val filteredCategoryGroups: List<AppCategoryGroup> = emptyList(),

    val isLoading: Boolean = true,
    val error: String? = null
)