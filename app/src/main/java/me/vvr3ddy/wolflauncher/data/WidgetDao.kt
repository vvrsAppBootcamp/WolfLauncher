package me.vvr3ddy.wolflauncher.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import me.vvr3ddy.wolflauncher.domain.HomeWidget

@Dao
interface WidgetDao {
    @Query("SELECT * FROM widgets")
    fun getAllWidgets(): Flow<List<HomeWidget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidget(widget: HomeWidget): Long

    @Update
    suspend fun updateWidget(widget: HomeWidget)

    @Delete
    suspend fun deleteWidget(widget: HomeWidget)
}
