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
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

class LauncherViewModel(
    private val appRepository: AppRepository,
    private val categoryClassifier: AppCategoryClassifier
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
    }

    init {
        loadApps()
    }

    private fun loadApps() {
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

                val recentlyInstalledApps = apps
                    .filter { app ->
                        now - app.firstInstallTime <= RECENT_INSTALL_WINDOW_MS
                    }
                    .sortedByDescending { it.firstInstallTime }

                Triple(
                    apps,
                    categoryGroups,
                    recentlyInstalledApps
                )

            }.onSuccess { (apps, categoryGroups, recentlyInstalledApps) ->
                _uiState.update {
                    it.copy(
                        apps = apps,
                        categoryGroups = categoryGroups,
                        recentlyInstalled = recentlyInstalledApps,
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