package com.antiphone.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OverrideEventDao {
    @Insert
    suspend fun insert(entity: OverrideEventEntity)

    @Query("SELECT * FROM override_events ORDER BY atEpochMs DESC LIMIT 50")
    fun observeRecent(): Flow<List<OverrideEventEntity>>
}
