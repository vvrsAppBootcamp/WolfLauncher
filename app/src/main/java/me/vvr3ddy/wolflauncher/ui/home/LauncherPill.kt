package me.vvr3ddy.wolflauncher.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherPill(
    pagerState: PagerState,
    isDarkWallpaper: Boolean,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit = {}
) {
    val isScrolling by remember {
        derivedStateOf {
            pagerState.isScrollInProgress || pagerState.currentPageOffsetFraction != 0f
        }
    }
    
    Surface(
        modifier = modifier
            .animateContentSize(spring(stiffness = 800f))
            .padding(vertical = 8.dp),
        shape = CircleShape,
        color = (if (isDarkWallpaper) Color.White else Color.Black).copy(alpha = 0.15f),
        tonalElevation = 4.dp
    ) {
        AnimatedContent(
            targetState = isScrolling,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "pill_morph"
        ) { scrolling ->
            if (scrolling) {
                PaginationDots(pagerState, isDarkWallpaper)
            } else {
                SearchButton(isDarkWallpaper, onSearchClick)
            }
        }
    }
}

@Composable
private fun SearchButton(
    isDarkWallpaper: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val contentColor = if (isDarkWallpaper) Color.White else Color.Black
        
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = contentColor.copy(alpha = 0.8f)
        )
        Text(
            text = "Search",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                letterSpacing = 0.5.sp
            ),
            color = contentColor.copy(alpha = 0.8f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PaginationDots(
    pagerState: PagerState,
    isDarkWallpaper: Boolean
) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val totalPages = pagerState.pageCount
        val currentPage = pagerState.currentPage
        
        // Window logic: display 4 dots max. 
        // If > 4, keep current at 2nd dot (index 1) if possible.
        val visibleCount = minOf(totalPages, 4)
        val startPage = if (totalPages <= 4) {
            0
        } else {
            (currentPage - 1).coerceIn(0, totalPages - visibleCount)
        }

        repeat(visibleCount) { index ->
            val pageIndex = startPage + index
            val isActive = pageIndex == currentPage
            
            val dotColor by animateColorAsState(
                targetValue = if (isActive) {
                    if (isDarkWallpaper) Color.White else Color.Black
                } else {
                    (if (isDarkWallpaper) Color.White else Color.Black).copy(alpha = 0.3f)
                },
                label = "dot_color"
            )

            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}
