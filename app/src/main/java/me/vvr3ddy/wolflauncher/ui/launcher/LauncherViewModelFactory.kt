package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import me.vvr3ddy.wolflauncher.data.AppCategoryClassifier
import me.vvr3ddy.wolflauncher.data.AppRepository

class LauncherViewModelFactory(
    private val appRepository: AppRepository,
    private val categoryClassifier: AppCategoryClassifier
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return LauncherViewModel(
            appRepository = appRepository,
            categoryClassifier = categoryClassifier
        ) as T
    }
}