package com.antiphone.app.data.trigger

import com.antiphone.app.data.local.TriggerDeviceDao
import com.antiphone.app.data.local.toEntity
import com.antiphone.app.domain.model.TriggerDevice
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TriggerDeviceRepository @Inject constructor(
    private val dao: TriggerDeviceDao,
) {
    fun observeAll(): Flow<List<TriggerDevice>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    fun observeEnabledCount(): Flow<Int> = dao.observeEnabledCount()

    suspend fun enabled(): List<TriggerDevice> = dao.enabled().map { it.toDomain() }

    suspend fun save(device: TriggerDevice) {
        dao.upsert(device.toEntity())
    }

    suspend fun delete(address: String) {
        dao.delete(address.uppercase())
    }

    suspend fun setCdmAssociated(address: String, associated: Boolean) {
        dao.setCdmAssociated(address.uppercase(), associated)
    }
}
