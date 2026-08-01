package me.vvr3ddy.wolflauncher.ui.launcher

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.vvr3ddy.wolflauncher.data.AppIconProvider
import me.vvr3ddy.wolflauncher.data.AppLauncher
import me.vvr3ddy.wolflauncher.domain.LauncherApp
import me.vvr3ddy.wolflauncher.ui.home.HomePage
import me.vvr3ddy.wolflauncher.ui.library.AppCategoryGroup

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
                groups = uiState.categoryGroups,
                recentlyInstalled = uiState.recentlyInstalled,
                recentlyUsed = uiState.recentlyUsed,
                hasUsageAccess = uiState.hasUsageAccess,
                iconProvider = iconProvider,
                appLauncher = appLauncher,
                onEnableUsageAccess = onEnableUsageAccess
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherPager(
    groups: List<AppCategoryGroup>,
    recentlyInstalled: List<LauncherApp>,
    recentlyUsed: List<LauncherApp>,
    hasUsageAccess: Boolean,
    iconProvider: AppIconProvider,
    appLauncher: AppLauncher,
    onEnableUsageAccess: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { 2 }
    )

    HorizontalPager(
        state = pagerState
    ) { page ->
        when (page) {
            0 -> {
                HomePage()
            }

            1 -> {
                AppLibraryPage(
                    groups = groups,
                    recentlyInstalled = recentlyInstalled,
                    recentlyUsed = recentlyUsed,
                    hasUsageAccess = hasUsageAccess,
                    iconProvider = iconProvider,
                    appLauncher = appLauncher,
                    onEnableUsageAccess = onEnableUsageAccess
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