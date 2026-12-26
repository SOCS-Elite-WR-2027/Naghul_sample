package com.switchcontrol.app.service

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Keeps cross-app scanning alive while the user is in other apps and exposes
 * Pause / Resume / Select / Stop from the notification shade.
 *
 * All real work stays in the accessibility service; this service only owns the
 * foreground notification lifecycle.
 */
class ScanForegroundService : Service() {

    companion object {
        const val ACTION_START = "com.switchcontrol.app.action.START"
        const val ACTION_PAUSE = "com.switchcontrol.app.action.PAUSE"
        const val ACTION_RESUME = "com.switchcontrol.app.action.RESUME"
        const val ACTION_SELECT = "com.switchcontrol.app.action.SELECT"
        const val ACTION_STOP = "com.switchcontrol.app.action.STOP"

        /** Best effort: starting a foreground service can be restricted by the OS. */
        fun start(context: Context) {
            runCatching {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, ScanForegroundService::class.java).setAction(ACTION_START)
                )
            }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, ScanForegroundService::class.java)) }
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observeJob: Job? = null
    private var inForeground = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                enterForeground()
                observeState()
            }

            ACTION_PAUSE -> ScanSession.pause()
            ACTION_RESUME -> ScanSession.resume()
            ACTION_SELECT -> ScanSession.select()
            ACTION_STOP -> {
                ScanSession.stop()
                leaveForeground()
            }

            else -> enterForeground()
        }
        return Service.START_NOT_STICKY
    }

    private fun enterForeground() {
        if (inForeground) return
        inForeground = true
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        runCatching {
            ServiceCompat.startForeground(
                this,
                NotificationHelper.NOTIFICATION_ID,
                NotificationHelper.build(this, ScanSession.state.value),
                type
            )
        }
    }

    private fun observeState() {
        if (observeJob != null) return
        observeJob = scope.launch {
            ScanSession.state.collect { state ->
                if (!inForeground) return@collect
                val canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        this@ScanForegroundService,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                if (!canNotify) return@collect
                runCatching {
                    NotificationManagerCompat.from(this@ScanForegroundService)
                        .notify(
                            NotificationHelper.NOTIFICATION_ID,
                            NotificationHelper.build(this@ScanForegroundService, state)
                        )
                }
            }
        }
    }

    private fun leaveForeground() {
        inForeground = false
        observeJob?.cancel()
        observeJob = null
        stopForeground(Service.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        observeJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }
}
