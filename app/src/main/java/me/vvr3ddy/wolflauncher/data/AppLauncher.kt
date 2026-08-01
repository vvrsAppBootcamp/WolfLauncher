package me.vvr3ddy.wolflauncher.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import me.vvr3ddy.wolflauncher.domain.AppCategory
import me.vvr3ddy.wolflauncher.domain.LauncherApp

interface AppLauncher {
    fun launch(app: LauncherApp)
}

class AndroidAppLauncher(
    context: Context
) : AppLauncher {

    private val launcherApps =
        context.getSystemService(LauncherApps::class.java)

    override fun launch(app: LauncherApp) {
        launcherApps.startMainActivity(
            app.componentName,
            app.user,
            null,
            null
        )
    }
}

class AppCategoryClassifier {

    fun classify(app: LauncherApp): AppCategory {
        return when (app.systemCategory) {
            ApplicationInfo.CATEGORY_GAME ->
                AppCategory.GAMES

            ApplicationInfo.CATEGORY_AUDIO ->
                AppCategory.MUSIC

            ApplicationInfo.CATEGORY_VIDEO ->
                AppCategory.ENTERTAINMENT

            ApplicationInfo.CATEGORY_IMAGE ->
                AppCategory.PHOTOGRAPHY

            ApplicationInfo.CATEGORY_SOCIAL ->
                AppCategory.SOCIAL

            ApplicationInfo.CATEGORY_NEWS ->
                AppCategory.NEWS

            ApplicationInfo.CATEGORY_MAPS ->
                AppCategory.NAVIGATION

            ApplicationInfo.CATEGORY_PRODUCTIVITY ->
                AppCategory.PRODUCTIVITY

            else ->
                classifyFallback(app)
        }
    }

    private fun classifyFallback(
        app: LauncherApp
    ): AppCategory {
        return AppCategory.OTHER
    }
}