package com.alpriest.energystats.ui.flow

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alpriest.energystats.preview.FakeConfigManager
import com.alpriest.energystats.preview.FakeUserManager
import com.alpriest.energystats.shared.config.ConfigManaging
import com.alpriest.energystats.shared.models.AppSettings
import com.alpriest.energystats.shared.models.ColorThemeMode
import com.alpriest.energystats.shared.models.PowerTabItem
import com.alpriest.energystats.shared.models.demo
import com.alpriest.energystats.shared.network.DemoNetworking
import com.alpriest.energystats.shared.network.Networking
import com.alpriest.energystats.ui.flow.home.LoadedPowerFlowViewModel
import com.alpriest.energystats.ui.flow.home.previewLoadedPowerFlowViewModel
import com.alpriest.energystats.ui.flow.powerflowstate.PendingUpdateMessageState
import com.alpriest.energystats.ui.flow.powerflowstate.UiUpdateMessageState
import com.alpriest.energystats.ui.login.UserManaging
import com.alpriest.energystats.ui.settings.inverter.schedule.templates.TemplateStore
import com.alpriest.energystats.ui.settings.inverter.schedule.templates.TemplateStoring
import com.alpriest.energystats.ui.theme.EnergyStatsTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDateTime

@Composable
fun LoadedLatestDataAsListView(
    viewModel: PowerFlowTabViewModel,
    configManager: ConfigManaging,
    loadedPowerFlowViewModel: LoadedPowerFlowViewModel,
    appSettingsStream: StateFlow<AppSettings>,
    network: Networking,
    userManager: UserManaging,
    templateStore: TemplateStoring
) {
    LoadedLatestDataAsListView(
        updateMessageStream = viewModel.updateMessage,
        configManager = configManager,
        loadedPowerFlowViewModel = loadedPowerFlowViewModel,
        appSettingsStream = appSettingsStream,
        network = network,
        userManager = userManager,
        templateStore = templateStore)
}

@Composable
fun LoadedLatestDataAsListView(
    updateMessageStream: StateFlow<UiUpdateMessageState>,
    configManager: ConfigManaging,
    loadedPowerFlowViewModel: LoadedPowerFlowViewModel,
    appSettingsStream: StateFlow<AppSettings>,
    network: Networking,
    userManager: UserManaging,
    templateStore: TemplateStoring
) {
    val scrollState = rememberScrollState()
    val appSettings = appSettingsStream.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .verticalScroll(scrollState)
    ) {
        appSettings.powerTabItems.filter { it.isSelected }.forEach {
            when (it.item) {
                PowerTabItem.CurrentSolar -> TODO()
                PowerTabItem.CurrentGrid -> TODO()
                PowerTabItem.CurrentCT2 -> TODO()
                PowerTabItem.CurrentHome -> TODO()
                PowerTabItem.CurrentBattery -> TODO()
                PowerTabItem.CurrentBatteryExtra -> TODO()
                PowerTabItem.CurrentBatterySoC -> TODO()
                PowerTabItem.TotalSolar -> TODO()
                PowerTabItem.TotalGridIn -> TODO()
                PowerTabItem.TotalGridOut -> TODO()
                PowerTabItem.TotalHome -> TODO()
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
fun LoadedLatestDataAsListViewPreview() {
    val configManager = remember { FakeConfigManager() }
    val updateMessageStream = remember {
        MutableStateFlow(UiUpdateMessageState(PendingUpdateMessageState(30, LocalDateTime.now())))
    }

    EnergyStatsTheme(colorThemeMode = ColorThemeMode.Light) {
        LoadedLatestDataAsListView(
            updateMessageStream = updateMessageStream,
            configManager = configManager,
            loadedPowerFlowViewModel = previewLoadedPowerFlowViewModel,
            appSettingsStream = remember { MutableStateFlow(AppSettings.demo()) },
            network = remember { DemoNetworking() },
            userManager = remember { FakeUserManager() },
            templateStore = remember { TemplateStore(configManager) }
        )
    }
}
