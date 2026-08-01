package me.vvr3ddy.wolflauncher.data

import android.content.Context
import android.content.pm.LauncherApps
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