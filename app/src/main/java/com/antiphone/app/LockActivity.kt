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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.data.prefs.PrefsRepository
import com.antiphone.app.domain.session.SessionEngine
import com.antiphone.app.ui.emergency.EmergencyRoute
import com.antiphone.app.ui.lock.LockRoute
import com.antiphone.app.ui.theme.AntiPhoneTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LockActivity : ComponentActivity() {
    @Inject lateinit var engine: SessionEngine
    @Inject lateinit var prefs: PrefsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = Unit
            },
        )
        enableEdgeToEdge()
        val blockedLabel = intent.getStringExtra(EXTRA_BLOCKED_LABEL) ?: "This app"
        val deviceName = intent.getStringExtra(EXTRA_DEVICE_NAME) ?: "your trigger device"
        setContent {
            val settings by prefs.settings.collectAsStateWithLifecycle(
                com.antiphone.app.data.prefs.UserSettings(),
            )
            var showEmergency by remember { mutableStateOf(false) }
            AntiPhoneTheme {
                if (showEmergency) {
                    EmergencyRoute(
                        countdownSeconds = settings.emergencyCountdownSeconds,
                        unlockMinutes = settings.tempUnlockMinutes,
                        onFinished = {
                            engine.confirmEmergency()
                            finish()
                        },
                        onCancelled = {
                            engine.cancelEmergency()
                            showEmergency = false
                        },
                    )
                } else {
                    LockRoute(
                        blockedLabel = blockedLabel,
                        deviceName = deviceName,
                        onEmergency = {
                            engine.startEmergency()
                            showEmergency = true
                        },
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
