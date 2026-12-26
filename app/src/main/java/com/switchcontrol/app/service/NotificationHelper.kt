package com.switchcontrol.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.switchcontrol.app.MainActivity
import com.switchcontrol.app.R
import com.switchcontrol.app.domain.model.ScanStatus
import com.switchcontrol.app.domain.model.ScanUiState
import com.switchcontrol.app.utils.formatSeconds

/** Builds the persistent scanning notification with switch-friendly actions. */
object NotificationHelper {

    const val CHANNEL_ID = "scan_controls"
    const val NOTIFICATION_ID = 42

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun build(context: Context, state: ScanUiState): Notification {
        val contentIntent = PendingIntent.getActivity(
            context,
            1,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(
                state.currentLabel ?: when (state.status) {
                    ScanStatus.SCANNING -> context.getString(R.string.notification_scanning)
                    ScanStatus.PAUSED -> context.getString(R.string.notification_paused)
                    ScanStatus.IDLE -> context.getString(R.string.notification_ready)
                }
            )
            .setSubText(
                if (state.total > 0) {
                    "${state.position}/${state.total} · ${formatSeconds(state.intervalMs)}"
                } else {
                    context.getString(R.string.app_name)
                }
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentIntent)

        if (state.status == ScanStatus.PAUSED) {
            builder.addAction(0, context.getString(R.string.action_resume), action(context, ScanForegroundService.ACTION_RESUME, 2))
        } else {
            builder.addAction(0, context.getString(R.string.action_pause), action(context, ScanForegroundService.ACTION_PAUSE, 3))
        }
        builder.addAction(0, context.getString(R.string.action_select), action(context, ScanForegroundService.ACTION_SELECT, 4))
        builder.addAction(0, context.getString(R.string.action_stop), action(context, ScanForegroundService.ACTION_STOP, 5))
        return builder.build()
    }

    private fun action(context: Context, action: String, requestCode: Int): PendingIntent =
        PendingIntent.getService(
            context,
            requestCode,
            Intent(context, ScanForegroundService::class.java).setAction(action),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
}
