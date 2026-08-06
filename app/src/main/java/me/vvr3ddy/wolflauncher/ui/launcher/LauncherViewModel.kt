package me.vvr3ddy.wolflauncher.ui.launcher

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.data.AppRepository
import me.vvr3ddy.wolflauncher.data.SettingsRepository
import me.vvr3ddy.wolflauncher.data.UsageRepository
import me.vvr3ddy.wolflauncher.domain.DockStyle
import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

class LauncherViewModel(
    private val appRepository: AppRepository,
    private val categoryClassifier: AppCategoryClassifier,
    private val usageRepository: UsageRepository,
    private val settingsRepository: SettingsRepository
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

        // Apps used in the last 24 hours for queryEvents reliability
        const val RECENT_USAGE_WINDOW_MS =
            24L * 60 * 60 * 1000
    }

    init {
        loadApps()
        observeSettings()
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

    fun cycleDockStyle() {
        viewModelScope.launch {
            val current = _uiState.value.dockStyle
            val styles = DockStyle.values()
            val next = styles[(current.ordinal + 1) % styles.size]
            settingsRepository.setDockStyle(next)
        }
    }
}
