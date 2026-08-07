package me.vvr3ddy.wolflauncher.domain

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "widgets")
data class HomeWidget(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val appWidgetId: Int,
    val cellX: Int,
    val cellY: Int,
    val spanX: Int,
    val spanY: Int,
    val pageIndex: Int = 0
)
