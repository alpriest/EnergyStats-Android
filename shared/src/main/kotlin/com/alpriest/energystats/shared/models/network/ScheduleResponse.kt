package com.alpriest.energystats.shared.models.network

import com.google.gson.annotations.SerializedName

import com.alpriest.energystats.shared.network.ScheduleResponseSerializer
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.reflect.TypeToken
import kotlinx.serialization.Serializable
import java.lang.reflect.Type
import com.google.gson.JsonElement

@Serializable(with = ScheduleResponseSerializer::class)
data class ScheduleResponse(
    @field:SerializedName("enable") val enable: Int,
    @field:SerializedName("groups") val groups: List<SchedulePhaseResponse>,
    @field:SerializedName("workModes") val workModes: List<String>,
    @field:SerializedName("maxGroupCount") val maxGroupCount: Int,
    @field:SerializedName("properties") val properties: Map<String, SchedulePropertyDefinition>
) {
    class Deserializer : JsonDeserializer<ScheduleResponse> {
        override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): ScheduleResponse {
            val jsonObject = json.asJsonObject

            val enable = jsonObject["enable"].asInt
            val groups = context.deserialize<List<SchedulePhaseResponse>>(
                jsonObject["groups"],
                object : TypeToken<List<SchedulePhaseResponse>>() {}.type
            )

            val maxGroupCount = jsonObject["maxGroupCount"].asInt
            val properties = context.deserialize<Map<String, SchedulePropertyDefinition>>(
                jsonObject["properties"],
                object : TypeToken<Map<String, SchedulePropertyDefinition>>() {}.type
            )
            val workModes = properties["workmode"]?.enumList ?: emptyList()

            return ScheduleResponse(enable, groups, workModes, maxGroupCount, properties)
        }
    }
}

@Serializable
data class SchedulePropertyDefinition(
    @field:SerializedName("enumList") val enumList: List<String>?,
    @field:SerializedName("precision") val precision: Double,
    @field:SerializedName("range") val range: SchedulePropertyDefinitionRange?,
    @field:SerializedName("unit") val unit: String
)

@Serializable
data class SchedulePropertyDefinitionRange(
    @field:SerializedName("max") val max: Double,
    @field:SerializedName("min") val min: Double
)