package me.vvr3ddy.wolflauncher.domain

import android.graphics.drawable.Drawable

data class AppShortcut(
    val id: String,
    val label: String,
    val icon: Drawable?,
    val rank: Int
)
