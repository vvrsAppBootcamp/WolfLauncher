package me.vvr3ddy.wolflauncher.ui.launcher

import android.annotation.SuppressLint
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.home.HomePage
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

@SuppressLint("MissingPermission")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit,
    onPickWidget: (Int, Int) -> Unit,
    onConfigureWidget: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { 2 }
    )

    val context = LocalContext.current
    val wallpaperManager = remember { WallpaperManager.getInstance(context) }
    var wallpaperBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var isDarkWallpaper by remember { mutableStateOf(true) }

    LaunchedEffect(context) {
        kotlin.runCatching {
            val drawable = wallpaperManager.peekDrawable() ?: wallpaperManager.drawable
            drawable?.toBitmap()?.asImageBitmap()
        }.onSuccess {
            wallpaperBitmap = it
        }
    }

    DisposableEffect(wallpaperManager) {
        val listener = WallpaperManager.OnColorsChangedListener { colors, _ ->
            if (colors != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                val supportsDarkText = (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
                isDarkWallpaper = !supportsDarkText
            }
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)?.let { colors ->
                val supportsDarkText = (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
                isDarkWallpaper = !supportsDarkText
            }
            wallpaperManager.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper()))
        }

        onDispose {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                wallpaperManager.removeOnColorsChangedListener(listener)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            if (event is LauncherUiEvent.ScrollToHome) {
                pagerState.scrollToPage(0)
            }
        }
    }

    val wrappedAppLauncher = remember(appLauncher, viewModel) {
        object : AppLauncher {
            override fun launch(app: LauncherApp) {
                viewModel.onAppLaunched(app)
                viewModel.onSearchQueryChanged("")
                appLauncher.launch(app)
            }

            override fun launchShortcut(app: LauncherApp, shortcutId: String) {
                viewModel.onAppLaunched(app)
                viewModel.onSearchQueryChanged("")
                appLauncher.launchShortcut(app, shortcutId)
            }

            override fun openAppInfo(app: LauncherApp) = appLauncher.openAppInfo(app)
            override fun uninstallApp(app: LauncherApp) = appLauncher.uninstallApp(app)
            override fun getShortcuts(app: LauncherApp) = appLauncher.getShortcuts(app)
            override fun launchSearch() = appLauncher.launchSearch()
            override fun configureWidget(appWidgetId: Int) = appLauncher.configureWidget(appWidgetId)
            override fun openNotifications() = appLauncher.openNotifications()
            override fun getWidgetsForApp(packageName: String) = appLauncher.getWidgetsForApp(packageName)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Shared Wallpaper Background
        wallpaperBitmap?.let { bitmap ->
            val progress = pagerState.currentPage + pagerState.currentPageOffsetFraction
            val blurRadius = (progress * 30).coerceAtLeast(0f).dp

            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(blurRadius),
                contentScale = ContentScale.Crop
            )
        }

        when {
            uiState.isLoading -> {
                LoadingState()
            }

            uiState.error != null -> {
                ErrorState(
                    message = uiState.error ?: "Unknown error"
                )
            }

            else -> {
                LauncherPager(
                    pagerState = pagerState,
                    isDarkWallpaper = isDarkWallpaper,
                    widgets = uiState.widgets,
                    widgetHostManager = viewModel.widgetHostManager,
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChanged = viewModel::onSearchQueryChanged,
                    groups = uiState.filteredCategoryGroups,
                    recentlyInstalled = uiState.recentlyInstalled,
                    recentlyUsed = uiState.recentlyUsed,
                    hasUsageAccess = uiState.hasUsageAccess,
                    iconProvider = iconProvider,
                    appLauncher = wrappedAppLauncher,
                    onEnableUsageAccess = onEnableUsageAccess,
                    onUpdateWidget = viewModel::updateWidget,
                    onRemoveWidget = viewModel::removeWidget,
                    onPickWidget = onPickWidget,
                    onConfigureWidget = onConfigureWidget,
                    dockApps = uiState.dockApps,
                    minimizedApps = uiState.minimizedApps
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherPager(
    pagerState: androidx.compose.foundation.pager.PagerState,
    isDarkWallpaper: Boolean,
    widgets: List<me.vvr3ddy.wolflauncher.domain.HomeWidget>,
    widgetHostManager: me.vvr3ddy.wolflauncher.data.WidgetHostManager,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    groups: List<AppCategoryGroup>,
    recentlyInstalled: List<LauncherApp>,
    recentlyUsed: List<LauncherApp>,
    hasUsageAccess: Boolean,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit,
    onUpdateWidget: (me.vvr3ddy.wolflauncher.domain.HomeWidget) -> Unit,
    onRemoveWidget: (me.vvr3ddy.wolflauncher.domain.HomeWidget) -> Unit,
    onPickWidget: (Int, Int) -> Unit,
    onConfigureWidget: (Int) -> Unit,
    dockApps: List<LauncherApp>,
    minimizedApps: List<LauncherApp>
) {
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Color.Black.copy(
                    alpha = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f) * 0.4f
                )
            )
    ) { page ->
        when (page) {
            0 -> {
                HomePage(
                    pagerState = pagerState,
                    isDarkWallpaper = isDarkWallpaper,
                    widgets = widgets.filter { it.pageIndex == 0 },
                    widgetHostManager = widgetHostManager,
                    iconProvider = iconProvider,
                    appLauncher = appLauncher,
                    onPickWidget = onPickWidget,
                    onUpdateWidget = onUpdateWidget,
                    onRemoveWidget = onRemoveWidget,
                    onConfigureWidget = onConfigureWidget,
                    dockApps = dockApps,
                    minimizedApps = minimizedApps,
                    onSearchClick = {
                        if (!appLauncher.launchSearch()) {
                            scope.launch {
                                pagerState.animateScrollToPage(1)
                            }
                        }
                    }
                )
            }

            1 -> {
                AppLibraryPage(
                    isDarkWallpaper = isDarkWallpaper,
                    searchQuery = searchQuery,
                    onSearchQueryChanged = onSearchQueryChanged,
                    groups = groups,
                    recentlyInstalled = recentlyInstalled,
                    recentlyUsed = recentlyUsed,
                    hasUsageAccess = hasUsageAccess,
                    iconProvider = iconProvider,
                    appLauncher = appLauncher,
                    onEnableUsageAccess = onEnableUsageAccess,
                    gridState = gridState
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(
    message: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
        )
    }
}
