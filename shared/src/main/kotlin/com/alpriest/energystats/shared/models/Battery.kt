package com.alpriest.energystats.shared.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Battery(
    @SerialName("capacity")
    val capacity: String?,
    @SerialName("minSOC")
    val minSOC: String?,
    @SerialName("hasError")
    val hasError: Boolean
)
