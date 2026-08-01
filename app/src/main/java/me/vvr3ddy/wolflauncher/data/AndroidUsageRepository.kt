package me.vvr3ddy.wolflauncher.data

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidUsageRepository(
    private val context: Context
) : UsageRepository {

    private val usageStatsManager =
        context.getSystemService(
            UsageStatsManager::class.java
        )

    override fun hasUsageAccess(): Boolean {
        val appOpsManager =
            context.getSystemService(
                AppOpsManager::class.java
            )

        val mode = appOpsManager.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )

        return mode == AppOpsManager.MODE_ALLOWED
    }

    override suspend fun getRecentlyUsedApps(
        sinceMillis: Long
    ): List<AppUsage> =
        withContext(Dispatchers.IO) {

            if (!hasUsageAccess()) {
                return@withContext emptyList()
            }

            val now =
                System.currentTimeMillis()

            usageStatsManager
                .queryAndAggregateUsageStats(
                    sinceMillis,
                    now
                )
                .values
                .filter {
                    it.lastTimeUsed > 0L
                }
                .sortedByDescending {
                    it.lastTimeUsed
                }
                .map {
                    AppUsage(
                        packageName = it.packageName,
                        lastTimeUsed = it.lastTimeUsed
                    )
                }
        }
}