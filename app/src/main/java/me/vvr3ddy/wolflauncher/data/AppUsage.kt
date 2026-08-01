package me.vvr3ddy.wolflauncher.data

data class AppUsage(
    val packageName: String,
    val lastTimeUsed: Long
)

interface UsageRepository {
    fun hasUsageAccess(): Boolean

    suspend fun getRecentlyUsedApps(
        sinceMillis: Long
    ): List<AppUsage>
}