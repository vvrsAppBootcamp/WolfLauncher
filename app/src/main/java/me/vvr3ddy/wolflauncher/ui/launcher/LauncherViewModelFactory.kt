package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.data.AppRepository
import me.vvr3ddy.wolflauncher.data.SettingsRepository
import me.vvr3ddy.wolflauncher.data.UsageRepository

class LauncherViewModelFactory(
    private val appRepository: AppRepository,
    private val categoryClassifier: AppCategoryClassifier,
    private val usageRepository: UsageRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return LauncherViewModel(
            appRepository = appRepository,
            categoryClassifier = categoryClassifier,
            usageRepository = usageRepository,
            settingsRepository = settingsRepository
        ) as T
    }
}
