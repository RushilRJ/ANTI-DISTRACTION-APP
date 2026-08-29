package com.antiphone.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.antiphone.app.domain.model.BlockedApp

@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val enabled: Boolean,
) {
    fun toDomain() = BlockedApp(
        packageName = packageName,
        label = label,
        enabled = enabled,
    )
}

fun BlockedApp.toEntity() = BlockedAppEntity(
    packageName = packageName,
    label = label,
    enabled = enabled,
)
