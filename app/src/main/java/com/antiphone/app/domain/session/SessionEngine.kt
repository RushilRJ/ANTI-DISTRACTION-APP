package com.antiphone.app.domain.session

import android.content.Context
import com.antiphone.app.data.local.OverrideEventRepository
import com.antiphone.app.data.prefs.PrefsRepository
import com.antiphone.app.data.trigger.TriggerDeviceRepository
import com.antiphone.app.domain.reminder.RoomEntryCoordinator
import com.antiphone.app.platform.FocusLockService
import com.antiphone.app.platform.PermissionQueries
import com.antiphone.app.trigger.TriggerMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Singleton
class SessionEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs: PrefsRepository,
    private val triggerDevices: TriggerDeviceRepository,
    private val triggerMonitor: TriggerMonitor,
    private val roomEntry: RoomEntryCoordinator,
    private val overrides: OverrideEventRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _snapshot = MutableStateFlow(SessionSnapshot())
    val snapshot: StateFlow<SessionSnapshot> = _snapshot.asStateFlow()
    val presentName: StateFlow<String?> get() = triggerMonitor.presentName

    @Volatile
    private var started = false

    fun start() {
        if (started) return
        started = true
        triggerMonitor.start(scope)
        scope.launch {
            val restored = prefs.loadSnapshot()
            _snapshot.value = restored
            while (true) {
                dispatch(SessionEvent.Tick)
                delay(1_000)
            }
        }
        scope.launch {
            combine(
                triggerDevices.observeEnabledCount(),
                triggerMonitor.present,
            ) { count, present -> count to present }
                .collect { (count, present) ->
                    val complete = PermissionQueries.hasBluetooth(context) && count > 0
                    dispatch(SessionEvent.SetupChanged(complete))
                    dispatch(if (present) SessionEvent.TriggerPresent else SessionEvent.TriggerAbsent)
                }
        }
        scope.launch {
            snapshot.distinctUntilChanged { a, b -> a.state == b.state && a.armed == b.armed }
                .collect { syncService(it) }
        }
    }

    fun refreshSetup(triggerCount: Int? = null) {
        scope.launch {
            val count = triggerCount ?: triggerDevices.enabled().size
            val complete = PermissionQueries.hasBluetooth(context) && count > 0
            dispatch(SessionEvent.SetupChanged(complete))
        }
    }

    fun setArmed(armed: Boolean) {
        scope.launch { dispatch(SessionEvent.SetArmed(armed)) }
    }

    fun startEmergency() {
        scope.launch { dispatch(SessionEvent.EmergencyStarted) }
    }

    fun cancelEmergency() {
        scope.launch { dispatch(SessionEvent.EmergencyCancelled) }
    }

    fun confirmEmergency() {
        scope.launch {
            val minutes = prefs.settingsOnce().tempUnlockMinutes
            dispatch(SessionEvent.EmergencyConfirmed(minutes * 60_000L))
            overrides.recordEmergency(minutes * 60_000L)
        }
    }

    private suspend fun dispatch(event: SessionEvent) {
        val settings = prefs.settingsOnce()
        val previous = _snapshot.value
        val next = SessionReducer.reduce(
            current = previous,
            event = event,
            nowEpochMs = System.currentTimeMillis(),
            graceMs = settings.disconnectGraceSeconds * 1000L,
        )
        if (next != previous) {
            _snapshot.value = next
            prefs.saveSnapshot(next)
            if (next.isWalkIn(previous)) {
                roomEntry.onEnteredRoom()
            }
        }
    }

    private fun syncService(snapshot: SessionSnapshot) {
        scope.launch(Dispatchers.Main.immediate) {
            if (snapshot.state.holdsFocusService) {
                runCatching { FocusLockService.start(context) }
            } else {
                runCatching { FocusLockService.stop(context) }
            }
        }
    }

    fun isBlockingActive(): Boolean = snapshot.value.state.isBlockingActive
}
