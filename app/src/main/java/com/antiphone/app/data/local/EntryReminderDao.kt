package com.antiphone.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryReminderDao {
    @Query("SELECT * FROM entry_reminders ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<EntryReminderEntity>>

    @Query("SELECT * FROM entry_reminders ORDER BY sortOrder ASC, id ASC")
    suspend fun getAll(): List<EntryReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: EntryReminderEntity): Long

    @Query("UPDATE entry_reminders SET done = :done WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean)

    @Query("UPDATE entry_reminders SET done = 0 WHERE everyVisit = 1 AND enabled = 1")
    suspend fun resetRecurring()

    @Query("DELETE FROM entry_reminders WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM entry_reminders")
    suspend fun maxSortOrder(): Int
}
