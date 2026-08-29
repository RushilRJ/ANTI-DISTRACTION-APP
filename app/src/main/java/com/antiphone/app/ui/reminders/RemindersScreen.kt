package com.antiphone.app.ui.reminders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import com.antiphone.app.ui.components.AntiPhoneTopBar
import com.antiphone.app.ui.theme.Gold
import com.antiphone.app.ui.theme.Night
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.domain.model.EntryReminder

@Composable
fun RemindersScreen(
    viewModel: RemindersViewModel,
    onBack: () -> Unit,
) {
    val items by viewModel.reminders.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<EntryReminder?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AntiPhoneTopBar("When you walk in", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editing = null
                    showEditor = true
                },
                containerColor = Gold,
                contentColor = Night,
                elevation = FloatingActionButtonDefaults.elevation(0.dp),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add reminder")
            }
        },
    ) { padding ->
        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Nothing on the list yet", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Add the things you forget when you sit down — charger, water, start the timer, take your keys off the desk. They’ll show up as soon as the trigger device appears.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                items(items, key = { it.id }) { reminder ->
                    ListItem(
                        modifier = Modifier.clickable {
                            editing = reminder
                            showEditor = true
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        headlineContent = { Text(reminder.title) },
                        supportingContent = {
                            val bits = buildList {
                                if (reminder.note.isNotBlank()) add(reminder.note)
                                add(if (reminder.everyVisit) "Every visit" else "Until you check it off")
                            }
                            Text(bits.joinToString(" · "))
                        },
                        trailingContent = {
                            Row {
                                Switch(
                                    checked = reminder.enabled,
                                    onCheckedChange = { viewModel.setEnabled(reminder, it) },
                                )
                                IconButton(onClick = { viewModel.delete(reminder.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                                }
                            }
                        },
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showEditor) {
        ReminderEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = { reminder ->
                viewModel.save(reminder)
                showEditor = false
            },
        )
    }
}

@Composable
private fun ReminderEditorDialog(
    initial: EntryReminder?,
    onDismiss: () -> Unit,
    onSave: (EntryReminder) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var everyVisit by remember { mutableStateOf(initial?.everyVisit ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add reminder" else "Edit reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("What should you remember?") },
                    placeholder = { Text("Fill water bottle") },
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Note (optional)") },
                )
                ListItem(
                    headlineContent = { Text("Every time I walk in") },
                    supportingContent = {
                        Text(
                            if (everyVisit) {
                                "Unchecks itself for the next visit"
                            } else {
                                "Shows until you check it off once"
                            },
                        )
                    },
                    trailingContent = {
                        Switch(checked = everyVisit, onCheckedChange = { everyVisit = it })
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) return@TextButton
                    onSave(
                        EntryReminder(
                            id = initial?.id ?: 0,
                            title = trimmed,
                            note = note.trim(),
                            everyVisit = everyVisit,
                            enabled = initial?.enabled ?: true,
                            done = initial?.done ?: false,
                            sortOrder = initial?.sortOrder ?: 0,
                        ),
                    )
                },
                enabled = title.trim().isNotEmpty(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
