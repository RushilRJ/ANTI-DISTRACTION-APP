package com.antiphone.app.trigger

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.antiphone.app.data.trigger.TriggerDeviceRepository
import com.antiphone.app.domain.model.TriggerDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Singleton
class TriggerMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val devices: TriggerDeviceRepository,
    private val hub: TriggerPresenceHub,
) {
    private val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
    private val _present = MutableStateFlow(false)
    val present: StateFlow<Boolean> = _present.asStateFlow()

    private val _presentName = MutableStateFlow<String?>(null)
    val presentName: StateFlow<String?> = _presentName.asStateFlow()

    private var pollJob: Job? = null
    private var started = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            evaluate(latestDevices)
        }
    }

    @Volatile
    private var latestDevices: List<TriggerDevice> = emptyList()

    fun start(scope: CoroutineScope) {
        if (started) return
        started = true
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(android.bluetooth.BluetoothAdapter.ACTION_STATE_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        scope.launch {
            combine(devices.observeAll(), hub.cdmAddresses) { list, _ -> list }
                .collect { list ->
                    latestDevices = list.filter { it.enabled }
                    evaluate(latestDevices)
                }
        }
        pollJob = scope.launch {
            while (true) {
                evaluate(latestDevices)
                delay(3_000)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun evaluate(triggers: List<TriggerDevice>) {
        if (triggers.isEmpty()) {
            _present.value = false
            _presentName.value = null
            return
        }
        val wanted = triggers.map { it.address.uppercase() }.toSet()
        val connected = connectedAddresses()
        val viaCdm = hub.cdmAddresses.value.intersect(wanted)
        val viaClassic = connected.intersect(wanted)
        val active = viaCdm + viaClassic
        _present.value = active.isNotEmpty()
        _presentName.value = triggers.firstOrNull { it.address.uppercase() in active }?.name
            ?: triggers.firstOrNull()?.name
    }

    @SuppressLint("MissingPermission")
    private fun connectedAddresses(): Set<String> {
        val adapter = bluetoothManager?.adapter ?: return emptySet()
        if (!adapter.isEnabled) return emptySet()
        val out = mutableSetOf<String>()
        val profiles = buildList {
            add(BluetoothProfile.A2DP)
            add(BluetoothProfile.HEADSET)
            add(BluetoothProfile.GATT)
            add(BluetoothProfile.GATT_SERVER)
            add(BluetoothProfile.HID_DEVICE)
            if (Build.VERSION.SDK_INT >= 33) add(BluetoothProfile.LE_AUDIO)
        }
        for (profile in profiles) {
            try {
                bluetoothManager.getConnectedDevices(profile).forEach { device ->
                    device.address?.let { out += it.uppercase() }
                }
            } catch (_: SecurityException) {
            } catch (_: Exception) {
            }
        }
        return out
    }
}
