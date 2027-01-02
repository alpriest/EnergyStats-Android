package com.alpriest.energystats.ui.flow

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alpriest.energystats.preview.FakeConfigManager
import com.alpriest.energystats.preview.FakeUserManager
import com.alpriest.energystats.shared.config.ConfigManaging
import com.alpriest.energystats.shared.models.AppSettings
import com.alpriest.energystats.shared.models.ColorThemeMode
import com.alpriest.energystats.shared.models.demo
import com.alpriest.energystats.shared.network.DemoNetworking
import com.alpriest.energystats.shared.network.Networking
import com.alpriest.energystats.ui.flow.home.LoadedPowerFlowView
import com.alpriest.energystats.ui.flow.home.LoadedPowerFlowViewModel
import com.alpriest.energystats.ui.flow.home.previewLoadedPowerFlowViewModel
import com.alpriest.energystats.ui.flow.powerflowstate.PendingUpdateMessageState
import com.alpriest.energystats.ui.flow.powerflowstate.UiUpdateMessageState
import com.alpriest.energystats.ui.login.UserManaging
import com.alpriest.energystats.ui.settings.inverter.schedule.PopupScheduleSummaryView
import com.alpriest.energystats.ui.settings.inverter.schedule.templates.TemplateStore
import com.alpriest.energystats.ui.settings.inverter.schedule.templates.TemplateStoring
import com.alpriest.energystats.ui.theme.EnergyStatsTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDateTime

@Composable
fun LoadedLatestDataAsFlowView(
    viewModel: PowerFlowTabViewModel,
    configManager: ConfigManaging,
    loadedPowerFlowViewModel: LoadedPowerFlowViewModel,
    appSettingsStream: StateFlow<AppSettings>,
    network: Networking,
    userManager: UserManaging,
    templateStore: TemplateStoring
) {
    LoadedLatestDataAsFlowView(
        updateMessageStream = viewModel.updateMessage,
        configManager = configManager,
        loadedPowerFlowViewModel = loadedPowerFlowViewModel,
        appSettingsStream = appSettingsStream,
        network = network,
        userManager = userManager,
        templateStore = templateStore
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoadedLatestDataAsFlowView(
    updateMessageStream: StateFlow<UiUpdateMessageState>,
    configManager: ConfigManaging,
    loadedPowerFlowViewModel: LoadedPowerFlowViewModel,
    appSettingsStream: StateFlow<AppSettings>,
    network: Networking,
    userManager: UserManaging,
    templateStore: TemplateStoring
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    val appSettings = appSettingsStream.collectAsState().value

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Box {
            if (appSettings.showInverterScheduleQuickLink) {
                Column(
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "Inverter schedule",
                        modifier = Modifier
                            .clickable {
                                showBottomSheet = true
                            }
                            .align(Alignment.End)
                    )

                    appSettings.detectedActiveTemplate?.let {
                        Text(it)
                    }
                }
            }

            LoadedPowerFlowView(
                configManager = configManager,
                updateMessageStream = updateMessageStream,
                loadedPowerFlowViewModel = loadedPowerFlowViewModel,
                appSettingsStream = appSettingsStream
            )

            if (showBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest = {
                        showBottomSheet = false
                    },
                    sheetState = sheetState,
                    contentWindowInsets = { WindowInsets.Companion.safeDrawing }
                ) {
                    Column(modifier = Modifier.Companion.fillMaxHeight()) {
                        PopupScheduleSummaryView(configManager, userManager, network, templateStore).Content()
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
fun LoadedLatestDataAsFlowViewPreview() {
    val configManager = remember { FakeConfigManager() }
    val updateMessageStream = remember {
        MutableStateFlow(UiUpdateMessageState(PendingUpdateMessageState(30, LocalDateTime.now())))
    }

    EnergyStatsTheme(colorThemeMode = ColorThemeMode.Light) {
        LoadedLatestDataAsFlowView(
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
