package com.antiphone.app.trigger

import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.companion.AssociationRequest
import android.companion.BluetoothDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.IntentSender
import android.os.Handler
import android.os.Looper
import com.antiphone.app.data.trigger.TriggerDeviceRepository
import com.antiphone.app.domain.model.TriggerDevice
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompanionAssociation @Inject constructor(
    private val repository: TriggerDeviceRepository,
) {
    @SuppressLint("MissingPermission")
    fun bondedDevices(activity: Activity): List<TriggerDevice> {
        val manager = activity.getSystemService(BluetoothManager::class.java) ?: return emptyList()
        val adapter = manager.adapter ?: return emptyList()
        return try {
            adapter.bondedDevices.orEmpty().map { device ->
                TriggerDevice(
                    address = device.address.uppercase(),
                    name = device.name?.ifBlank { device.address } ?: device.address,
                )
            }.sortedBy { it.name.lowercase() }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun requestNearby(
        activity: Activity,
        onChooser: (IntentSender) -> Unit,
        onFailure: (String) -> Unit,
    ) {
        val cdm = activity.getSystemService(CompanionDeviceManager::class.java)
        if (cdm == null) {
            onFailure("Companion Device Manager is not available on this phone.")
            return
        }
        val request = AssociationRequest.Builder()
            .addDeviceFilter(BluetoothDeviceFilter.Builder().build())
            .setSingleDevice(true)
            .build()
        cdm.associate(
            request,
            object : CompanionDeviceManager.Callback() {
                override fun onAssociationPending(intentSender: IntentSender) {
                    onChooser(intentSender)
                }

                @Deprecated("Deprecated in Java")
                override fun onDeviceFound(intentSender: IntentSender) {
                    onChooser(intentSender)
                }

                override fun onFailure(error: CharSequence?) {
                    onFailure(error?.toString() ?: "Could not find a nearby device.")
                }
            },
            Handler(Looper.getMainLooper()),
        )
    }

    @SuppressLint("MissingPermission")
    suspend fun completeAssociation(activity: Activity, device: BluetoothDevice) {
        val address = device.address.uppercase()
        val name = try {
            device.name?.ifBlank { address } ?: address
        } catch (_: SecurityException) {
            address
        }
        repository.save(
            TriggerDevice(
                address = address,
                name = name,
                cdmAssociated = true,
                enabled = true,
            ),
        )
        runCatching {
            val cdm = activity.getSystemService(CompanionDeviceManager::class.java)
            cdm?.startObservingDevicePresence(address)
        }
        repository.setCdmAssociated(address, true)
    }

    suspend fun saveBonded(device: TriggerDevice) {
        repository.save(device.copy(enabled = true))
    }

    fun startObserving(activity: Activity, address: String) {
        runCatching {
            activity.getSystemService(CompanionDeviceManager::class.java)
                ?.startObservingDevicePresence(address)
        }
    }
}
