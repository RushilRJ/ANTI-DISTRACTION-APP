package com.antiphone.app.ui.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.antiphone.app.ui.components.Overline
import com.antiphone.app.ui.components.QuietButton
import com.antiphone.app.ui.theme.LockedCoral
import com.antiphone.app.ui.theme.Night

@Composable
fun LockRoute(
    blockedLabel: String,
    deviceName: String,
    onEmergency: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Night)
            .padding(horizontal = 28.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(LockedCoral),
        )
        Spacer(Modifier.height(24.dp))
        Overline("Locked", LockedCoral)
        Spacer(Modifier.height(16.dp))
        Text(
            blockedLabel,
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Put it down. This stays closed while $deviceName is with you.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        QuietButton("Emergency unlock", onClick = onEmergency, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
    }
}
