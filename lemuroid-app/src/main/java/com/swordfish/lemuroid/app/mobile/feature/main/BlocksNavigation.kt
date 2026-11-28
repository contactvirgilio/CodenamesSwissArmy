package com.swordfish.lemuroid.app.mobile.feature.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.apps.rememberAppsTabVisible
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.focusHighlight

private val CHIP_MIN_WIDTH = 76.dp
private val CHIP_GAP = 6.dp

/** The Blocks style's navigation: a row of square chips along the top. */
@Composable
fun BlocksNavigation(
    modifier: Modifier = Modifier,
    currentRoute: MainRoute,
    navController: NavHostController,
) {
    val appsTabVisible = rememberAppsTabVisible()

    // Leave the Apps tab if it gets hidden while open.
    LaunchedEffect(appsTabVisible, currentRoute) {
        if (!appsTabVisible && currentRoute == MainRoute.APPS) {
            navController.navigate(MainRoute.HOME.route) {
                popUpTo(navController.graph.findStartDestination().id)
                launchSingleTop = true
            }
        }
    }

    val destinations =
        MainNavigationRoutes.values().filter { it != MainNavigationRoutes.APPS || appsTabVisible }

    BoxWithConstraints(modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
        // Equal widths when every chip fits; otherwise the row scrolls sideways.
        val count = destinations.size + 1
        val even = (maxWidth - CHIP_GAP * (count - 1)) / count
        val fits = even >= CHIP_MIN_WIDTH
        Row(
            modifier = if (fits) Modifier else Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(CHIP_GAP),
        ) {
            val width = if (fits) Modifier.width(even) else Modifier
            destinations.forEach { destination ->
                Chip(
                    modifier = width,
                    title = stringResource(destination.titleId),
                    selected = currentRoute.root == destination.route,
                ) {
                    navController.navigate(destination.route.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                        launchSingleTop = true
                        restoreState = false
                    }
                }
            }
            Chip(modifier = width, title = stringResource(R.string.settings), selected = false) {
                navController.navigate(MainRoute.SETTINGS.route)
            }
        }
    }
}

@Composable
private fun Chip(
    modifier: Modifier,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            modifier
                .focusHighlight(shape = RectangleShape, zoom = 1f)
                .height(40.dp)
                .background(if (selected) Color.White else Color(0xFF1B1B1F))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color.Black else Color(0xFFB0B0B8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
