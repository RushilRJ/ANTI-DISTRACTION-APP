package com.antiphone.app.domain.model

data class BlockedApp(
    val packageName: String,
    val label: String,
    val enabled: Boolean = true,
)

data class LaunchableApp(
    val packageName: String,
    val label: String,
)
