package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.data.AppRepository
import me.vvr3ddy.wolflauncher.data.UsageRepository
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

class LauncherViewModel(
    private val appRepository: AppRepository,
    private val categoryClassifier: AppCategoryClassifier,
    private val usageRepository: UsageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LauncherUiState()
    )

    val uiState: StateFlow<LauncherUiState> =
        _uiState.asStateFlow()

    private companion object {
        // Apps Installed in the last 14 days count as recently installed
        const val RECENT_INSTALL_WINDOW_MS =
            14L * 24 * 60 * 60 * 1000

        // Apps used in the last half of day -
        // we could update this to more dynamic time of day approach
        const val RECENT_USAGE_WINDOW_MS =
            0.5 * 24 * 60 * 60 * 1000
    }

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            runCatching {
                val apps = appRepository.getInstalledApps()
                    .sortedBy { app ->
                        app.label.lowercase()
                    }
                val categoryGroups = apps
                    .groupBy { app ->
                        categoryClassifier.classify(app)
                    }
                    .map { (category, apps) ->
                        AppCategoryGroup(
                            category = category,
                            apps = apps
                        )
                    }
                    .sortedBy { group ->
                        group.category.name
                    }
                val now = System.currentTimeMillis()

                val recentlyInstalled = apps
                    .filter { app ->
                        now - app.firstInstallTime <= RECENT_INSTALL_WINDOW_MS
                    }
                    .sortedByDescending { it.firstInstallTime }

                val hasUsageAccess = usageRepository.hasUsageAccess()

                val recentlyUsed = if (hasUsageAccess) {
                    val usage = usageRepository.getRecentlyUsedApps(
                        sinceMillis = now - RECENT_USAGE_WINDOW_MS.toLong()
                    )

                    val appsByPackage = apps.groupBy { it.packageName }

                    usage.flatMap { appUsage ->
                        appsByPackage[appUsage.packageName].orEmpty()
                    }.filterNot {
                        it.packageName == "me.vvr3ddy.wolflauncher"
                    }.take(8)
                } else {
                    emptyList()
                }

                _uiState.update {
                    it.copy(
                        apps = apps,
                        categoryGroups = categoryGroups,
                        recentlyInstalled = recentlyInstalled,
                        recentlyUsed = recentlyUsed,
                        hasUsageAccess = hasUsageAccess,
                        isLoading = false,
                        error = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message
                            ?: "Unable to load apps"
                    )
                }
            }
        }
    }
}