package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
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
    groups: List<AppCategoryGroup>,
    recentlyInstalled: List<LauncherApp>,
    recentlyUsed: List<LauncherApp>,
    hasUsageAccess: Boolean,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit
) {
    var expandedFolder by remember { mutableStateOf<FolderState?>(null) }

    SharedTransitionLayout {
        AnimatedContent(
            targetState = expandedFolder,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith
                        fadeOut(animationSpec = tween(300))
            },
            label = "folder_expansion"
        ) { targetFolder ->
            if (targetFolder == null) {
                MainLibraryGrid(
                    groups = groups,
                    recentlyInstalled = recentlyInstalled,
                    recentlyUsed = recentlyUsed,
                    hasUsageAccess = hasUsageAccess,
                    iconProvider = iconProvider,
                    appLauncher = appLauncher,
                    onEnableUsageAccess = onEnableUsageAccess,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedContent,
                    onExpandFolder = { expandedFolder = it }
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
    groups: List<AppCategoryGroup>,
    recentlyInstalled: List<LauncherApp>,
    recentlyUsed: List<LauncherApp>,
    hasUsageAccess: Boolean,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onExpandFolder: (FolderState) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 180.dp),
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing
            ),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement =
            Arrangement.spacedBy(12.dp),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        item(key = "recently-used") {
            if (hasUsageAccess) {
                AppCollectionCard(
                    title = "Recently Used",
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

        items(
            items = groups,
            key = { group ->
                group.category.name
            }
        ) { group ->
            AppCategoryCard(
                group = group,
                iconProvider = iconProvider,
                appLauncher = appLauncher,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                onExpand = { 
                    val title = group.category.name
                        .lowercase()
                        .replaceFirstChar { it.uppercase() }
                    onExpandFolder(FolderState(title, group.apps, group.category.name))
                }
            )
        }
    }
}

@Composable
fun UsageAccessPrompt(
    onEnableClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Recently Used",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Enable Usage Access to show recently used apps",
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

@Composable
fun AppGridItem(
    app: LauncherApp,
    iconProvider: AppIconProvider,
    onClick: () -> Unit
) {
    val iconPainter = remember(app.componentName, app.user) {
        iconProvider
            .getIcon(app)
            .toBitmap()
            .asImageBitmap()
            .let(::BitmapPainter)
    }

    Column(
        modifier = Modifier.clickable(onClick = onClick),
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppCollectionCard(
    title: String,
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
        Text(
            text = title,
            style =
                MaterialTheme.typography.titleMedium
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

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
                    MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp)
            )
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppCategoryCard(
    group: AppCategoryGroup,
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
        Text(
            text = group.category.name
                .lowercase()
                .replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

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
                    MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp)
            )
        )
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

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clickable {
                appLauncher.launch(app)
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = iconPainter,
            contentDescription = app.label,
            modifier = Modifier.size(58.dp)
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

@OptIn(ExperimentalSharedTransitionApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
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
                modifier = Modifier
                    .padding(24.dp)
                    .sharedElement(
                        rememberSharedContentState(key = "cluster-$transitionKey"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(28.dp)
                    )
                    .clickable(enabled = false) { } // Prevent dismiss on click inside
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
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
                            .fillMaxWidth()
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
                    Box(modifier = Modifier.fillMaxHeight(0.6f)) {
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
private fun FolderPageGrid(
    apps: List<LauncherApp>,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(apps) { app ->
            AppGridItem(
                app = app,
                iconProvider = iconProvider,
                onClick = { appLauncher.launch(app) }
            )
        }
    }
}
