package com.antiphone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.antiphone.app.ui.emergency.EmergencyRoute
import com.antiphone.app.ui.lock.LockRoute
import com.antiphone.app.ui.theme.AntiPhoneTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Hard lock: back does not dismiss.
                }
            },
        )
        enableEdgeToEdge()
        val blockedLabel = intent.getStringExtra(EXTRA_BLOCKED_LABEL) ?: "This app"
        val deviceName = intent.getStringExtra(EXTRA_DEVICE_NAME) ?: "your trigger device"
        setContent {
            var showEmergency by remember { mutableStateOf(false) }
            AntiPhoneTheme {
                if (showEmergency) {
                    EmergencyRoute(
                        onFinished = { finish() },
                        onCancelled = { showEmergency = false },
                    )
                } else {
                    LockRoute(
                        blockedLabel = blockedLabel,
                        deviceName = deviceName,
                        onEmergency = { showEmergency = true },
                    )
                }
            }
        }
    }

    companion object {
        const val EXTRA_BLOCKED_LABEL = "blocked_label"
        const val EXTRA_DEVICE_NAME = "device_name"
    }
}
