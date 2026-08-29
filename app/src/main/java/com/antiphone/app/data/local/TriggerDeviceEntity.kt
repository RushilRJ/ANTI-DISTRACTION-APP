package com.antiphone.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.antiphone.app.domain.model.TriggerDevice

@Entity(tableName = "trigger_devices")
data class TriggerDeviceEntity(
    @PrimaryKey val address: String,
    val name: String,
    val cdmAssociated: Boolean,
    val enabled: Boolean,
) {
    fun toDomain() = TriggerDevice(
        address = address,
        name = name,
        cdmAssociated = cdmAssociated,
        enabled = enabled,
    )
}

fun TriggerDevice.toEntity() = TriggerDeviceEntity(
    address = address.uppercase(),
    name = name,
    cdmAssociated = cdmAssociated,
    enabled = enabled,
)
