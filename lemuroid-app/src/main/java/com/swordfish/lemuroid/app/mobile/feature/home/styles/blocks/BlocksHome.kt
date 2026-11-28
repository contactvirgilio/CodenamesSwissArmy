package com.swordfish.lemuroid.app.mobile.feature.home.styles.blocks

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.home.HomeActions
import com.swordfish.lemuroid.app.mobile.feature.home.HomeNotification
import com.swordfish.lemuroid.app.mobile.feature.home.HomeViewModel
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.GameMediaImage
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.SelectionStyle
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.focusHighlight
import com.swordfish.lemuroid.app.shared.screenshots.rememberGameScreenshot
import com.swordfish.lemuroid.app.shared.screenshots.rememberScreenshotStyle
import com.swordfish.lemuroid.app.shared.tiles.SystemTileColors
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.db.entity.Game

private val GAP = 8.dp
private val BLOCK_DARK = Color(0xFF1B1B1F)

/**
 * Blocks Home: square colour tiles. The last played game fills a wide Continue block, then the
 * other recent games, this week's play time, and Discover.
 */
@Composable
fun BlocksHome(
    modifier: Modifier,
    state: HomeViewModel.UIState,
    actions: HomeActions,
) {
    val gridState = rememberLazyGridState()

    // Sections load separately; stay at the top while the user hasn't scrolled.
    LaunchedEffect(state.recentGames.map { it.id }, state.discoveryGames.map { it.id }) {
        if (gridState.firstVisibleItemIndex <= 3) gridState.scrollToItem(0)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // Wide screens (RPC, landscape) get four columns, phones two.
        val wide = maxWidth > maxHeight
        val columns = if (wide) 4 else 2
        val continueHeight = (maxHeight * if (wide) 0.40f else 0.24f).coerceAtLeast(130.dp)
        val tileHeight = (maxHeight * if (wide) 0.30f else 0.19f).coerceAtLeast(110.dp)
        val last = state.recentGames.firstOrNull()

        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            state = gridState,
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(10.dp),
            horizontalArrangement = Arrangement.spacedBy(GAP),
            verticalArrangement = Arrangement.spacedBy(GAP),
        ) {
            notifications(state, actions)
            if (last != null) {
                item(key = "continue", span = { GridItemSpan(maxLineSpan) }) {
                    ContinueBlock(last, state.playTime.byGame[last.id] ?: 0, continueHeight, actions)
                }
            }
            items(state.recentGames.drop(1), key = { "recent-${it.id}" }) { game ->
                GameBlock(game, tileHeight, actions)
            }
            item(key = "week", span = { GridItemSpan(maxLineSpan) }) {
                WeekBlock(state.playTime, actions.onOpenActivity)
            }
            if (state.discoveryGames.isNotEmpty()) {
                item(key = "discover-title", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        modifier = Modifier.padding(top = 8.dp),
                        text = stringResource(R.string.discover),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                items(state.discoveryGames, key = { "discover-${it.id}" }) { game ->
                    GameBlock(game, tileHeight, actions)
                }
            }
        }
    }
}

private fun LazyGridScope.notifications(
    state: HomeViewModel.UIState,
    actions: HomeActions,
) {
    if (state.showNoNotificationPermissionCard) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            HomeNotification(
                titleId = R.string.home_notification_title,
                messageId = R.string.home_notification_message,
                actionId = R.string.home_notification_action,
                onAction = actions.onEnableNotifications,
            )
        }
    }
    if (state.showNoGamesCard) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            HomeNotification(
                titleId = R.string.home_empty_title,
                messageId = R.string.home_empty_message,
                actionId = R.string.home_empty_action,
                onAction = actions.onSetDirectory,
                enabled = !state.indexInProgress,
            )
        }
    }
    if (state.showNoMicrophonePermissionCard) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            HomeNotification(
                titleId = R.string.home_microphone_title,
                messageId = R.string.home_microphone_message,
                actionId = R.string.home_microphone_action,
                onAction = actions.onEnableMicrophone,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.gameActions(
    game: Game,
    actions: HomeActions,
): Modifier =
    combinedClickable(
        onClick = { actions.onGameClick(game) },
        onLongClick = { actions.onGameLongClick(game) },
    )

@Composable
private fun ContinueBlock(
    game: Game,
    played: Long,
    height: Dp,
    actions: HomeActions,
) {
    val colors = SystemTileColors.forSystemId(game.systemId)
    val text = Color(colors.text)
    val system = stringResource(GameSystem.findById(game.systemId).shortTitleResId)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height)
                .focusHighlight(shape = RectangleShape, zoom = 1f)
                .background(Color(colors.base))
                .border(3.dp, SelectionStyle.color, RectangleShape)
                .gameActions(game, actions)
                .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GamePicture(game, Modifier.fillMaxHeight().weight(0.42f))
        Column(modifier = Modifier.weight(0.58f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.home_continue).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = text,
            )
            Text(
                text = game.displayName(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = text,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (played >= MINUTE) "$system · ${formatPlayTime(played)}" else system,
                style = MaterialTheme.typography.labelMedium,
                color = text,
            )
        }
    }
}

@Composable
private fun GameBlock(
    game: Game,
    height: Dp,
    actions: HomeActions,
) {
    val colors = SystemTileColors.forSystemId(game.systemId)
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height)
                .focusHighlight(shape = RectangleShape, zoom = 1.04f)
                .background(Color(colors.base))
                .gameActions(game, actions)
                .padding(8.dp),
    ) {
        GamePicture(game, Modifier.fillMaxWidth().weight(1f))
        Text(
            modifier = Modifier.padding(top = 6.dp),
            text = game.displayName(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(colors.text),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The game's screenshot in the Screenshots style (once taken), otherwise its cartridge or disc. */
@Composable
private fun GamePicture(
    game: Game,
    modifier: Modifier,
) {
    val shot = if (rememberScreenshotStyle()) rememberGameScreenshot(game) else null
    if (shot != null) {
        val bitmap = remember(shot) { shot.asImageBitmap() }
        Image(
            bitmap = bitmap,
            contentDescription = game.displayName(),
            modifier = modifier,
            contentScale = ContentScale.Fit,
            filterQuality = FilterQuality.None,
        )
    } else {
        GameMediaImage(modifier = modifier, game = game)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WeekBlock(
    playTime: HomeViewModel.PlayTime,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .focusHighlight(shape = RectangleShape, zoom = 1f)
                .background(BLOCK_DARK)
                .combinedClickable(onClick = onClick)
                .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.home_this_week).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = Color.LightGray,
        )
        Text(
            text = formatPlayTime(playTime.week),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            text = pluralStringResource(R.plurals.home_week_games, playTime.weekGames, playTime.weekGames),
            style = MaterialTheme.typography.labelMedium,
            color = Color.LightGray,
        )
    }
}

private const val MINUTE = 60_000L

/** "6 h 20 min", "45 min": the units read the same in English, Portuguese and Spanish. */
private fun formatPlayTime(millis: Long): String {
    val minutes = millis / MINUTE
    val hours = minutes / 60
    return if (hours > 0) "$hours h ${minutes % 60} min" else "$minutes min"
}
