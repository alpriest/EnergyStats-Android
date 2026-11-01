package com.alpriest.energystats.shared.models

import com.google.gson.annotations.SerializedName

data class BatteryData(
    @field:SerializedName("chargeDescription") val chargeDescription: String?,
    @field:SerializedName("chargeLevel") val chargeLevel: Double
)