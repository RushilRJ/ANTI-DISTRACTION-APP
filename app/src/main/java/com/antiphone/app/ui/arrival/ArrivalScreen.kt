package com.antiphone.app.ui.arrival

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.domain.model.EntryReminder
import com.antiphone.app.ui.components.GoldButton
import com.antiphone.app.ui.components.Overline
import com.antiphone.app.ui.theme.Night

@Composable
fun ArrivalRoute(
    viewModel: ArrivalViewModel,
    onDone: () -> Unit,
) {
    val pending by viewModel.pending.collectAsStateWithLifecycle()
    ArrivalScreen(
        pending = pending,
        onToggle = viewModel::setDone,
        onDismiss = onDone,
    )
}

@Composable
fun ArrivalScreen(
    pending: List<EntryReminder>,
    onToggle: (id: Long, done: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Night)
            .padding(horizontal = 20.dp, vertical = 36.dp),
    ) {
        Overline("You walked in")
        Spacer(Modifier.height(12.dp))
        Text("Don’t forget", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        Text(
            if (pending.isEmpty()) "You’re clear for this visit."
            else "Check these before you sit down.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(pending, key = { it.id }) { reminder ->
                ListItem(
                    headlineContent = { Text(reminder.title, style = MaterialTheme.typography.titleMedium) },
                    supportingContent = {
                        if (reminder.note.isNotBlank()) Text(reminder.note)
                    },
                    leadingContent = {
                        Checkbox(
                            checked = reminder.done,
                            onCheckedChange = { onToggle(reminder.id, it) },
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
            }
        }
        GoldButton(if (pending.isEmpty()) "Got it" else "I’m set", onClick = onDismiss)
        Spacer(Modifier.height(12.dp))
    }
}
