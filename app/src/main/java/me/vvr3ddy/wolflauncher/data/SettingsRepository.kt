package me.vvr3ddy.wolflauncher.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.vvr3ddy.wolflauncher.domain.DockStyle

private val Context.dataStore by preferencesDataStore(name = "settings")

interface SettingsRepository {
    val dockStyle: Flow<DockStyle>
    suspend fun setDockStyle(style: DockStyle)
}

class AndroidSettingsRepository(private val context: Context) : SettingsRepository {

    private object Keys {
        val DOCK_STYLE = stringPreferencesKey("dock_style")
    }

    override val dockStyle: Flow<DockStyle> = context.dataStore.data.map { preferences ->
        val styleName = preferences[Keys.DOCK_STYLE] ?: DockStyle.CENTERED.name
        try {
            DockStyle.valueOf(styleName)
        } catch (e: Exception) {
            DockStyle.CENTERED
        }
    }

    override suspend fun setDockStyle(style: DockStyle) {
        context.dataStore.edit { preferences ->
            preferences[Keys.DOCK_STYLE] = style.name
        }
    }
}
