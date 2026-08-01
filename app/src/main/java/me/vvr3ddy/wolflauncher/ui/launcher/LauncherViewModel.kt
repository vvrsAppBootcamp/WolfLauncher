package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.vvr3ddy.wolflauncher.data.AppRepository

class LauncherViewModel(
    private val appRepository: AppRepository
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
                appRepository.getInstalledApps()
                    .sortedBy { app ->
                        app.label.lowercase()
                    }
            }.onSuccess { apps ->
                _uiState.update {
                    it.copy(
                        apps = apps,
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