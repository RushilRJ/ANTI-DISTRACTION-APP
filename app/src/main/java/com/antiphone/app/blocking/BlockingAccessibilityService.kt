package com.antiphone.app.blocking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.antiphone.app.LockActivity
import com.antiphone.app.data.apps.BlockedAppRepository
import com.antiphone.app.data.apps.InstalledAppsRepository
import com.antiphone.app.domain.blocking.Allowlist
import com.antiphone.app.domain.session.SessionEngine
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BlockingAccessibilityService : AccessibilityService() {
    @Inject lateinit var engine: SessionEngine
    @Inject lateinit var blockedApps: BlockedAppRepository
    @Inject lateinit var installedApps: InstalledAppsRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile private var blockedPackages: Set<String> = emptySet()
    private var lastKickAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        scope.launch {
            blockedApps.observeAll().collect { list ->
                blockedPackages = list.filter { it.enabled }.map { it.packageName }.toSet()
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) {
            return
        }
        if (!engine.isBlockingActive()) return
        val pkg = event.packageName?.toString() ?: return
        if (Allowlist.isProtected(pkg)) return
        if (pkg !in blockedPackages) return
        val now = System.currentTimeMillis()
        if (now - lastKickAt < 350) return
        lastKickAt = now
        performGlobalAction(GLOBAL_ACTION_HOME)
        val label = installedApps.labelFor(pkg)
        val device = engine.presentName.value ?: "your trigger device"
        val intent = Intent(this, LockActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(LockActivity.EXTRA_BLOCKED_LABEL, label)
            putExtra(LockActivity.EXTRA_DEVICE_NAME, device)
        }
        startActivity(intent)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
