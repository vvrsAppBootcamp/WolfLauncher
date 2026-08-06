package me.vvr3ddy.wolflauncher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.vvr3ddy.wolflauncher.domain.LauncherApp

interface AppRepository {

    suspend fun getInstalledApps(): List<LauncherApp>
}

class AndroidAppRepository(
    context: Context
) : AppRepository {

    private val launcherApps: LauncherApps =
        context.getSystemService(LauncherApps::class.java)

    private val packageManager =
        context.packageManager

    override suspend fun getInstalledApps(): List<LauncherApp> =
        withContext(Dispatchers.IO) {
            launcherApps.profiles.flatMap { user ->

                launcherApps
                    .getActivityList(null, user)
                    .map { activityInfo ->

                        val packageName =
                            activityInfo.applicationInfo.packageName

                        val packageInfo =
                            packageManager.getPackageInfo(
                                packageName,
                                0
                            )

                        val isSystemApp =
                            (activityInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0

                        LauncherApp(
                            label = activityInfo.label.toString(),
                            packageName = packageName,
                            componentName = activityInfo.componentName,
                            user = user,
                            systemCategory =
                                activityInfo.applicationInfo.category,
                            firstInstallTime =
                                packageInfo.firstInstallTime,
                            isSystemApp = isSystemApp
                        )
                    }
            }
        }
}