package com.antiphone.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        EntryReminderEntity::class,
        TriggerDeviceEntity::class,
        BlockedAppEntity::class,
        OverrideEventEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AntiPhoneDatabase : RoomDatabase() {
    abstract fun entryReminderDao(): EntryReminderDao
    abstract fun triggerDeviceDao(): TriggerDeviceDao
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun overrideEventDao(): OverrideEventDao
}
