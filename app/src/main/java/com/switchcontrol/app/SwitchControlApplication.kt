package com.switchcontrol.app

import android.app.Application
import com.switchcontrol.app.input.InputSourceRegistry
import com.switchcontrol.app.input.SimulatedSwitchAdapter
import com.switchcontrol.app.service.NotificationHelper
import com.switchcontrol.app.utils.ServiceLocator

class SwitchControlApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        NotificationHelper.ensureChannel(this)
        registerDevelopmentInputs()
    }

    /**
     * Debug builds list clearly-labelled simulated adapters so the input
     * testing UI can be exercised without sensor hardware. Release builds
     * register nothing unless a real vendor SDK is added.
     */
    private fun registerDevelopmentInputs() {
        if (!BuildConfig.DEBUG) return
        InputSourceRegistry.register(SimulatedSwitchAdapter.breath())
        InputSourceRegistry.register(SimulatedSwitchAdapter.headTracker())
    }
}
