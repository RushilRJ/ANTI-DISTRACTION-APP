package com.antiphone.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TriggerDeviceDao {
    @Query("SELECT * FROM trigger_devices ORDER BY name ASC")
    fun observeAll(): Flow<List<TriggerDeviceEntity>>

    @Query("SELECT * FROM trigger_devices WHERE enabled = 1")
    suspend fun enabled(): List<TriggerDeviceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TriggerDeviceEntity)

    @Query("DELETE FROM trigger_devices WHERE address = :address")
    suspend fun delete(address: String)

    @Query("UPDATE trigger_devices SET enabled = :enabled WHERE address = :address")
    suspend fun setEnabled(address: String, enabled: Boolean)

    @Query("UPDATE trigger_devices SET cdmAssociated = :associated WHERE address = :address")
    suspend fun setCdmAssociated(address: String, associated: Boolean)

    @Query("SELECT COUNT(*) FROM trigger_devices WHERE enabled = 1")
    fun observeEnabledCount(): Flow<Int>
}
