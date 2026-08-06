package me.vvr3ddy.wolflauncher.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidUsageRepository(
    private val context: Context
) : UsageRepository {

    private val usageStatsManager =
        context.getSystemService(UsageStatsManager::class.java)

    override fun hasUsageAccess(): Boolean {
        val appOpsManager =
            context.getSystemService(AppOpsManager::class.java) ?: return false

        val mode = appOpsManager.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )

        val granted = mode == AppOpsManager.MODE_ALLOWED
        Log.i("WolfUsage", "Access check: $granted (mode $mode)")
        return granted
    }

    override fun getLauncherPackageName(): String {
        return context.packageName
    }

    override suspend fun getRecentlyUsedApps(
        sinceMillis: Long
    ): List<AppUsage> =
        withContext(Dispatchers.IO) {
            if (!hasUsageAccess()) return@withContext emptyList()
            val manager = usageStatsManager ?: return@withContext emptyList()
            val now = System.currentTimeMillis()
            val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000)

            val lastUsageMap = mutableMapOf<String, Long>()

            // 1. Try granular events first (Last 24h)
            val events = manager.queryEvents(sinceMillis, now)
            if (events != null) {
                val event = UsageEvents.Event()
                while (events.hasNextEvent()) {
                    events.getNextEvent(event)
                    if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED || 
                        @Suppress("DEPRECATION") (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND)) {
                        lastUsageMap[event.packageName] = maxOf(lastUsageMap[event.packageName] ?: 0L, event.timeStamp)
                    }
                }
            }
            Log.d("WolfUsage", "Events pass: ${lastUsageMap.size} apps")

            // 2. If empty, try multiple intervals with a 30-day window
            if (lastUsageMap.isEmpty()) {
                val intervals = intArrayOf(
                    UsageStatsManager.INTERVAL_DAILY,
                    UsageStatsManager.INTERVAL_WEEKLY,
                    UsageStatsManager.INTERVAL_MONTHLY
                )
                for (interval in intervals) {
                    val stats = manager.queryUsageStats(interval, thirtyDaysAgo, now)
                    if (!stats.isNullOrEmpty()) {
                        stats.forEach { stat ->
                            if (stat.lastTimeUsed > 0) {
                                lastUsageMap[stat.packageName] = maxOf(lastUsageMap[stat.packageName] ?: 0L, stat.lastTimeUsed)
                            }
                        }
                        Log.d("WolfUsage", "Stats pass (interval $interval): ${lastUsageMap.size} apps")
                        if (lastUsageMap.isNotEmpty()) break
                    }
                }
            }

            // 3. Last ditch effort: Aggregate search
            if (lastUsageMap.isEmpty()) {
                manager.queryAndAggregateUsageStats(thirtyDaysAgo, now).forEach { (pkg, stat) ->
                    if (stat.lastTimeUsed > 0) {
                        lastUsageMap[pkg] = maxOf(lastUsageMap[pkg] ?: 0L, stat.lastTimeUsed)
                    }
                }
                Log.d("WolfUsage", "Aggregate pass: ${lastUsageMap.size} apps")
            }

            lastUsageMap.map { AppUsage(it.key, it.value) }
                .sortedByDescending { it.lastTimeUsed }
        }
}
