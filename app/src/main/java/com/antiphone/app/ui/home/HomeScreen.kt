package com.antiphone.app.ui.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.domain.model.SessionState
import com.antiphone.app.platform.SetupStatus
import com.antiphone.app.ui.components.AntiPhoneTopBar
import com.antiphone.app.ui.components.CheckRow
import com.antiphone.app.ui.components.GoldButton
import com.antiphone.app.ui.components.Overline
import com.antiphone.app.ui.components.Panel
import com.antiphone.app.ui.components.Tile
import com.antiphone.app.ui.theme.ArmedSage
import com.antiphone.app.ui.theme.Gold
import com.antiphone.app.ui.theme.LockedCoral

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSetup: () -> Unit,
    onDevices: () -> Unit,
    onApps: () -> Unit,
    onReminders: () -> Unit,
    onSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AntiPhoneTopBar(
                title = "AntiPhone",
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StatusHero(
                session = state.session,
                deviceName = state.deviceName,
                setup = state.setup,
                armed = state.armedSwitchOn,
                canArm = state.canArm,
                onArm = viewModel::onArmToggled,
            )
            if (state.session == SessionState.NeedsSetup || !state.setup.blockingReady) {
                SetupPanel(
                    setup = state.setup,
                    onFinish = onSetup,
                    onDevices = onDevices,
                    onApps = onApps,
                    onAccessibility = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tile(
                    title = "Device",
                    subtitle = state.deviceName ?: "Choose trigger",
                    icon = Icons.Outlined.Bluetooth,
                    modifier = Modifier.weight(1f),
                    onClick = onDevices,
                )
                Tile(
                    title = "Apps",
                    subtitle = "${state.setup.blockedAppCount} blocked",
                    icon = Icons.Outlined.Apps,
                    modifier = Modifier.weight(1f),
                    onClick = onApps,
                )
            }
            Tile(
                title = "When you walk in",
                subtitle = if (state.setup.reminderCount == 0) {
                    "Add things you forget"
                } else {
                    "${state.setup.reminderCount} reminders ready"
                },
                icon = Icons.Outlined.Checklist,
                modifier = Modifier.fillMaxWidth(),
                onClick = onReminders,
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun StatusHero(
    session: SessionState,
    deviceName: String?,
    setup: SetupStatus,
    armed: Boolean,
    canArm: Boolean,
    onArm: (Boolean) -> Unit,
) {
    val accent = when (session) {
        SessionState.Locked, SessionState.EmergencyWait -> LockedCoral
        SessionState.ArmedIdle, SessionState.UnlockGrace, SessionState.TemporaryUnlock -> ArmedSage
        else -> Gold
    }
    Panel(modifier = Modifier.fillMaxWidth()) {
        Overline(session.label, accent)
        Spacer(Modifier.height(10.dp))
        Text(session.headline, style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(10.dp))
        Text(
            statusCopy(session, deviceName, setup),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Watch", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (!setup.canArm) "Add a trigger device first"
                    else if (armed) "Listening for ${deviceName ?: "your device"}"
                    else "Off — nothing is blocked",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = armed,
                enabled = canArm,
                onCheckedChange = onArm,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Gold,
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

@Composable
private fun SetupPanel(
    setup: SetupStatus,
    onFinish: () -> Unit,
    onDevices: () -> Unit,
    onApps: () -> Unit,
    onAccessibility: () -> Unit,
) {
    Panel(modifier = Modifier.fillMaxWidth()) {
        Overline("Setup  ${setup.readySteps}/${setup.totalSteps}")
        Spacer(Modifier.height(8.dp))
        Text("A few things left", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        CheckRow("Nearby devices", "See paired headphones and speakers", setup.bluetooth, onFinish)
        CheckRow("Trigger device", "The one that means you walked in", setup.hasTrigger, onDevices)
        CheckRow("Accessibility", "Required to close blocked apps", setup.accessibility, onAccessibility)
        CheckRow("Blocked apps", "Pick the distractions", setup.blockedAppCount > 0, onApps)
        Spacer(Modifier.height(8.dp))
        GoldButton("Continue setup", onClick = onFinish)
    }
}

private fun statusCopy(session: SessionState, deviceName: String?, setup: SetupStatus): String {
    val device = deviceName ?: "your trigger device"
    return when (session) {
        SessionState.NeedsSetup ->
            "Grant Nearby devices, pick $device, and choose apps. Then turn Watch on."
        SessionState.Disarmed ->
            "Watcher is idle. Flip Watch on before you sit down."
        SessionState.ArmedIdle ->
            "As soon as $device connects, reminders appear and blocked apps lock."
        SessionState.Locked ->
            if (setup.accessibility && setup.blockedAppCount > 0) {
                "Blocked apps cannot be used while $device is present."
            } else {
                "You’re in the room. Enable Accessibility and pick apps to hard-block them."
            }
        SessionState.UnlockGrace ->
            "Connection dropped. Lock holds for a few seconds in case it comes back."
        SessionState.TemporaryUnlock ->
            "Emergency unlock is active. The lock returns when the timer ends."
        SessionState.EmergencyWait ->
            "Stay on the countdown. Leaving the screen resets it."
    }
}
