package com.antiphone.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "override_events")
data class OverrideEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val atEpochMs: Long,
    val durationMs: Long,
    val reason: String,
)
