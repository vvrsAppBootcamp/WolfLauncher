package me.vvr3ddy.wolflauncher.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Context

class WidgetHostManager(private val context: Context) {
    companion object {
        const val HOST_ID = 1001
    }

    private val appWidgetHost = AppWidgetHost(context, HOST_ID)
    private val appWidgetManager = AppWidgetManager.getInstance(context)

    fun startListening() {
        appWidgetHost.startListening()
    }

    fun stopListening() {
        appWidgetHost.stopListening()
    }

    fun allocateWidgetId(): Int {
        return appWidgetHost.allocateAppWidgetId()
    }

    fun deleteWidgetId(appWidgetId: Int) {
        appWidgetHost.deleteAppWidgetId(appWidgetId)
    }

    fun getAppWidgetHost(): AppWidgetHost = appWidgetHost
    fun getAppWidgetManager(): AppWidgetManager = appWidgetManager
}
