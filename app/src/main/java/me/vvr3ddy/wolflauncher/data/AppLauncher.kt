package me.vvr3ddy.wolflauncher.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import me.vvr3ddy.wolflauncher.domain.AppCategory
import me.vvr3ddy.wolflauncher.domain.AppShortcut
import me.vvr3ddy.wolflauncher.domain.LauncherApp

interface AppLauncher {
    fun launch(app: LauncherApp)
    fun openAppInfo(app: LauncherApp)
    fun uninstallApp(app: LauncherApp)
    fun getShortcuts(app: LauncherApp): List<AppShortcut>
    fun launchShortcut(app: LauncherApp, shortcutId: String)
    fun launchSearch(): Boolean
    fun configureWidget(appWidgetId: Int)
    fun openNotifications()
    fun getWidgetsForApp(packageName: String): List<android.appwidget.AppWidgetProviderInfo>
}

class AndroidAppLauncher(
    private val context: Context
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

    override fun openAppInfo(app: LauncherApp) {
        launcherApps.startAppDetailsActivity(
            app.componentName,
            app.user,
            null,
            null
        )
    }

    override fun uninstallApp(app: LauncherApp) {
        // Direct uninstall intent for launcher behavior
        val uninstallIntent = android.content.Intent(android.content.Intent.ACTION_DELETE).apply {
            data = android.net.Uri.parse("package:${app.packageName}")
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(uninstallIntent)
    }

    override fun getShortcuts(app: LauncherApp): List<AppShortcut> {
        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(app.packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
            )
        }

        return try {
            launcherApps.getShortcuts(query, app.user)?.map { shortcut ->
                AppShortcut(
                    id = shortcut.id,
                    label = (shortcut.shortLabel ?: shortcut.longLabel ?: "").toString(),
                    icon = launcherApps.getShortcutIconDrawable(shortcut, context.resources.displayMetrics.densityDpi),
                    rank = shortcut.rank
                )
            }?.sortedBy { it.rank } ?: emptyList()
        } catch (e: SecurityException) {
            // Launcher might not have permission if not set as default
            emptyList()
        }
    }

    override fun launchShortcut(app: LauncherApp, shortcutId: String) {
        launcherApps.startShortcut(app.packageName, shortcutId, null, null, app.user)
    }

    override fun launchSearch(): Boolean {
        val intent = android.content.Intent(android.content.Intent.ACTION_WEB_SEARCH).apply {
            setPackage("com.google.android.googlequicksearchbox")
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    override fun configureWidget(appWidgetId: Int) {
        // This is now handled by LauncherActivity via startAppWidgetConfigureActivityForResult
    }

    override fun openNotifications() {
        try {
            val service = context.getSystemService("statusbar")
            val statusbarManager = Class.forName("android.app.StatusBarManager")
            val expand = statusbarManager.getMethod("expandNotificationsPanel")
            expand.invoke(service)
        } catch (e: Exception) {
            // Fallback for devices where reflection might fail or permission is missing
        }
    }

    override fun getWidgetsForApp(packageName: String): List<android.appwidget.AppWidgetProviderInfo> {
        val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)
        return appWidgetManager.installedProviders.filter { it.provider.packageName == packageName }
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