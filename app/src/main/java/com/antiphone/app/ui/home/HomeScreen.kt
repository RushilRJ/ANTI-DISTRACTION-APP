package com.antiphone.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.domain.model.SessionState
import com.antiphone.app.ui.theme.ArmedGreen
import com.antiphone.app.ui.theme.Gold
import com.antiphone.app.ui.theme.LockedRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSetup: () -> Unit,
    onDevices: () -> Unit,
    onApps: () -> Unit,
    onSettings: () -> Unit,
    onPreviewLock: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val canArm = state.session != SessionState.NeedsSetup && state.session != SessionState.Locked
    val armed = state.session != SessionState.NeedsSetup && state.session != SessionState.Disarmed

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AntiPhone") },
                actions = {
                    TextButton(onClick = onSettings) {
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
            StatusCard(session = state.session)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Arm watcher", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.session == SessionState.NeedsSetup) {
                            "Finish setup before arming"
                        } else {
                            "Lock selected apps when the trigger device is present"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = armed,
                    enabled = canArm,
                    onCheckedChange = viewModel::onArmToggled,
                )
            }

            Button(
                onClick = onSetup,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Open setup checklist")
            }

            OutlinedButton(
                onClick = onDevices,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.Bluetooth, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(state.triggerName?.let { "Trigger: $it" } ?: "Choose trigger device")
            }

            OutlinedButton(
                onClick = onApps,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.Apps, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("${state.blockedAppCount} blocked apps")
            }

            OutlinedButton(
                onClick = onPreviewLock,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Preview lock screen")
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "Bluetooth blocking is not wired yet. This shell is what you open in Android Studio.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatusCard(session: SessionState) {
    val accent = when (session) {
        SessionState.Locked, SessionState.EmergencyWait -> LockedRed
        SessionState.ArmedIdle, SessionState.UnlockGrace, SessionState.TemporaryUnlock -> ArmedGreen
        else -> Gold
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("STATUS", style = MaterialTheme.typography.labelLarge, color = accent)
            Text(session.label, style = MaterialTheme.typography.headlineLarge)
            Text(
                when (session) {
                    SessionState.NeedsSetup ->
                        "Grant permissions, pick a paired Bluetooth device, and choose apps to block."
                    SessionState.Disarmed ->
                        "Watcher is off. Arm it when you want the lock to engage."
                    SessionState.ArmedIdle ->
                        "Waiting for your trigger device."
                    SessionState.Locked ->
                        "Blocked apps cannot be used until the device leaves range."
                    else -> session.label
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
