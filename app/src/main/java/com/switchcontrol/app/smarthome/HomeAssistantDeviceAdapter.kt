package com.switchcontrol.app.smarthome

import com.switchcontrol.app.domain.model.AppSettings

/**
 * Boundary between the device service and a smart-home platform.
 *
 * The service only knows this interface, so adding another platform means
 * writing one more adapter instead of touching the dashboard.
 */
interface SmartHomePlatformAdapter {
    suspend fun fetchDevices(): Result<List<SmartDevice>>

    suspend fun callService(
        domain: String,
        service: String,
        entityId: String,
        attributes: Map<String, Any?> = emptyMap()
    ): Result<Unit>
}

/** Home Assistant REST implementation of [SmartHomePlatformAdapter]. */
class HomeAssistantDeviceAdapter(settings: AppSettings) : SmartHomePlatformAdapter {

    private val client = HomeAssistantClient(settings.smartHomeUrl, settings.smartHomeToken)

    override suspend fun fetchDevices(): Result<List<SmartDevice>> = client.fetchDevices()

    override suspend fun callService(
        domain: String,
        service: String,
        entityId: String,
        attributes: Map<String, Any?>
    ): Result<Unit> = client.callService(domain, service, entityId, attributes)
}
