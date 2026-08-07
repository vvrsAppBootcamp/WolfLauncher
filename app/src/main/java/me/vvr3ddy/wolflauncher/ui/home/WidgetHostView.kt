package me.vvr3ddy.wolflauncher.ui.home

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun WidgetHostView(
    appWidgetId: Int,
    appWidgetManager: AppWidgetManager,
    host: AppWidgetHost,
    widthDp: Int,
    heightDp: Int,
    modifier: Modifier = Modifier
) {
    val widgetInfo = appWidgetManager.getAppWidgetInfo(appWidgetId) ?: return

    AndroidView(
        factory = { context ->
            host.createView(context, appWidgetId, widgetInfo).apply {
                setAppWidget(appWidgetId, widgetInfo)
            }
        },
        modifier = modifier,
        update = { view ->
            val options = Bundle().apply {
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
            }
            view.updateAppWidgetOptions(options)
        }
    )
}
