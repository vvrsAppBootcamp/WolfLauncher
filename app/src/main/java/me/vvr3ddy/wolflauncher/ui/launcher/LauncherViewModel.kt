package me.vvr3ddy.wolflauncher.ui.launcher

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.data.AppRepository
import me.vvr3ddy.wolflauncher.data.SettingsRepository
import me.vvr3ddy.wolflauncher.data.UsageRepository
import me.vvr3ddy.wolflauncher.data.WidgetHostManager
import me.vvr3ddy.wolflauncher.data.WidgetRepository
import me.vvr3ddy.wolflauncher.domain.HomeWidget
import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

sealed class LauncherUiEvent {
    data class ShowToast(val message: String) : LauncherUiEvent()
    object ScrollToHome : LauncherUiEvent()
}

class LauncherViewModel(
    private val appRepository: AppRepository,
    private val categoryClassifier: AppCategoryClassifier,
    private val usageRepository: UsageRepository,
    private val settingsRepository: SettingsRepository,
    private val widgetRepository: WidgetRepository,
    val widgetHostManager: WidgetHostManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LauncherUiState()
    )

    val uiState: StateFlow<LauncherUiState> =
        _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<LauncherUiEvent>()
    val uiEvents: SharedFlow<LauncherUiEvent> = _uiEvents.asSharedFlow()

    private companion object {
        // Apps Installed in the last 14 days count as recently installed
        const val RECENT_INSTALL_WINDOW_MS =
            14L * 24 * 60 * 60 * 1000

        // Apps used in the last 24 hours for queryEvents reliability
        const val RECENT_USAGE_WINDOW_MS =
            24L * 60 * 60 * 1000
    }

    init {
        loadApps()
        observeSettings()
        observeWidgets()
    }

    private fun observeWidgets() {
        viewModelScope.launch {
            widgetRepository.getAllWidgets().collect { widgets ->
                _uiState.update { it.copy(widgets = widgets) }
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.dockStyle.collect { style ->
                _uiState.update { it.copy(dockStyle = style) }
            }
        }
    }

    fun loadApps() {
        Log.i("WolfVM", "loadApps() called")
        viewModelScope.launch {
            runCatching {
                val launcherPackage = usageRepository.getLauncherPackageName()
                val allApps = appRepository.getInstalledApps()
                
                val apps = allApps
                    .filterNot { it.packageName == launcherPackage }
                    .sortedBy { app ->
                        app.label.lowercase()
                    }
                
                Log.d("WolfVM", "Total installed apps: ${allApps.size}, shown: ${apps.size}")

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
                        !app.isSystemApp && (now - app.firstInstallTime <= RECENT_INSTALL_WINDOW_MS)
                    }
                    .sortedByDescending { it.firstInstallTime }

                val hasUsageAccess = usageRepository.hasUsageAccess()

                val recentlyUsed = if (hasUsageAccess) {
                    val usage = usageRepository.getRecentlyUsedApps(
                        sinceMillis = now - RECENT_USAGE_WINDOW_MS
                    )

                    val appsByPackage = apps.groupBy { it.packageName }

                    val matched = usage.flatMap { appUsage ->
                        appsByPackage[appUsage.packageName].orEmpty()
                    }.take(8)

                    Log.i("WolfVM", "Matched ${matched.size} recently used apps")
                    matched
                } else {
                    Log.i("WolfVM", "No usage access, showing prompt")
                    emptyList()
                }

                val dockApps = findDefaultDockApps(apps)

                _uiState.update {
                    it.copy(
                        apps = apps,
                        categoryGroups = categoryGroups,
                        filteredCategoryGroups = categoryGroups,
                        recentlyInstalled = recentlyInstalled,
                        recentlyUsed = recentlyUsed,
                        dockApps = dockApps,
                        hasUsageAccess = hasUsageAccess,
                        isLoading = false,
                        error = null
                    )
                }
            }.onFailure { throwable ->
                Log.e("WolfVM", "Error loading apps", throwable)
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

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            val filtered = if (query.isBlank()) {
                state.categoryGroups
            } else {
                state.categoryGroups.mapNotNull { group ->
                    val filteredApps = group.apps.filter { app ->
                        app.label.contains(query, ignoreCase = true)
                    }
                    if (filteredApps.isNotEmpty()) {
                        group.copy(apps = filteredApps)
                    } else {
                        null
                    }
                }
            }
            state.copy(
                searchQuery = query,
                filteredCategoryGroups = filtered
            )
        }
    }

    fun onAppLaunched(app: LauncherApp) {
        _uiState.update { it.copy(currentlyOpenApp = app) }
        viewModelScope.launch {
            _uiEvents.emit(LauncherUiEvent.ScrollToHome)
        }
    }

    fun onReturnedHome() {
        _uiState.update { state ->
            val app = state.currentlyOpenApp
            if (app != null) {
                // At most 2 such apps, last minimized and last second minimized.
                // Filter out apps already in the dock.
                val newList = (listOf(app) + state.minimizedApps)
                    .filterNot { minimized -> state.dockApps.any { it.packageName == minimized.packageName } }
                    .distinctBy { it.packageName }
                    .take(2)
                state.copy(
                    minimizedApps = newList,
                    currentlyOpenApp = null
                )
            } else {
                state
            }
        }
    }

    private fun findDefaultDockApps(allApps: List<LauncherApp>): List<LauncherApp> {
        val result = mutableListOf<LauncherApp>()
        
        // Dialer
        allApps.find { it.packageName.contains("dialer", true) || it.packageName.contains("phone", true) }?.let { result.add(it) }
        
        // Messages
        allApps.find { it.packageName.contains("messaging", true) || it.packageName.contains("mms", true) || it.packageName.contains("sms", true) }?.let { result.add(it) }
        
        // Contacts
        allApps.find { it.packageName.contains("contacts", true) }?.let { result.add(it) }
        
        // Camera
        allApps.find { it.packageName.contains("camera", true) }?.let { result.add(it) }
        
        return result.take(4)
    }


    fun addWidget(appWidgetId: Int, cellX: Int, cellY: Int, spanX: Int, spanY: Int, pageIndex: Int = 0) {
        viewModelScope.launch {
            val isOccupied = _uiState.value.widgets.any { 
                it.pageIndex == pageIndex && 
                it.cellX < cellX + spanX && it.cellX + it.spanX > cellX &&
                it.cellY < cellY + spanY && it.cellY + it.spanY > cellY
            }
            
            if (isOccupied) {
                _uiEvents.emit(LauncherUiEvent.ShowToast("Not enough space to add widget"))
                widgetHostManager.deleteWidgetId(appWidgetId)
                return@launch
            }

            val widget = HomeWidget(
                appWidgetId = appWidgetId,
                cellX = cellX,
                cellY = cellY,
                spanX = spanX,
                spanY = spanY,
                pageIndex = pageIndex
            )
            widgetRepository.addWidget(widget)
        }
    }

    fun updateWidget(widget: HomeWidget) {
        viewModelScope.launch {
            val isOccupied = _uiState.value.widgets.any { 
                it.id != widget.id &&
                it.pageIndex == widget.pageIndex && 
                it.cellX < widget.cellX + widget.spanX && it.cellX + it.spanX > widget.cellX &&
                it.cellY < widget.cellY + widget.spanY && it.cellY + it.spanY > widget.cellY
            }
            
            if (!isOccupied) {
                widgetRepository.updateWidget(widget)
            }
        }
    }

    fun clearMinimizedApps() {
        _uiState.update { it.copy(minimizedApps = emptyList(), currentlyOpenApp = null) }
    }

    fun removeWidget(widget: HomeWidget) {
        viewModelScope.launch {
            widgetRepository.deleteWidget(widget)
            widgetHostManager.deleteWidgetId(widget.appWidgetId)
        }
    }

    fun requestScrollToHome() {
        viewModelScope.launch {
            _uiEvents.emit(LauncherUiEvent.ScrollToHome)
        }
    }
}
