package com.antiphone.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.antiphone.app.domain.model.EntryReminder

@Entity(tableName = "entry_reminders")
data class EntryReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String,
    val enabled: Boolean,
    val everyVisit: Boolean,
    val done: Boolean,
    val sortOrder: Int,
    val createdAtEpochMs: Long,
) {
    fun toDomain() = EntryReminder(
        id = id,
        title = title,
        note = note,
        enabled = enabled,
        everyVisit = everyVisit,
        done = done,
        sortOrder = sortOrder,
    )
}

fun EntryReminder.toEntity(createdAtEpochMs: Long = System.currentTimeMillis()) =
    EntryReminderEntity(
        id = id,
        title = title,
        note = note,
        enabled = enabled,
        everyVisit = everyVisit,
        done = done,
        sortOrder = sortOrder,
        createdAtEpochMs = createdAtEpochMs,
    )
