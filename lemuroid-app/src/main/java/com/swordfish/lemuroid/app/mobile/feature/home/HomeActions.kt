package com.swordfish.lemuroid.app.mobile.feature.home

import com.swordfish.lemuroid.lib.library.db.entity.Game

/** Everything a Home screen can do, whatever its style. */
class HomeActions(
    val onGameClick: (Game) -> Unit,
    val onGameLongClick: (Game) -> Unit,
    val onOpenActivity: () -> Unit,
    val onEnableNotifications: () -> Unit,
    val onEnableMicrophone: () -> Unit,
    val onSetDirectory: () -> Unit,
)
