package com.alpriest.energystats.shared.models

import android.content.Context

enum class PowerTabStyle(val value: Int) {
    Flow(0),
    List(1),
    Grid(2);

    fun title(context: Context): String {
        return when (this) {
            Flow -> "Flow"
            List -> "List"
            Grid -> "Grid"
        }
    }

    fun description(context: Context): String {
        return when (this) {
            Flow -> "Latest values are shown in a flow diagram"
            List -> "Latest values are shown in a configurable list."
            Grid -> "Latest values are shown in a configurable grid."
        }
    }

    companion object {
        fun fromInt(value: Int) = entries.firstOrNull { it.value == value } ?: Flow
    }
}