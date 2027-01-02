package com.alpriest.energystats.shared.models

import com.google.gson.annotations.SerializedName

enum class PowerTabItem(val id: String, val title: String) {
    @SerializedName("currentSolar")
    CurrentSolar("currentSolar", "Current solar"),

    @SerializedName("currentGrid")
    CurrentGrid("currentGrid", "Current grid"),

    @SerializedName("currentCT2")
    CurrentCT2("currentCT2", "Current CT2"),

    @SerializedName("currentHome")
    CurrentHome("currentHome", "Current home"),

    @SerializedName("currentBattery")
    CurrentBattery("currentBattery", "Current battery"),

    @SerializedName("currentBatteryExtra")
    CurrentBatteryExtra("currentBatteryExtra", "Current battery time estimate"),

    @SerializedName("currentBatterySoC")
    CurrentBatterySoC("currentBatterySoC", "Current battery SoC"),

    @SerializedName("totalSolar")
    TotalSolar("totalSolar", "Total solar"),

    @SerializedName("totalGridIn")
    TotalGridIn("totalGridIn", "Total grid in"),

    @SerializedName("totalGridOut")
    TotalGridOut("totalGridOut", "Total grid out"),

    @SerializedName("totalHome")
    TotalHome("totalHome", "Total home")
}

data class SelectablePowerTabItem(
    @field:SerializedName("item") val item: PowerTabItem,
    @field:SerializedName("isSelected") val isSelected: Boolean = true
) {
    val id: String get() = item.id

    companion object {
        val defaults: List<SelectablePowerTabItem>
            get() = PowerTabItem.entries.map { SelectablePowerTabItem(it) }
    }
}
