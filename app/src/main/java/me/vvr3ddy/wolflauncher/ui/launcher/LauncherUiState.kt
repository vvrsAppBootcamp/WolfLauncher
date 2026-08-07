package me.vvr3ddy.wolflauncher.ui.launcher

import me.vvr3ddy.wolflauncher.domain.DockStyle
import me.vvr3ddy.wolflauncher.domain.HomeWidget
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

    val dockApps: List<LauncherApp> = emptyList(),
    val minimizedApps: List<LauncherApp> = emptyList(),
    val currentlyOpenApp: LauncherApp? = null,
    val dockStyle: DockStyle = DockStyle.COMPACT,

    val widgets: List<HomeWidget> = emptyList(),

    val isLoading: Boolean = true,
    val error: String? = null
)
