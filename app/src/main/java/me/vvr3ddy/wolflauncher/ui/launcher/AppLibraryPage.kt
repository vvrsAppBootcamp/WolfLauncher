package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
import me.vvr3ddy.wolflauncher.domain.LauncherApp

@Composable
fun AppLibraryPage(
    apps: List<LauncherApp>,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 16.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(
            items = apps,
            key = { app ->
                "${app.user.hashCode()}-${app.componentName.flattenToString()}"
            }
        ) { app ->
            AppGridItem(
                app = app,
                iconProvider = iconProvider,
                onClick = {
                    appLauncher.launch(app)
                }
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