package com.sleeppet.domain.model

data class WatchedApp(
    val id: String,
    val displayName: String,
    val iconKey: String,
    val isSelected: Boolean,
)

typealias SelectableApp = WatchedApp
