package com.antiphone.app.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.ui.components.AntiPhoneTopBar
import com.antiphone.app.ui.components.GoldButton
import com.antiphone.app.ui.components.Overline
import com.antiphone.app.ui.components.Panel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AntiPhoneTopBar("Settings", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Overline("Timing")
            Spacer(Modifier.height(12.dp))
            Panel {
                SettingSlider(
                    title = "Emergency countdown",
                    valueLabel = "${settings.emergencyCountdownSeconds}s",
                    value = settings.emergencyCountdownSeconds.toFloat(),
                    range = 15f..120f,
                    steps = 20,
                    onChange = { viewModel.setEmergency(it.roundToInt()) },
                )
                Spacer(Modifier.height(16.dp))
                SettingSlider(
                    title = "Temporary unlock",
                    valueLabel = "${settings.tempUnlockMinutes} min",
                    value = settings.tempUnlockMinutes.toFloat(),
                    range = 5f..45f,
                    steps = 7,
                    onChange = { viewModel.setUnlockMinutes(it.roundToInt()) },
                )
                Spacer(Modifier.height(16.dp))
                SettingSlider(
                    title = "Disconnect grace",
                    valueLabel = "${settings.disconnectGraceSeconds}s",
                    value = settings.disconnectGraceSeconds.toFloat(),
                    range = 5f..45f,
                    steps = 7,
                    onChange = { viewModel.setGrace(it.roundToInt()) },
                )
            }
            Spacer(Modifier.height(24.dp))
            Overline("Test")
            Spacer(Modifier.height(12.dp))
            Panel {
                Text(
                    "Fire the walk-in checklist without waiting for Bluetooth.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                GoldButton("Preview arrival", onClick = viewModel::previewArrival)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "AntiPhone 1.0 · On-device only. No account, no network.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingSlider(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit,
) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    Text(valueLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
}
