package com.antiphone.app.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antiphone.app.data.apps.BlockedAppRepository
import com.antiphone.app.data.reminder.EntryReminderRepository
import com.antiphone.app.data.trigger.TriggerDeviceRepository
import com.antiphone.app.domain.model.SessionState
import com.antiphone.app.domain.session.SessionEngine
import com.antiphone.app.domain.session.SessionSnapshot
import com.antiphone.app.platform.PermissionQueries
import com.antiphone.app.platform.SetupStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val snapshot: SessionSnapshot = SessionSnapshot(),
    val deviceName: String? = null,
    val setup: SetupStatus = SetupStatus(
        notifications = false,
        bluetooth = false,
        accessibility = false,
        batteryUnrestricted = false,
        hasTrigger = false,
        blockedAppCount = 0,
        reminderCount = 0,
    ),
) {
    val session: SessionState get() = snapshot.state
    val canArm: Boolean
        get() = setup.canArm &&
            session != SessionState.Locked &&
            session != SessionState.EmergencyWait
    val armedSwitchOn: Boolean
        get() = snapshot.armed && session != SessionState.NeedsSetup && session != SessionState.Disarmed
}

private data class DevicePerms(
    val notifications: Boolean = false,
    val bluetooth: Boolean = false,
    val accessibility: Boolean = false,
    val battery: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sessionEngine: SessionEngine,
    triggerDevices: TriggerDeviceRepository,
    blockedApps: BlockedAppRepository,
    reminders: EntryReminderRepository,
) : ViewModel() {
    private val perms = MutableStateFlow(DevicePerms())

    private val reminderCount = reminders.observeAll()

    val state: StateFlow<HomeUiState> = combine(
        sessionEngine.snapshot,
        sessionEngine.presentName,
        triggerDevices.observeEnabledCount(),
        blockedApps.observeEnabledCount(),
        combine(reminderCount, perms) { list, p -> list to p },
    ) { snapshot, name, triggerCount, blockedCount, remAndPerms ->
        val remindersList = remAndPerms.first
        val p = remAndPerms.second
        HomeUiState(
            snapshot = snapshot,
            deviceName = name,
            setup = SetupStatus(
                notifications = p.notifications,
                bluetooth = p.bluetooth,
                accessibility = p.accessibility,
                batteryUnrestricted = p.battery,
                hasTrigger = triggerCount > 0,
                blockedAppCount = blockedCount,
                reminderCount = remindersList.size,
            ),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun refresh(context: Context) {
        perms.value = DevicePerms(
            notifications = PermissionQueries.hasNotifications(context),
            bluetooth = PermissionQueries.hasBluetooth(context),
            accessibility = PermissionQueries.hasAccessibility(context),
            battery = PermissionQueries.batteryUnrestricted(context),
        )
        sessionEngine.refreshSetup()
    }

    fun onArmToggled(armed: Boolean) {
        if (!state.value.setup.canArm) return
        sessionEngine.setArmed(armed)
    }
}
