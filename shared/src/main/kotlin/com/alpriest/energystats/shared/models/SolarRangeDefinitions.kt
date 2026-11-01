package com.alpriest.energystats.shared.models

import com.google.gson.annotations.SerializedName

data class SolarRangeDefinitions(
    @field:SerializedName("threshold1") val threshold1: Double,
    @field:SerializedName("threshold2") val threshold2: Double,
    @field:SerializedName("threshold3") val threshold3: Double
) {
    companion object {
        val defaults: SolarRangeDefinitions
            get() = SolarRangeDefinitions(1.0, 2.0, 3.0)
    }
}