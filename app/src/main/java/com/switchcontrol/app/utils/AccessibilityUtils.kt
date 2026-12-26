package com.switchcontrol.app.utils

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import com.switchcontrol.app.accessibility.SwitchAccessibilityService

/** Helpers to inspect the runtime state of the accessibility setup. */
object AccessibilityUtils {

    /** True when the user has enabled SwitchControl in Android accessibility settings. */
    fun isScanningServiceEnabled(context: Context): Boolean {
        if (SwitchAccessibilityService.isConnected) return true
        val manager = context.getSystemService(AccessibilityManager::class.java) ?: return false
        val expected = SwitchAccessibilityService::class.java.name
        return manager
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { info ->
                val serviceInfo = info.resolveInfo?.serviceInfo ?: return@any false
                serviceInfo.packageName == context.packageName && serviceInfo.name == expected
            }
    }

    fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasPermission(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
