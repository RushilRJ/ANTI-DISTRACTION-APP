package com.antiphone.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS trigger_devices (
                address TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                cdmAssociated INTEGER NOT NULL,
                enabled INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS blocked_apps (
                packageName TEXT NOT NULL PRIMARY KEY,
                label TEXT NOT NULL,
                enabled INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS override_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                atEpochMs INTEGER NOT NULL,
                durationMs INTEGER NOT NULL,
                reason TEXT NOT NULL
            )
            """.trimIndent(),
        )
    }
}
