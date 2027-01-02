package com.alpriest.energystats.stores

import android.content.SharedPreferences
import androidx.core.content.edit
import com.alpriest.energystats.shared.config.StoredConfig
import com.alpriest.energystats.shared.helpers.DeviceCacheSerializer
import com.alpriest.energystats.shared.models.BatteryData
import com.alpriest.energystats.shared.models.BatteryTemperatureDisplayMode
import com.alpriest.energystats.shared.models.CT2DisplayMode
import com.alpriest.energystats.shared.models.ColorThemeMode
import com.alpriest.energystats.shared.models.DataCeiling
import com.alpriest.energystats.shared.models.Device
import com.alpriest.energystats.shared.models.DisplayUnit
import com.alpriest.energystats.shared.models.EarningsModel
import com.alpriest.energystats.shared.models.EnergyPriceRate
import com.alpriest.energystats.shared.models.GenerationViewData
import com.alpriest.energystats.shared.models.InverterGeneration
import com.alpriest.energystats.shared.models.ParameterGroup
import com.alpriest.energystats.shared.models.PowerFlowStringsSettings
import com.alpriest.energystats.shared.models.PowerStationDetail
import com.alpriest.energystats.shared.models.PowerTabStyle
import com.alpriest.energystats.shared.models.RefreshFrequency
import com.alpriest.energystats.shared.models.SchedulePhaseV3
import com.alpriest.energystats.shared.models.ScheduleTemplateV1
import com.alpriest.energystats.shared.models.ScheduleTemplateV3
import com.alpriest.energystats.shared.models.SelectablePowerTabItem
import com.alpriest.energystats.shared.models.SelfSufficiencyEstimateMode
import com.alpriest.energystats.shared.models.SolarRangeDefinitions
import com.alpriest.energystats.shared.models.SolcastSettings
import com.alpriest.energystats.shared.models.StatsTimeUsageGraphStyle
import com.alpriest.energystats.shared.models.SummaryDateRange
import com.alpriest.energystats.shared.models.TotalYieldModel
import com.alpriest.energystats.shared.models.Variable
import com.alpriest.energystats.shared.models.WidgetTapAction
import com.alpriest.energystats.shared.models.WorkModes
import com.alpriest.energystats.shared.network.ParameterGroupDeserializer
import com.alpriest.energystats.ui.summary.MonthYear
import com.alpriest.energystats.ui.summary.SummaryDateRangeSerialised
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

interface StoredConfigManaging : StoredConfig {
    fun clearDisplaySettings()
    fun clearDeviceSettings()
}

class SharedPreferencesConfigStore(private val sharedPreferences: SharedPreferences) :
    StoredConfigManaging {

    private enum class SharedPreferenceDeviceKey {
        IS_DEMO_USER,
        DEVICES,
        SELECTED_DEVICE_SN,
        POWER_STATION_DETAIL,
        BATTERY_CAPACITY_OVERRIDES
    }

    private enum class SharedPreferenceDisplayKey {
        USE_LARGE_DISPLAY,
        USE_COLOURED_FLOW_LINES,
        SHOW_BATTERY_TEMPERATURE,
        REFRESH_FREQUENCY,
        SHOW_SUNNY_BACKGROUND,
        DECIMAL_PLACES,
        SHOW_BATTERY_ESTIMATE,
        SHOW_USABLE_BATTERY_ONLY,
        SELF_SUFFICIENCY_ESTIMATE_MODE,
        SHOW_ESTIMATED_EARNINGS,
        DISPLAY_UNIT,
        SHOW_INVERTER_TEMPERATURES,
        SELECTED_PARAMETER_GRAPH_VARIABLES,
        SHOW_INVERTER_ICON,
        SHOW_HOME_TOTAL,
        SHOULD_INVERT_CT2,
        SHOW_GRID_TOTALS,
        SHOW_INVERTER_TYPE_NAME_ON_POWERFLOW,
        SHOW_INVERTER_PLANT_NAME_ON_POWERFLOW,
        SHOW_LAST_UPDATE_TIMESTAMP,
        SOLAR_RANGE_DEFINITIONS,
        PARAMETER_GROUPS,
        CURRENCY_SYMBOL,
        CURRENCY_CODE,
        FEED_IN_UNIT_PRICE,
        FEED_IN_PRICE_RATES,
        GRID_IMPORT_PRICE_RATES,
        GRID_IMPORT_UNIT_PRICE,
        SHOULD_COMBINE_CT2_WITH_PVPOWER,
        SHOULD_COMBINE_CT2_WITH_LOADSPOWER,
        SHOW_GRAPH_VALUE_DESCRIPTIONS,
        COLOR_THEME_MODE,
        SOLCAST_SETTINGS,
        DATA_CEILING,
        TOTAL_YIELD_MODEL,
        SHOW_FINANCIAL_SUMMARY_ON_POWERFLOW,
        SEPARATE_PARAMETER_GRAPHS_BY_UNIT,
        VARIABLES,
        SHOW_BATTERY_SOC_AS_PERCENTAGE,
        USE_TRADITIONAL_LOAD_FORMULA,
        POWER_FLOW_STRINGS,
        SHOW_ESTIMATED_TIME_ON_WIDGET,
        SHOW_SELF_SUFFICIENCY_STATS_GRAPH_OVERLAY,
        TRUNCATED_Y_AXIS_ON_PARAMETER_GRAPHS,
        EARNINGS_MODEl,
        SUMMARY_DATE_RANGE,
        SCHEDULE_TEMPLATES,
        SCHEDULE_TEMPLATES_V3,
        LAST_SOLCAST_REFRESH,
        WIDGET_TAP_ACTION,
        BATTERY_DATA,
        BATTERY_TEMPERATURE_DISPLAY_MODE,
        SHOW_INVERTER_SCHEDULE_QUICK_LINK,
        FETCH_SOLCAST_ON_APP_LAUNCH,
        CT2_DISPLAY_MODE,
        SHOW_STRING_TOTALS_AS_PERCENTAGE,
        GENERATION_VIEW_DATA,
        SHOW_INVERTER_CONSUMPTION,
        SHOW_BATTERY_SOC_ON_DAILY_STATS,
        INVERTER_WORK_MODES,
        ALLOW_NEGATIVE_LOADS,
        SHOW_OUTPUT_ENERGY_ON_STATS,
        SHOW_ENERGY_SOURCE_USAGE_GRAPH_ON_STATS,
        IS_READ_ONLY,
        READ_ONLY_PASSCODE,
        TIME_PERIOD_GRAPH_STYLE_ON_STATS,
        SHOW_BATTERY_MAX_CURRENT_CHARGE,
        INVERTER_GENERATION,
        SHOW_TODAY_PERCENTAGE_SOLAR_FORECAST_ACHIEVED,
        USE_ROLLING_SOLAR_FORECAST_TOTAL_FOR_TODAY,
        INSTALLATION_PURCHASE_PRICE,
        DEDUCT_INVERTER_CONSUMPTION_FROM_GRID_AVOIDED,
        POWER_TAB_STYLE,
        POWER_TAB_FONT_SIZE,
        POWER_TAB_ITEMS
    }

    // Local in-memory only
    override var detectedActiveTemplate: String? = null

    override fun clearDisplaySettings() {
        sharedPreferences.edit {
            SharedPreferenceDisplayKey.entries.forEach {
                remove(it.name)
            }
        }
    }

    override fun clearDeviceSettings() {
        sharedPreferences.edit {
            SharedPreferenceDeviceKey.entries.forEach {
                remove(it.name)
            }
        }
    }

    override var colorTheme: ColorThemeMode
        get() = ColorThemeMode.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.COLOR_THEME_MODE.name, ColorThemeMode.Auto.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.COLOR_THEME_MODE.name, value.value)
            }
        }

    override var showGraphValueDescriptions: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_GRAPH_VALUE_DESCRIPTIONS.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_GRAPH_VALUE_DESCRIPTIONS.name, value)
            }
        }

    override var shouldCombineCT2WithPVPower: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOULD_COMBINE_CT2_WITH_PVPOWER.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOULD_COMBINE_CT2_WITH_PVPOWER.name, value)
            }
        }

    override var powerStationDetail: PowerStationDetail?
        get() {
            val data: String? = sharedPreferences.getString(SharedPreferenceDeviceKey.POWER_STATION_DETAIL.name, null) ?: return null

            return Gson().fromJson(data, object : TypeToken<PowerStationDetail>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDeviceKey.POWER_STATION_DETAIL.name, jsonString)
            }
        }

    override var shouldCombineCT2WithLoadsPower: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOULD_COMBINE_CT2_WITH_LOADSPOWER.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOULD_COMBINE_CT2_WITH_LOADSPOWER.name, value)
            }
        }

    override var feedInPriceRates: List<EnergyPriceRate>
        get() {
            val stored = sharedPreferences.getString(SharedPreferenceDisplayKey.FEED_IN_PRICE_RATES.name, null)
            val rates = runCatching { Gson().fromJson<List<EnergyPriceRate>>(stored, object : TypeToken<List<EnergyPriceRate>>() {}.type) }.getOrNull()
            if (!rates.isNullOrEmpty()) return rates
            val migrated = listOf(EnergyPriceRate(feedInUnitPrice))
            feedInPriceRates = migrated
            return migrated
        }
        set(value) {
            sharedPreferences.edit { putString(SharedPreferenceDisplayKey.FEED_IN_PRICE_RATES.name, Gson().toJson(value)) }
        }

    override var gridImportPriceRates: List<EnergyPriceRate>
        get() {
            val stored = sharedPreferences.getString(SharedPreferenceDisplayKey.GRID_IMPORT_PRICE_RATES.name, null)
            val rates = runCatching { Gson().fromJson<List<EnergyPriceRate>>(stored, object : TypeToken<List<EnergyPriceRate>>() {}.type) }.getOrNull()
            if (!rates.isNullOrEmpty()) return rates
            val migrated = listOf(EnergyPriceRate(gridImportUnitPrice))
            gridImportPriceRates = migrated
            return migrated
        }
        set(value) {
            sharedPreferences.edit { putString(SharedPreferenceDisplayKey.GRID_IMPORT_PRICE_RATES.name, Gson().toJson(value)) }
        }

    private val gridImportUnitPrice: Double
        get() = (sharedPreferences.getString(SharedPreferenceDisplayKey.GRID_IMPORT_UNIT_PRICE.name, "0.15") ?: "0.15").toDouble()

    private val feedInUnitPrice: Double
        get() = (sharedPreferences.getString(SharedPreferenceDisplayKey.FEED_IN_UNIT_PRICE.name, "0.05") ?: "0.05").toDouble()

    override var currencyCode: String
        get() = sharedPreferences.getString(SharedPreferenceDisplayKey.CURRENCY_CODE.name, "GBP") ?: "GBP"
        set(value) {
            sharedPreferences.edit {
                putString(SharedPreferenceDisplayKey.CURRENCY_CODE.name, value)
            }
        }

    override var currencySymbol: String
        get() = sharedPreferences.getString(SharedPreferenceDisplayKey.CURRENCY_SYMBOL.name, "£") ?: "£"
        set(value) {
            sharedPreferences.edit {
                putString(SharedPreferenceDisplayKey.CURRENCY_SYMBOL.name, value)
            }
        }

    override var showGridTotals: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_GRID_TOTALS.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_GRID_TOTALS.name, value)
            }
        }

    override var showHomeTotal: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_HOME_TOTAL.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_HOME_TOTAL.name, value)
            }
        }

    override var showInverterIcon: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_ICON.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_ICON.name, value)
            }
        }

    override var showUsableBatteryOnly: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_USABLE_BATTERY_ONLY.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_USABLE_BATTERY_ONLY.name, value)
            }
        }

    override var showBatteryEstimate: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_ESTIMATE.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_ESTIMATE.name, value)
            }
        }

    override var selfSufficiencyEstimateMode: SelfSufficiencyEstimateMode
        get() = SelfSufficiencyEstimateMode.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.SELF_SUFFICIENCY_ESTIMATE_MODE.name, SelfSufficiencyEstimateMode.Off.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.SELF_SUFFICIENCY_ESTIMATE_MODE.name, value.value)
            }
        }

    override var showSunnyBackground: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_SUNNY_BACKGROUND.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_SUNNY_BACKGROUND.name, value)
            }
        }

    override var decimalPlaces: Int
        get() = sharedPreferences.getInt(SharedPreferenceDisplayKey.DECIMAL_PLACES.name, 2)
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.DECIMAL_PLACES.name, value)
            }
        }

    override var selectedDeviceSN: String?
        get() = sharedPreferences.getString(SharedPreferenceDeviceKey.SELECTED_DEVICE_SN.name, null)
        set(value) {
            sharedPreferences.edit {
                putString(SharedPreferenceDeviceKey.SELECTED_DEVICE_SN.name, value)
            }
        }

    override var devices: List<Device>
        get() {
            val key = SharedPreferenceDeviceKey.DEVICES.name
            val rawString = sharedPreferences.getString(key, null) ?: return emptyList()
            return try {
                DeviceCacheSerializer.decode(rawString)
            } catch (_: IllegalArgumentException) {
                // Includes serialization failures from old obfuscated or malformed caches.
                // An empty list leaves currentDevice unset so the home screen refetches it.
                // Preserve credentials, selection and every unrelated setting.
                sharedPreferences.edit { remove(key) }
                emptyList()
            }
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = DeviceCacheSerializer.encode(value)
                putString(SharedPreferenceDeviceKey.DEVICES.name, jsonString)
            }
        }

    override var refreshFrequency: RefreshFrequency
        get() = RefreshFrequency.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.REFRESH_FREQUENCY.name, RefreshFrequency.Auto.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.REFRESH_FREQUENCY.name, value.value)
            }
        }

    override var showBatteryTemperature: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_TEMPERATURE.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_TEMPERATURE.name, value)
            }
        }

    override var useColouredFlowLines: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.USE_COLOURED_FLOW_LINES.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.USE_COLOURED_FLOW_LINES.name, value)
            }
        }

    override var useLargeDisplay: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.USE_LARGE_DISPLAY.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.USE_LARGE_DISPLAY.name, value)
            }
        }

    override var isDemoUser: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDeviceKey.IS_DEMO_USER.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDeviceKey.IS_DEMO_USER.name, value)
            }
        }

    override var showFinancialSummary: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_ESTIMATED_EARNINGS.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_ESTIMATED_EARNINGS.name, value)
            }
        }

    override var displayUnit: DisplayUnit
        get() = DisplayUnit.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.DISPLAY_UNIT.name, DisplayUnit.Adaptive.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.DISPLAY_UNIT.name, value.value)
            }
        }

    override var showInverterTemperatures: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_TEMPERATURES.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_TEMPERATURES.name, value)
            }
        }

    override var selectedParameterGraphVariables: List<String>
        get() {
            val variables = sharedPreferences.getString(SharedPreferenceDisplayKey.SELECTED_PARAMETER_GRAPH_VARIABLES.name, Gson().toJson(listOf<String>()))
            return Gson().fromJson(variables, object : TypeToken<List<String>>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.SELECTED_PARAMETER_GRAPH_VARIABLES.name, jsonString)
            }
        }

    override var shouldInvertCT2: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOULD_INVERT_CT2.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOULD_INVERT_CT2.name, value)
            }
        }

    override var showInverterTypeNameOnPowerflow: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_TYPE_NAME_ON_POWERFLOW.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_TYPE_NAME_ON_POWERFLOW.name, value)
            }
        }

    override var showInverterStationNameOnPowerflow: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_PLANT_NAME_ON_POWERFLOW.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_PLANT_NAME_ON_POWERFLOW.name, value)
            }
        }

    override var deviceBatteryOverrides: Map<String, String>
        get() {
            val variables = sharedPreferences.getString(SharedPreferenceDeviceKey.BATTERY_CAPACITY_OVERRIDES.name, Gson().toJson(mapOf<String, String>()))
            return Gson().fromJson(variables, object : TypeToken<Map<String, String>>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDeviceKey.BATTERY_CAPACITY_OVERRIDES.name, jsonString)
            }
        }

    override var showLastUpdateTimestamp: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_LAST_UPDATE_TIMESTAMP.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_LAST_UPDATE_TIMESTAMP.name, value)
            }
        }

    override var solarRangeDefinitions: SolarRangeDefinitions
        get() {
            val data = sharedPreferences.getString(SharedPreferenceDisplayKey.SOLAR_RANGE_DEFINITIONS.name, Gson().toJson(SolarRangeDefinitions.defaults))
            return Gson().fromJson(data, object : TypeToken<SolarRangeDefinitions>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.SOLAR_RANGE_DEFINITIONS.name, jsonString)
            }
        }

    override var parameterGroups: List<ParameterGroup>
        get() {
            var data = sharedPreferences.getString(SharedPreferenceDisplayKey.PARAMETER_GROUPS.name, null)
            val gson = GsonBuilder()
                .registerTypeAdapter(
                    ParameterGroup::class.java, ParameterGroupDeserializer()
                ).create()

            if (data == null) {
                data = gson.toJson(ParameterGroup.defaults)
                parameterGroups = ParameterGroup.defaults
            }
            var returnValue: List<ParameterGroup> = gson.fromJson(data, object : TypeToken<List<ParameterGroup>>() {}.type)

            if (returnValue.isEmpty()) {
                returnValue = ParameterGroup.defaults
                parameterGroups = returnValue
            }

            return returnValue
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.PARAMETER_GROUPS.name, jsonString)
            }
        }

    override var solcastSettings: SolcastSettings
        get() {
            var data = sharedPreferences.getString(SharedPreferenceDisplayKey.SOLCAST_SETTINGS.name, null)

            if (data == null) {
                data = Json.encodeToString(SolcastSettings.defaults)
                solcastSettings = SolcastSettings.defaults
            }

            return Json.decodeFromString<SolcastSettings>(data)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Json.encodeToString(value)
                putString(SharedPreferenceDisplayKey.SOLCAST_SETTINGS.name, jsonString)
            }
        }

    override var dataCeiling: DataCeiling
        get() = DataCeiling.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.DATA_CEILING.name, DataCeiling.Mild.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.DATA_CEILING.name, value.value)
            }
        }

    override var totalYieldModel: TotalYieldModel
        get() = TotalYieldModel.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.TOTAL_YIELD_MODEL.name, TotalYieldModel.Off.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.TOTAL_YIELD_MODEL.name, value.value)
            }
        }

    override var showFinancialSummaryOnFlowPage: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_FINANCIAL_SUMMARY_ON_POWERFLOW.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_FINANCIAL_SUMMARY_ON_POWERFLOW.name, value)
            }
        }

    override var useTraditionalLoadFormula: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.USE_TRADITIONAL_LOAD_FORMULA.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.USE_TRADITIONAL_LOAD_FORMULA.name, value)
            }
        }

    override var powerFlowStrings: PowerFlowStringsSettings
        get() {
            var data = sharedPreferences.getString(SharedPreferenceDisplayKey.POWER_FLOW_STRINGS.name, null)
            if (data == null) {
                data = Gson().toJson(PowerFlowStringsSettings.defaults)
                powerFlowStrings = PowerFlowStringsSettings.defaults
            }

            return Gson().fromJson(data, object : TypeToken<PowerFlowStringsSettings>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.POWER_FLOW_STRINGS.name, jsonString)
            }
        }

    override var separateParameterGraphsByUnit: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SEPARATE_PARAMETER_GRAPHS_BY_UNIT.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SEPARATE_PARAMETER_GRAPHS_BY_UNIT.name, value)
            }
        }

    override var showBatterySOCAsPercentage: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_SOC_AS_PERCENTAGE.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_SOC_AS_PERCENTAGE.name, value)
            }
        }

    override var variables: List<Variable>
        get() {
            var data = sharedPreferences.getString(SharedPreferenceDisplayKey.VARIABLES.name, null)
            if (data == null) {
                data = Gson().toJson(listOf<Variable>())
                variables = listOf()
            }

            return Gson().fromJson(data, object : TypeToken<List<Variable>>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.VARIABLES.name, jsonString)
            }
        }

    override var showBatteryTimeEstimateOnWidget: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_ESTIMATED_TIME_ON_WIDGET.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_ESTIMATED_TIME_ON_WIDGET.name, value)
            }
        }

    override var showSelfSufficiencyStatsGraphOverlay: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_SELF_SUFFICIENCY_STATS_GRAPH_OVERLAY.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_SELF_SUFFICIENCY_STATS_GRAPH_OVERLAY.name, value)
            }
        }

    override var scheduleTemplates: List<ScheduleTemplateV3>
        get() {
            val v1Data = sharedPreferences.getString(SharedPreferenceDisplayKey.SCHEDULE_TEMPLATES.name, null)
            if (v1Data != null) {
                val v1Templates: List<ScheduleTemplateV1> = Gson().fromJson(v1Data, object : TypeToken<List<ScheduleTemplateV1>>() {}.type)
                val v3Templates: List<ScheduleTemplateV3> = v1Templates.map { v1 ->
                    val v3phases: List<SchedulePhaseV3> = v1.phases.map { v1Phase ->
                        val params: MutableMap<String, Double> = mutableMapOf(
                            "minSocOnGrid" to v1Phase.minSocOnGrid.toDouble()
                        )

                        if (v1Phase.mode in listOf(WorkModes.ForceCharge, WorkModes.ForceDischarge)) {
                            params["fdPwr"] = v1Phase.forceDischargePower.toDouble()
                            params["fdSoc"] = v1Phase.forceDischargePower.toDouble()
                        }

                        return@map SchedulePhaseV3(
                            id = v1Phase.id,
                            start = v1Phase.start,
                            end = v1Phase.end,
                            mode = v1Phase.mode,
                            extraParam = params
                        )
                    }

                    ScheduleTemplateV3(id = v1.id, name = v1.name, phases = v3phases)
                }

                // Save to v3
                this.scheduleTemplates = v3Templates

                // Remove v1
                sharedPreferences.edit { remove(SharedPreferenceDisplayKey.SCHEDULE_TEMPLATES.name) }

                return v3Templates
            } else {
                val v3Data = sharedPreferences.getString(SharedPreferenceDisplayKey.SCHEDULE_TEMPLATES_V3.name, null)
                if (v3Data == null) {
                    scheduleTemplates = emptyList()
                    return emptyList()
                } else {
                    return Gson().fromJson(v3Data, object : TypeToken<List<ScheduleTemplateV3>>() {}.type)
                }
            }
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.SCHEDULE_TEMPLATES_V3.name, jsonString)
            }
        }

    override var truncatedYAxisOnParameterGraphs: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.TRUNCATED_Y_AXIS_ON_PARAMETER_GRAPHS.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.TRUNCATED_Y_AXIS_ON_PARAMETER_GRAPHS.name, value)
            }
        }

    override var earningsModel: EarningsModel
        get() = EarningsModel.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.EARNINGS_MODEl.name, EarningsModel.Exported.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.EARNINGS_MODEl.name, value.value)
            }
        }

    override var summaryDateRange: SummaryDateRange
        get() {
            var data = sharedPreferences.getString(SharedPreferenceDisplayKey.SUMMARY_DATE_RANGE.name, null)
            if (data == null) {
                data = Gson().toJson(SummaryDateRangeSerialised(automatic = true, from = null, to = null))
                summaryDateRange = SummaryDateRange.Automatic
            }

            val deserialisedValue: SummaryDateRangeSerialised = Gson().fromJson(data, object : TypeToken<SummaryDateRangeSerialised>() {}.type)
            return if (deserialisedValue.automatic || deserialisedValue.from == null || deserialisedValue.to == null) {
                SummaryDateRange.Automatic
            } else {
                val from = deserialisedValue.from!!
                val to = deserialisedValue.to!!
                var fromLocalDate: LocalDate
                var toLocalDate: LocalDate

                if (from.year == 0 || from.month == 0) {
                    fromLocalDate = LocalDate.now()
                } else {
                    fromLocalDate = LocalDate.of(from.year, from.month, 1)
                }
                if (to.year == 0 || to.month == 0) {
                    toLocalDate = LocalDate.now()
                } else {
                    toLocalDate = LocalDate.of(to.year, to.month, 1)
                }

                SummaryDateRange.Manual(fromLocalDate, toLocalDate)
            }
        }
        set(value) {
            sharedPreferences.edit {
                val serialisedValue = when (value) {
                    is SummaryDateRange.Automatic -> SummaryDateRangeSerialised(automatic = true, from = null, to = null)
                    is SummaryDateRange.Manual -> SummaryDateRangeSerialised(
                        automatic = false, from = MonthYear(value.from.monthValue, value.from.year),
                        to = MonthYear(value.to.monthValue, value.to.year)
                    )
                }

                val jsonString = Gson().toJson(serialisedValue)
                putString(SharedPreferenceDisplayKey.SUMMARY_DATE_RANGE.name, jsonString)
            }
        }

    override var lastSolcastRefresh: LocalDateTime?
        get() {
            val epochMillis = sharedPreferences.getLong(SharedPreferenceDisplayKey.LAST_SOLCAST_REFRESH.name, 0)
            return if (epochMillis == 0L) {
                null
            } else {
                LocalDateTime.ofEpochSecond(epochMillis / 1000, (epochMillis % 1000 * 1_000_000).toInt(), ZoneOffset.UTC)
            }
        }
        set(value) {
            sharedPreferences.edit {
                if (value != null) {
                    val epochMillis = value.toInstant(ZoneOffset.UTC).toEpochMilli()
                    putLong(SharedPreferenceDisplayKey.LAST_SOLCAST_REFRESH.name, epochMillis)
                } else {
                    remove(SharedPreferenceDisplayKey.LAST_SOLCAST_REFRESH.name)
                }
            }
        }

    override var batteryData: BatteryData?
        get() {
            val data: String = sharedPreferences.getString(SharedPreferenceDisplayKey.BATTERY_DATA.name, null) ?: return null

            return Gson().fromJson(data, object : TypeToken<BatteryData>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.BATTERY_DATA.name, jsonString)
            }
        }

    override var widgetTapAction: WidgetTapAction
        get() = WidgetTapAction.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.WIDGET_TAP_ACTION.name, WidgetTapAction.Launch.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.WIDGET_TAP_ACTION.name, value.value)
            }
        }

    override var batteryTemperatureDisplayMode: BatteryTemperatureDisplayMode
        get() = BatteryTemperatureDisplayMode.fromInt(
            sharedPreferences.getInt(
                SharedPreferenceDisplayKey.BATTERY_TEMPERATURE_DISPLAY_MODE.name,
                BatteryTemperatureDisplayMode.Automatic.value
            )
        )
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.BATTERY_TEMPERATURE_DISPLAY_MODE.name, value.value)
            }
        }

    override var showInverterScheduleQuickLink: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_SCHEDULE_QUICK_LINK.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_SCHEDULE_QUICK_LINK.name, value)
            }
        }

    override var fetchSolcastOnAppLaunch: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.FETCH_SOLCAST_ON_APP_LAUNCH.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.FETCH_SOLCAST_ON_APP_LAUNCH.name, value)
            }
        }

    override var ct2DisplayMode: CT2DisplayMode
        get() = CT2DisplayMode.fromInt(sharedPreferences.getInt(SharedPreferenceDisplayKey.CT2_DISPLAY_MODE.name, CT2DisplayMode.Hidden.value))
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.CT2_DISPLAY_MODE.name, value.value)
            }
        }

    override var showStringTotalsAsPercentage: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_STRING_TOTALS_AS_PERCENTAGE.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_STRING_TOTALS_AS_PERCENTAGE.name, value)
            }
        }

    override var generationViewData: GenerationViewData?
        get() {
            val data: String? = sharedPreferences.getString(SharedPreferenceDisplayKey.GENERATION_VIEW_DATA.name, null) ?: return null

            return if (data != null) {
                Gson().fromJson(data, object : TypeToken<GenerationViewData>() {}.type)
            } else {
                null
            }
        }
        set(value) {
            sharedPreferences.edit {
                if (value == null) {
                    remove(SharedPreferenceDisplayKey.GENERATION_VIEW_DATA.name)
                } else {
                    val jsonString = Gson().toJson(value)
                    putString(SharedPreferenceDisplayKey.GENERATION_VIEW_DATA.name, jsonString)
                }
            }
        }

    override var showInverterConsumption: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_CONSUMPTION.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_INVERTER_CONSUMPTION.name, value)
            }
        }

    override var showBatterySOCOnDailyStats: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_SOC_ON_DAILY_STATS.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_SOC_ON_DAILY_STATS.name, value)
            }
        }

    override var workModes: List<String>
        get() {
            val workModes = sharedPreferences.getString(SharedPreferenceDisplayKey.INVERTER_WORK_MODES.name, Gson().toJson(listOf<String>()))
            return Gson().fromJson(workModes, object : TypeToken<List<String>>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                val jsonString = Gson().toJson(value)
                putString(SharedPreferenceDisplayKey.INVERTER_WORK_MODES.name, jsonString)
            }
        }

    override var allowNegativeLoad: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.ALLOW_NEGATIVE_LOADS.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.ALLOW_NEGATIVE_LOADS.name, value)
            }
        }

    override var showOutputEnergyOnStats: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_OUTPUT_ENERGY_ON_STATS.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_OUTPUT_ENERGY_ON_STATS.name, value)
            }
        }

    override var statsTimeUsageGraphStyle: StatsTimeUsageGraphStyle
        get() {
            val value = sharedPreferences.getInt(SharedPreferenceDisplayKey.TIME_PERIOD_GRAPH_STYLE_ON_STATS.name, StatsTimeUsageGraphStyle.Bar.value)
            return StatsTimeUsageGraphStyle.fromInt(value)
        }
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.TIME_PERIOD_GRAPH_STYLE_ON_STATS.name, value.value)
            }
        }

    override var showEnergySourceUsageGraphOnStats: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_ENERGY_SOURCE_USAGE_GRAPH_ON_STATS.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_ENERGY_SOURCE_USAGE_GRAPH_ON_STATS.name, value)
            }
        }

    override var isReadOnly: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.IS_READ_ONLY.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.IS_READ_ONLY.name, value)
            }
        }

    override var readOnlyPasscode: String
        get() = sharedPreferences.getString(SharedPreferenceDisplayKey.READ_ONLY_PASSCODE.name, "") ?: ""
        set(value) {
            sharedPreferences.edit {
                putString(SharedPreferenceDisplayKey.READ_ONLY_PASSCODE.name, value)
            }
        }

    override var showBatteryMaxCurrentCharge: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_MAX_CURRENT_CHARGE.name, false)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_BATTERY_MAX_CURRENT_CHARGE.name, value)
            }
        }

    override var inverterGeneration: InverterGeneration
        get() {
            val value = sharedPreferences.getInt(SharedPreferenceDisplayKey.INVERTER_GENERATION.name, InverterGeneration.Unknown.value)
            return InverterGeneration.fromInt(value)
        }
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.INVERTER_GENERATION.name, value.value)
            }
        }

    override var showTodayPercentageSolarForecastAchieved: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.SHOW_TODAY_PERCENTAGE_SOLAR_FORECAST_ACHIEVED.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.SHOW_TODAY_PERCENTAGE_SOLAR_FORECAST_ACHIEVED.name, value)
            }
        }

    override var useRollingSolarForecastTotalForToday: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.USE_ROLLING_SOLAR_FORECAST_TOTAL_FOR_TODAY.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.USE_ROLLING_SOLAR_FORECAST_TOTAL_FOR_TODAY.name, value)
            }
        }

    override var installationPurchasePrice: Double
        get() = sharedPreferences.getFloat(SharedPreferenceDisplayKey.INSTALLATION_PURCHASE_PRICE.name, 0.0f).toDouble()
        set(value) {
            sharedPreferences.edit {
                putFloat(SharedPreferenceDisplayKey.INSTALLATION_PURCHASE_PRICE.name, value.toFloat())
            }
        }

    override var deductInverterConsumptionFromGridAvoided: Boolean
        get() = sharedPreferences.getBoolean(SharedPreferenceDisplayKey.DEDUCT_INVERTER_CONSUMPTION_FROM_GRID_AVOIDED.name, true)
        set(value) {
            sharedPreferences.edit {
                putBoolean(SharedPreferenceDisplayKey.DEDUCT_INVERTER_CONSUMPTION_FROM_GRID_AVOIDED.name, value)
            }
        }

    override var powerTabStyle: PowerTabStyle
        get() {
            val value = sharedPreferences.getInt(SharedPreferenceDisplayKey.POWER_TAB_STYLE.name, PowerTabStyle.Flow.value)
            return PowerTabStyle.fromInt(value)
        }
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.POWER_TAB_STYLE.name, value.value)
            }
        }

    override var powerTabFontSize: Int
        get() = sharedPreferences.getInt(SharedPreferenceDisplayKey.POWER_TAB_FONT_SIZE.name, 28)
        set(value) {
            sharedPreferences.edit {
                putInt(SharedPreferenceDisplayKey.POWER_TAB_FONT_SIZE.name, value)
            }
        }

    override var powerTabItems: List<SelectablePowerTabItem>
        get() {
            val data = sharedPreferences.getString(SharedPreferenceDisplayKey.POWER_TAB_ITEMS.name, null)
                ?: return SelectablePowerTabItem.defaults

            return Gson().fromJson(data, object : TypeToken<List<SelectablePowerTabItem>>() {}.type)
        }
        set(value) {
            sharedPreferences.edit {
                putString(SharedPreferenceDisplayKey.POWER_TAB_ITEMS.name, Gson().toJson(value))
            }
        }
}
