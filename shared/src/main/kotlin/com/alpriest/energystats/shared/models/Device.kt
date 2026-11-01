package com.alpriest.energystats.shared.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Device(
    @SerialName("deviceSN")
    val deviceSN: String,
    @SerialName("hasPV")
    val hasPV: Boolean,
    @SerialName("stationName")
    val stationName: String?,
    @SerialName("stationID")
    val stationID: String,
    @SerialName("hasBattery")
    val hasBattery: Boolean,
    @SerialName("deviceType")
    val deviceType: String,
    @SerialName("battery")
    val battery: Battery?,
    @SerialName("moduleSN")
    val moduleSN: String,
    @SerialName("capacity")
    val capacity: Double?
) {
    companion object
}

fun Device.Companion.preview(): Device {
    return Device("", true, "", "", true, "", null, "", capacity = null)
}
