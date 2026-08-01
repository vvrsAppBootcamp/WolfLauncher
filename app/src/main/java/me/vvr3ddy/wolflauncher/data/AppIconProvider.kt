package me.vvr3ddy.wolflauncher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import me.vvr3ddy.wolflauncher.domain.LauncherApp

interface AppIconProvider {
    fun getIcon(app: LauncherApp): Drawable
}

class AndroidAppIconProvider(
    context: Context
) : AppIconProvider {

    private val launcherApps =
        context.getSystemService(LauncherApps::class.java)

    override fun getIcon(
        app: LauncherApp
    ): Drawable {

        val activityInfo =
            launcherApps.resolveActivity(
                android.content.Intent()
                    .setComponent(app.componentName),
                app.user
            )

        return requireNotNull(activityInfo).getIcon(0)
    }
}