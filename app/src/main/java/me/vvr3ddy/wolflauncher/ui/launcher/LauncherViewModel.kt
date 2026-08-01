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

                apps to categoryGroups

            }.onSuccess { (apps, categoryGroups) ->
                _uiState.update {
                    it.copy(
                        apps = apps,
                        categoryGroups = categoryGroups,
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