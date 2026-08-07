package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.graphics.drawable.toBitmap
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
import me.vvr3ddy.wolflauncher.domain.AppShortcut
import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

data class FolderState(
    val title: String,
    val apps: List<LauncherApp>,
    val key: String
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppLibraryPage(
    isDarkWallpaper: Boolean,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    groups: List<AppCategoryGroup>,
    recentlyInstalled: List<LauncherApp>,
    recentlyUsed: List<LauncherApp>,
    hasUsageAccess: Boolean,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit,
    gridState: LazyGridState = rememberLazyGridState()
) {
    var expandedFolder by remember { mutableStateOf<FolderState?>(null) }

    SharedTransitionLayout {
        AnimatedContent(
            targetState = expandedFolder,
            transitionSpec = {
                fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) togetherWith
                        fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow))
            },
            label = "folder_expansion"
        ) { targetFolder ->
            if (targetFolder == null) {
                MainLibraryGrid(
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
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedContent,
                    onExpandFolder = { expandedFolder = it },
                    gridState = gridState
                )
            } else {
                AppFolderOverlay(
                    title = targetFolder.title,
                    apps = targetFolder.apps,
                    transitionKey = targetFolder.key,
                    iconProvider = iconProvider,
                    appLauncher = appLauncher,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedContent,
                    onDismiss = { expandedFolder = null }
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun MainLibraryGrid(
    isDarkWallpaper: Boolean,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    groups: List<AppCategoryGroup>,
    recentlyInstalled: List<LauncherApp>,
    recentlyUsed: List<LauncherApp>,
    hasUsageAccess: Boolean,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onExpandFolder: (FolderState) -> Unit,
    gridState: LazyGridState
) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 180.dp),
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            ),
        contentPadding = PaddingValues(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 160.dp),
        horizontalArrangement =
            Arrangement.spacedBy(12.dp),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {
        item(key = "search-bar", span = { GridItemSpan(maxLineSpan) }) {
            DrawerSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChanged,
                isDarkWallpaper = isDarkWallpaper,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }

        if (searchQuery.isBlank()) {
            item(key = "recently-used") {
                if (hasUsageAccess) {
                    AppCollectionCard(
                        title = "Recently Used",
                        isDarkWallpaper = isDarkWallpaper,
                        apps = recentlyUsed,
                        iconProvider = iconProvider,
                        appLauncher = appLauncher,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onExpand = { 
                            onExpandFolder(FolderState("Recently Used", recentlyUsed, "Recently Used"))
                        }
                    )
                } else {
                    UsageAccessPrompt(
                        isDarkWallpaper = isDarkWallpaper,
                        onEnableClick = onEnableUsageAccess
                    )
                }
            }

            if (recentlyInstalled.isNotEmpty()) {
                item(
                    key = "recently-installed"
                ) {
                    AppCollectionCard(
                        title = "Recently Added",
                        isDarkWallpaper = isDarkWallpaper,
                        apps = recentlyInstalled,
                        iconProvider = iconProvider,
                        appLauncher = appLauncher,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onExpand = {
                            onExpandFolder(FolderState("Recently Added", recentlyInstalled, "Recently Added"))
                        }
                    )
                }
            }
        }

        items(
            items = groups,
            key = { group ->
                group.category.name
            }
        ) { group ->
            AppCategoryCard(
                group = group,
                isDarkWallpaper = isDarkWallpaper,
                iconProvider = iconProvider,
                appLauncher = appLauncher,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                onExpand = { 
                    val title = group.category.name.uppercase()
                    onExpandFolder(FolderState(title, group.apps, group.category.name))
                }
            )
        }
    }
}

@Composable
fun DrawerSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isDarkWallpaper: Boolean,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .background(
                color = (if (isDarkWallpaper) Color.White else Color.Black).copy(alpha = 0.1f),
                shape = RoundedCornerShape(24.dp)
            ),
        placeholder = { 
            Text(
                "Search apps...", 
                color = (if (isDarkWallpaper) Color.White else Color.Black).copy(alpha = 0.6f)
            ) 
        },
        leadingIcon = { 
            Icon(
                Icons.Default.Search, 
                contentDescription = null,
                tint = (if (isDarkWallpaper) Color.White else Color.Black).copy(alpha = 0.6f)
            ) 
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Default.Close, 
                        contentDescription = "Clear search",
                        tint = (if (isDarkWallpaper) Color.White else Color.Black).copy(alpha = 0.6f)
                    )
                }
            }
        },
        shape = RoundedCornerShape(percent = 50),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = if (isDarkWallpaper) Color.White else Color.Black,
            focusedTextColor = if (isDarkWallpaper) Color.White else Color.Black,
            unfocusedTextColor = if (isDarkWallpaper) Color.White else Color.Black
        ),
        singleLine = true
    )
}

@Composable
fun UsageAccessPrompt(
    isDarkWallpaper: Boolean,
    onEnableClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Recently Used",
            color = if (isDarkWallpaper) Color.White else Color.Black,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Enable Usage Access to show recently used apps",
            color = if (isDarkWallpaper) Color.White.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onEnableClick,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            modifier = Modifier.height(32.dp)
        ) {
            Text(
                text = "Enable",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGridItem(
    app: LauncherApp,
    iconProvider: AppIconProvider,
    isDarkWallpaper: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    textColor: Color = Color.Unspecified
) {
    val iconPainter = remember(app.componentName, app.user) {
        iconProvider
            .getIcon(app)
            .toBitmap()
            .asImageBitmap()
            .let(::BitmapPainter)
    }

    val finalTextColor = if (textColor != Color.Unspecified) {
        textColor
    } else {
        if (isDarkWallpaper) Color.White else Color.Black
    }

    val shadowColor = if (textColor != Color.Unspecified) {
        Color.Transparent
    } else {
        if (isDarkWallpaper) Color.Black.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.5f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = iconPainter,
            contentDescription = app.label,
            modifier = Modifier.size(56.dp)
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = app.label,
            color = finalTextColor,
            style = MaterialTheme.typography.bodySmall.copy(
                shadow = if (shadowColor != Color.Transparent) {
                    Shadow(
                        color = shadowColor,
                        offset = Offset(1f, 1f),
                        blurRadius = 3f
                    )
                } else null
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppCollectionCard(
    title: String,
    isDarkWallpaper: Boolean,
    apps: List<LauncherApp>,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onExpand: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        AppPreviewGrid(
            apps = apps,
            iconProvider = iconProvider,
            appLauncher = appLauncher,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            onExpandCluster = onExpand,
            clusterKey = title,
            modifier = Modifier.background(
                color =
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                color = if (isDarkWallpaper) Color.White else Color.Black,
                style =
                    MaterialTheme.typography.titleMedium
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppCategoryCard(
    group: AppCategoryGroup,
    isDarkWallpaper: Boolean,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onExpand: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {

        AppPreviewGrid(
            apps = group.apps,
            iconProvider = iconProvider,
            appLauncher = appLauncher,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            onExpandCluster = onExpand,
            clusterKey = group.category.name,
            modifier = Modifier.background(
                color =
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
        )
        Spacer(
            modifier = Modifier.height(12.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = group.category.name.uppercase(),
                color = if (isDarkWallpaper) Color.White else Color.Black,
                style =
                    MaterialTheme.typography.titleMedium
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppPreviewGrid(
    apps: List<LauncherApp>,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onExpandCluster: (() -> Unit)? = null,
    clusterKey: String? = null,
    modifier: Modifier = Modifier
) {
    val primaryApps = apps.take(3)
    val remainingApps = apps.drop(3)

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CategoryAppSlot(
                app = primaryApps.getOrNull(0),
                iconProvider = iconProvider,
                appLauncher = appLauncher,
                modifier = Modifier.weight(1f)
            )

            CategoryAppSlot(
                app = primaryApps.getOrNull(1),
                iconProvider = iconProvider,
                appLauncher = appLauncher,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CategoryAppSlot(
                app = primaryApps.getOrNull(2),
                iconProvider = iconProvider,
                appLauncher = appLauncher,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when {
                    remainingApps.isEmpty() -> {
                        Spacer(modifier = Modifier.aspectRatio(1f))
                    }

                    remainingApps.size == 1 -> {
                        CategoryAppSlot(
                            app = remainingApps.first(),
                            iconProvider = iconProvider,
                            appLauncher = appLauncher
                        )
                    }

                    else -> {
                        MiniAppCluster(
                            apps = remainingApps,
                            iconProvider = iconProvider,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            clusterKey = clusterKey,
                            onClick = onExpandCluster ?: {}
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryAppSlot(
    app: LauncherApp?,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    modifier: Modifier = Modifier
) {
    if (app == null) {
        Spacer(
            modifier = modifier
                .aspectRatio(1f)
        )
        return
    }

    val iconPainter = remember(
        app.componentName,
        app.user
    ) {
        iconProvider
            .getIcon(app)
            .toBitmap()
            .asImageBitmap()
            .let(::BitmapPainter)
    }

    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.roundToPx() }

    var showMenu by remember { mutableStateOf(false) }
    var shortcuts by remember { mutableStateOf(emptyList<AppShortcut>()) }
    var widgets by remember { mutableStateOf(emptyList<android.appwidget.AppWidgetProviderInfo>()) }
    var isAbove by remember { mutableStateOf(true) }
    var boxHeightPx by remember { mutableStateOf(0) }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .onGloballyPositioned { coords ->
                boxHeightPx = coords.size.height
                val windowY = coords.positionInWindow().y
                isAbove = windowY > (screenHeightPx / 2)
            }
            .clip(androidx.compose.foundation.shape.CircleShape)
            .combinedClickable(
                onClick = {
                    appLauncher.launch(app)
                },
                onLongClick = {
                    shortcuts = appLauncher.getShortcuts(app)
                    widgets = appLauncher.getWidgetsForApp(app.packageName)
                    showMenu = true
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = iconPainter,
            contentDescription = app.label,
            modifier = Modifier.size(58.dp)
        )

        CompactAppContextMenu(
            expanded = showMenu,
            shortcuts = shortcuts,
            widgets = widgets,
            isAbove = isAbove,
            boxHeightPx = boxHeightPx,
            onDismiss = { showMenu = false },
            onShortcutClick = { shortcut ->
                appLauncher.launchShortcut(app, shortcut.id)
            },
            onAppInfo = { appLauncher.openAppInfo(app) },
            onUninstall = { appLauncher.uninstallApp(app) }
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun MiniAppCluster(
    apps: List<LauncherApp>,
    iconProvider: AppIconProvider,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    clusterKey: String? = null,
    onClick: () -> Unit
) {
    val previewApps = apps.take(4)

    val clusterModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null && clusterKey != null) {
        with(sharedTransitionScope) {
            Modifier
                .sharedElement(
                    rememberSharedContentState(key = "cluster-$clusterKey"),
                    animatedVisibilityScope = animatedVisibilityScope
                )
        }
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .then(clusterModifier)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MiniAppIcon(
                app = previewApps.getOrNull(0),
                iconProvider = iconProvider,
                modifier = Modifier.weight(1f)
            )

            MiniAppIcon(
                app = previewApps.getOrNull(1),
                iconProvider = iconProvider,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MiniAppIcon(
                app = previewApps.getOrNull(2),
                iconProvider = iconProvider,
                modifier = Modifier.weight(1f)
            )

            MiniAppIcon(
                app = previewApps.getOrNull(3),
                iconProvider = iconProvider,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniAppIcon(
    app: LauncherApp?,
    iconProvider: AppIconProvider,
    modifier: Modifier = Modifier
) {
    if (app == null) {
        Spacer(modifier = modifier)
        return
    }

    val painter = remember(
        app.componentName,
        app.user
    ) {
        iconProvider
            .getIcon(app)
            .toBitmap()
            .asImageBitmap()
            .let(::BitmapPainter)
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = app.label,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalFoundationApi::class)
@Composable
fun AppFolderOverlay(
    title: String,
    apps: List<LauncherApp>,
    transitionKey: String,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        with(sharedTransitionScope) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 48.dp)
                    .widthIn(max = 480.dp)
                    .sharedElement(
                        rememberSharedContentState(key = "cluster-$transitionKey"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .clickable(enabled = false) { } // Prevent dismiss on click inside
                    .padding(24.dp),
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                val appsPerPage = 16
                val pageCount = (apps.size + appsPerPage - 1) / appsPerPage

                if (pageCount > 1) {
                    val pagerState = rememberPagerState(pageCount = { pageCount })
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxHeight(0.6f)
                    ) { page ->
                        val pageApps = apps.drop(page * appsPerPage).take(appsPerPage)
                        FolderPageGrid(
                            apps = pageApps,
                            iconProvider = iconProvider,
                            appLauncher = appLauncher
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(0.6f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        FolderPageGrid(
                            apps = apps,
                            iconProvider = iconProvider,
                            appLauncher = appLauncher
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactAppContextMenu(
    expanded: Boolean,
    shortcuts: List<AppShortcut>,
    widgets: List<android.appwidget.AppWidgetProviderInfo> = emptyList(),
    isAbove: Boolean,
    boxHeightPx: Int,
    onDismiss: () -> Unit,
    onShortcutClick: (AppShortcut) -> Unit,
    onWidgetClick: (android.appwidget.AppWidgetProviderInfo) -> Unit = {},
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    if (expanded) {
        val transformOrigin = if (isAbove) TransformOrigin(0.5f, 1f) else TransformOrigin(0.5f, 0f)

        val alignment = if (isAbove) Alignment.BottomCenter else Alignment.TopCenter
        val yOffsetPx = if (isAbove) -(boxHeightPx + 20) else (boxHeightPx + 20)

        Popup(
            onDismissRequest = onDismiss,
            alignment = alignment,
            offset = IntOffset(0, yOffsetPx),
            properties = PopupProperties(focusable = true)
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(spring(stiffness = Spring.StiffnessLow)) +
                        scaleIn(
                            spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
                            initialScale = 0.8f,
                            transformOrigin = transformOrigin
                        ),
                exit = fadeOut(spring(stiffness = Spring.StiffnessLow)) + 
                        scaleOut(
                            spring(stiffness = Spring.StiffnessLow),
                            targetScale = 0.8f, 
                            transformOrigin = transformOrigin
                        )
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .widthIn(min = 200.dp)
                        .padding(vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                        if (shortcuts.isNotEmpty()) {
                            shortcuts.forEach { shortcut ->
                                CompactMenuItem(
                                    text = shortcut.label,
                                    icon = {
                                        shortcut.icon?.let { icon ->
                                            Image(
                                                painter = BitmapPainter(icon.toBitmap().asImageBitmap()),
                                                contentDescription = null,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        onShortcutClick(shortcut)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        if (widgets.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            
                            val context = androidx.compose.ui.platform.LocalContext.current
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                widgets.forEach { widget ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(72.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                onWidgetClick(widget)
                                                onDismiss()
                                            }
                                            .padding(4.dp)
                                    ) {
                                        val preview = widget.loadPreviewImage(context, 0)
                                        if (preview != null) {
                                            Image(
                                                painter = BitmapPainter(preview.toBitmap().asImageBitmap()),
                                                contentDescription = null,
                                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(4.dp))
                                            )
                                        } else {
                                            val icon = widget.loadIcon(context, 0)
                                            Image(
                                                painter = BitmapPainter(icon.toBitmap().asImageBitmap()),
                                                contentDescription = null,
                                                modifier = Modifier.size(48.dp)
                                            )
                                        }
                                        Text(
                                            text = "${widget.minWidth / 70}x${widget.minHeight / 70}",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (shortcuts.isNotEmpty() || widgets.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }

                        CompactMenuItem(
                            text = "Add to Home",
                            icon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(24.dp)) },
                            onClick = { onDismiss() }
                        )
                        CompactMenuItem(
                            text = "Pause App",
                            icon = { Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(24.dp)) },
                            onClick = { onDismiss() }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        CompactMenuItem(
                            text = "App Info",
                            icon = { Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(24.dp)) },
                            onClick = {
                                onAppInfo()
                                onDismiss()
                            }
                        )
                        CompactMenuItem(
                            text = "Uninstall",
                            icon = {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                onUninstall()
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactMenuItem(
    text: String,
    icon: @Composable (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (icon != null) {
            Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FolderPageGrid(
    apps: List<LauncherApp>,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher
) {
    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.roundToPx() }

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxHeight()
    ) {
        items(apps) { app ->
            var showMenu by remember { mutableStateOf(false) }
            var shortcuts by remember { mutableStateOf(emptyList<AppShortcut>()) }
            var isAbove by remember { mutableStateOf(true) }
            var boxHeightPx by remember { mutableStateOf(0) }

            Box(modifier = Modifier.onGloballyPositioned { coords ->
                boxHeightPx = coords.size.height
                val windowY = coords.positionInWindow().y
                isAbove = windowY > (screenHeightPx / 2)
            }) {
                var widgets by remember { mutableStateOf(emptyList<android.appwidget.AppWidgetProviderInfo>()) }
                
                AppGridItem(
                    app = app,
                    iconProvider = iconProvider,
                    isDarkWallpaper = false,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { appLauncher.launch(app) },
                    onLongClick = {
                        shortcuts = appLauncher.getShortcuts(app)
                        widgets = appLauncher.getWidgetsForApp(app.packageName)
                        showMenu = true
                    }
                )

                CompactAppContextMenu(
                    expanded = showMenu,
                    shortcuts = shortcuts,
                    widgets = widgets,
                    isAbove = isAbove,
                    boxHeightPx = boxHeightPx,
                    onDismiss = { showMenu = false },
                    onShortcutClick = { shortcut ->
                        appLauncher.launchShortcut(app, shortcut.id)
                    },
                    onAppInfo = { appLauncher.openAppInfo(app) },
                    onUninstall = { appLauncher.uninstallApp(app) }
                )
            }
        }
    }
}
