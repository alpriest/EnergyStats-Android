package com.alpriest.energystats.shared.models

import com.google.gson.annotations.SerializedName

data class GenerationViewData(
    @field:SerializedName("today") var today: Double,
    @field:SerializedName("month") var month: Double,
    @field:SerializedName("cumulative") var cumulative: Double
)