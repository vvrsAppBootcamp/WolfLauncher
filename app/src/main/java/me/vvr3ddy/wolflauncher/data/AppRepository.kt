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

    override suspend fun getInstalledApps(): List<LauncherApp> =
        withContext(Dispatchers.IO) {

            launcherApps.profiles.flatMap { user ->

                val activities =
                    launcherApps.getActivityList(
                        null,
                        user
                    )


                activities.map { activityInfo ->
                    LauncherApp(
                        label = activityInfo.label.toString(),
                        packageName = activityInfo.applicationInfo.packageName,
                        componentName = activityInfo.componentName,
                        user = user,
                        systemCategory = activityInfo.applicationInfo.category
                    )
                }
            }
        }
}