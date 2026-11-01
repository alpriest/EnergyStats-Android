package com.alpriest.energystats.shared.models

import com.google.gson.annotations.SerializedName

data class PowerStationDetail(@field:SerializedName("stationName") val stationName: String, @field:SerializedName("capacity") val capacity: Double, @field:SerializedName("timezone") val timezone: String) {
    companion object {
        val defaults: PowerStationDetail
            get() {
                return PowerStationDetail("", 0.0, "")
            }
    }
}