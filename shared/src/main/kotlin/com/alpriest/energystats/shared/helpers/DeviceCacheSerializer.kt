package com.alpriest.energystats.shared.helpers

import com.alpriest.energystats.shared.models.Device
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Uses the original Gson field names, without depending on reflection or R8 names. */
object DeviceCacheSerializer {
    private val json = Json {
        ignoreUnknownKeys = true
        // Gson omitted null fields in existing installations.
        explicitNulls = false
    }

    fun decode(stored: String): List<Device> {
        val devices = json.decodeFromString<List<Device>>(stored)
        require(devices.all { it.deviceSN.isNotBlank() }) { "Invalid cached device serial number" }
        return devices
    }

    fun encode(devices: List<Device>): String = json.encodeToString(devices)
}
