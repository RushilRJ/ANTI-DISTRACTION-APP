package com.antiphone.app.platform

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import com.antiphone.app.blocking.BlockingAccessibilityService

data class SetupStatus(
    val notifications: Boolean,
    val bluetooth: Boolean,
    val accessibility: Boolean,
    val batteryUnrestricted: Boolean,
    val hasTrigger: Boolean,
    val blockedAppCount: Int,
    val reminderCount: Int,
) {
    val canArm: Boolean get() = bluetooth && hasTrigger
    val blockingReady: Boolean get() = canArm && accessibility && blockedAppCount > 0
    val readySteps: Int
        get() = listOf(notifications, bluetooth, accessibility, hasTrigger, blockedAppCount > 0)
            .count { it }
    val totalSteps: Int = 5
}

object PermissionQueries {
    fun hasNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasBluetooth(context: Context): Boolean {
        val connect = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT,
        ) == PackageManager.PERMISSION_GRANTED
        val scan = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_SCAN,
        ) == PackageManager.PERMISSION_GRANTED
        return connect && scan
    }

    fun hasAccessibility(context: Context): Boolean {
        val manager = context.getSystemService(AccessibilityManager::class.java) ?: return false
        val enabled = manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC)
        val expected = BlockingAccessibilityService::class.java.name
        return enabled.any { it.resolveInfo?.serviceInfo?.name == expected } ||
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ).orEmpty().contains(context.packageName)
    }

    fun batteryUnrestricted(context: Context): Boolean {
        val pm = context.getSystemService(PowerManager::class.java) ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }
}
