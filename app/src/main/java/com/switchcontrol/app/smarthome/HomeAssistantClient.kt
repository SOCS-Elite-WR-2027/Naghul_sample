package com.switchcontrol.app.smarthome

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

/** A controllable smart-home entity. */
data class SmartDevice(
    val entityId: String,
    val name: String,
    val domain: String,
    val state: String,
    val simulated: Boolean = false,
    val brightness: Int? = null,
    val fanSpeed: Int? = null,
    val temperature: Float? = null
) {
    val isOn: Boolean
        get() = state.lowercase() in setOf("on", "playing", "heat", "cool", "auto", "dry", "fan_only")

    /** False when the platform reports the entity as unreachable. */
    val isAvailable: Boolean
        get() = state != "unavailable" && state != "unknown"

    /** Human readable state including the values that matter per device type. */
    val stateLabel: String
        get() = buildString {
            append(if (isAvailable) state.replaceFirstChar { it.uppercase() } else "Unavailable")
            brightness?.let { append(" · $it% light") }
            fanSpeed?.let { append(" · $it% speed") }
            temperature?.let { append(" · ${it.toInt()}°C") }
        }
}

/**
 * Minimal Home Assistant REST client.
 *
 * Configure the server base URL (for example https://homeassistant.local:8123)
 * and a long-lived access token created in Home Assistant under
 * Profile → Security → Long-lived access tokens.
 *
 * Uses the built-in [HttpURLConnection] so no third-party networking library is
 * needed. Every call returns a real result; failures are never hidden.
 */
class HomeAssistantClient(
    baseUrl: String,
    private val token: String
) {
    private val base = baseUrl.trim().trimEnd('/')

    init {
        require(base.startsWith("http://") || base.startsWith("https://")) {
            "The Home Assistant address must start with http:// or https://"
        }
    }

    suspend fun fetchDevices(): Result<List<SmartDevice>> = withContext(Dispatchers.IO) {
        runCatching {
            val body = request("/api/states", "GET")
            parseDevices(body)
        }
    }

    suspend fun callService(
        domain: String,
        service: String,
        entityId: String,
        attributes: Map<String, Any?> = emptyMap()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().put("entity_id", entityId)
            attributes.forEach { (key, value) -> payload.put(key, value) }
            request("/api/services/$domain/$service", "POST", payload.toString())
            Unit
        }
    }

    private fun parseDevices(body: String): List<SmartDevice> {
        val array = JSONArray(body)
        val devices = ArrayList<SmartDevice>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val entityId = item.optString("entity_id")
            val domain = entityId.substringBefore('.')
            if (domain !in SUPPORTED_DOMAINS) continue
            val attributes = item.optJSONObject("attributes")
            val friendlyName = attributes?.optString("friendly_name")?.takeIf { it.isNotBlank() }
            val rawBrightness = attributes?.optInt("brightness", -1) ?: -1
            val rawPercentage = attributes?.optInt("percentage", -1) ?: -1
            val rawTemperature = attributes?.optDouble("current_temperature", Double.NaN) ?: Double.NaN
            devices += SmartDevice(
                entityId = entityId,
                name = friendlyName ?: entityId.substringAfter('.'),
                domain = domain,
                state = item.optString("state", "unknown"),
                brightness = rawBrightness.takeIf { it >= 0 }?.let { it * 100 / 255 },
                fanSpeed = rawPercentage.takeIf { it >= 0 },
                temperature = rawTemperature.takeIf { !it.isNaN() }?.toFloat()
            )
        }
        return devices.sortedBy { it.name.lowercase() }
    }

    private fun request(path: String, method: String, body: String? = null): String {
        val connection = (URL(base + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        try {
            if (body != null) {
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (code !in 200..299) {
                val detail = text.take(180).ifBlank { connection.responseMessage.orEmpty() }
                throw IllegalStateException("Home Assistant returned $code. $detail".trim())
            }
            return text
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        val SUPPORTED_DOMAINS = setOf("light", "switch", "fan", "input_boolean", "climate")

        fun serviceFor(domain: String, turnOn: Boolean): String =
            if (domain == "scene") "turn_on" else if (turnOn) "turn_on" else "turn_off"
    }
}
