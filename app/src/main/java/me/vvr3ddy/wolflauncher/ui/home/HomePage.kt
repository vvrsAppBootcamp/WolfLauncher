package me.vvr3ddy.wolflauncher.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
import me.vvr3ddy.wolflauncher.domain.DockStyle
import me.vvr3ddy.wolflauncher.domain.LauncherApp

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomePage(
    pagerState: PagerState,
    isDarkWallpaper: Boolean,
    dockApps: List<LauncherApp>,
    dockStyle: DockStyle,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onCycleDockStyle: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            LauncherPill(
                pagerState = pagerState,
                isDarkWallpaper = isDarkWallpaper,
                onSearchClick = onSearchClick
            )
            
            LauncherDock(
                apps = dockApps,
                style = dockStyle,
                iconProvider = iconProvider,
                appLauncher = appLauncher,
                onCycleStyle = onCycleDockStyle
            )
        }
    }
}
