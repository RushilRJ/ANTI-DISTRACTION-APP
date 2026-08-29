package com.antiphone.app.ui.onboarding

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.antiphone.app.ui.components.AntiPhoneTopBar
import com.antiphone.app.ui.components.GoldButton
import com.antiphone.app.ui.components.Overline
import com.antiphone.app.ui.components.QuietButton

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onDone: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val notify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val nearby = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { }

    val pages = listOf(
        OnboardPage(
            kicker = "Welcome",
            title = "Walk in. Focus on.",
            body = "AntiPhone watches a Bluetooth device you already own. When it appears, your distractions lock and a checklist reminds you what this room is for.",
            cta = "Get started",
            action = { step = 1 },
        ),
        OnboardPage(
            kicker = "Step 1 of 4",
            title = "Allow notifications",
            body = "A quiet persistent notice shows while the watcher is on, so you always know the lock is real — not a silent background trick.",
            cta = "Allow notifications",
            action = {
                if (Build.VERSION.SDK_INT >= 33) {
                    notify.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                step = 2
            },
        ),
        OnboardPage(
            kicker = "Step 2 of 4",
            title = "Nearby devices",
            body = "This is how AntiPhone sees your headphones, speaker, or car kit. Names stay on this phone.",
            cta = "Allow Nearby devices",
            action = {
                nearby.launch(
                    arrayOf(
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                    ),
                )
                step = 3
            },
        ),
        OnboardPage(
            kicker = "Step 3 of 4",
            title = "App blocking access",
            body = "Android calls this Accessibility. AntiPhone only reads which app is in front, then presses Home. It never reads your screen or keystrokes.\n\nIf the switch is greyed out: App info → ⋮ → Allow restricted settings.",
            cta = "Open Accessibility",
            action = {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                step = 4
            },
        ),
        OnboardPage(
            kicker = "Step 4 of 4",
            title = "Keep it alive",
            body = "Lenovo and most Android phones kill background apps. Exempt AntiPhone from battery optimization so the watcher still runs when you pocket the phone.",
            cta = "Allow battery exception",
            action = {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).setData(
                            Uri.parse("package:${context.packageName}"),
                        ),
                    )
                }
                viewModel.complete(onDone)
            },
            secondary = "Skip for now" to { viewModel.complete(onDone) },
        ),
    )
    val page = pages[step.coerceIn(pages.indices)]

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AntiPhoneTopBar(title = "") },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Overline(page.kicker)
                Spacer(Modifier.height(16.dp))
                Text(page.title, style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(16.dp))
                Text(
                    page.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldButton(page.cta, onClick = page.action)
                page.secondary?.let { (label, action) ->
                    QuietButton(label, onClick = action)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private data class OnboardPage(
    val kicker: String,
    val title: String,
    val body: String,
    val cta: String,
    val action: () -> Unit,
    val secondary: Pair<String, () -> Unit>? = null,
)
