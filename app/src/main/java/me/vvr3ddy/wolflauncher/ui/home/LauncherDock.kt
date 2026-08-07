package me.vvr3ddy.wolflauncher.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.coroutineScope
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.launch
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
import me.vvr3ddy.wolflauncher.domain.AppShortcut
import me.vvr3ddy.wolflauncher.domain.DockStyle
import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.launcher.CompactAppContextMenu
import me.vvr3ddy.wolflauncher.ui.launcher.CompactMenuItem
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherDock(
    apps: List<LauncherApp>,
    minimizedApps: List<LauncherApp> = emptyList(),
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    modifier: Modifier = Modifier
) {
    var dockHeightPx by remember { mutableStateOf(0) }

    val surfaceModifier = modifier.padding(16.dp)

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.wrapContentSize(), contentAlignment = Alignment.TopStart) {
            Surface(
                modifier = surfaceModifier
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.7f,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    .onSizeChanged { dockHeightPx = it.height },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                val totalIcons = apps.size + minimizedApps.size
                val dynamicSpacing = when {
                    totalIcons <= 4 -> 24.dp
                    totalIcons == 5 -> 16.dp
                    else -> 8.dp
                }

                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(dynamicSpacing, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    apps.forEach { app ->
                        androidx.compose.runtime.key(app.packageName) {
                            DockItem(
                                app = app,
                                iconProvider = iconProvider,
                                appLauncher = appLauncher
                            )
                        }
                    }

                    if (apps.isNotEmpty() && minimizedApps.isNotEmpty()) {
                        androidx.compose.foundation.layout.Spacer(Modifier.width(dynamicSpacing))
                    }

                    minimizedApps.forEach { app ->
                        androidx.compose.runtime.key(app.packageName) {
                            DockItem(
                                app = app,
                                iconProvider = iconProvider,
                                appLauncher = appLauncher,
                                isMinimized = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockItem(
    app: LauncherApp,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    isMinimized: Boolean = false
) {
    val iconPainter = remember(app.componentName, app.user) {
        iconProvider
            .getIcon(app)
            .toBitmap()
            .asImageBitmap()
            .let(::BitmapPainter)
    }

    var showMenu by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.roundToPx() }

    var shortcuts by remember { mutableStateOf(emptyList<AppShortcut>()) }
    var isAbove by remember { mutableStateOf(true) }
    var boxHeightPx by remember { mutableStateOf(0) }

    val scale = remember { Animatable(if (isMinimized) 1.8f else 1f) }
    val translationY = remember { Animatable(if (isMinimized) -400f else 0f) }

    LaunchedEffect(app.packageName) {
        if (isMinimized) {
            coroutineScope {
                launch {
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
                launch {
                    translationY.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
            }
        }
    }

    Box(modifier = Modifier
        .onGloballyPositioned { coords ->
            boxHeightPx = coords.size.height
            val windowY = coords.positionInWindow().y
            isAbove = windowY > (screenHeightPx / 2)
        }
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            this.translationY = translationY.value
        }
        .clip(CircleShape)
        .then(
            if (isMinimized) {
                Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape)
            } else Modifier
        )
    ) {
        Image(
            painter = iconPainter,
            contentDescription = app.label,
            modifier = Modifier
                .size(42.dp)
                .padding(if (isMinimized) 2.dp else 0.dp)
                .combinedClickable(
                    onClick = { appLauncher.launch(app) },
                    onLongClick = {
                        shortcuts = appLauncher.getShortcuts(app)
                        showMenu = true
                    }
                )
        )

        CompactAppContextMenu(
            expanded = showMenu,
            shortcuts = shortcuts,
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
