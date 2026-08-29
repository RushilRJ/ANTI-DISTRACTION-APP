package com.antiphone.app.ui.devices

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.ui.components.AntiPhoneTopBar
import com.antiphone.app.ui.components.GoldButton
import com.antiphone.app.ui.components.Overline

@Composable
fun TriggerDeviceScreen(
    viewModel: TriggerDeviceViewModel,
    onBack: () -> Unit,
) {
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val bonded by viewModel.bonded.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as Activity
    val snackbar = remember { SnackbarHostState() }
    val chooser = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.deviceFromResult(result.data)?.let { viewModel.onAssociated(activity, it) }
        }
    }

    LaunchedEffect(Unit) { viewModel.refreshBonded(activity) }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val savedAddresses = saved.map { it.address }.toSet()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AntiPhoneTopBar("Trigger device", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item {
                Text(
                    "When this device is connected or nearby, AntiPhone treats you as in the room.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                GoldButton(
                    "Add nearby device",
                    onClick = {
                        viewModel.requestNearby(activity) { sender ->
                            chooser.launch(IntentSenderRequest.Builder(sender).build())
                        }
                    },
                )
            }
            if (saved.isNotEmpty()) {
                item {
                    Column(Modifier.padding(top = 24.dp, bottom = 8.dp)) {
                        Overline("Active")
                    }
                }
                items(saved, key = { it.address }) { device ->
                    ListItem(
                        headlineContent = { Text(device.name) },
                        supportingContent = { Text(device.address) },
                        trailingContent = {
                            IconButton(onClick = { viewModel.remove(device.address) }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Remove")
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    )
                    HorizontalDivider()
                }
            }
            item {
                Column(Modifier.padding(top = 24.dp, bottom = 8.dp)) {
                    Overline("Already paired")
                    Text(
                        "Tap to use a device this phone already knows.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(bonded.filter { it.address !in savedAddresses }, key = { it.address }) { device ->
                ListItem(
                    headlineContent = { Text(device.name) },
                    supportingContent = { Text("Use as trigger") },
                    modifier = Modifier,
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    trailingContent = {
                        androidx.compose.material3.TextButton(onClick = { viewModel.addBonded(device) }) {
                            Text("Add")
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }
}
