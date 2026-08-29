package com.antiphone.app.ui.apps

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antiphone.app.ui.components.AntiPhoneTopBar

@Composable
fun BlockedAppsScreen(
    viewModel: BlockedAppsViewModel,
    onBack: () -> Unit,
) {
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    val search by viewModel.search.collectAsStateWithLifecycle()
    val pm = LocalContext.current.packageManager

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AntiPhoneTopBar("Blocked apps", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = viewModel::onSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                singleLine = true,
                placeholder = { Text("Search apps") },
            )
            Text(
                "Checked apps are kicked Home while a trigger device is present.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(rows, key = { it.app.packageName }) { row ->
                    val icon = remember(row.app.packageName) {
                        runCatching { pm.getApplicationIcon(row.app.packageName) }.getOrNull()
                    }
                    ListItem(
                        modifier = Modifier.clickable { viewModel.toggle(row) },
                        headlineContent = { Text(row.app.label) },
                        leadingContent = { AppGlyph(icon) },
                        trailingContent = {
                            Checkbox(checked = row.blocked, onCheckedChange = { viewModel.toggle(row) })
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun AppGlyph(drawable: Drawable?) {
    if (drawable == null) return
    val bitmap = remember(drawable) { drawable.toBitmap(96, 96).asImageBitmap() }
    Image(
        bitmap = bitmap,
        contentDescription = null,
        modifier = Modifier.size(40.dp),
    )
}
