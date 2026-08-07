package me.vvr3ddy.wolflauncher.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
import me.vvr3ddy.wolflauncher.data.WidgetHostManager
import me.vvr3ddy.wolflauncher.domain.HomeWidget
import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.launcher.CompactMenuItem
import kotlin.math.abs
import kotlin.math.roundToInt

object WidgetGridMath {

    data class GridSpec(val columns: Int, val rows: Int) {
        init {
            require(columns > 0) { "GridSpec.columns must be > 0, was $columns" }
            require(rows > 0) { "GridSpec.rows must be > 0, was $rows" }
        }
    }

    data class CellRect(val x: Int, val y: Int, val spanX: Int, val spanY: Int) {
        init {
            require(x >= 0) { "CellRect.x must be >= 0, was $x" }
            require(y >= 0) { "CellRect.y must be >= 0, was $y" }
            require(spanX >= 1) { "CellRect.spanX must be >= 1, was $spanX" }
            require(spanY >= 1) { "CellRect.spanY must be >= 1, was $spanY" }
        }

        val right: Int get() = x + spanX
        val bottom: Int get() = y + spanY

        fun overlaps(other: CellRect): Boolean =
            x < other.right && right > other.x && y < other.bottom && bottom > other.y
    }

    enum class ResizeEdge { START, END, TOP, BOTTOM }

    fun calculateResizedRect(
        initial: CellRect,
        edge: ResizeEdge,
        dragPx: Float,
        cellSizePx: Float,
        spec: GridSpec,
        others: List<CellRect>
    ): CellRect {
        if (cellSizePx <= 0f) return initial

        val cellDelta = if (dragPx >= 0f) {
            ((dragPx + cellSizePx * 0.5f) / cellSizePx).toInt()
        } else {
            ((dragPx - cellSizePx * 0.5f) / cellSizePx).toInt()
        }

        if (cellDelta == 0) return initial

        val step = if (cellDelta > 0) 1 else -1
        var best = initial

        for (i in 1..abs(cellDelta)) {
            val d = i * step
            val candidate = when (edge) {
                ResizeEdge.START -> {
                    val targetX = (initial.x + d).coerceIn(0, initial.right - 1)
                    val targetSpan = initial.right - targetX
                    initial.copy(x = targetX, spanX = targetSpan)
                }
                ResizeEdge.END -> {
                    val targetSpan = (initial.spanX + d).coerceIn(1, spec.columns - initial.x)
                    initial.copy(spanX = targetSpan)
                }
                ResizeEdge.TOP -> {
                    val targetY = (initial.y + d).coerceIn(0, initial.bottom - 1)
                    val targetSpan = initial.bottom - targetY
                    initial.copy(y = targetY, spanY = targetSpan)
                }
                ResizeEdge.BOTTOM -> {
                    val targetSpan = (initial.spanY + d).coerceIn(1, spec.rows - initial.y)
                    initial.copy(spanY = targetSpan)
                }
            }

            if (isValid(candidate, spec, others)) {
                best = candidate
            } else {
                break
            }
        }

        return best
    }

    fun isValid(rect: CellRect, spec: GridSpec, others: List<CellRect>): Boolean {
        if (rect.x < 0 || rect.y < 0) return false
        if (rect.right > spec.columns || rect.bottom > spec.rows) return false
        return others.none { it.overlaps(rect) }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomePage(
    pagerState: PagerState,
    isDarkWallpaper: Boolean,
    widgets: List<HomeWidget>,
    widgetHostManager: WidgetHostManager,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onPickWidget: (Int, Int) -> Unit,
    onUpdateWidget: (HomeWidget) -> Unit,
    onRemoveWidget: (HomeWidget) -> Unit,
    onConfigureWidget: (Int) -> Unit,
    dockApps: List<LauncherApp>,
    minimizedApps: List<LauncherApp>,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var resizingWidget by remember { mutableStateOf<HomeWidget?>(null) }
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val haptics = LocalHapticFeedback.current

    val gridColumns = if (configuration.screenWidthDp > 360) 5 else 4
    val gridRows = if (configuration.screenHeightDp > 700) 6 else 5

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag < -100f) { // Swipe up
                            onSearchClick()
                        } else if (totalDrag > 100f) { // Swipe down
                            appLauncher.openNotifications()
                        }
                    },
                    onDragCancel = { totalDrag = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { resizingWidget = null },
                    onLongPress = { offset ->
                        val cellWidthPx = (size.width / gridColumns).coerceAtLeast(1)
                        val topMargin = with(density) { 64.dp.toPx() }
                        val bottomMargin = with(density) { 160.dp.toPx() }
                        val cellHeightPx = ((size.height - topMargin - bottomMargin) / gridRows).coerceAtLeast(1f)

                        val x = (offset.x / cellWidthPx).toInt().coerceIn(0, gridColumns - 1)
                        val y = ((offset.y - topMargin) / cellHeightPx).toInt().coerceIn(0, gridRows - 1)

                        onPickWidget(x, y)
                    }
                )
            }
    ) {
        val cellWidth = maxWidth / gridColumns
        val topMargin = 64.dp
        val bottomMargin = 160.dp
        val cellHeight = (maxHeight - topMargin - bottomMargin) / gridRows

        if (resizingWidget != null) {
            DottedGridOverlay(gridColumns, gridRows, cellWidth, cellHeight, topMargin)
        }

        val gridSpec = WidgetGridMath.GridSpec(gridColumns, gridRows)

        widgets.forEach { widgetItem ->
            val widget = if (resizingWidget?.id == widgetItem.id) resizingWidget!! else widgetItem
            val isResizing = resizingWidget?.id == widget.id
            var showMenu by remember { mutableStateOf(false) }
            var isAbove by remember { mutableStateOf(true) }

            Box(
                modifier = Modifier
                    .offset {
                        with(density) {
                            IntOffset(
                                (widget.cellX * cellWidth.toPx()).roundToInt(),
                                (topMargin.toPx() + widget.cellY * cellHeight.toPx()).roundToInt()
                            )
                        }
                    }
                    .size(
                        width = cellWidth * widget.spanX,
                        height = cellHeight * widget.spanY
                    )
                    .onGloballyPositioned { coords ->
                        val windowY = coords.positionInWindow().y
                        val screenHeight = coords.parentLayoutCoordinates?.size?.height ?: 2000
                        isAbove = windowY > (screenHeight / 2)
                    }
                    .zIndex(if (isResizing) 1f else 0f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .pointerInput(widget.id, isResizing) {
                            if (!isResizing) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                                    val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                                    val upOrCancel = withTimeoutOrNull(longPressTimeout) {
                                        waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                    }
                                    if (upOrCancel == null) {
                                        resizingWidget = widget
                                        showMenu = true
                                        down.consume()
                                    }
                                }
                            }
                        }
                        .then(
                            if (isResizing) {
                                Modifier
                                    .border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), MaterialTheme.shapes.large)
                            } else Modifier
                        )
                ) {
                    WidgetHostView(
                        appWidgetId = widget.appWidgetId,
                        appWidgetManager = widgetHostManager.getAppWidgetManager(),
                        host = widgetHostManager.getAppWidgetHost(),
                        widthDp = (cellWidth * widget.spanX).value.roundToInt(),
                        heightDp = (cellHeight * widget.spanY).value.roundToInt(),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isResizing) 8.dp else 0.dp)
                    )

                    if (isResizing) {
                        Box(modifier = Modifier.fillMaxSize().clickable(enabled = false) {})
                    }
                }

                if (isResizing) {
                    val cellWidthPx = with(density) { cellWidth.toPx() }.coerceAtLeast(1f)
                    val cellHeightPx = with(density) { cellHeight.toPx() }.coerceAtLeast(1f)

                    val others = remember(widgets, widget.id, widget.pageIndex) {
                        widgets
                            .filter { it.id != widget.id && it.pageIndex == widget.pageIndex }
                            .map { WidgetGridMath.CellRect(it.cellX, it.cellY, it.spanX, it.spanY) }
                    }

                    fun onRectUpdated(newRect: WidgetGridMath.CellRect) {
                        if (newRect.x != widget.cellX || newRect.y != widget.cellY ||
                            newRect.spanX != widget.spanX || newRect.spanY != widget.spanY
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            val updated = widget.copy(
                                cellX = newRect.x,
                                cellY = newRect.y,
                                spanX = newRect.spanX,
                                spanY = newRect.spanY
                            )
                            resizingWidget = updated
                        }
                    }

                    ResizeHandle(
                        modifier = Modifier.align(Alignment.CenterStart),
                        edge = WidgetGridMath.ResizeEdge.START,
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        cellSizePx = cellWidthPx,
                        currentWidget = widget,
                        spec = gridSpec,
                        others = others,
                        onRectChanged = ::onRectUpdated,
                        onCommit = { onUpdateWidget(widget) }
                    )
                    ResizeHandle(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        edge = WidgetGridMath.ResizeEdge.END,
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        cellSizePx = cellWidthPx,
                        currentWidget = widget,
                        spec = gridSpec,
                        others = others,
                        onRectChanged = ::onRectUpdated,
                        onCommit = { onUpdateWidget(widget) }
                    )
                    ResizeHandle(
                        modifier = Modifier.align(Alignment.TopCenter),
                        edge = WidgetGridMath.ResizeEdge.TOP,
                        icon = Icons.Default.KeyboardArrowUp,
                        cellSizePx = cellHeightPx,
                        currentWidget = widget,
                        spec = gridSpec,
                        others = others,
                        onRectChanged = ::onRectUpdated,
                        onCommit = { onUpdateWidget(widget) }
                    )
                    ResizeHandle(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        edge = WidgetGridMath.ResizeEdge.BOTTOM,
                        icon = Icons.Default.KeyboardArrowDown,
                        cellSizePx = cellHeightPx,
                        currentWidget = widget,
                        spec = gridSpec,
                        others = others,
                        onRectChanged = ::onRectUpdated,
                        onCommit = { onUpdateWidget(widget) }
                    )
                }

                val hasConfiguration = remember(widget.appWidgetId) {
                    widgetHostManager.getAppWidgetManager().getAppWidgetInfo(widget.appWidgetId)?.configure != null
                }

                WidgetContextMenu(
                    expanded = showMenu,
                    isAbove = isAbove,
                    onDismiss = { showMenu = false },
                    onRemove = { onRemoveWidget(widget) },
                    onConfigure = { onConfigureWidget(widget.appWidgetId) },
                    hasConfiguration = hasConfiguration
                )
            }
        }

        // Dock is part of the Home Page
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            LauncherPill(
                pagerState = pagerState,
                isDarkWallpaper = isDarkWallpaper,
                onSearchClick = onSearchClick,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LauncherDock(
                apps = dockApps,
                minimizedApps = minimizedApps,
                iconProvider = iconProvider,
                appLauncher = appLauncher
            )
        }
    }
}

@Composable
fun WidgetContextMenu(
    expanded: Boolean,
    isAbove: Boolean,
    onDismiss: () -> Unit,
    onRemove: () -> Unit,
    onConfigure: () -> Unit,
    hasConfiguration: Boolean
) {
    if (expanded) {
        val transformOrigin = if (isAbove) TransformOrigin(0.5f, 1f) else TransformOrigin(0.5f, 0f)
        var menuSize by remember { mutableStateOf(IntSize.Zero) }

        val yOffsetPx = if (isAbove) {
            -(menuSize.height + 20)
        } else {
            20
        }

        Popup(
            onDismissRequest = onDismiss,
            alignment = Alignment.TopCenter,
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
                        .width(IntrinsicSize.Max)
                        .padding(vertical = 8.dp)
                        .onSizeChanged { menuSize = it }
                ) {
                    Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                        if (hasConfiguration) {
                            CompactMenuItem(
                                text = "Configure",
                                icon = { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                onClick = {
                                    onConfigure()
                                    onDismiss()
                                }
                            )
                        }
                        CompactMenuItem(
                            text = "Remove",
                            icon = { Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                onRemove()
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
private fun DottedGridOverlay(
    cols: Int,
    rows: Int,
    cellWidth: Dp,
    cellHeight: Dp,
    topMargin: Dp
) {
    val dotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val topMarginPx = topMargin.toPx()
        for (i in 0..cols) {
            for (j in 0..rows) {
                drawCircle(
                    color = dotColor,
                    radius = 2.dp.toPx(),
                    center = Offset(i * cellWidth.toPx(), topMarginPx + j * cellHeight.toPx())
                )
            }
        }
    }
}

@Composable
private fun ResizeHandle(
    modifier: Modifier = Modifier,
    edge: WidgetGridMath.ResizeEdge,
    icon: ImageVector,
    cellSizePx: Float,
    currentWidget: HomeWidget,
    spec: WidgetGridMath.GridSpec,
    others: List<WidgetGridMath.CellRect>,
    onRectChanged: (WidgetGridMath.CellRect) -> Unit,
    onCommit: () -> Unit
) {
    var dragPx by remember { mutableFloatStateOf(0f) }
    var initialRect by remember {
        mutableStateOf(
            WidgetGridMath.CellRect(
                currentWidget.cellX,
                currentWidget.cellY,
                currentWidget.spanX,
                currentWidget.spanY
            )
        )
    }

    val isHorizontal = edge == WidgetGridMath.ResizeEdge.START || edge == WidgetGridMath.ResizeEdge.END

    Box(
        modifier = modifier
            .size(44.dp) // Increased touch target
            .offset {
                if (isHorizontal) {
                    IntOffset(dragPx.roundToInt(), 0)
                } else {
                    IntOffset(0, dragPx.roundToInt())
                }
            }
            .pointerInput(edge, cellSizePx) {
                if (cellSizePx <= 0f) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        dragPx = 0f
                        initialRect = WidgetGridMath.CellRect(
                            currentWidget.cellX,
                            currentWidget.cellY,
                            currentWidget.spanX,
                            currentWidget.spanY
                        )
                    },
                    onDragEnd = {
                        dragPx = 0f
                        onCommit()
                    },
                    onDragCancel = {
                        dragPx = 0f
                        onCommit()
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val delta = if (isHorizontal) dragAmount.x else dragAmount.y
                    dragPx += delta

                    val minPx = when (edge) {
                        WidgetGridMath.ResizeEdge.START -> -initialRect.x * cellSizePx
                        WidgetGridMath.ResizeEdge.END -> -(initialRect.spanX - 1) * cellSizePx
                        WidgetGridMath.ResizeEdge.TOP -> -initialRect.y * cellSizePx
                        WidgetGridMath.ResizeEdge.BOTTOM -> -(initialRect.spanY - 1) * cellSizePx
                    }
                    val maxPx = when (edge) {
                        WidgetGridMath.ResizeEdge.START -> (initialRect.spanX - 1) * cellSizePx
                        WidgetGridMath.ResizeEdge.END -> (spec.columns - initialRect.x - initialRect.spanX) * cellSizePx
                        WidgetGridMath.ResizeEdge.TOP -> (initialRect.spanY - 1) * cellSizePx
                        WidgetGridMath.ResizeEdge.BOTTOM -> (spec.rows - initialRect.y - initialRect.spanY) * cellSizePx
                    }

                    // Fluid feel: Allow the handle to move slightly past limits but coerce the calculation
                    val calculationDragPx = dragPx.coerceIn(minPx - cellSizePx * 0.4f, maxPx + cellSizePx * 0.4f)

                    val newRect = WidgetGridMath.calculateResizedRect(
                        initial = initialRect,
                        edge = edge,
                        dragPx = calculationDragPx,
                        cellSizePx = cellSizePx,
                        spec = spec,
                        others = others
                    )
                    onRectChanged(newRect)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            tonalElevation = 6.dp,
            shadowElevation = 4.dp,
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
