package com.antiphone.app.ui.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.antiphone.app.ui.components.GoldButton
import com.antiphone.app.ui.components.Overline
import com.antiphone.app.ui.components.QuietButton
import com.antiphone.app.ui.theme.Gold
import com.antiphone.app.ui.theme.Night
import kotlinx.coroutines.delay

@Composable
fun EmergencyRoute(
    countdownSeconds: Int,
    unlockMinutes: Int,
    onFinished: () -> Unit,
    onCancelled: () -> Unit,
) {
    var remaining by remember { mutableIntStateOf(countdownSeconds) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) onCancelled()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(countdownSeconds) {
        remaining = countdownSeconds
        while (remaining > 0) {
            delay(1_000)
            remaining -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Night)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(56.dp))
        Overline("Emergency")
        Spacer(Modifier.height(16.dp))
        Text(
            remaining.toString().padStart(2, '0'),
            style = MaterialTheme.typography.displaySmall,
            color = Gold,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Stay here. Leaving resets the clock. When it hits zero you get $unlockMinutes minutes — then the lock returns.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        GoldButton(
            "Unlock for $unlockMinutes min",
            onClick = onFinished,
            enabled = remaining == 0,
        )
        QuietButton("Cancel", onClick = onCancelled)
        Spacer(Modifier.height(12.dp))
    }
}
