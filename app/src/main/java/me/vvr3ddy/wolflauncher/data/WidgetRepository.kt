package me.vvr3ddy.wolflauncher.data

import kotlinx.coroutines.flow.Flow
import me.vvr3ddy.wolflauncher.domain.HomeWidget

interface WidgetRepository {
    fun getAllWidgets(): Flow<List<HomeWidget>>
    suspend fun addWidget(widget: HomeWidget): Long
    suspend fun updateWidget(widget: HomeWidget)
    suspend fun deleteWidget(widget: HomeWidget)
}

class AndroidWidgetRepository(private val widgetDao: WidgetDao) : WidgetRepository {
    override fun getAllWidgets(): Flow<List<HomeWidget>> = widgetDao.getAllWidgets()
    override suspend fun addWidget(widget: HomeWidget): Long = widgetDao.insertWidget(widget)
    override suspend fun updateWidget(widget: HomeWidget) = widgetDao.updateWidget(widget)
    override suspend fun deleteWidget(widget: HomeWidget) = widgetDao.deleteWidget(widget)
}
