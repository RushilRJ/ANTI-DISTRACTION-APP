package com.antiphone.app.ui.devices

import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antiphone.app.data.trigger.TriggerDeviceRepository
import com.antiphone.app.domain.model.TriggerDevice
import com.antiphone.app.trigger.CompanionAssociation
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TriggerDeviceViewModel @Inject constructor(
    private val repository: TriggerDeviceRepository,
    private val association: CompanionAssociation,
) : ViewModel() {
    val saved: StateFlow<List<TriggerDevice>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _bonded = MutableStateFlow<List<TriggerDevice>>(emptyList())
    val bonded: StateFlow<List<TriggerDevice>> = _bonded

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun refreshBonded(activity: Activity) {
        _bonded.value = association.bondedDevices(activity)
    }

    fun addBonded(device: TriggerDevice) {
        viewModelScope.launch {
            association.saveBonded(device)
            _message.value = "Watching ${device.name}"
        }
    }

    fun remove(address: String) {
        viewModelScope.launch { repository.delete(address) }
    }

    fun requestNearby(
        activity: Activity,
        onChooser: (android.content.IntentSender) -> Unit,
    ) {
        association.requestNearby(
            activity = activity,
            onChooser = onChooser,
            onFailure = { _message.value = it },
        )
    }

    fun onAssociated(activity: Activity, device: BluetoothDevice) {
        viewModelScope.launch {
            association.completeAssociation(activity, device)
            _message.value = "Trigger added"
        }
    }

    @Suppress("DEPRECATION")
    fun deviceFromResult(data: android.content.Intent?): BluetoothDevice? {
        if (data == null) return null
        return if (Build.VERSION.SDK_INT >= 33) {
            data.getParcelableExtra(
                android.companion.CompanionDeviceManager.EXTRA_DEVICE,
                BluetoothDevice::class.java,
            )
        } else {
            data.getParcelableExtra(android.companion.CompanionDeviceManager.EXTRA_DEVICE)
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
