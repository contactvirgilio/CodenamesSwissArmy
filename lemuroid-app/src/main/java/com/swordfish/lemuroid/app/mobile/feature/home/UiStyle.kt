package com.swordfish.lemuroid.app.mobile.feature.home

/**
 * The front UI styles. All styles share the same state ([HomeViewModel]) and actions
 * ([HomeActions]); each one only draws. Shelf and List + preview will be added here.
 */
enum class UiStyle {
    BLOCKS,
}

/** The style in use. Becomes a Settings choice once there is more than one. */
val currentUiStyle = UiStyle.BLOCKS
