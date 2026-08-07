package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.data.AppRepository
import me.vvr3ddy.wolflauncher.data.SettingsRepository
import me.vvr3ddy.wolflauncher.data.UsageRepository
import me.vvr3ddy.wolflauncher.data.WidgetHostManager
import me.vvr3ddy.wolflauncher.data.WidgetRepository

class LauncherViewModelFactory(
    private val appRepository: AppRepository,
    private val categoryClassifier: AppCategoryClassifier,
    private val usageRepository: UsageRepository,
    private val settingsRepository: SettingsRepository,
    private val widgetRepository: WidgetRepository,
    private val widgetHostManager: WidgetHostManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return LauncherViewModel(
            appRepository = appRepository,
            categoryClassifier = categoryClassifier,
            usageRepository = usageRepository,
            settingsRepository = settingsRepository,
            widgetRepository = widgetRepository,
            widgetHostManager = widgetHostManager
        ) as T
    }
}
