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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.graphics.drawable.toBitmap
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
    style: DockStyle,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onCycleStyle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDockMenu by remember { mutableStateOf(false) }
    var tapOffset by remember { mutableStateOf(Offset.Zero) }

    val surfaceModifier = when (style) {
        DockStyle.COMPACT -> modifier.padding(16.dp)
        else -> modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    }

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
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = { offset ->
                                tapOffset = offset
                                showDockMenu = true
                            }
                        )
                    },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                AnimatedContent(
                    targetState = style,
                    label = "dock_content_animation",
                    transitionSpec = {
                        fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) togetherWith
                                fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow))
                    }
                ) { targetStyle ->
                    val arrangement = when (targetStyle) {
                        DockStyle.SPREAD -> Arrangement.SpaceEvenly
                        else -> Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally)
                    }

                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = arrangement,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        apps.forEach { app ->
                            DockItem(
                                app = app,
                                iconProvider = iconProvider,
                                appLauncher = appLauncher
                            )
                        }
                    }
                }
            }

            if (showDockMenu) {
                var menuSize by remember { mutableStateOf(IntSize.Zero) }
                Popup(
                    onDismissRequest = { showDockMenu = false },
                    alignment = Alignment.TopCenter,
                    offset = IntOffset(
                        x = (tapOffset.x - 100).roundToInt().coerceAtLeast(0),
                        y = -(menuSize.height + 20)
                    ),
                    properties = PopupProperties(focusable = true)
                ) {
                    AnimatedVisibility(
                        visible = showDockMenu,
                        enter = fadeIn(spring(stiffness = Spring.StiffnessLow)) +
                                scaleIn(
                                    spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
                                    initialScale = 0.8f,
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                ),
                        exit = fadeOut(spring(stiffness = Spring.StiffnessLow)) + 
                                scaleOut(
                                    spring(stiffness = Spring.StiffnessLow),
                                    targetScale = 0.8f, 
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                )
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.extraLarge,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = 6.dp,
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .onSizeChanged { menuSize = it }
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                                CompactMenuItem(
                                    text = "Cycle Dock Style",
                                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                    onClick = {
                                        onCycleStyle()
                                        showDockMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockItem(
    app: LauncherApp,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher
) {
    val iconPainter = remember(app.componentName, app.user) {
        iconProvider
            .getIcon(app)
            .toBitmap()
            .asImageBitmap()
            .let(::BitmapPainter)
    }

    var showMenu by remember { mutableStateOf(false) }
    var shortcuts by remember { mutableStateOf(emptyList<AppShortcut>()) }
    var isAbove by remember { mutableStateOf(true) }

    Box(modifier = Modifier
        .onGloballyPositioned { coords ->
            val windowY = coords.positionInWindow().y
            val screenHeight = coords.parentLayoutCoordinates?.size?.height ?: 2000
            isAbove = windowY > (screenHeight / 2)
        }
        .clip(CircleShape)
    ) {
        Image(
            painter = iconPainter,
            contentDescription = app.label,
            modifier = Modifier
                .size(48.dp)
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
            onDismiss = { showMenu = false },
            onShortcutClick = { shortcut ->
                appLauncher.launchShortcut(app, shortcut.id)
            },
            onAppInfo = { appLauncher.openAppInfo(app) },
            onUninstall = { appLauncher.uninstallApp(app) }
        )
    }
}
